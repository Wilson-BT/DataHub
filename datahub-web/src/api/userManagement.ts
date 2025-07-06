import request from '/@/utils/request'

export function getList(params?: any) {
  return request({
    url: '/user/list',
    method: 'get',
    params,
  })
}

export const doEdit = (data: any) => {
  return request({
    url: '/user/update',
    method: 'post',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data,
  })
}
export const userDetail = (params?: any) => {
  return request({
    url: '/user/detail',
    method: 'get',
    params,
  })
}
export const doInsert = (data: any) => {
  return request({
    url: '/user/insert',
    method: 'post',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data,
  })
}
export const doDelete = (data: any) => {
  return request({
    url: '/user/delete',
    method: 'post',
    data,
  })
}
export const search = (data: any) => {
  return request({
    url: '/user/search',
    method: 'post',
    data,
  })
}
