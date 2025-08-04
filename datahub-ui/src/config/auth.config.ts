/**
 * 认证相关配置
 */

import { CONTENT_TYPE } from '@/constants/http';

/**
 * 是否启用登录RSA加密
 * 与datahub-web保持一致
 */
export const loginRSA = true;

/**
 * Token相关配置
 */
export const tokenConfig = {
  /** Token存储key */
  tokenName: 'token',
  /** Token过期时间(天) */
  tokenExpireDays: 7
};

/**
 * 请求相关配置
 */
export const requestConfig = {
  /** 请求超时时间(毫秒) */
  timeout: 60000,
  /** Content-Type */
  contentType: CONTENT_TYPE.FORM_URLENCODED,
  /** 成功状态码 */
  successCode: [200],
  /** 状态码字段名 */
  statusName: 'code',
  /** 消息字段名 */
  messageName: 'msg'
};

/**
 * 防抖配置 - 这些接口需要显示loading
 */
export const debounceAPIs = [
  '/login',
  '/logout',
  '/user/info'
]; 