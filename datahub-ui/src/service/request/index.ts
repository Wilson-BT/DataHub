import type { AxiosResponse } from 'axios';
import { BACKEND_ERROR_CODE, createFlatRequest, createRequest } from '@sa/axios';
import { useAuthStore } from '@/store/modules/auth';
import { $t } from '@/locales';
import { localStg } from '@/utils/storage';
import { getServiceBaseURL } from '@/utils/service';
import { CONTENT_TYPE } from '@/constants/http';
import { getAuthorization, showErrorMsg } from './shared';
import type { RequestInstanceState } from './type';

// Token刷新状态管理
let isRefreshing = false;
let failedQueue: Array<{resolve: (value: any) => void, reject: (reason?: any) => void, config: any}> = [];

const isHttpProxy = import.meta.env.DEV && import.meta.env.VITE_HTTP_PROXY === 'Y';
const { baseURL, otherBaseURL } = getServiceBaseURL(import.meta.env, isHttpProxy);
console.log('baseURL', baseURL); // datahub


function handleLogout() {
  const authStore = useAuthStore();
  authStore.resetStore();
}
// 处理等待队列
function processQueue(error: any, token: string | null = null) {
  failedQueue.forEach(({ resolve, reject, config }) => {
    if (error) {
      reject(error);
    } else {
      // 更新请求头中的token
      config.headers.token = token;
      resolve(config);
    }
  });
  failedQueue = [];
}

// Token刷新处理函数
async function handleTokenRefresh(response: AxiosResponse, instance: any): Promise<any> {
  const originalConfig = response.config;

  if (isRefreshing) {
    // 如果正在刷新，将请求加入队列
    return new Promise((resolve, reject) => {
      failedQueue.push({ resolve, reject, config: originalConfig });
    }).then(config => {
      return instance(config);
    });
  }

  isRefreshing = true;

  try {
    // 动态导入fetchRefreshToken避免循环依赖
    const { fetchRefreshToken } = await import('@/service/api/auth');
    const { data: refreshResult, error } = await fetchRefreshToken();

    if (!error && refreshResult?.token) {
      // 更新本地存储的token
      // 更新认证store中的token
      const authStore = useAuthStore();
      // console.log('refreshResult.token:',refreshResult.token)
      authStore.updateToken(refreshResult.token);

      // 处理等待队列
      processQueue(null, refreshResult.token);

      // 更新原始请求的token
      originalConfig.headers.token = refreshResult.token;

      // 重新发送原始请求
      return instance(originalConfig);
    }
    // 刷新失败，处理等待队列并登出
    processQueue(new Error('Token刷新失败'), null);
    handleLogout();
    return Promise.reject(new Error('Token刷新失败，请重新登录'));

  } catch (error) {
    // 刷新token失败，处理等待队列并登出
    console.error('Token刷新失败:', error);
    processQueue(error, null);
    handleLogout();
    return Promise.reject(error);
  } finally {
    isRefreshing = false;
  }
}

export const request = createFlatRequest<App.Service.Response, RequestInstanceState>(
  {
    baseURL, // 基础路径，后面会被拼接具体接口的 url 比如login等，如果开启了代理，那么后续会被代理到其他地址
    headers: {
      'Content-Type': CONTENT_TYPE.FORM_URLENCODED
    }
  },
  {
    async onRequest(config) {
      const tokenStr = getAuthorization();
      Object.assign(config.headers, { token: tokenStr });

      return config;
    },
    isBackendSuccess(response) {
      // when the backend response code is "0000"(default), it means the request is success
      // to change this logic by yourself, you can modify the `VITE_SERVICE_SUCCESS_CODE` in `.env` file
      return String(response.data.code) === import.meta.env.VITE_SERVICE_SUCCESS_CODE;
    },
    async onBackendFail(response, instance) {
      // const authStore = useAuthStore();
      const responseCode = String(response.data.code);

      function logoutAndCleanup() {
        handleLogout();
        window.removeEventListener('beforeunload', handleLogout);

        request.state.errMsgStack = request.state.errMsgStack.filter(msg => msg !== response.data.msg);
      }

      // when the backend response code is in `logoutCodes`, it means the user will be logged out and redirected to login page
      const logoutCodes = import.meta.env.VITE_SERVICE_LOGOUT_CODES?.split(',') || [];
      if (logoutCodes.includes(responseCode)) {
        handleLogout();
        return null;
      }

      // when the backend response code is in `modalLogoutCodes`, it means the user will be logged out by displaying a modal
      const modalLogoutCodes = import.meta.env.VITE_SERVICE_MODAL_LOGOUT_CODES?.split(',') || [];
      if (modalLogoutCodes.includes(responseCode) && !request.state.errMsgStack?.includes(response.data.msg)) {
        request.state.errMsgStack = [...(request.state.errMsgStack || []), response.data.msg];

        // prevent the user from refreshing the page
        window.addEventListener('beforeunload', handleLogout);

        window.$messageBox
          ?.confirm(response.data.msg, $t('common.error'), {
            confirmButtonText: $t('common.confirm'),
            cancelButtonText: $t('common.cancel'),
            type: 'error',
            closeOnClickModal: false,
            closeOnPressEscape: false
          })
          .then(() => {
            logoutAndCleanup();
          });

        return null;
      }

      // when the backend response code is in `expiredTokenCodes`, it means the token is expired, logout user
      const expiredTokenCodes = import.meta.env.VITE_SERVICE_EXPIRED_TOKEN_CODES?.split(',') || [];
      if (expiredTokenCodes.includes(responseCode)) {
        handleLogout();
      }

      return null;
    },
    transformBackendResponse(response) {
      // 导出接口直接返回完整响应
      if (response.config?.url?.includes('/export')) {
        return response;
      }
      return response.data.data;
    },
    onError(error) {
      // when the request is fail, you can show error message

      let message = error.message;
      let backendErrorCode = '';

      // get backend error message and code
      if (error.code === BACKEND_ERROR_CODE) {
        message = error.response?.data?.msg || message;
        backendErrorCode = String(error.response?.data?.code || '');
      }

      // 处理HTTP状态码401和402 (这些是HTTP状态码，不是业务状态码)
      if (error.response?.status === 401) {
        // 401: 完全未授权，直接登出
        handleLogout();
        return;
      }

      if (error.response?.status === 402) {
        // 402: token过期但可刷新
        handleTokenRefresh(error.response, request);
        return;
      }

      // the error message is displayed in the modal
      const modalLogoutCodes = import.meta.env.VITE_SERVICE_MODAL_LOGOUT_CODES?.split(',') || [];
      if (modalLogoutCodes.includes(backendErrorCode)) {
        return;
      }

      // when the token is expired, refresh token and retry request, so no need to show error message
      const expiredTokenCodes = import.meta.env.VITE_SERVICE_EXPIRED_TOKEN_CODES?.split(',') || [];
      if (expiredTokenCodes.includes(backendErrorCode)) {
        return;
      }

      showErrorMsg(request.state, message);
    }
  }
);

export const demoRequest = createRequest<App.Service.DemoResponse>(
  {
    baseURL: otherBaseURL.demo
  },
  {
    async onRequest(config) {
      const { headers } = config;

      // set token
      const token = localStg.get('token');
      const Authorization = token ? `Bearer ${token}` : null;
      Object.assign(headers, { Authorization });

      return config;
    },
    isBackendSuccess(response) {
      // when the backend response code is "200", it means the request is success
      // you can change this logic by yourself
      return response.data.status === '200';
    },
    async onBackendFail(_response) {
      // when the backend response code is not "200", it means the request is fail
      // for example: the token is expired, refresh token and retry request
    },
    transformBackendResponse(response) {
      return response.data.result;
    },
    onError(error) {
      // when the request is fail, you can show error message

      let message = error.message;

      // show backend error message
      if (error.code === BACKEND_ERROR_CODE) {
        message = error.response?.data?.message || message;
      }

      window.$message?.error(message);
    }
  }
);
