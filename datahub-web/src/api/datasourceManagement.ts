import { contentJsonType } from '/@/config'
import request from '/@/utils/request'

/**
 * 数据源信息接口
 */
export interface DataSourceInfo {
  id: string
  name: string
  type: string
  status: 'connected' | 'disconnected' | 'error'
  connection_params: string
  origin_params: string
  note: string
  create_time: string
  update_time: string
}


export function getList(params?: any) {
  return request({
    url: '/datasource/list',
    method: 'get',
    params,
  })
}

export const doEdit = (data: any) => {
  return request({
    url: '/datasource/update',
    method: 'post',
    headers: {
      'Content-Type': contentJsonType,
    },
    data,
  })
}

export const doTest = (data: any) => {
  return request({
    url: '/datasource/test',
    method: 'post',
    headers: {
      'Content-Type': contentJsonType,
    },
    data,
  })
}

export const doInsert = (data: any) => {
  return request({
    url: '/datasource/create',
    method: 'post',
    headers: {
      'Content-Type': contentJsonType,
    },
    data,
  })
}
export const doDelete = (data: any) => {
  return request({
    url: '/datasource/delete',
    method: 'post',
    data,
  })
}

// 获取数据源未授权的用户列表
export const getUnAuthedUsers = (params?: any) => {
  return request({
    url: `/datasource/unAuthedUsers`,
    method: 'get',
    params,
  })
}

// 获取数据源已授权的用户列表
export const getAuthUsers = (params?: any) => {
  return request({
    url: `/datasource/authedUsers`,
    method: 'get',
    params,
  })
}

// 保存数据源授权配置
export const saveDataSourceAuthorization = (data: any) => {
  return request({
    url: '/datasource/auth',
    method: 'post',
    headers: {
      'Content-Type': contentJsonType,
    },
    data,
  })
}

/**
 * 获取所有可用的数据源列表
 * @returns Promise<DataSourceInfo[]>
 */
export function getDataSourceList(): Promise<{ data: DataSourceInfo[] }> {
  return request({
    url: '/datasource/authedDataSources',
    method: 'get',
  })
}


