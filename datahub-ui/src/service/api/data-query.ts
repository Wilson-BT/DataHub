import { request } from '../request'
import { CONTENT_TYPE } from '@/constants/http'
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
export function getDataBaseTree(params?: any) {
  return request({
    url: '/dataQuery/getDataBaseTree',
    method: 'get',
    params,
  })
}

/**
 * 获取catalog列表
 * @param dataSourceId 数据源ID
 * @returns Promise<TreeNode[]>
 */
export function getCatalogList(dataSourceId: number) {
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
export function getDatabaseList(dataSourceId: string, catalog: string) {
  return request({
    url: '/dataQuery/getDatabaseList',
    method: 'get',
    params: { dataSourceId, catalog },
  })
}

export function getDatabaseNameList(dataSourceId: string, catalog: string) {
  return request({
    url: '/dataQuery/getDatabaseNameList',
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
export function getTablesAndViews(dataSourceId: string, catalog: string, database: string, catalogType: string) {
  return request({
    url: '/dataQuery/getTablesAndViews',
    method: 'get',
    params: { dataSourceId, catalog, database, catalogType },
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
}) {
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
export function getDataSourceFullTree(datasourceId: string) {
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
export function getTreeNodeChildren(nodeId: string, params?: any) {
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
export function testDataSourceConnection(datasourceId: string) {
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
}) {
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
}) {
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
}) {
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
 * 刷新数据源树缓存
 * @param datasourceId 数据源ID
 * @returns Promise
 */
export function refreshDataSourceTree(datasourceId?: string) {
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
  database?: string
  sql: string
  limit?: number
  sessionId?: string
}) {
  return request({
    url: '/dataQuery/executeSql',
    headers: {
      'Content-Type': CONTENT_TYPE.JSON,
    },
    method: 'post',
    data: params,
    timeout: 400000 // 超时时间设置为5分钟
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
}) {
  return request({
    url: '/dataQuery/validateSql',
    method: 'post',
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
  database: string
  sql: string
  limit?: number
  fileName?: string     // 新增：导出文件名，对接后端/export接口的fileName字段
  fileType?: string     // 新增：导出文件类型，可选值：CSV, XLSX, JSON，对应后端FileType枚举
  sessionId?: string    // 新增：会话ID，使用tabId作为sessionId
}) {
  return request({
    url: '/dataQuery/export',
    method: 'post',
    data: params,
    responseType: 'blob',
    headers: {
      'Content-Type':CONTENT_TYPE.JSON,
    },
    timeout: 400000 // 超时时间设置为5分钟
  })
}

/**
 * 搜索表名
 * @param params 搜索参数
 * @returns Promise<TreeNode[]>
 */
export function searchTables(params: {
  dataSourceId: string  // 数据源ID
  keyword: string       // 搜索关键词
  catalog?: string      // 可选的catalog参数，不传则搜索所有catalog
}) {
  return request({
    url: '/dataQuery/searchTables',
    method: 'get',
    params
  })
}

/**
 * 表基本信息接口
 */
export interface TableBasicInfo {
  tableName: string
  engine?: string
  dataLength?: number
  tableRows?: number
  createTime: string
  updateTime?: string
  tableType: 'table' | 'view'
  tableComment?: string
}

/**
 * 获取表基本信息
 * @param params 表信息参数
 * @returns Promise<TableBasicInfo>
 */
export function getTableBasicInfo(params: {
  datasourceId: string
  catalog: string
  database: string
  tableName: string
}) {
  return request({
    url: '/dataQuery/table/basic-info',
    method: 'get',
    params
  })
}

/**
 * Note数据结构定义
 */
export interface NoteItem {
  id?: string
  title: string
  tabId: string
  content: string
  dataSourceId: string
  createTime?: string
  updateTime?: string
}

/**
 * 保存Note到数据库
 * @param note Note数据
 * @returns Promise
 */
export function saveNote(note: NoteItem) {
  return request({
    url: '/sqlNote/save',
    method: 'post',
    headers: {
      'Content-Type': CONTENT_TYPE.JSON,
    },
    data: note,
  })
}

/**
 * 获取指定数据源的最新Note
 * @param dataSourceId 数据源ID
 * @param catalog catalog名称（可选）
 * @returns Promise<NoteItem>
 */
export function getLatestNote(dataSourceId: number) {
  return request({
    url: '/sqlNote/getLatestNote',
    method: 'get',
    params: { dataSourceId },
  })
}

/**
 * 获取Note历史列表
 * @param dataSourceId 数据源ID
 * @param catalog catalog名称（可选）
 * @returns Promise<NoteItem[]>
 */
export function getNoteHistory(dataSourceId: number) {
  return request({
    url: '/sqlNote/getNoteHistory',
    method: 'get',
    params: { dataSourceId },
  })
}

/**
 * 根据ID获取Note详情
 * @param noteId Note ID
 * @returns Promise<NoteItem>
 */
// export function getNoteById(id: string) {
//   return request({
//     url: `/sqlNote/getNoteById`,
//     method: 'get',
//     params: { id }
//   })
// }

/**
 * 删除指定的笔记
 * @param noteId 笔记ID
 * @returns Promise
 */
export function deleteNote(id: number) {
  return request({
    url: `/sqlNote/delete`,
    method: 'post',
    params: { id }
  })
}

/**
 * 根据tabId列表批量获取笔记
 * @param tabIds tabId数组
 * @param dataSourceId 数据源ID
 * @returns Promise<NoteItem[]>
 */
export function getNotesByTabIds(tabIds: string[] , dataSourceId: number) {
  return request({
    url: '/sqlNote/getNotesByTabIds',
    method: 'post',
    headers: {
      'Content-Type': CONTENT_TYPE.JSON,
    },
    data: { tabIds, dataSourceId }
  })
}

/**
 * 关闭指定的session
 * @param sessionId 会话ID（即tabId）
 * @returns Promise
 */
export function closeSession(sessionId: string) {
  return request({
    url: '/dataQuery/releaseSession',
    method: 'post',
    params: { sessionId }
  })
}

/**
 * 批量关闭多个session
 * @param sessionIds 会话ID数组
 * @returns Promise
 */
export function closeSessions(sessionIds: string[]) {
  if (!sessionIds || sessionIds.length === 0) {
    return Promise.resolve()
  }
  // 将sessionIds数组转换为逗号分隔的字符串，一次性请求释放所有session
  const sessionIdString = sessionIds.join(',')

  return request({
    url: '/dataQuery/releaseSessions',
    method: 'post',
    params: { sessionIds: sessionIdString }
  })
}

/**
 * 停止SQL查询执行
 * @param sessionId 会话ID（即tabId）
 * @returns Promise
 */
export function stopSqlExecution(sessionId: string) {
  return request({
    url: '/dataQuery/stopSqlExecution',
    method: 'post',
    params: { sessionId }
  })
}

/**
 * 清理所有旧的session连接
 * 页面初始化时调用，清理之前遗留的旧会话连接
 * @returns Promise
 */
export function cleanupOldSessions() {
  return request({
    url: '/dataQuery/cleanupOldSessions',
    method: 'post'
  })
}

