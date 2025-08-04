import { rest } from 'msw'

export const handlers = [
  // 登录接口
  rest.post('/login', (req, res, ctx) => {
    return res(
      ctx.status(200),
      ctx.json({
        code: '0000',
        msg: 'success',
        data: {
          token: 'mock-jwt-token-' + Date.now(),
          userId: '1',
          userName: 'mockUser'
        }
      })
    )
  }),

  // 获取用户信息
  rest.get('/user/info', (req, res, ctx) => {
    return res(
      ctx.status(200),
      ctx.json({
        code: '0000',
        msg: 'success',
        data: {
          userId: '1',
          userName: 'MockUser',
          roles: ['admin'],
          buttons: ['create', 'edit', 'delete']
        }
      })
    )
  }),

  // 登出接口
  rest.get('/logout', (req, res, ctx) => {
    return res(
      ctx.status(200),
      ctx.json({
        code: '0000',
        msg: 'success',
        data: null
      })
    )
  }),

  // 获取用户路由权限列表
  rest.get('/access/user_route/list', (req, res, ctx) => {
    return res(
      ctx.status(200),
      ctx.json({
        code: '0000',
        msg: 'success',
        data: {
          routes: [
            {
              routeName: 'home',
              routePath: '/home',
              title: '首页',
              hasPermission: true,
              permissionId: 1,
              level: 1,
              order: 1
            },
            {
              routeName: 'data_governance',
              routePath: '/data-governance',
              title: '数据治理',
              hasPermission: true,
              permissionId: 2,
              level: 1,
              order: 2
            },
            {
              routeName: 'data_governance_data_query',
              routePath: '/data-governance/data-query',
              title: '数据查询',
              hasPermission: true,
              permissionId: 3,
              parentRoute: 'data_governance',
              level: 2,
              order: 1
            },
            {
              routeName: 'manage',
              routePath: '/manage',
              title: '系统管理',
              hasPermission: true,
              permissionId: 4,
              level: 1,
              order: 3
            },
            {
              routeName: 'manage_menu',
              routePath: '/manage/menu',
              title: '菜单管理',
              hasPermission: true,
              permissionId: 5,
              parentRoute: 'manage',
              level: 2,
              order: 1
            },
            {
              routeName: 'user_management',
              routePath: '/user-management',
              title: '用户管理',
              hasPermission: true,
              permissionId: 6,
              level: 1,
              order: 4
            },
            {
              routeName: 'user_management_user',
              routePath: '/user-management/user',
              title: '用户列表',
              hasPermission: true,
              permissionId: 7,
              parentRoute: 'user_management',
              level: 2,
              order: 1
            },
            {
              routeName: 'user_management_role',
              routePath: '/user-management/role',
              title: '角色管理',
              hasPermission: true,
              permissionId: 8,
              parentRoute: 'user_management',
              level: 2,
              order: 2
            }
          ]
        }
      })
    )
  }),

  // 获取角色路由权限列表
  rest.get('/access/role_route_permission/list', (req, res, ctx) => {
    const roleId = req.url.searchParams.get('roleId')
    
    // 模拟不同角色的权限
    let routes = [
      {
        routeName: 'home',
        routePath: '/home',
        title: '首页',
        hasPermission: true,
        permissionId: 1,
        level: 1,
        order: 1
      },
      {
        routeName: 'data_governance',
        routePath: '/data-governance',
        title: '数据治理',
        hasPermission: true,
        permissionId: 2,
        level: 1,
        order: 2
      },
      {
        routeName: 'data_governance_data_query',
        routePath: '/data-governance/data-query',
        title: '数据查询',
        hasPermission: true,
        permissionId: 3,
        parentRoute: 'data_governance',
        level: 2,
        order: 1
      },
      {
        routeName: 'manage',
        routePath: '/manage',
        title: '系统管理',
        hasPermission: roleId === '1', // 只有管理员有权限
        permissionId: 4,
        level: 1,
        order: 3
      },
      {
        routeName: 'manage_menu',
        routePath: '/manage/menu',
        title: '菜单管理',
        hasPermission: roleId === '1', // 只有管理员有权限
        permissionId: 5,
        parentRoute: 'manage',
        level: 2,
        order: 1
      },
      {
        routeName: 'user_management',
        routePath: '/user-management',
        title: '用户管理',
        hasPermission: roleId === '1', // 只有管理员有权限
        permissionId: 6,
        level: 1,
        order: 4
      },
      {
        routeName: 'user_management_user',
        routePath: '/user-management/user',
        title: '用户列表',
        hasPermission: roleId === '1', // 只有管理员有权限
        permissionId: 7,
        parentRoute: 'user_management',
        level: 2,
        order: 1
      },
      {
        routeName: 'user_management_role',
        routePath: '/user-management/role',
        title: '角色管理',
        hasPermission: roleId === '1', // 只有管理员有权限
        permissionId: 8,
        parentRoute: 'user_management',
        level: 2,
        order: 2
      }
    ]

    return res(
      ctx.status(200),
      ctx.json({
        code: '0000',
        msg: 'success',
        data: {
          roleId: Number(roleId) || 0,
          routes
        }
      })
    )
  }),

  // 保存角色路由权限
  rest.post('/access/role_route_permission/save', async (req, res, ctx) => {
    const body = await req.json()
    
    return res(
      ctx.status(200),
      ctx.json({
        code: '0000',
        msg: 'success',
        data: {
          success: true
        }
      })
    )
  })
] 