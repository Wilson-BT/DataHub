import request from '/@/utils/request'

export function getList(params?: any) {
  return request({
    url: '/role/list',
    method: 'get',
    params,
  })
}
export function getRoleList(params?: any) {
  return request({
    url: '/role/name/list',
    method: 'get',
    params,
  })
}

export const edit = (data: any) => {
  return request({
    url: '/role/update',
    method: 'post',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data,
  })
}
export const add = (data: any) => {
  return request({
    url: '/role/add',
    method: 'post',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
    },
    data,
  })
}

export const doDelete = (data: any) => {
  return request({
    url: '/role/delete',
    method: 'post',
    data,
  })
}
