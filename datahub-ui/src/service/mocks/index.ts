// Mock数据配置
export const mockData = {
  '/login': {
    method: 'POST',
    response: {
      code: '0000',
      msg: 'success',
      data: {
        token: 'mock-jwt-token',
        userId: '1',
        userName: 'mockUser'
      }
    }
  },
  '/user/info': {
    method: 'GET', 
    response: {
      code: '0000',
      msg: 'success',
      data: {
        userId: '1',
        userName: 'MockUser',
        roles: ['admin'],
        buttons: ['create', 'edit', 'delete']
      }
    }
  },
  '/logout': {
    method: 'GET',
    response: {
      code: '0000',
      msg: 'success',
      data: null
    }
  },

} 