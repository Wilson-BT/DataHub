import { loginRSA } from '/@/config'
import { encryptedData } from '/@/utils/encrypt'
import request from '/@/utils/request'

interface FormType {
  password: string
  password2?: string
  phone: string
  phoneCode: string
  username: string
  verificationCode: string
}

/**
 * @description 用户登陆
 * @module api/user
 */
export const login = async (data: any) => {
  if (loginRSA) data = { ...data, password: await encryptedData(data) }
  return request({
    url: '/login',
    method: 'post',
    data,
  })
}

export const getUserInfo = () => {
  return request({
    url: '/user/info',
    method: 'get',
  })
}

export const logout = () => {
  return request({
    url: '/logout',
    method: 'get',
  })
}

export const register = (data: FormType) => {
  return request({
    url: '/register',
    method: 'post',
    data,
  })
}

export const password = (data: FormType) => {
  return request({
    url: '/password',
    method: 'post',
    data,
  })
}
// 获取所有用户列表（用于授权选择）
export const getAllUsers = (params?: any) => {
  return request({
    url: '/user/simpleList',
    method: 'get',
    params,
  })
}
