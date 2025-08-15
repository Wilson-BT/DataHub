import { computed, reactive, ref } from 'vue';
import { useRoute } from 'vue-router';
import { defineStore } from 'pinia';
import { useLoading } from '@sa/hooks';
import { loginRSA } from '@/config/auth.config';
import { fetchGetUserInfo, fetchLogin, LoginParams } from '@/service/api';
import { cleanupOldSessions } from '@/service/api/data-query';
import { useRouterPush } from '@/hooks/common/router';
import { localStg } from '@/utils/storage';
import { SetupStoreId } from '@/enum';
import { $t } from '@/locales';
// import { encryptPassword } from '@/utils/encrypt'; // 需要安装jsencrypt后启用
import { useRouteStore } from '../route';
import { useTabStore } from '../tab';
import { clearAuthStorage, getToken } from './shared';

export const useAuthStore = defineStore(SetupStoreId.Auth, () => {
  const route = useRoute();
  const routeStore = useRouteStore();
  const tabStore = useTabStore();
  const { toLogin, redirectFromLogin } = useRouterPush(false);
  const { loading: loginLoading, startLoading, endLoading } = useLoading();

  const token = ref(getToken());

  // 更新token方法
  function updateToken(newToken: string) {
    localStg.set('token', newToken);
    token.value = newToken;
  }

  const userInfo: Api.Auth.UserInfo = reactive({
    id: 0,
    userId: '',
    roleId: 0,
    roleName: '',
    roleType: '',
    userName: '',
    roles: [],
    buttons: []
  });

  /** is super role in static route */
  const isStaticSuper = computed(() => {
    const { VITE_AUTH_ROUTE_MODE } = import.meta.env;

    return VITE_AUTH_ROUTE_MODE === 'static' && userInfo.roleType === 'ADMIN';
  });

  const isAdmin = computed(() => {
    return userInfo.roleType === 'ADMIN';
  });

  /** Is login */
  const isLogin = computed(() => Boolean(token.value));

  /** Reset auth store */
  async function resetStore() {
    const authStore = useAuthStore();

    recordUserId();

    clearAuthStorage();

    // 清除路由权限缓存
    localStg.remove('userRoutePermissions');

    authStore.$reset();

    if (!route.meta.constant) {
      await toLogin();
    }

    tabStore.cacheTabs();
    routeStore.resetStore();
  }

  /** Record the user ID of the previous login session Used to compare with the current user ID on next login */
  function recordUserId() {
    if (!userInfo.userId) {
      return;
    }

    // Store current user ID locally for next login comparison
    localStg.set('lastLoginUserId', userInfo.userId);
  }

  /**
   * Check if current login user is different from previous login user If different, clear all tabs
   *
   * @returns {boolean} Whether to clear all tabs
   */
  function checkTabClear(): boolean {
    if (!userInfo.userId) {
      return false;
    }

    const lastLoginUserId = localStg.get('lastLoginUserId');

    // Clear all tabs if current user is different from previous user
    if (!lastLoginUserId || lastLoginUserId !== userInfo.userId) {
      localStg.remove('globalTabs');
      tabStore.clearTabs();

      // 清除上一个用户的路由权限缓存
      localStg.remove('userRoutePermissions');

      localStg.remove('lastLoginUserId');
      return true;
    }

    localStg.remove('lastLoginUserId');
    return false;
  }

  /**
   * Login
   *
   * @param userName User name
   * @param password Password
   * @param [redirect=true] Whether to redirect after login. Default is `true`
   */
  async function login(userName: string, password: string, redirect = true) {
    startLoading();

    const processedPassword = password;

    // RSA加密密码（需要安装jsencrypt后启用）
    // if (loginRSA) {
    //   try {
    //     processedPassword = await encryptPassword(password);
    //   } catch (error) {
    //     console.error('密码加密失败:', error);
    //     window.$message?.error('登录失败：密码加密错误');
    //     endLoading();
    //     return;
    //   }
    // }

    const loginParams: LoginParams = {
      username: userName,
      password: processedPassword
    };

    const { data: loginToken, error } = await fetchLogin(loginParams);

    if (!error) {
      const pass = await loginByToken(loginToken);

      if (pass) {
        // Check if the tab needs to be cleared
        const isClear = checkTabClear();
        let needRedirect = redirect;

        if (isClear) {
          // If the tab needs to be cleared,it means we don't need to redirect.
          needRedirect = false;
        }
        await redirectFromLogin(needRedirect);

        window.$notification?.success({
          title: $t('page.login.common.loginSuccess'),
          message: $t('page.login.common.welcomeBack', { userName: userInfo.userName }),
          duration: 4500
        });
      }
    } else {
      resetStore();
    }

    endLoading();
  }

  async function loginByToken(loginToken: Api.Auth.LoginToken) {
    // 1. stored in the localStorage, the later requests need it in headers
    localStg.set('token', loginToken.token);

    // 2. get user info
    const pass = await getUserInfo();

    if (pass) {
      token.value = loginToken.token;

      return true;
    }

    return false;
  }

  async function getUserInfo() {
    // 获取用户信息
    if (userInfo.userId) {
      return true;
    }

    const { data: info, error } = await fetchGetUserInfo();

    if (!error && info) {
      // 获取角色信息（使用类型断言访问 roleId）
      const isAdmin = (info as any).roleId === 1;

      // 兼容处理返回的数据格式，映射到 UserInfo 类型
      const userData: Api.Auth.UserInfo = {
        id: Number(info.id) || 0,
        userId: info.id?.toString() || '',
        userName: info.userName || '',
        nickname: info.userName || '',  // 使用 userName 作为 nickname
        email: info.email || '',
        phone: info.phone || '',
        roleId: info.roleId || 0,
        roleName: info.roleName || '',
        roleType: info.roleType || '',
        // 根据角色ID设置角色，如果是1则为admin角色
        roles: isAdmin ? ['admin'] : ['user'],
        // 默认按钮权限
        buttons: ['create', 'edit', 'delete'],
        // 可选字段
        permissions: [],
        createTime: info.createTime,
        updateTime: info.updateTime
      };

      // 更新 store
      Object.assign(userInfo, userData);
      console.log('[DataHub认证] 👤 用户信息已更新:', userInfo);
      return true;
    }

    return false;
  }

  async function initUserInfo() {
    const hasToken = getToken();

    if (hasToken) {
      const pass = await getUserInfo();

      if (!pass) {
        resetStore();
      }
    }
  }

  /**
   * 退出登录并清理 sessions
   */
  async function logoutWithSessionCleanup() {
    try {
      // 在退出登录前清理所有 sessions
      await cleanupOldSessions();
      console.log('[DataHub认证] 🧹 Sessions 清理完成');
    } catch (error) {
      console.warn('[DataHub认证] ⚠️ Sessions 清理失败:', error);
      // 即使清理失败也继续退出登录流程
    }

    // 执行正常的退出登录流程
    await resetStore();
  }

  return {
    token,
    userInfo,
    isStaticSuper,
    isAdmin,
    isLogin,
    loginLoading,
    resetStore,
    login,
    initUserInfo,
    updateToken,
    logoutWithSessionCleanup
  };
});
