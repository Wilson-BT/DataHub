import { request } from '../request';
import { CONTENT_TYPE } from '@/constants/http';

/**
 * 登录接口参数类型
 */
export interface LoginParams {
  username: string;
  password: string;
  verificationCode?: string;
}

/**
 * 注册接口参数类型
 */
export interface RegisterParams {
  username: string;
  password: string;
  password2?: string;
  phone: string;
  phoneCode: string;
  verificationCode: string;
}

/**
 * 重置密码接口参数类型
 */
export interface ResetPasswordParams {
  username: string;
  password: string;
  password2?: string;
  phone: string;
  phoneCode: string;
  verificationCode: string;
}

/**
 * 用户登录
 * 
 * @param data 登录参数
 */
export function fetchLogin(data: LoginParams) {
  return request<Api.Auth.LoginToken>({
    url: '/login',
    method: 'post',
    headers: {
      'Content-Type': CONTENT_TYPE.FORM_URLENCODED
    },
    data
  });
}

/**
 * 获取用户信息
 */
export function fetchGetUserInfo() {
  return request<Api.Auth.UserInfo>({
    url: '/user/info',
    method: 'get'
  });
}

/**
 * 用户登出
 */
export function fetchLogout() {
  return request({
    url: '/logout',
    method: 'get'
  });
}

/**
 * 用户注册
 * 
 * @param data 注册参数
 */
export function fetchRegister(data: RegisterParams) {
  return request({
    url: '/register',
    method: 'post',
    data
  });
}

/**
 * 重置密码
 * 
 * @param data 重置密码参数
 */
export function fetchResetPassword(data: ResetPasswordParams) {
  return request({
    url: '/password',
    method: 'post',
    data
  });
}

/**
 * 获取所有用户列表（用于授权选择）
 * 
 * @param params 查询参数
 */
export function fetchGetAllUsers(params?: any) {
  return request({
    url: '/user/simpleList',
    method: 'get',
    params
  });
}

/**
 * 获取公钥（用于RSA加密）
 */
export function fetchGetPublicKey() {
  return request<{ publicKey: string }>({
    url: '/publicKey',
    method: 'get'
  });
}

/**
 * 刷新token
 */
export function fetchRefreshToken() {
  return request<{ token: string }>({
    url: '/refreshToken',
    method: 'get'
  });
}



/**
 * return custom backend error
 *
 * @param code error code
 * @param msg error message
 */
export function fetchCustomBackendError(code: string, msg: string) {
  return request({ url: '/auth/error', params: { code, msg } });
}
