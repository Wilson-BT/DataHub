/**
 * @description router全局配置，如有必要可分文件抽离，其中asyncRoutes只有在intelligence模式下才会用到，pro版只支持remixIcon图标，具体配置请查看vip群文档
 */
import type { App } from 'vue'
import type { RouteRecordName, RouteRecordRaw } from 'vue-router'
import { createRouter, createWebHashHistory, createWebHistory } from 'vue-router'
import { authentication, base, disableRouterWarning, isHashRouterMode } from '/@/config'
import { setupPermissions } from '/@/router/permissions'
import Layout from '/@vab/layouts/index.vue'

export const constantRoutes: VabRouteRecord[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('/@/views/login/Login.vue'),
    meta: {
      hidden: true,
    },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('/@/views/login/Register.vue'),
    meta: {
      hidden: true,
    },
  },
  {
    path: '/password',
    name: 'Password',
    component: () => import('/@/views/login/Password.vue'),
    meta: {
      hidden: true,
    },
  },
  {
    path: '/redirect',
    name: 'Redirect',
    component: () => import('/@/views/redirect/Redirect.vue'),
    meta: {
      hidden: true,
    },
  },
  {
    path: '/403',
    name: '403',
    component: () => import('/@/views/error/403.vue'),
    meta: {
      hidden: true,
    },
  },
  {
    path: '/404',
    name: '404',
    component: () => import('/@/views/error/404.vue'),
    meta: {
      hidden: true,
    },
  },
]
export const asyncRoutes: VabRouteRecord[] = [
  {
    path: '/',
    name: 'Root',
    component: Layout,
    meta: {
      title: '首页',
      icon: 'home-2-line',
    },
    children: [
      {
        path: 'index',
        name: 'Index',
        component: () => import('/@/views/index/dashboard.vue'),
        meta: {
          title: '看板',
          icon: 'dashboard-2-line',
        },
      },
      // {
      //   path: 'dashboard',
      //   name: 'Dashboard',
      //   component: () => import('/@/views/index/dashboard.vue'),
      //   meta: {
      //     title: '工作台',
      //     icon: 'dashboard-2-line',
      //   },
      // },
    ],
  },
  {
    path: '/data-develop',
    name: 'DataDevelop',
    component: Layout,
    meta: {
      title: '数据开发',
      icon: 'settings-2-line',
    },
    children: [
      // {
      //   path: 'project-manager',
      //   name: 'ProjectManager',
      //   component: () => import('/@/views/data-dev/projectManagement/ProjectManagement.vue'),
      //   meta: {
      //     title: '项目管理',
      //     icon: 'ticket-line',
      //     dynamicNewTab: true,
      //   },
      // },
      {
        path: 'offline-etl',
        name: 'OfflineEtl',
        // component: () => import('/@/views/other/iframe/view.vue'),
        meta: {
          title: '离线开发',
          icon: 'window-line',
          // dynamicNewTab: true,
        },
        children: [
          // {
          //   path: 'job-develop',
          //   name: 'JobDevelop',
          //   component: () => import('/@/views/other/iframe/view.vue'),
          //   meta: {
          //     title: '开发中心',
          //     icon: 'ticket-line',
          //     dynamicNewTab: true,
          //   },
          // },
          // {
          //   path: 'task-instance',
          //   name: 'TaskInstance',
          //   component: () => import('/@/views/other/iframe/view.vue'),
          //   meta: {
          //     title: '任务实例',
          //     icon: 'ticket-line',
          //     dynamicNewTab: true,
          //   },
          // },
          // {
          //   path: 'flow-instance',
          //   name: 'FlowInstance',
          //   component: () => import('/@/views/other/iframe/view.vue'),
          //   meta: {
          //     title: '流程实例',
          //     icon: 'ticket-line',
          //     dynamicNewTab: true,
          //   },
          // },
        ],
      },
      // {
      //   path: 'realTime-task',
      //   name: 'RealTimeTask',
      //   component: () => {
      //     return import('/@/views/data-dev/realtimeDev/realTimeDev.vue')
      //   },
      //   meta: {
      //     title: '实时开发',
      //     icon: 'window-line',
      //     dynamicNewTab: true,
      //   },
      // },
      // {
      //   path: 'data-sync',
      //   name: 'RetailDataSync',
      //   component: () => import('/@/views/other/iframe/view.vue'),
      //   meta: {
      //     title: '数据集成',
      //     icon: 'window-line',
      //     dynamicNewTab: true,
      //   },
      // },
    ],
  },

  {
    path: '/data-manage',
    name: 'DataManage',
    component: Layout,
    meta: {
      title: '数据治理',
      icon: 'mastodon-line',
    },
    children: [
      {
        path: 'dataQuery',
        name: 'DataQuery',
        component: () => import('/@/views/data-manage/dataQuery/index.vue'),
        meta: {
          title: '数据查询',
          icon: 'database-2-line',
        },
      },
      {
        path: 'dataMap',
        name: 'DataMap',
        component: () => import('/@/views/data-manage/dataMap/index.vue'),
        meta: {
          title: '数据地图',
          icon: 'mastercard-line',
          // noKeepAlive: true,
        },
      },
      
      // {
      //   path: 'srManagement',
      //   name: 'SRManagement',
      //   component: () => import('/@/views/setting/srManagement/index.vue'),
      //   meta: {
      //     title: 'SR运维',
      //     icon: 'mastercard-line',
      //     badge: 'New',
      //   },
      // },
    ],
  },
  {
    path: '/system-setting',
    name: 'SystemManagement',
    component: Layout,
    meta: {
      title: '系统配置',
      icon: 'settings-2-line',
    },
    children: [
      {
        path: 'datasourceManagement',
        name: 'DataSourceManagement',
        component: () => import('/@/views/setting/datasourceManagement/index.vue'),
        meta: {
          title: '数据源配置',
          icon: 'mastercard-line',
        },
      },
      // {
      //   path: 'srManagement',
      //   name: 'SRManagement',
      //   component: () => import('/@/views/setting/srManagement/index.vue'),
      //   meta: {
      //     title: 'SR运维',
      //     icon: 'mastercard-line',
      //     badge: 'New',
      //   },
      // },
      {
        path: 'systemLog',
        name: 'SystemLog',
        component: () => import('/@/views/setting/systemLog/index.vue'),
        meta: {
          title: '系统日志',
          icon: 'file-shield-2-line',
        },
      },
    ],
  },
  {
    path: '/user-setting',
    name: 'PersonnelManagement',
    component: Layout,
    meta: {
      title: '用户配置',
      icon: 'user-settings-line',
      guard: ['Admin'],
    },
    children: [
      {
        path: 'userManagement',
        name: 'UserManagement',
        component: () => import('/@/views/setting/userManagement/index.vue'),
        meta: {
          title: '用户管理',
          icon: 'user-3-line',
        },
      },
      {
        path: 'roleManagement',
        name: 'RoleManagement',
        component: () => import('/@/views/setting/roleManagement/index.vue'),
        meta: {
          title: '角色管理',
          icon: 'admin-line',
        },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404',
    name: 'NotFound',
    meta: {
      title: '404',
      hidden: true,
    },
  },
]

const router = createRouter({
  history: isHashRouterMode ? createWebHashHistory(base) : createWebHistory(base),
  routes: constantRoutes as RouteRecordRaw[],
})

const fatteningRoutes = (routes: VabRouteRecord[]): VabRouteRecord[] => {
  return routes.flatMap((route) => {
    return route.children ? fatteningRoutes(route.children) : route
  })
}

const addRouter = (routes: VabRouteRecord[]) => {
  routes.forEach((route: VabRouteRecord) => {
    if (!router.hasRoute(route.name)) router.addRoute(route as RouteRecordRaw)
    if (route.children) addRouter(route.children)
  })
}

export const resetRouter = (routes: VabRouteRecord[] = constantRoutes) => {
  routes.map((route: VabRouteRecord) => {
    if (route.children) route.children = fatteningRoutes(route.children)
  })
  router.getRoutes().forEach((route) => {
    if (route.name) {
      const routeName: RouteRecordName = route.name
      router.hasRoute(routeName) && router.removeRoute(routeName)
    }
  })
  addRouter(routes)
}

export const setupRouter = (app: App<Element>) => {
  /*
   * @description: 控制台禁止出现[Vue Router warn]: No match found for location with path "/index"报黄
   * @tips: 未经全面测试，请谨慎使用！如遇问题请前往config/cli.config.ts配置disableRouterWarning:false
   */
  if (disableRouterWarning)
    router.addRoute({
      path: '/:pathMatch(.*)*',
      component: () => {},
    })

  if (authentication === 'intelligence') addRouter(asyncRoutes)
  setupPermissions(router)
  app.use(router)

  return router
}

export default router
