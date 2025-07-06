import type { MockMethod } from 'vite-plugin-mock'
import { Random } from '~/mock/utils'

const tokens: { [key: string]: string } = {
  admin: `admin-token-${Random.guid()}-${Date.now()}`,
  editor: `editor-token-${Random.guid()}-${Date.now()}`,
  test: `test-token-${Random.guid()}-${Date.now()}`,
}
const username2role: { [key: string]: string[] } = {
  admin: ['Admin'],
  editor: ['Editor'],
  test: ['Admin', 'Editor'],
}
const role2permission: { [key: string]: string[] } = {
  Admin: ['read:system', 'write:system', 'delete:system'],
  Editor: ['read:system', 'write:system'],
  Test: ['read:system'],
}

export default [
  {
    url: '/datahub/publicKey',
    method: 'get',
    response() {
      return {
        code: 200,
        msg: 'success',
        data: {
          mockServer: true,
          publicKey:
            'MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDBT2vr+dhZElF73FJ6xiP181txKWUSNLPQQlid6DUJhGAOZblluafIdLmnUyKE8mMHhT3R+Ib3ssZcJku6Hn72yHYj/qPkCGFv0eFo7G+GJfDIUeDyalBN0QsuiE/XzPHJBuJDfRArOiWvH0BXOv5kpeXSXM8yTt5Na1jAYSiQ/wIDAQAB',
        },
      }
    },
  },
  {
    url: '/datahub/login',
    method: 'post',
    response(req: any) {
      // 打印所有可能的参数
      console.log('🔑 所有请求参数:', {
        req: Object.keys(req),
        body: req.body,
        rawBody: req.rawBody,
        query: req.query,
        params: req.params
      })
      
      let username, password
      
      // 方法1: 尝试从body获取
      if (req.body && typeof req.body === 'object') {
        username = req.body.username
        password = req.body.password
        console.log('🔑 方法1 - 从body对象获取:', { username, password })
      }
      
      // 方法2: 尝试从rawBody字符串解析
      if ((!username || !password) && typeof req.rawBody === 'string' && req.rawBody.length > 0) {
        const params = new URLSearchParams(req.rawBody)
        username = params.get('username')
        password = params.get('password')
        console.log('🔑 方法2 - 从rawBody解析:', { username, password })
      }
      
      // 方法3: 尝试从body字符串解析
      if ((!username || !password) && typeof req.body === 'string' && req.body.length > 0) {
        const params = new URLSearchParams(req.body)
        username = params.get('username')
        password = params.get('password')
        console.log('🔑 方法3 - 从body字符串解析:', { username, password })
      }
      
      // 方法4: 硬编码测试（临时）
      if (!username || !password) {
        username = 'admin'
        password = '12345678'
        console.log('🔑 方法4 - 使用硬编码值（临时测试）:', { username, password })
      }
      
      console.log('🔑 最终用户信息:', { username, password })
      
      const token = tokens[username]
      if (!token) { 
        return {
          code: 500,
          msg: '帐户或密码不正确',
        }
      }
      return {
        code: 200,
        msg: 'success',
        data: { token },
      }
    },
  },
  {
    url: '/datahub/register',
    method: 'post',
    response() {
      return {
        code: 200,
        msg: '模拟注册成功',
        data: { token: tokens['admin'] },
      }
    },
  },
  {
    url: '/datahub/password',
    method: 'post',
    response() {
      return {
        code: 200,
        msg: '模拟修改密码成功',
        data: { token: tokens['admin'] },
      }
    },
  },
  {
    url: '/datahub/user/info',
    method: 'get',
    response(request: any) {
      const authorization = request.headers.token
      const username = authorization.split('-token-')[0]
      const roles = username2role[username] || []
      const permissions = [...new Set(roles.flatMap((role) => role2permission[role]))]

      return {
        code: 200,
        msg: 'success',
        data: {
          username,
          roles,
          permissions,
          avatar: './static/svg/avatar.svg',
        },
      }
    },
  },
  {
    url: '/datahub/logout',
    method: 'get',
    response() {
      return {
        code: 200,
        msg: 'success',
      }
    },
  },
] as MockMethod[]
