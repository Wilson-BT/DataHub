/**
 * 核心路由守卫文件
 *
 * 功能说明：
 * 1. 用户认证检查（登录状态验证）
 * 2. 权限验证（角色权限检查）
 * 3. 路由重定向逻辑
 * 4. 初始化路由数据
 * 5. 处理登录页面的特殊逻辑
 *
 * 核心逻辑：
 * - 检查用户是否已登录（token 验证）
 * - 验证用户是否有访问当前路由的权限
 * - 处理未登录用户的重定向
 * - 处理权限不足的重定向
 * - 管理路由数据的初始化
 *
 * 路由类型：
 * - 常量路由：无需认证即可访问（如登录页、错误页）
 * - 认证路由：需要登录后才能访问
 * - 权限路由：需要特定角色权限才能访问
 */

import type {
  LocationQueryRaw,
  NavigationGuardNext,
  RouteLocationNormalized,
  RouteLocationRaw,
  RouteRecordNormalized,
  Router
} from 'vue-router';
import type { RouteKey, RoutePath } from '@elegant-router/types';
import { useAuthStore } from '@/store/modules/auth';
import { useRouteStore } from '@/store/modules/route';
import { localStg } from '@/utils/storage';
import { getRouteName } from '@/router/elegant/transform';

/**
 * 检查用户是否有访问当前路由的权限
 *
 * 权限判断逻辑：
 * 1. 如果用户是超级管理员，直接返回true
 * 2. 检查当前路由是否在已注册的路由列表中
 * 3. 如果路由存在且用户有对应权限，返回true
 *
 * @param to 目标路由
 * @param router Vue Router实例
 * @param authStore 认证状态存储
 * @returns 是否有权限访问
 */
function checkRouteAuth(
  to: RouteLocationNormalized,
  router: Router,
  authStore: ReturnType<typeof useAuthStore>
): boolean {
  // 如果是超级管理员，直接返回true
  if (authStore.isStaticSuper) {
    return true;
  }

  // 获取当前路由名称
  const routeName = to.name as string;
  if (!routeName) {
    return false;
  }

  // 获取所有已注册的路由
  const routes = router.getRoutes();
  // 检查路由是否存在
  const routeExists = routes.some(route => route.name === routeName);
  if (!routeExists) {
    return false;
  }
  // 默认情况下，如果路由存在且用户已登录，允许访问
  return true;
}

/**
 * 获取智能重定向路径
 * 
 * 逻辑：
 * 1. 首先检查环境变量配置的 VITE_ROUTE_HOME 路由是否在用户权限路由中存在
 * 2. 如果存在，重定向到该路由
 * 3. 如果不存在，重定向到用户权限路由中的第一个路由
 * 4. 如果没有权限路由，则重定向到默认的 /home
 * 
 * @returns 重定向路径
 */
function getSmartRedirectPath(): string {
  const routeStore = useRouteStore();
  
  // 获取默认首页路径
  const defaultHomePath = `/${import.meta.env.VITE_ROUTE_HOME || 'home'}`;
  
  // 获取用户的认证路由列表
  const authRoutes = routeStore.getAuthRoutes();
  
  if (!authRoutes || authRoutes.length === 0) {
    return defaultHomePath;
  }
  
  // 检查默认首页路由是否在认证路由中存在
  const homeRouteExists = authRoutes.some(route => {
    const routePath = route.path;
    return routePath === defaultHomePath;
  });
  
  if (homeRouteExists) {
    return defaultHomePath;
  }
  
  // 如果默认首页路由不存在，使用认证路由中的第一个路由
  const firstAuthRoute = authRoutes[0];
  
  return firstAuthRoute?.path || defaultHomePath;
}

/**
 * 创建核心路由守卫
 *
 * 功能：
 * - 在每次路由切换前进行安全检查
 * - 处理用户认证和权限验证
 * - 管理路由重定向逻辑
 *
 * 检查流程：
 * 1. 初始化路由数据（如果需要）
 * 2. 获取用户登录状态和权限信息
 * 3. 判断目标路由是否需要认证
 * 4. 验证用户权限是否满足要求
 * 5. 执行相应的跳转或拦截操作
 *
 * 重定向规则：
 * - 已登录访问登录页 → 跳转到首页
 * - 常量路由 → 直接允许访问
 * - 未登录访问认证路由 → 跳转到登录页
 * - 权限不足 → 跳转到403页面
 * - 正常访问 → 继续路由流程
 *
 * @param router Vue Router 实例
 */
export function createRouteGuard(router: Router) {
  router.beforeEach(async (to, from, next) => {
    // ==================== 步骤1: 路由初始化检查 ====================
    const location = await initRoute(to);

    if (location) {
      next(location);
      return;
    }

    // ==================== 步骤2: 获取认证状态和路由配置 ====================
    const authStore = useAuthStore();

    // 定义关键路由名称
    const rootRoute: RouteKey = 'root';
    const loginRoute: RouteKey = 'login';
    const noAuthorizationRoute: RouteKey = '403';

    // ==================== 步骤3: 检查登录状态和路由权限要求 ====================
    const isLogin = Boolean(localStg.get('token'));
    const needLogin = !to.meta.constant;

    // ==================== 步骤4: 权限验证 ====================
    const hasAuth = checkRouteAuth(to, router, authStore);

    // ==================== 步骤5: 路由场景处理 ====================

    // 场景1: 已登录用户访问登录页，重定向到首页
    if (to.name === loginRoute && isLogin) {
      next({ name: rootRoute });
      return;
    }

    // 场景2: 访问常量路由（如错误页），直接允许
    if (!needLogin) {
      handleRouteSwitch(to, from, next, router);
      return;
    }

    // 场景3: 未登录用户访问需要认证的路由，重定向到登录页
    if (!isLogin) {
      next({ name: loginRoute, query: { redirect: to.fullPath } });
      return;
    }

    // 场景4: 已登录但权限不足，重定向到有权限的第一个路由
    if (!hasAuth) {
      // 查找用户有权限访问的第一个认证路由
      const firstAuthorizedRoute = findFirstAuthorizedRoute(router.getRoutes());
      
      if (firstAuthorizedRoute) {
        next({ name: firstAuthorizedRoute.name });
      } else {
        next({ name: noAuthorizationRoute });
      }
      return;
    }

    // 场景5: 正常访问，继续路由流程
    handleRouteSwitch(to, from, next, router);
  });
}

/**
 * 初始化路由数据
 *
 * 功能：
 * - 在首次访问或页面刷新时初始化路由系统
 * - 处理常量路由和认证路由的初始化
 * - 管理未登录用户的路由访问
 *
 * 初始化流程：
 * 1. 检查常量路由是否已初始化
 * 2. 检查用户登录状态
 * 3. 根据登录状态初始化相应的路由
 * 4. 处理初始化过程中的重定向
 *
 * 返回值：
 * - null: 无需重定向，继续正常路由流程
 * - RouteLocationRaw: 需要重定向到指定位置
 *
 * @param to 目标路由对象
 * @returns 重定向位置或null
 */
async function initRoute(to: RouteLocationNormalized): Promise<RouteLocationRaw | null> {
  const routeStore = useRouteStore();

  const notFoundRoute: RouteKey = 'not-found';
  const isNotFoundRoute = to.name === notFoundRoute;

  // ==================== 阶段1: 常量路由初始化检查 ====================
  if (!routeStore.isInitConstantRoute) {
    await routeStore.initConstantRoute();

    // 常量路由初始化完成后，重定向到原始路由
    // 这是因为在路由未初始化时，可能被"not-found"路由捕获
    const path = to.fullPath;
    const location: RouteLocationRaw = {
      path,
      replace: true,
      query: to.query,
      hash: to.hash
    };

    return location;
  }

  // ==================== 阶段2: 用户登录状态检查 ====================
  const isLogin = Boolean(localStg.get('token'));

  // ==================== 阶段3: 未登录用户处理 ====================
  if (!isLogin) {
    // 如果是常量路由且不是404页面，允许访问
    if (to.meta.constant && !isNotFoundRoute) {
      return null;
    }
    
    // 未登录用户访问需要认证的路由，重定向到登录页
    const loginRoute: RouteKey = 'login';
    const query = getRouteQueryOfLoginRoute(to, routeStore.routeHome);

    const location: RouteLocationRaw = {
      name: loginRoute,
      query
    };

    return location;
  }

  // ==================== 阶段4: 认证路由初始化 ====================
  if (!routeStore.isInitAuthRoute) {
    // 初始化认证路由
    await routeStore.initAuthRoute();

    // 认证路由初始化完成后，处理可能的重定向
    if (isNotFoundRoute) {
      const rootRoute: RouteKey = 'root';
      const isFromRoot = to.redirectedFrom?.name === rootRoute;
      
      let path: string;
      
      if (isFromRoot) {
        // 如果是从根路由重定向过来的404，执行智能重定向逻辑
        path = getSmartRedirectPath();
      } else {
        path = to.fullPath;
      }

      const location: RouteLocationRaw = {
        path,
        replace: true,
        query: to.query,
        hash: to.hash
      };

      return location;
    }
  }

  // ==================== 阶段5: 用户权限获取 ====================
  await routeStore.onRouteSwitchWhenLoggedIn();

  // ==================== 阶段6: 最终路由验证 ====================
  // 认证路由已初始化，如果不是404路由，则允许访问
  if (!isNotFoundRoute) {
    return null;
  }

  // 如果被404路由捕获，检查路由是否在全局认证路由中存在
  const exist = await routeStore.getIsAuthRouteExist(to.path as RoutePath);

  const noPermissionRoute: RouteKey = '403';

  if (exist) {
    const location: RouteLocationRaw = {
      name: noPermissionRoute
    };

    return location;
  }

  return null;
}

/**
 * 查找路由的第一个可见子路由
 *
 * 功能：
 * - 通过Vue Router获取路由数据，查找第一个可访问的子路由
 * - 过滤掉隐藏的菜单项
 * - 返回第一个有效的子路由路径
 *
 * @param routeName 父路由名称
 * @param routes 路由记录数组
 * @returns 第一个子路由的路径，如果没有则返回null
 */
function findFirstVisibleChildRoute(routeName: string, routes: RouteRecordNormalized[]): string | null {
  // 查找目标路由
  const targetRoute = routes.find((route: RouteRecordNormalized) => route.name === routeName);

  if (!targetRoute || !targetRoute.children || targetRoute.children.length === 0) {
    return null;
  }

  // 按order排序，找到第一个可见的子路由
  const visibleChildren = targetRoute.children
    .filter((child: any) => !child.meta?.hideInMenu)
    .sort((a: any, b: any) => {
      const orderA = a.meta?.order || 999;
      const orderB = b.meta?.order || 999;
      return orderA - orderB;
    });

  if (visibleChildren.length > 0) {
    return visibleChildren[0].path;
  }

  return null;
}

/**
 * 检查路由是否有可见的子路由
 *
 * @param routeName 路由名称
 * @param routes 路由记录数组
 * @returns 是否有可见的子路由
 */
function hasVisibleChildren(routeName: string, routes: RouteRecordNormalized[]): boolean {
  // 查找目标路由
  const targetRoute = routes.find((route: RouteRecordNormalized) => route.name === routeName);

  if (!targetRoute || !targetRoute.children || targetRoute.children.length === 0) {
    return false;
  }

  return targetRoute.children.some((child: any) => !child.meta?.hideInMenu);
}

/**
 * 查找用户有权限访问的第一个认证路由
 * 
 * 功能：
 * - 遍历所有已注册的路由
 * - 过滤出非常量路由（需要认证的路由）
 * - 返回第一个有权限访问的路由
 * 
 * @param routes 路由记录数组
 * @returns 有权限访问的第一个路由，如果没有则返回null
 */
function findFirstAuthorizedRoute(
  routes: RouteRecordNormalized[]
): RouteRecordNormalized | null {
  // 过滤出非常量路由（需要认证的路由）
  const authRoutes = routes.filter(route => 
    // 排除常量路由（登录页、错误页等）
    !route.meta?.constant && 
    // 排除隐藏的菜单项
    !route.meta?.hideInMenu &&
    // 排除特殊路由（如根路由、重定向路由等）
    route.name !== 'root' && 
    route.name !== 'not-found' && 
    route.name !== '403' && 
    route.name !== '404' && 
    route.name !== '500'
  );
  
  // 按照菜单顺序排序
  authRoutes.sort((a, b) => {
    const orderA = a.meta?.order || 999;
    const orderB = b.meta?.order || 999;
    return orderA - orderB;
  });
  
  return authRoutes[0];
}

function handleRouteSwitch(to: RouteLocationNormalized, from: RouteLocationNormalized, next: NavigationGuardNext, router: Router) {
  // 处理外部链接路由
  // 如果路由配置中包含href属性，表示这是一个外部链接
  // 使用window.open在新标签页中打开外部链接
  // 然后将用户留在当前页面（通过返回from路由）
  if (to.meta.href) {
    // 在新标签页中打开外部链接
    window.open(to.meta.href, '_blank');

    // 阻止实际导航，保持用户在当前页面
    // 通过返回用户之前的路由位置实现
    next({ path: from.fullPath, replace: true, query: from.query, hash: from.hash });

    return;
  }

  const routes: RouteRecordNormalized[] = router.getRoutes();
  // 检查是否访问的是有子路由的父级路由
  if (to.name && hasVisibleChildren(to.name as string, routes)) {
    const firstChildPath = findFirstVisibleChildRoute(to.name as string, routes);

    if (firstChildPath) {
      // 重定向到第一个子路由
      next({ path: firstChildPath, replace: true });
      return;
    }
  }

  next();
}

/**
 * 生成登录页面的查询参数
 *
 * 功能：
 * - 为登录页面生成包含重定向信息的查询参数
 * - 确保登录成功后能正确跳转到目标页面
 *
 * 参数处理：
 * - 如果目标路由是首页，不添加重定向参数
 * - 否则添加 redirect 参数，包含完整的目标路径
 *
 * @param to 目标路由对象
 * @param routeHome 首页路由名称
 * @returns 登录页面的查询参数对象
 */
function getRouteQueryOfLoginRoute(to: RouteLocationNormalized, routeHome: RouteKey) {
  const loginRoute: RouteKey = 'login';
  const redirect = to.fullPath;
  const [redirectPath, redirectQuery] = redirect.split('?');
  const redirectName = getRouteName(redirectPath as RoutePath);

  const isRedirectHome = routeHome === redirectName;

  const query: LocationQueryRaw = to.name !== loginRoute && !isRedirectHome ? { redirect } : {};

  if (isRedirectHome && redirectQuery) {
    query.redirect = `/?${redirectQuery}`;
  }

  return query;
}