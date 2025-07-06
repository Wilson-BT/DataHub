import { contentJsonType } from '/@/config'
import request from '/@/utils/request'

/**
 * 树节点数据结构定义
 */
export interface TreeNode {
  id: string
  label: string
  type: 'catalog' | 'database' | 'category' | 'table' | 'view'
  children?: TreeNode[]
  isLeaf?: boolean
  catalogType?: string // catalog类型 Internal 或者其他
  catalog?: string // catalog名称，从database层级开始有值
  database?: string // database名称，从category层级开始有值
  category?: string // category名称，从table/view层级开始有值
  comment?: string // 表或视图的注释信息
}

/**
 * 获取数据库树形结构（保留兼容性）
 * @param params 查询参数
 * @returns Promise<TreeNode[]>
 */
export function getDataBaseTree(params?: any): Promise<{ data: TreeNode[] }> {
  return request({
    url: '/dataQuery/getDataBaseTree',
    method: 'get',
    params,
  })
}

/**
 * 根据数据源获取catalog列表
 * @param dataSourceId 数据源ID
 * @returns Promise<TreeNode[]>
 */
export function getCatalogList(dataSourceId: string): Promise<{ data: TreeNode[] }> {
  return request({
    url: '/dataQuery/getCatalogList',
    method: 'get',
    params: { dataSourceId },
  })
}

/**
 * 根据数据源和catalog获取数据库列表
 * @param dataSourceId 数据源ID
 * @param catalog catalog名称
 * @returns Promise<TreeNode[]>
 */
export function getDatabaseList(dataSourceId: string, catalog: string): Promise<{ data: TreeNode[] }> {
  return request({
    url: '/dataQuery/getDatabaseList',
    method: 'get',
    params: { dataSourceId, catalog },
  })
}

/**
 * 根据数据源、catalog、数据库获取表和视图列表
 * @param dataSourceId 数据源ID
 * @param catalog catalog名称
 * @param database 数据库名称
 * @returns Promise<TreeNode[]>
 */
export function getTablesAndViews(dataSourceId: string, catalog: string, database: string, catalogType: string): Promise<{ data: TreeNode[] }> {
  return request({
    url: '/dataQuery/getTablesAndViews',
    method: 'get',
    params: { dataSourceId, catalog, database, catalogType},
  })
}

/**
 * 获取数据源目录树
 * @param params 查询参数，可包含数据源ID、展开层级等
 * @returns Promise<TreeNode[]>
 */
export function getDataSourceTree(params?: {
  datasourceId?: string
  expandLevel?: number
  includeSystemTables?: boolean
}): Promise<{ data: TreeNode[] }> {
  return request({
    url: '/dataQuery/getDataSourceTree',
    method: 'get',
    params,
  })
}

/**
 * 获取指定数据源的完整树形结构
 * @param datasourceId 数据源ID
 * @returns Promise<TreeNode[]>
 */
export function getDataSourceFullTree(datasourceId: string): Promise<{ data: TreeNode[] }> {
  return request({
    url: `/dataQuery/getDataSourceFullTree/${datasourceId}`,
    method: 'get',
  })
}

/**
 * 懒加载获取树节点的子节点
 * @param nodeId 父节点ID
 * @param params 额外参数
 * @returns Promise<TreeNode[]>
 */
export function getTreeNodeChildren(nodeId: string, params?: any): Promise<{ data: TreeNode[] }> {
  return request({
    url: `/dataQuery/getTreeNodeChildren/${nodeId}`,
    method: 'get',
    params,
  })
}

/**
 * 测试数据源连接状态
 * @param datasourceId 数据源ID
 * @returns Promise<boolean>
 */
export function testDataSourceConnection(datasourceId: string): Promise<{ data: { connected: boolean, message?: string } }> {
  return request({
    url: `/dataQuery/testConnection/${datasourceId}`,
    method: 'post',
  })
}

/**
 * 表字段信息接口
 */
export interface TableColumn {
  name: string
  type: string
  nullable: boolean
  comment?: string
  isPrimaryKey?: boolean
  defaultValue?: string
}

/**
 * 表索引信息接口
 */
export interface TableIndex {
  name: string
  type: string
  columns: string[]
}

/**
 * 表结构信息接口
 */
export interface TableStructure {
  tableName: string
  database: string
  catalog?: string
  columns: TableColumn[]
  indexes?: TableIndex[]
  comment?: string
}

/**
 * 获取表结构信息
 * @param params 表信息参数
 * @returns Promise<TableStructure>
 */
export function getTableStructure(params: {
  dataSourceId: string
  catalog?: string
  database: string
  tableName: string
  catalogType?: string
}): Promise<{ data: TableStructure }> {
  return request({
    url: '/dataQuery/getTableStructure',
    method: 'get',
    params,
  })
}

/**
 * 获取表的建表语句
 * @param params 表信息参数
 * @returns Promise
 */
export function getTableDDL(params: {
  dataSourceId: string
  catalog?: string
  database: string
  tableName: string
}): Promise<{ data: { ddl: string } }> {
  return request({
    url: '/dataQuery/getTableDDL',
    method: 'get',
    params,
  })
}

/**
 * 获取表数据预览（前50条）
 * @param params 表信息参数
 * @returns Promise
 */
export function getTablePreview(params: {
  dataSourceId: string
  catalog?: string
  database: string
  tableName: string
  limit?: number
}): Promise<{ data: any }> {
  return request({
    url: '/dataQuery/getTablePreview',
    method: 'get',
    params: {
      ...params,
      limit: params.limit || 50,
    },
  })
}

/**
 * 创建数据源（兼容现有接口）
 * @param data 数据源配置
 * @returns Promise
 */
export const doInsert = (data: any) => {
  return request({
    url: '/datasource/create',
    method: 'post',
    headers: {
      'Content-Type': contentJsonType,
    },
    data,
  })
}

/**
 * 刷新数据源树缓存
 * @param datasourceId 数据源ID
 * @returns Promise
 */
export function refreshDataSourceTree(datasourceId?: string): Promise<{ data: { success: boolean } }> {
  return request({
    url: '/dataQuery/refreshTree',
    method: 'get',
    params: { datasourceId },
  })
}

/**
 * SQL查询结果接口
 */
export interface SqlQueryResult {
  columns: string[]     // 列名数组
  rows: any[][]         // 行数据二维数组
  total: number         // 总行数
  executionTime?: number // 执行时间(毫秒)
  status?: string       // 查询状态
  errorMsg?: string     // 错误消息，兼容前端显示
}

/**
 * 执行SQL查询
 * @param params SQL查询参数
 * @returns Promise<SqlQueryResult>
 */
export function executeSql(params: {
  dataSourceId: string
  catalog: string
  sql: string
  limit?: number
}): Promise<{ data: SqlQueryResult }> {
  return request({
    url: '/dataQuery/executeSql',
    method: 'post',
    headers: {
      'Content-Type': contentJsonType,
    },
    data: params,
  })
}

/**
 * 验证SQL语法
 * @param params SQL验证参数
 * @returns Promise
 */
export function validateSql(params: {
  dataSourceId: string
  catalog: string
  sql: string
}): Promise<{ data: { valid: boolean, message?: string } }> {
  return request({
    url: '/dataQuery/validateSql',
    method: 'post',
    headers: {
      'Content-Type': contentJsonType,
    },
    data: params,
  })
}

/**
 * 导出SQL查询结果
 * @param params 导出参数，与executeSql接口使用相同的参数结构，添加了fileName和fileType参数
 * @returns Promise
 */
export function exportSqlResult(params: {
  dataSourceId: string  // 后端会将字符串转为Long
  catalog: string
  sql: string
  limit?: number
  fileName?: string     // 新增：导出文件名，对接后端/export接口的fileName字段
  fileType?: string     // 新增：导出文件类型，可选值：CSV, XLSX, JSON，对应后端FileType枚举
}): Promise<any> {
    // 现在可以直接使用request，我们已修改其拦截器以支持文件下载
    return request({
      url: '/dataQuery/export',
      method: 'post',
      headers: {
        'Content-Type': contentJsonType,
      },
      data: params,
      responseType: 'blob' // 设置响应类型为blob，用于文件下载
    })
}