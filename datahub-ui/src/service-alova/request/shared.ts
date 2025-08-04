import { useAuthStore } from '@/store/modules/auth';
import { localStg } from '@/utils/storage';
import type { RequestInstanceState } from './type';

export function getAuthorization() {
  const token = localStg.get('token');
  const Authorization = token ? `Bearer ${token}` : null;

  return Authorization;
}

/** refresh token */
export async function handleRefreshToken() {
  const { resetStore } = useAuthStore();

  // 由于移除了refreshToken功能，直接重置登录状态
  resetStore();
  throw new Error('Token expired, please login again');
}

export function showErrorMsg(state: RequestInstanceState, message: string) {
  if (!state.errMsgStack?.length) {
    state.errMsgStack = [];
  }

  const isExist = state.errMsgStack.includes(message);

  if (!isExist) {
    state.errMsgStack.push(message);

    if (window.$message) {
      window.$message({
        type: 'error',
        message,
        onClose: () => {
          state.errMsgStack = state.errMsgStack.filter(msg => msg !== message);

          setTimeout(() => {
            state.errMsgStack = [];
          }, 5000);
        }
      });
    }
  }
}
