import request from '/@/utils/request'

export const getList = (params?: any) => {
  return request({
    url: '/access/list',
    method: 'get',
    params,
  })
}
