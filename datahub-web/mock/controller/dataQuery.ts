import { MockMethod } from 'vite-plugin-mock'

// 树节点数据结构定义
interface TreeNode {
  id: string
  label: string
  type: 'catalog' | 'database' | 'category' | 'table' | 'view'
  children?: TreeNode[]
  isLeaf?: boolean
  catalogType?: string // catalog类型 Internal 或者其他
  catalog?: string // catalog名称，从database层级开始有值
  database?: string // database名称，从category层级开始有值
  category?: string // category名称，从table/view层级开始有值
  tableName?: string
}

// 数据源信息接口
interface DataSourceInfo {
  id: string
  name: string
  type: string
  status: 'connected' | 'disconnected' | 'error'
}

// 模拟数据库树数据
const mockTreeData: TreeNode[] = [
  {
    id: 'catalog-1',
    label: 'default_catalog',
    type: 'catalog',
    catalogType: 'Internal',
    isLeaf: false,
    children: [
      {
        id: 'db-1',
        label: 'business_trade',
        type: 'database',
        catalog: 'default_catalog',
        isLeaf: false,
        children: [
          {
            id: 'category-tables-1',
            label: '表',
            type: 'category',
            catalog: 'default_catalog',
            database: 'business_trade',
            isLeaf: false,
            children: [
              {
                id: 'table-1',
                label: 'dim_commerce_platform_da',
                type: 'table',
                catalog: 'default_catalog',
                database: 'business_trade',
                category: 'tables',
                tableName: 'dim_commerce_platform_da',
                isLeaf: true
              },
              {
                id: 'table-2',
                label: 'dim_wdt_area_da',
                type: 'table',
                catalog: 'default_catalog',
                database: 'business_trade',
                category: 'tables',
                tableName: 'dim_wdt_area_da',
                isLeaf: true
              },
              {
                id: 'table-3',
                label: 'dim_wdt_product_info_da',
                type: 'table',
                catalog: 'default_catalog',
                database: 'business_trade',
                category: 'tables',
                tableName: 'dim_wdt_product_info_da',
                isLeaf: true
              },
              {
                id: 'table-4',
                label: 'dwd_customer_refund_new_da',
                type: 'table',
                catalog: 'default_catalog',
                database: 'business_trade',
                category: 'tables',
                tableName: 'dwd_customer_refund_new_da',
                isLeaf: true
              }
            ]
          },
          {
            id: 'category-views-1',
            label: '视图',
            type: 'category',
            catalog: 'default_catalog',
            database: 'business_trade',
            isLeaf: false,
            children: [
              {
                id: 'view-1',
                label: 'v_platform_summary',
                type: 'view',
                catalog: 'default_catalog',
                database: 'business_trade',
                category: 'views',
                tableName: 'v_platform_summary',
                isLeaf: true
              },
              {
                id: 'view-2',
                label: 'v_order_analysis',
                type: 'view',
                catalog: 'default_catalog',
                database: 'business_trade',
                category: 'views',
                tableName: 'v_order_analysis',
                isLeaf: true
              }
            ]
          }
        ]
      },
      {
        id: 'db-2',
        label: 'statistics',
        type: 'database',
        catalog: 'default_catalog',
        isLeaf: false,
        children: [
          {
            id: 'category-tables-2',
            label: '表',
            type: 'category',
            catalog: 'default_catalog',
            database: 'statistics',
            isLeaf: false,
            children: [
              {
                id: 'table-5',
                label: 'user_behavior_log',
                type: 'table',
                catalog: 'default_catalog',
                database: 'statistics',
                category: 'tables',
                tableName: 'user_behavior_log',
                isLeaf: true
              },
              {
                id: 'table-6',
                label: 'sales_report',
                type: 'table',
                catalog: 'default_catalog',
                database: 'statistics',
                category: 'tables',
                tableName: 'sales_report',
                isLeaf: true
              }
            ]
          }
        ]
      }
    ]
  }
]

// 模拟数据源列表
const mockDataSources: DataSourceInfo[] = [
  {
    id: '1',
    name: '测试数据源2',
    type: 'MYSQL',
    status: 'connected'
  },
  {
    id: '2',
    name: 'StarRocks生产地址',
    type: 'STARROCKS',
    status: 'connected'
  },
  {
    id: '3',
    name: 'Oracle数据仓库',
    type: 'ORACLE',
    status: 'connected'
  }
]

// 模拟表结构数据
const mockTableStructure = {
  columns: [
    { name: 'id', type: 'bigint', nullable: false, comment: '主键ID' },
    { name: 'name', type: 'varchar(255)', nullable: true, comment: '名称' },
    { name: 'create_time', type: 'datetime', nullable: false, comment: '创建时间' },
    { name: 'update_time', type: 'datetime', nullable: false, comment: '更新时间' }
  ],
  indexes: [
    { name: 'PRIMARY', type: 'PRIMARY KEY', columns: ['id'] },
    { name: 'idx_name', type: 'INDEX', columns: ['name'] }
  ],
  comment: '示例表'
}

// 模拟表数据预览
const mockTablePreview = {
  columns: ['id', 'name', 'create_time', 'update_time'],
  rows: [
    [1, '示例数据1', '2024-01-01 10:00:00', '2024-01-01 10:00:00'],
    [2, '示例数据2', '2024-01-01 11:00:00', '2024-01-01 11:00:00'],
    [3, '示例数据3', '2024-01-01 12:00:00', '2024-01-01 12:00:00']
  ],
  total: 3
}

export default [
  // 测试路径 - 用于验证mock是否工作
  {
    url: '/api/test',
    method: 'get',
    response: () => {
      return {
        code: 200,
        msg: 'Mock is working!',
        data: { test: true }
      }
    }
  },

  // 获取数据库树形结构（保留兼容性）
  {
    url: '/datahub/dataQuery/getDataBaseTree',
    method: 'get',
    response: ({ query }: any) => {
      console.log('Mock: getDataBaseTree called with query:', query)
      return {
        code: 200,
        msg: '获取成功',
        data: mockTreeData
      }
    }
  },

  // 根据数据源获取catalog列表
  {
    url: '/datahub/dataQuery/getCatalogList',
    method: 'get',
    response: ({ query }: any) => {
      console.log('Mock: 获取catalog列表', query)
      
      const dataSourceId = query.dataSourceId
      let catalogs: TreeNode[] = []
      
      if (dataSourceId === '1' || dataSourceId === 18086870785216) {
        catalogs = [
          {
            id: 'catalog-1',
            label: 'default_catalog',
            type: 'catalog',
            catalogType: 'Internal',
            isLeaf: false
          }
        ]
      } else if (dataSourceId === '2') {
        catalogs = [
          {
            id: 'catalog-sr-1',
            label: 'starrocks_catalog',
            type: 'catalog',
            catalogType: 'Internal',
            isLeaf: false
          }
        ]
      } else if (dataSourceId === '3') {
        catalogs = [
          {
            id: 'catalog-oracle-1',
            label: 'oracle_catalog',
            type: 'catalog',
            catalogType: 'External',
            isLeaf: false
          }
        ]
      }
      
      return {
        code: 200,
        msg: '获取catalog列表成功',
        data: catalogs
      }
    }
  },

  // 根据数据源和catalog获取数据库列表
  {
    url: '/datahub/dataQuery/getDatabaseList',
    method: 'get',
    response: ({ query }: any) => {
      console.log('Mock: 获取数据库列表', query)
      
      const { dataSourceId, catalog } = query
      let databases: TreeNode[] = []
      
      if (dataSourceId === '1' && catalog === 'default_catalog') {
        databases = [
          {
            id: 'db-1',
            label: 'business_trade',
            type: 'database',
            catalog: 'default_catalog',
            isLeaf: false
          },
          {
            id: 'db-2',
            label: 'statistics',
            type: 'database',
            catalog: 'default_catalog',
            isLeaf: false
          }
        ]
      } else if (dataSourceId === '2' && catalog === 'starrocks_catalog') {
        databases = [
          {
            id: 'db-sr-1',
            label: 'warehouse',
            type: 'database',
            catalog: 'starrocks_catalog',
            isLeaf: false
          },
          {
            id: 'db-sr-2',
            label: 'analytics',
            type: 'database',
            catalog: 'starrocks_catalog',
            isLeaf: false
          }
        ]
      } else if (dataSourceId === '3' && catalog === 'oracle_catalog') {
        databases = [
          {
            id: 'db-oracle-1',
            label: 'HR',
            type: 'database',
            catalog: 'oracle_catalog',
            isLeaf: false
          },
          {
            id: 'db-oracle-2',
            label: 'FINANCE',
            type: 'database',
            catalog: 'oracle_catalog',
            isLeaf: false
          }
        ]
      }
      
      return {
        code: 200,
        msg: '获取数据库列表成功',
        data: databases
      }
    }
  },

  // 根据数据源、catalog、数据库获取表和视图列表
  {
    url: '/datahub/dataQuery/getTablesAndViews',
    method: 'get',
    response: ({ query }: any) => {
      console.log('Mock: 获取表和视图列表', query)
      
      const { dataSourceId, catalog, database } = query
      let tablesAndViews: TreeNode[] = []
      
      // 根据不同的数据源、catalog、数据库组合返回不同的表和视图
      if (dataSourceId === '1' && catalog === 'default_catalog' && database === 'business_trade') {
        tablesAndViews = [
          {
            id: 'category-tables-1',
            label: '表',
            type: 'category',
            catalog: 'default_catalog',
            database: 'business_trade',
            isLeaf: false,
            children: [
              {
                id: 'table-1',
                label: 'dim_commerce_platform_da',
                type: 'table',
                catalog: 'default_catalog',
                database: 'business_trade',
                category: 'tables',
                tableName: 'dim_commerce_platform_da',
                isLeaf: true
              },
              {
                id: 'table-2',
                label: 'dim_wdt_area_da',
                type: 'table',
                catalog: 'default_catalog',
                database: 'business_trade',
                category: 'tables',
                tableName: 'dim_wdt_area_da',
                isLeaf: true
              },
              {
                id: 'table-3',
                label: 'dim_wdt_product_info_da',
                type: 'table',
                catalog: 'default_catalog',
                database: 'business_trade',
                category: 'tables',
                tableName: 'dim_wdt_product_info_da',
                isLeaf: true
              },
              {
                id: 'table-4',
                label: 'dwd_customer_refund_new_da',
                type: 'table',
                catalog: 'default_catalog',
                database: 'business_trade',
                category: 'tables',
                tableName: 'dwd_customer_refund_new_da',
                isLeaf: true
              }
            ]
          },
          {
            id: 'category-views-1',
            label: '视图',
            type: 'category',
            catalog: 'default_catalog',
            database: 'business_trade',
            isLeaf: false,
            children: [
              {
                id: 'view-1',
                label: 'v_platform_summary',
                type: 'view',
                catalog: 'default_catalog',
                database: 'business_trade',
                category: 'views',
                tableName: 'v_platform_summary',
                isLeaf: true
              },
              {
                id: 'view-2',
                label: 'v_order_analysis',
                type: 'view',
                catalog: 'default_catalog',
                database: 'business_trade',
                category: 'views',
                tableName: 'v_order_analysis',
                isLeaf: true
              }
            ]
          }
        ]
      } else if (dataSourceId === '1' && catalog === 'default_catalog' && database === 'statistics') {
        tablesAndViews = [
          {
            id: 'category-tables-2',
            label: '表',
            type: 'category',
            catalog: 'default_catalog',
            database: 'statistics',
            isLeaf: false,
            children: [
              {
                id: 'table-5',
                label: 'user_behavior_log',
                type: 'table',
                catalog: 'default_catalog',
                database: 'statistics',
                category: 'tables',
                tableName: 'user_behavior_log',
                isLeaf: true
              },
              {
                id: 'table-6',
                label: 'sales_report',
                type: 'table',
                catalog: 'default_catalog',
                database: 'statistics',
                category: 'tables',
                tableName: 'sales_report',
                isLeaf: true
              }
            ]
          }
        ]
      } else if (dataSourceId === '2' && catalog === 'starrocks_catalog' && database === 'warehouse') {
        tablesAndViews = [
          {
            id: 'category-tables-sr-1',
            label: '表',
            type: 'category',
            catalog: 'starrocks_catalog',
            database: 'warehouse',
            isLeaf: false,
            children: [
              {
                id: 'table-sr-1',
                label: 'fact_orders',
                type: 'table',
                catalog: 'starrocks_catalog',
                database: 'warehouse',
                category: 'tables',
                tableName: 'fact_orders',
                isLeaf: true
              },
              {
                id: 'table-sr-2',
                label: 'dim_products',
                type: 'table',
                catalog: 'starrocks_catalog',
                database: 'warehouse',
                category: 'tables',
                tableName: 'dim_products',
                isLeaf: true
              }
            ]
          }
        ]
      }
      
      return {
        code: 200,
        msg: '获取表和视图列表成功',
        data: tablesAndViews
      }
    }
  },

  // 获取数据源目录树
  {
    url: '/datahub/dataQuery/getDataSourceTree',
    method: 'get',
    response: ({ query }: any) => {
      const { dataSourceId, expandLevel, includeSystemTables } = query
      let filteredData = mockTreeData

      // 根据参数过滤数据
      if (dataSourceId && dataSourceId !== 'all') {
        // 可以根据数据源ID过滤特定数据源的数据
        filteredData = mockTreeData
      }

      return {
        code: 200,
        msg: '获取成功',
        data: filteredData
      }
    }
  },

  // 获取指定数据源的完整树形结构
  {
    url: '/datahub/dataQuery/getDataSourceFullTree/:dataSourceId',
    method: 'get',
    response: ({ query }: any) => {
      return {
        code: 200,
        msg: '获取成功',
        data: mockTreeData
      }
    }
  },

  // 懒加载获取树节点的子节点
  {
    url: '/datahub/dataQuery/getTreeNodeChildren/:nodeId',
    method: 'get',
    response: ({ query, url }: any) => {
      const nodeId = url.split('/').pop()
      
      // 根据nodeId返回对应的子节点
      const findNodeChildren = (nodes: TreeNode[], targetId: string): TreeNode[] => {
        for (const node of nodes) {
          if (node.id === targetId) {
            return node.children || []
          }
          if (node.children) {
            const result = findNodeChildren(node.children, targetId)
            if (result.length > 0) return result
          }
        }
        return []
      }

      const children = findNodeChildren(mockTreeData, nodeId)
      
      return {
        code: 200,
        msg: '获取成功',
        data: children
      }
    }
  },

  // 获取所有可用的数据源列表
  {
    url: '/datahub/dataQuery/getDataSourceList',
    method: 'get',
    response: () => {
      return {
        code: 200,
        msg: '获取成功',
        data: mockDataSources
      }
    }
  },

  // 测试数据源连接状态
  {
    url: '/datahub/dataQuery/testConnection/:dataSourceId',
    method: 'post',
    response: ({ url }: any) => {
      const dataSourceId = url.split('/').pop()
      const dataSource = mockDataSources.find(ds => ds.id === dataSourceId)
      
      return {
        code: 200,
        msg: '测试完成',
        data: {
          connected: dataSource ? dataSource.status === 'connected' : false,
          message: dataSource ? 
            (dataSource.status === 'connected' ? '连接成功' : '连接失败') : 
            '数据源不存在'
        }
      }
    }
  },

  // 获取表结构信息
  {
    url: '/datahub/dataQuery/getTableStructure',
    method: 'get',
    response: ({ query }: any) => {
      const { dataSourceId, catalog, database, tableName } = query
      
      return {
        code: 200,
        msg: '获取成功',
        data: {
          ...mockTableStructure,
          tableName,
          database,
          catalog
        }
      }
    }
  },

  // 获取表的建表语句
  {
    url: '/datahub/dataQuery/getTableDDL',
    method: 'get',
    response: ({ query }: any) => {
      const { dataSourceId, catalog, database, tableName } = query
      
      const ddl = `CREATE TABLE \`${database}\`.\`${tableName}\` (
  \`id\` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  \`name\` varchar(255) DEFAULT NULL COMMENT '名称',
  \`create_time\` datetime NOT NULL COMMENT '创建时间',
  \`update_time\` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (\`id\`),
  KEY \`idx_name\` (\`name\`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='${tableName}表';`

      return {
        code: 200,
        msg: '获取成功',
        data: { ddl }
      }
    }
  },

  // 获取表数据预览
  {
    url: '/datahub/dataQuery/getTablePreview',
    method: 'get',
    response: ({ query }: any) => {
      const { dataSourceId, catalog, database, tableName, limit = 50 } = query
      
      return {
        code: 200,
        msg: '获取成功',
        data: {
          ...mockTablePreview,
          tableName,
          database,
          catalog,
          limit: parseInt(limit)
        }
      }
    }
  },

  // 刷新数据源树缓存
  {
    url: '/datahub/dataQuery/refreshTree',
    method: 'get',
    response: ({ query }: any) => {
      console.log('Mock: refreshTree called with query:', query)
      const { dataSourceId } = query
      
      return {
        code: 200,
        msg: dataSourceId ? `数据源 ${dataSourceId} 树缓存刷新成功` : '所有数据源树缓存刷新成功',
        data: { success: true }
      }
    }
  },

  // 获取数据源未授权用户列表
  {
    url: '/datasource/unAuthedUsers',
    method: 'get',
    response: ({ query }: any) => {
      const dataSourceId = query.dataSourceId
      console.log('Mock: 获取未授权用户，数据源ID:', dataSourceId)
      
      // 模拟不同数据源的未授权用户
      let unAuthedUsers = []
      
             if (dataSourceId === '1') {
         unAuthedUsers = [
           { id: 3, userName: 'lisi', name: '李四', roleId: 2 },
           { id: 4, userName: 'wangwu', name: '王五', roleId: 2 },
           { id: 5, userName: 'zhaoliu', name: '赵六', roleId: 2 },
           { id: 6, userName: 'qianqi', name: '钱七', roleId: 2 }
         ]
       } else if (dataSourceId === '2') {
         unAuthedUsers = [
           { id: 2, userName: 'zhangsan', name: '张三', roleId: 2 },
           { id: 4, userName: 'wangwu', name: '王五', roleId: 2 },
           { id: 6, userName: 'qianqi', name: '钱七', roleId: 2 }
         ]
       } else {
         unAuthedUsers = [
           { id: 2, userName: 'zhangsan', name: '张三', roleId: 2 },
           { id: 3, userName: 'lisi', name: '李四', roleId: 2 },
           { id: 4, userName: 'wangwu', name: '王五', roleId: 2 },
           { id: 5, userName: 'zhaoliu', name: '赵六', roleId: 2 },
           { id: 6, userName: 'qianqi', name: '钱七', roleId: 2 }
         ]
       }

      return {
        code: 200,
        msg: '获取未授权用户成功',
        data: unAuthedUsers
      }
    }
  },

  // 获取数据源已授权用户列表
  {
    url: '/datasource/authedUsers',
    method: 'get',
    response: ({ query }: any) => {
      const dataSourceId = query.dataSourceId
      console.log('Mock: 获取已授权用户，数据源ID:', dataSourceId)
      
      // 模拟不同数据源的已授权用户
      let authorizedUsers = []
      
                    if (dataSourceId === '1') {
         authorizedUsers = [
            { id: 1, userName: 'admin', name: '管理员', roleId: 1 },
            { id: 2, userName: 'zhangsan', name: '张三', roleId: 2 }
         ]
       } else if (dataSourceId === '2') {
         authorizedUsers = [
            { id: 1, userName: 'admin', name: '管理员', roleId: 1 },
            { id: 3, userName: 'lisi', name: '李四', roleId: 2 },
            { id: 5, userName: 'zhaoliu', name: '赵六', roleId: 2 }
         ]
       } else {
         authorizedUsers = [
            { id: 1, userName: 'admin', name: '管理员', roleId: 1 }
         ]
       }

      return {
        code: 200,
        msg: '获取已授权用户成功',
        data: authorizedUsers
      }
    }
  },

  // 保存数据源授权配置
  {
    url: '/datasource/auth',
    method: 'post',
    response: ({ body }: any) => {
      console.log('Mock: 保存授权配置:', body)
      return {
        code: 200,
        msg: '授权配置保存成功',
        data: { success: true }
      }
    }
  }
] as MockMethod[] 