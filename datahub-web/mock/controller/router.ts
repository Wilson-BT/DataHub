import type { MockMethod } from 'vite-plugin-mock'

const Layout = 'Layout'
const list: VabRouteRecord[] = [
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
        component: '/@/views/index/index.vue',
        meta: {
          title: '首页',
          icon: 'home-2-line',
          noClosable: true,
          noKeepAlive: true,
        },
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: '/@/views/index/dashboard.vue',
        meta: {
          title: '看板',
          icon: 'dashboard-2-line',
        },
      },
      {
        path: 'creativeCenter',
        name: 'CreativeCenter',
        component: '/@/views/index/creativeCenter.vue',
        meta: {
          title: '创作中心',
          icon: 'ancient-gate-line',
        },
      },
      {
        path: 'monitor',
        name: 'Monitor',
        component: '/@/views/index/monitor.vue',
        meta: {
          title: '实时监控',
          icon: 'vidicon-2-line',
          dot: true,
        },
      },
      {
        path: 'tile',
        name: 'Tile',
        component: '/@/views/index/tile.vue',
        meta: {
          title: '磁贴',
          icon: 'collage-line',
        },
      },
      {
        path: 'separateLayout',
        name: 'SeparateLayout',
        component: '/@/views/index/separateLayout.vue',
        meta: {
          title: '独立布局',
          icon: 'layout-masonry-line',
        },
      },
      {
        path: 'dataScreen',
        name: 'DataScreen',
        component: '/@/views/index/dataScreen.vue',
        meta: {
          title: '数据大屏',
          icon: 'database-2-line',
          target: '_blank',
          badge: 'Hot',
        },
      },
      {
        path: 'application',
        name: 'Application',
        component: '/@/views/index/application.vue',
        meta: {
          title: '客户端',
          icon: 'apps-2-line',
          noKeepAlive: true,
          dot: true,
        },
      },
      {
        path: 'changeLog',
        name: 'ChangeLog',
        component: '/@/views/index/changeLog.vue',
        meta: {
          title: '更新日志',
          icon: 'file-word-line',
          noKeepAlive: true,
          badge: '99+',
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
      // {
      //   path: 'personalCenter',
      //   name: 'PersonalCenter',
      //   component: '/@/views/setting/personalCenter/index.vue',
      //   meta: {
      //     title: '个人中心',
      //     icon: 'user-follow-line',
      //   },
      // },
      {
        path: 'userManagement',
        name: 'UserManagement',
        component: '/@/views/setting/userManagement/index.vue',
        meta: {
          title: '用户管理',
          icon: 'user-3-line',
        },
      },
      {
        path: 'roleManagement',
        name: 'RoleManagement',
        component: '/@/views/setting/roleManagement/index.vue',
        meta: {
          title: '角色管理',
          icon: 'admin-line',
        },
      },
      {
        path: 'departmentManagement',
        name: 'DepartmentManagement',
        component: '/@/views/setting/departmentManagement/index.vue',
        meta: {
          title: '部门管理',
          icon: 'group-line',
        },
      },
      {
        path: 'menuManagement',
        name: 'MenuManagement',
        component: '/@/views/setting/menuManagement/index.vue',
        meta: {
          title: '菜单管理',
          icon: 'menu-2-fill',
        },
      },
    ],
  },
  {
    path: '/system-setting',
    name: 'SystemManagement',
    component: Layout,
    meta: {
      title: '系统配置',
      icon: 'settings-2-line',
      guard: ['Admin'],
    },
    children: [
      {
        path: 'serverManagement',
        name: 'ServerManagement',
        component: '/@/views/setting/serverManagement/index.vue',
        meta: {
          title: '数据源管理',
          icon: 'server-line',
          dot: true,
        },
      },
      {
        path: 'systemLog',
        name: 'SystemLog',
        component: '/@/views/setting/systemLog/index.vue',
        meta: {
          title: '系统日志',
          icon: 'file-shield-2-line',
        },
      },
    ],
  },
  // {
  //   path: '/noColumn',
  //   name: 'NoColumn',
  //   component: Layout,
  //   meta: {
  //     title: '单栏',
  //     icon: 'delete-column',
  //     guard: ['Admin'],
  //     levelHidden: true,
  //     breadcrumbHidden: true,
  //   },
  //   children: [
  //     {
  //       path: 'deleteColumn',
  //       name: 'DeleteColumn',
  //       component: '/@/views/noColumn/deleteColumn/index.vue',
  //       meta: {
  //         title: '单栏',
  //         icon: 'delete-column',
  //         noColumn: true,
  //       },
  //     },
  //   ],
  // },
  // {
  //   path: '/goods',
  //   name: 'Goods',
  //   component: Layout,
  //   meta: {
  //     title: '商品',
  //     icon: 'shopping-bag-3-line',
  //   },
  //   children: [
  //     {
  //       path: 'goodsManagement',
  //       name: 'GoodsManagement',
  //       component: '/@/views/goods/GoodsManagement.vue',
  //       meta: {
  //         title: '商品管理',
  //         icon: 'shopping-basket-line',
  //       },
  //     },
  //     {
  //       path: 'goodsStatistics',
  //       name: 'GoodsStatistics',
  //       component: '/@/views/goods/GoodsStatistics.vue',
  //       meta: {
  //         title: '商品统计',
  //         icon: 'line-chart-line',
  //         dot: true,
  //       },
  //     },
  //     {
  //       path: 'goodsList',
  //       name: 'GoodsList',
  //       component: '/@/views/goods/GoodsList.vue',
  //       meta: {
  //         title: '商品列表',
  //         icon: 'list-check-3',
  //       },
  //     },
  //     {
  //       path: 'goodsComment',
  //       name: 'GoodsComment',
  //       component: '/@/views/goods/GoodsComment.vue',
  //       meta: {
  //         title: '商品评论',
  //         icon: 'chat-smile-2-line',
  //       },
  //     },
  //     {
  //       path: 'workOrder',
  //       name: 'WorkOrder',
  //       component: '/@/views/goods/WorkOrder.vue',
  //       meta: {
  //         title: '工单管理',
  //         icon: 'list-ordered-2',
  //       },
  //     },
  //     {
  //       path: 'trade',
  //       name: 'Trade',
  //       component: '/@/views/goods/Trade.vue',
  //       meta: {
  //         title: '交易订单',
  //         icon: 'archive-2-line',
  //       },
  //     },
  //     {
  //       path: 'orderNotice',
  //       name: 'OrderNotice',
  //       component: '/@/views/goods/OrderNotice.vue',
  //       meta: {
  //         title: '订单提醒',
  //         icon: 'bell-line',
  //         badge: 'New',
  //       },
  //     },
  //     {
  //       path: 'cashier',
  //       name: 'Cashier',
  //       component: '/@/views/goods/Cashier.vue',
  //       meta: {
  //         title: '收银台',
  //         icon: 'copper-diamond-line',
  //       },
  //     },
  //     {
  //       path: 'productCenter',
  //       name: 'ProductCenter',
  //       component: '/@/views/goods/ProductCenter.vue',
  //       meta: {
  //         title: '产品中心',
  //         icon: 'presentation-line',
  //       },
  //     },
  //     {
  //       path: 'posterDesign',
  //       name: 'PosterDesign',
  //       component: '/@/views/goods/PosterDesign.vue',
  //       meta: {
  //         title: '海报设计',
  //         icon: 'image-2-line',
  //         badge: '全屏',
  //         fullscreen: true,
  //       },
  //     },
  //     {
  //       path: 'explorer',
  //       name: 'Explorer',
  //       component: '/@/views/goods/Explorer.vue',
  //       meta: {
  //         title: '资源管理器',
  //         icon: 'file-cloud-line',
  //         badge: 'New',
  //       },
  //     },
  //   ],
  // },
  // {
  //   path: '/chat',
  //   name: 'Chat',
  //   component: Layout,
  //   meta: {
  //     title: 'GPT',
  //     icon: 'chat-1-line',
  //   },
  //   children: [
  //     {
  //       path: 'chatGPT',
  //       name: 'ChatGPT',
  //       component: '/@/views/chatGPT/ChatGPT.vue',
  //       meta: {
  //         title: 'ChatGPT',
  //         icon: 'openai-line',
  //         dot: true,
  //       },
  //     },
  //     {
  //       path: 'speechSynthesis',
  //       name: 'SpeechSynthesis',
  //       component: '/@/views/chatGPT/SpeechSynthesis.vue',
  //       meta: {
  //         title: '语音合成',
  //         icon: 'customer-service-line',
  //       },
  //     },
  //     {
  //       path: '//bard.google.com/chat',
  //       name: 'Bard',
  //       meta: {
  //         title: 'Bard',
  //         target: '_blank',
  //         icon: 'bard-line',
  //       },
  //     },
  //     {
  //       path: '//copilot.microsoft.com',
  //       name: 'Copilot',
  //       meta: {
  //         title: 'Copilot',
  //         target: '_blank',
  //         icon: 'copilot-line',
  //       },
  //     },
  //     {
  //       path: '//claude.ai/chat',
  //       name: 'Claude',
  //       meta: {
  //         title: 'Claude',
  //         target: '_blank',
  //         icon: 'brain-line',
  //       },
  //     },
  //     {
  //       path: '//yiyan.baidu.com',
  //       name: 'Yiyan',
  //       meta: {
  //         title: '文心一言',
  //         target: '_blank',
  //         icon: 'baidu-line',
  //       },
  //     },
  //     {
  //       path: '//xinghuo.xfyun.cn/desk',
  //       name: 'Xinghuo',
  //       meta: {
  //         title: '讯飞星火',
  //         target: '_blank',
  //         icon: 'fire-line',
  //       },
  //     },
  //     {
  //       path: '//qianwen.aliyun.com/chat',
  //       name: 'Qianwen',
  //       meta: {
  //         title: '通义千问',
  //         target: '_blank',
  //         icon: 'taobao-line',
  //       },
  //     },
  //     {
  //       path: '//www.doubao.com/chat/',
  //       name: 'Doubao',
  //       meta: {
  //         title: '豆包',
  //         target: '_blank',
  //         icon: 'tiktok-line',
  //       },
  //     },
  //   ],
  // },
  // {
  //   path: '/portal',
  //   name: 'Portal',
  //   component: '/@/views/portal/Portal.vue',
  //   meta: {
  //     title: '门户',
  //     icon: 'building-line',
  //     target: '_blank',
  //   },
  // },
  // {
  //   path: '/product',
  //   name: 'Product',
  //   component: '/@/views/portal/Product.vue',
  //   meta: {
  //     title: '产品简介',
  //     hidden: true,
  //   },
  // },
  // {
  //   path: '/partner',
  //   name: 'Partner',
  //   component: '/@/views/portal/Partner.vue',
  //   meta: {
  //     title: '合作伙伴',
  //     hidden: true,
  //   },
  // },
  // {
  //   path: '/:pathMatch(.*)*',
  //   redirect: '/404',
  //   name: 'NotFound',
  //   meta: {
  //     title: '404',
  //     hidden: true,
  //   },
  // },
]

export default [
  {
    url: '/datahub/router/getList',
    method: 'get',
    response() {
      return {
        code: 200,
        msg: 'success',
        data: { list },
      }
    },
  },
  {
    url: '/datahub/access/list',
    method: 'get',
    response() {
      return {
        code: 200,
        msg: 'success',
        data: { list },
      }
    },
  },
] as MockMethod[]
