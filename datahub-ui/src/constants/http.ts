/**
 * HTTP相关常量
 */

/**
 * Content-Type 常量
 */
export const CONTENT_TYPE = {
  /** JSON格式 */
  JSON: 'application/json',
  /** JSON格式(带字符集) */
  JSON_UTF8: 'application/json;charset=UTF-8',
  /** 表单格式 */
  FORM_URLENCODED: 'application/x-www-form-urlencoded',
  /** 表单格式(带字符集) */
  FORM_URLENCODED_UTF8: 'application/x-www-form-urlencoded;charset=UTF-8',
  /** 文件上传 */
  FORM_DATA: 'multipart/form-data',
  /** 文本格式 */
  TEXT_PLAIN: 'text/plain',
  /** XML格式 */
  XML: 'application/xml',
  /** HTML格式 */
  HTML: 'text/html'
} as const;

/**
 * HTTP方法常量
 */
export const HTTP_METHOD = {
  GET: 'GET',
  POST: 'POST',
  PUT: 'PUT',
  DELETE: 'DELETE',
  PATCH: 'PATCH',
  HEAD: 'HEAD',
  OPTIONS: 'OPTIONS'
} as const;

/**
 * HTTP状态码常量
 */
export const HTTP_STATUS = {
  OK: 200,
  CREATED: 201,
  NO_CONTENT: 204,
  BAD_REQUEST: 400,
  UNAUTHORIZED: 401,
  FORBIDDEN: 403,
  NOT_FOUND: 404,
  INTERNAL_SERVER_ERROR: 500,
  BAD_GATEWAY: 502,
  SERVICE_UNAVAILABLE: 503
} as const;

/**
 * 响应状态码常量
 */
export const RESPONSE_CODE = {
  SUCCESS: 0,
  SUCCESS_STR: '0',
  ERROR: -1,
  UNAUTHORIZED: 401,
  FORBIDDEN: 403,
  NOT_FOUND: 404,
  INTERNAL_ERROR: 500
} as const; 