import request from '/@/utils/request'
import { stringify } from 'qs'

export function getList(params: any) {
  return request({
    url: '/projectManagement/list',
    method: 'get',
    params,
  })
}

export const doEdit = (data: any) => {
  return request({
    url: '/projectManagement/update',
    method: 'post',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data,
  })
}

export const doDelete = (data: any) => {
  return request({
    url: '/projectManagement/delete',
    method: 'post',
    data,
  })
}
export const doCreate = (data: any) => {
  return request({
    url: '/projectManagement/create',
    method: 'post',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data,
  })
}
