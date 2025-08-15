import { request } from '../request';
import { CONTENT_TYPE } from '@/constants/http';

/**
 * 数据源信息接口
 */
export interface DataSourceInfo {
  id: string;
  name: string;
  type: string;
  status: 'connected' | 'disconnected' | 'error';
  connectionParams: string;
  originParams: string;
  note: string;
  createTime: string;
  updateTime: string;
  detail?: {
    userName: string;
    password: string;
    address: string;
    jdbcUrl: string;
    driverClassName: string;
  };
  createUser: number;
}

/**
 * 数据源参数接口
 */
export interface DataSourceParam {
  id?: number;
  name: string;
  type: string;
  host: string;
  port: string;
  userName: string;
  password: string;
  database: string;
  other: any;
  note?: string;
}

/**
 * 分页查询数据源列表
 * @param params 查询参数
 * @returns 数据源列表
 */
export function getList(params?: {
  pageNo: number;
  pageSize: number;
  name?: string;
}) {
  return request({
    url: '/datasource/list',
    method: 'get',
    params,
  });
}

/**
 * 获取所有可用的数据源列表（已授权）
 * @returns 数据源列表
 */
export function getDataSourceList() {
  return request({
    url: '/datasource/authedDataSources',
    method: 'get',
  });
}

/**
 * 创建数据源
 * @param data 数据源参数
 * @returns 创建结果
 */
export function doInsert(data: DataSourceParam) {
  return request({
    url: '/datasource/create',
    method: 'post',
    headers: {
      'Content-Type': CONTENT_TYPE.JSON,
    },
    data,
  });
}

/**
 * 更新数据源
 * @param data 数据源参数
 * @returns 更新结果
 */
export function doEdit(data: DataSourceParam) {
  return request({
    url: '/datasource/update',
    method: 'post',
    headers: {
      'Content-Type': CONTENT_TYPE.JSON,
    },
    data,
  });
}

/**
 * 测试数据源连接
 * @param data 数据源参数
 * @returns 测试结果
 */
export function doTest(data: DataSourceParam) {
  return request({
    url: '/datasource/test',
    method: 'post',
    headers: {
      'Content-Type': CONTENT_TYPE.JSON,
    },
    data,
  });
}

/**
 * 删除数据源
 * @param data 包含ids字段的对象，ids为逗号分隔的ID字符串
 * @returns 删除结果
 */
export function doDelete(data: { ids: string }) {
  return request({
    url: '/datasource/delete',
    method: 'post',
    data,
  });
}

/**
 * 获取未授权的用户列表
 * @param params 查询参数
 * @returns 未授权用户列表
 */
export function getUnAuthedUsers(params: { dataSourceId: number | string }) {
  return request({
    url: '/datasource/unAuthedUsers',
    method: 'get',
    params,
  });
}

/**
 * 获取已授权的用户列表
 * @param params 查询参数
 * @returns 已授权用户列表
 */
export function getAuthUsers(params: { dataSourceId: number | string }) {
  return request({
    url: '/datasource/authedUsers',
    method: 'get',
    params,
  });
}

/**
 * 保存数据源授权
 * @param data 授权数据
 * @returns 授权结果
 */
export function saveDataSourceAuthorization(data: { dataSourceId: number, userIds: number[] }) {
  return request({
    url: '/datasource/auth',
    method: 'post',
    headers: {
      'Content-Type': CONTENT_TYPE.JSON,
    },
    data,
  });
}
