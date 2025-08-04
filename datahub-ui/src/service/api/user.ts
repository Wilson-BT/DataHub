import { request } from '../request'
import {CONTENT_TYPE} from "@/constants/http";

/**
 * 获取用户列表
 * @param params 查询参数
 */
export function getUserList(params?: any) {
  return request({
    url: '/user/list',
    method: 'get',
    params,
  })
}

/**
 * 获取用户详情
 * @param params 用户ID
 */
export function getUserDetail(params?: any) {
  return request({
    url: '/user/detail',
    method: 'get',
    params,
  })
}

/**
 * 更新用户信息
 * @param data 用户信息
 */
export function updateUser(data: any) {
  return request({
    url: '/user/update',
    method: 'post',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data,
  })
}

/**
 * 新增用户
 * @param data 用户信息
 */
export function addUser(data: any) {
  return request({
    url: '/user/create',
    method: 'post',
    headers: {
      'Content-Type': CONTENT_TYPE.JSON,
    },
    data,
  })
}

/**
 * 删除用户
 * @param data 用户ID
 */
export function deleteUser(ids: string) {
  return request({
    url: '/user/delete',
    method: 'post',
    params:{ ids },
  })
}

/**
 * 搜索用户
 * @param data 搜索条件
 */
export function searchUser(data: any) {
  return request({
    url: '/user/search',
    method: 'post',
    data,
  })
}

/**
 * 获取所有用户列表（用于授权选择）
 * @param params 查询参数
 */
export function getAllUsers(params?: any) {
  return request({
    url: '/user/simpleList',
    method: 'get',
    params,
  })
}

/**
 * 修改密码接口
 * @param data 密码修改数据
 */
// export interface UpdatePasswordRequest {
//   oldPassword: string
//   newPassword: string
// }

export function updatePassword(oldPassword : string, newPassword : string) {
  return request({
    url: '/user/password/update',
    method: 'post',
    params: {
      oldPassword,
      newPassword,
    },
  })
}
