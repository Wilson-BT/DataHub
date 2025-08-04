<template>
  <div class="data-query-container">
    <!-- 数据查询页面容器：无背景、自适应高度 -->
    <!-- 左右分屏面板，比例为1:4 -->
    <pane-split ratio="1/4">
      <template #one>
        <!-- 左侧数据库树形结构面板 -->
        <div class="left-panel">
          <DatabaseTree
            ref="databaseTreeRef"
            @table-select="handleTableSelect"
            @show-metadata="handleShowMetadata"
            @catalog-list-change="handleCatalogListChange"
          />
        </div>
      </template>
      <template #two>
        <!-- 右侧面板：根据状态显示SQL编辑器或元数据探查器 -->
        <div class="right-panel">
          <!-- 显示元数据探查器时 -->
          <div v-if="showMetadataExplorer" class="metadata-panel" key="metadata-panel">
            <MetadataExplorer
              v-model="showMetadataExplorer"
              :table-info="selectedTableInfo"

              :inline-mode="true"
            />
          </div>

          <!-- 默认显示SQL编辑器和查询结果 -->
          <div v-else class="editor-panel">
            <!-- 上下分屏面板，比例为3:2 -->
            <pane-split horizontal ratio="3/2">
              <template #one>
                <!-- 右上SQL编辑器面板 -->
                <div class="top-panel">
                  <SqlEditor
                    ref="sqlEditorRef"
                    v-model:tabs="editorTabs"
                    v-model:active-tab="activeTab"
                    @execute-sql="handleExecuteSql"
                    :catalog-list="catalogList"
                    :selected-catalog="selectedCatalog"
                    @update:selected-catalog="handleCatalogSelect"
                    :limit="getQueryLimit()"
                    @update:limit="setQueryLimit"
                    @toggle-history="showQueryHistory"
                    :showing-history="getCurrentHistoryState()"
                    :data-source-id="getSelectedDataSourceId()"
                  />
                </div>
              </template>
              <template #two>
                <!-- 右下查询结果面板 -->
                <div class="bottom-panel">
                  <QueryResult
                    v-if="!getCurrentHistoryState()"
                    :data="getCurrentQueryResult()"
                    :loading="getCurrentQueryResult().loading"
                    @export="handleExportData"
                    @export-latest-history="handleExportLatestHistory"
                  />
                  <QueryHistory
                    v-else
                    :records="getCurrentTabHistoryRecords()"
                    :tabId="activeTab"
                    @clear="clearQueryHistory"
                  />
                </div>
              </template>
            </pane-split>
          </div>
        </div>
      </template>
    </pane-split>
  </div>
</template>

<script lang="ts" setup>
/* eslint-disable */
// 导入API和工具函数
import { executeSql, exportSqlResult } from '@/service/api/data-query'
import type { QueryHistoryRecord } from '@/views/data-governance/data-query/components/query-history.vue'
import DatabaseTree from '@/views/data-governance/data-query/components/database-tree.vue'
import MetadataExplorer from '@/views/data-governance/data-query/components/metadata-explorer.vue'
import SqlEditor from '@/views/data-governance/data-query/components/sql-editor.vue'
import QueryResult from '@/views/data-governance/data-query/components/query-result.vue'
import QueryHistory from '@/views/data-governance/data-query/components/query-history.vue'
import { nextTick, onMounted, ref, watch } from 'vue'


// 辅助函数：生成当地时区的时间戳，格式：YYYY-MM-DDThh-mm-ss
const generateLocalTimestamp = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day}T${hours}-${minutes}-${seconds}`
}

// 定义组件名称
defineOptions({
  name: 'DataQuery'
})

// ==================== 元数据探查器状态管理 ====================
// 元数据探查器显示状态
const showMetadataExplorer = ref(false)
// 当前选中的表信息
const selectedTableInfo = ref(null)

// ==================== 编辑器状态管理 ====================
// 初始标签页的ID和标题将在组件挂载后通过SqlEditor组件生成
// 编辑器标签页管理：初始化一个默认查询标签页
// 使用临时ID和标题，将在组件挂载后通过SqlEditor组件更新

const initialTabId = `note-${Date.now()}`

// 定义查询结果数据结构接口
interface QueryResultData {
  columns: string[];      // 列名数组
  rows: any[][];          // 二维数组数据
  total: number;          // 总记录数
  executionTime: number;  // 执行时间（毫秒）
  status: string;         // 执行状态 'SUCCESS' 或 'FAILED'
  errorMsg: string;       // 错误信息
  loading: boolean;       // 加载状态
}

// 创建空的查询结果
const createEmptyResult = (): QueryResultData => ({
  columns: [],
  rows: [],
  total: 0,
  executionTime: 0,
  status: '',
  errorMsg: '',
  loading: false
})

// 扩展标签页数据结构，包含查询结果
interface TabItem {
  id: string;             // 标签页ID
  title: string;          // 标签页标题
  content: string;        // SQL内容
  isActive: boolean;      // 是否激活
  queryResult: QueryResultData; // 该标签页的查询结果
  queryLimit: number;     // 查询结果限制条数
  showHistory: boolean;   // 是否显示历史记录视图
}

// 初始化标签页
const editorTabs = ref<TabItem[]>([
  {
    id: initialTabId,
    title: new Date().toISOString().replace('T', ' ').substring(0, 23),
    content: 'select * from table_name limit 10;',
    isActive: true,
    queryResult: createEmptyResult(),
    queryLimit: 100,
    showHistory: false
  }
])

// 当前活动标签页ID - 初始化为临时ID
const activeTab = ref(initialTabId)

// 监听活动标签页变化
watch(activeTab, (newActiveTab) => {
  // 获取当前活动的标签页
  const currentTab = editorTabs.value.find(tab => tab.id === newActiveTab);
  if (currentTab) {
    // 确保标签页有查询结果和查询限制属性
    if (!('queryResult' in currentTab)) {
      (currentTab as any).queryResult = createEmptyResult();
    }
    if (!('queryLimit' in currentTab)) {
      (currentTab as any).queryLimit = 100;
    }
    if (!('showHistory' in currentTab)) {
      (currentTab as any).showHistory = false;
    }
  }
}, { immediate: true })



// 获取当前活动标签页的查询结果（非计算属性，使用函数返回引用）
const getCurrentQueryResult = (): QueryResultData => {
  const tab = editorTabs.value.find(tab => tab.id === activeTab.value)
  return tab ? tab.queryResult : editorTabs.value[0].queryResult
}



// 获取当前标签页的查询限制
const getQueryLimit = (): number => {
  const tab = editorTabs.value.find(tab => tab.id === activeTab.value)
  return tab ? tab.queryLimit : 100
}

// 设置当前标签页的查询限制
const setQueryLimit = (limit: number): void => {
  const tab = editorTabs.value.find(tab => tab.id === activeTab.value)
  if (tab) {
    tab.queryLimit = limit
  }
}

// ==================== catalog数据管理 ====================
// Catalog列表，用于SQL编辑器的下拉菜单
const catalogList = ref<{label: string, value: string}[]>([])
// 当前选中的catalog
const selectedCatalog = ref('')
// 组件引用
const databaseTreeRef = ref()
const sqlEditorRef = ref()

// ==================== 查询历史记录管理 ====================
// 查询历史记录数组 - 按标签页ID组织
const queryHistoryRecords = ref<{[tabId: string]: QueryHistoryRecord[]}>({
  [initialTabId]: [] // 初始化第一个标签页的历史记录数组
})

/**
 * 获取当前标签页是否显示历史记录
 */
const getCurrentHistoryState = (): boolean => {
  const tab = editorTabs.value.find(tab => tab.id === activeTab.value)
  return tab ? tab.showHistory : false
}

/**
 * 设置当前标签页的历史记录显示状态
 */
const setCurrentHistoryState = (state: boolean): void => {
  const tab = editorTabs.value.find(tab => tab.id === activeTab.value)
  if (tab) {
    tab.showHistory = state
  }
}

/**
 * 获取当前标签页的历史记录
 */
const getCurrentTabHistoryRecords = (): QueryHistoryRecord[] => {
  // 确保当前标签页的历史记录数组存在
  if (!queryHistoryRecords.value[activeTab.value]) {
    queryHistoryRecords.value[activeTab.value] = []
  }
  return queryHistoryRecords.value[activeTab.value]
}

// ==================== 事件处理函数 ====================
/**
 * 处理表格选择事件
 * @param tableInfo 选中的表信息对象
 */
const handleTableSelect = (tableInfo: any) => {
  console.log('Selected table:', tableInfo)

  // 构建完整的表名称，使用正确的格式
  let fullTableName = ''
  if (tableInfo.database) {
    // 二段式命名：database.table（如MySQL）
    fullTableName = `${tableInfo.database}.${tableInfo.tableName}`
  } else {
    // 仅表名
    fullTableName = tableInfo.tableName
  }

  // 根据不同的操作类型处理
  if (tableInfo.action === 'preview') {
    // 如果是预览操作，自动生成预览SQL
    const previewSql = `SELECT * FROM ${fullTableName} LIMIT 100;`

    // 更新当前活动标签页的内容
    const currentTab = editorTabs.value.find(tab => tab.id === activeTab.value)
    if (currentTab) {
      currentTab.content = previewSql
    }

    // 自动执行预览查询
    handleExecuteSql(previewSql, 100)
  } else {
    // 普通选择操作，插入表名到当前光标位置
    const currentTab = editorTabs.value.find(tab => tab.id === activeTab.value)
    if (currentTab) {
      // 在当前内容后追加表名（实际项目中可以改为插入到光标位置）
      currentTab.content += ` ${fullTableName}`
    }
  }
}

/**
 * 执行SQL查询
 * @param sql SQL语句
 * @param limit 结果限制条数
 */
const handleExecuteSql = async (sql: string, limit: number) => {
  console.log('Executing SQL:', sql, 'Limit:', limit)

  // 获取当前标签页的查询结果并重置
  const currentResult = getCurrentQueryResult()

  // 设置加载状态
  currentResult.loading = true

  // 重置查询结果
  currentResult.columns = []
  currentResult.rows = []
  currentResult.total = 0
  currentResult.executionTime = 0
  currentResult.status = ''
  currentResult.errorMsg = ''

  try {
    // 获取当前选中的数据源ID
    const dataSourceId = getSelectedDataSourceId()
    if (!dataSourceId) {
      window.$message?.error('请先选择数据源')
      return
    }

    // 确保已选择catalog
    if (!selectedCatalog.value) {
      window.$message?.error('请先选择Catalog')
      return
    }

    // 保存当前的limit值到当前标签页
    setQueryLimit(limit)

    // 调用API执行SQL
    const response = await executeSql({
      dataSourceId,
      catalog: selectedCatalog.value,
      sql,
      limit
    })

          // 处理返回结果
      if (response.data) {
        // 直接将 API 返回的数据映射到当前标签页的查询结果
        currentResult.columns = response.data.columns || []
        currentResult.rows = response.data.rows || []
        currentResult.total = response.data.total || 0
        currentResult.executionTime = response.data.executionTime || 0
        currentResult.status = response.data.status || ''
        currentResult.errorMsg = response.data.errorMsg || ''

        console.log('处理后的查询结果:', currentResult)

        // 添加查询记录到历史
        addQueryToHistory(sql, currentResult, selectedCatalog.value, limit)

        // 如果当前处于历史记录视图，切换回查询结果视图
        if (getCurrentHistoryState()) {
          setCurrentHistoryState(false)
        }
      }
  } catch (error) {
    console.error('SQL execution error:', error)
    // 清空结果
    currentResult.columns = []
    currentResult.rows = []
    currentResult.total = 0
    currentResult.executionTime = 0
    currentResult.status = ''
    currentResult.errorMsg = error instanceof Error ? error.message : '未知错误'
  } finally {
    // 重置加载状态
    currentResult.loading = false

    // 重置SQL编辑器的执行状态 - 这里延迟执行，确保UI更新完成
    if (sqlEditorRef.value && sqlEditorRef.value.executing !== undefined) {
      // 使用nextTick确保DOM已更新后再重置执行状态
      nextTick(() => {
        sqlEditorRef.value.executing = false
      })
    }
  }
}

/**
 * 获取当前选中的数据源ID
 * @returns 当前选中的数据源ID或null
 */
const getSelectedDataSourceId = () => {
  if (!databaseTreeRef.value) {
    return null;
  }

  return databaseTreeRef.value.selectedDataSourceId;
}



/**
 * 处理数据导出
 * @param data 要导出的数据
 */
/**
 * 导出当前页面的查询结果
 * @param data 当前页面的查询结果数据
 */
const handleExportData = async (data: any) => {
  console.log('正在导出当前页数据:', data)

  // 检查是否有数据可导出
  if (!data || !data.columns || !data.rows || data.rows.length === 0) {
    window.$message?.warning('没有可导出的数据')
    return
  }

  try {
    // 动态导入xlsx库
    const XLSX = await import('xlsx')

    // 创建工作表数据
    const wsData = [
      // 表头行
      data.columns
    ]

    // 添加数据行
    data.rows.forEach((row: any[]) => {
      wsData.push(row)
    })

    // 创建工作表
    const ws = XLSX.utils.aoa_to_sheet(wsData)

    // 创建工作簿
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, 'Query Result')

    // 生成文件名，使用当地时区
    const timestamp = generateLocalTimestamp()
    const fileName = `query_result_${timestamp}.xlsx`

    // 导出Excel文件
    XLSX.writeFile(wb, fileName)

    window.$message?.success(`数据已成功导出`)
  } catch (error) {
    console.error('导出Excel失败:', error)
    window.$message?.error('导出Excel失败，请查看控制台获取详细信息')
  }
}

/**
 * 处理导出最新的历史记录全量数据
 * 从当前标签页的历史记录中找到最新的记录，然后调用后端导出接口导出Excel
 */
const handleExportLatestHistory = async () => {
  // 获取当前标签页的历史记录
  const currentTabHistory = getCurrentTabHistoryRecords()

  // 如果没有历史记录，提示用户
  if (!currentTabHistory || currentTabHistory.length === 0) {
    window.$message?.warning('当前标签页没有查询历史记录')
    return
  }

  // 获取最新的历史记录（第一条）
  const latestRecord = currentTabHistory[0]

  console.log('准备导出最新查询全量数据:', latestRecord)

  try {
    // 显示加载提示
    // $baseMessage('正在导出SQL全量结果，请稍候...', 'info')

    // 生成文件名，使用当地时区
    const timestamp = generateLocalTimestamp()
    const defaultFileName = `query_result_${timestamp}`

    // 调用后端导出接口，使用与executeSql相同的参数结构，添加fileName和fileType参数
    const response = await exportSqlResult({
      dataSourceId: latestRecord.dataSourceId,
      catalog: latestRecord.catalog,
      sql: latestRecord.sql,
      limit: 1000000, // 设置一个很大的限制，使其导出全量数据
      fileName: defaultFileName, // 添加文件名参数，不包含扩展名，让后端根据类型添加
      fileType: 'CSV' // 指定导出类型为CSV，对应后端FileType.CSV枚举
    })
    console.log('导出响应:', response)

    // 现在使用修改后的request拦截器，应该能获取到完整的响应对象
    const headers = response.headers
    const contentDisposition = headers?.['content-disposition']
    console.log('响应头:', headers)
    console.log('Content-Disposition:', contentDisposition)

    // 默认文件名和内容类型
    let filename = defaultFileName + '.csv'
    let contentType = 'text/csv;charset=UTF-8'

    // 从响应头获取文件名
    if (contentDisposition) {
      const filenameRegex = /filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/
      const matches = filenameRegex.exec(contentDisposition)
      if (matches != null && matches[1]) {
        filename = matches[1].replace(/['"]/g, '')
      }
    }

    // 从响应头获取内容类型
    if (headers?.['content-type']) {
      contentType = headers['content-type']
    }

    console.log('导出文件名:', filename)
    console.log('导出文件内容类型:', contentType)

    // 根据内容类型确定文件扩展名
    let fileExt = '.csv'
    if (contentType.includes('spreadsheetml') || contentType.includes('excel')) {
      fileExt = '.xlsx'
    } else if (contentType.includes('json') || contentType.includes('octet-stream')) {
      fileExt = '.json'
    }

    // 如果文件名没有扩展名，添加对应的扩展名
    if (!filename.includes('.')) {
      filename = filename + fileExt
    }

    // 获取响应数据
    const responseData = response.data || response

    // 从响应创建blob对象
    const blob = new Blob([responseData], {
      type: contentType
    })

    // 创建下载链接
    const downloadLink = document.createElement('a')
    downloadLink.href = URL.createObjectURL(blob)
    downloadLink.download = filename

    // 触发下载
    document.body.appendChild(downloadLink)
    downloadLink.click()

    // 清理
    document.body.removeChild(downloadLink)
    URL.revokeObjectURL(downloadLink.href)

    window.$message?.success('数据已成功导出')

  } catch (error) {
    console.error('导出全量数据失败:', error)
    window.$message?.error('导出全量数据失败: ' + (error instanceof Error ? error.message : '未知错误'))
  }
}





/**
 * 处理显示元数据探查器事件
 */
const handleShowMetadata = (tableInfo: any) => {
  // 确保tableName属性存在
  if (tableInfo.label && !tableInfo.tableName) {
    tableInfo.tableName = tableInfo.label
  }

  selectedTableInfo.value = tableInfo
  showMetadataExplorer.value = true
}

/**
 * 处理Catalog列表变化事件
 * 当DatabaseTree组件的catalog列表发生变化时，更新编辑器组件的catalog下拉菜单
 * @param catalogs Catalog列表数据
 */
const handleCatalogListChange = (catalogs: any[]) => {
  console.log('Catalog列表已更新:', catalogs)

  // 将catalogs转换为下拉菜单所需的格式
  catalogList.value = catalogs.map(catalog => ({
    label: catalog.label,
    value: catalog.label
  }))

  // 如果有catalog列表且当前未选中任何catalog，默认选中第一个
  if (catalogList.value.length > 0 && !selectedCatalog.value) {
    selectedCatalog.value = catalogList.value[0].value
  }
}

/**
 * 处理Catalog选择事件
 * 当用户在SQL编辑器中选择不同的catalog时触发
 * @param catalog 选中的catalog值
 */
const handleCatalogSelect = (catalog: string) => {
  selectedCatalog.value = catalog
  console.log('已选择Catalog:', catalog)
}

// 监听标签页数组长度变化
watch(() => editorTabs.value.length, (newLength, oldLength) => {
  // 如果标签页数量增加了，说明添加了新标签页
  if (newLength > oldLength) {
    // 处理所有标签页，确保每个标签页都有必要的属性
    editorTabs.value.forEach((tab: any) => {
      if (!tab.queryResult) {
        console.log('检测到新标签页，添加查询结果属性');
        tab.queryResult = createEmptyResult();
      }
      if (!tab.queryLimit) {
        tab.queryLimit = 100;
      }
      if (tab.showHistory === undefined) {
        tab.showHistory = false;
      }
    });
  }
});

// 组件挂载后，主动获取一次catalog列表并确保所有标签页属性完整
onMounted(() => {
  // 确保所有现有标签页都有必要的属性
  editorTabs.value.forEach((tab: any) => {
    if (!tab.queryResult) {
      tab.queryResult = createEmptyResult();
    }
    if (!tab.queryLimit) {
      tab.queryLimit = 100;
    }
    if (tab.showHistory === undefined) {
      tab.showHistory = false;
    }
  });

  // 如果DatabaseTree组件已加载完成，可以主动请求catalog列表
  nextTick(() => {
    if (databaseTreeRef.value && databaseTreeRef.value.getCatalogList) {
      databaseTreeRef.value.getCatalogList()
    }
  })

  // 加载历史记录
  loadQueryHistoryFromLocalStorage()
})

/**
 * 切换查询历史记录面板
 */
const showQueryHistory = () => {
  // 切换当前标签页的历史记录显示状态
  setCurrentHistoryState(!getCurrentHistoryState())
}



/**
 * 清空当前标签页的查询历史记录
 */
const clearQueryHistory = () => {
  // 只清空当前标签页的历史记录
  queryHistoryRecords.value[activeTab.value] = []
  // 保存到localStorage
  saveQueryHistoryToLocalStorage()
}

/**
 * 保存查询历史记录到本地存储
 */
const saveQueryHistoryToLocalStorage = () => {
  try {
    localStorage.setItem('datahub_query_history', JSON.stringify(queryHistoryRecords.value))
  } catch (error) {
    console.error('保存查询历史记录失败:', error)
  }
}

/**
 * 从本地存储加载查询历史记录
 */
const loadQueryHistoryFromLocalStorage = () => {
  try {
    const savedHistory = localStorage.getItem('datahub_query_history')
    if (savedHistory) {
      // 直接解析保存的历史记录
      queryHistoryRecords.value = JSON.parse(savedHistory)
    } else {
      // 如果没有保存的历史记录，初始化为空对象
      queryHistoryRecords.value = {}
    }
  } catch (error) {
    console.error('加载查询历史记录失败:', error)
    // 出错时初始化为空对象
    queryHistoryRecords.value = {}
  }
}

/**
 * 添加查询记录到历史
 */
const addQueryToHistory = (sql: string, result: QueryResultData, catalog: string, limit: number) => {
  // 确保SQL不为空
  if (!sql.trim()) return

  // 获取当前数据源信息
  const dataSourceId = getSelectedDataSourceId() || ''

  // 从DatabaseTree组件获取数据源标签
  let dataSourceLabel = ''
  if (databaseTreeRef.value && databaseTreeRef.value.getDataSourceLabel) {
    dataSourceLabel = databaseTreeRef.value.getDataSourceLabel(dataSourceId) || dataSourceId
  } else {
    dataSourceLabel = dataSourceId
  }
  console.log('status', result.status)
  // 创建新的历史记录
  const newRecord: QueryHistoryRecord = {
    id: `history-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`,
    tabId: activeTab.value,
    executeTime: Date.now(),
    executionTime: result.executionTime || 0,
    dataSourceId,
    dataSourceLabel,
    catalog,
    sql,
    limit,
    status: result.status as 'SUCCESS' | 'FAILED',
    total: result.total || 0,
    errorMsg: result.errorMsg
  }

  // 确保当前标签页的历史记录数组存在
  if (!queryHistoryRecords.value[activeTab.value]) {
    queryHistoryRecords.value[activeTab.value] = []
  }

  // 添加到当前标签页历史记录数组的开头（最新的记录在最前面）
  queryHistoryRecords.value[activeTab.value].unshift(newRecord)

  // 先过滤掉20天前的记录
  const now = Date.now()
  const TWENTY_DAYS = 20 * 24 * 60 * 60 * 1000
  queryHistoryRecords.value[activeTab.value] = queryHistoryRecords.value[activeTab.value].filter(
    rec => now - rec.executeTime <= TWENTY_DAYS
  )

  // 只保留最新20条
  if (queryHistoryRecords.value[activeTab.value].length > 20) {
    queryHistoryRecords.value[activeTab.value] = queryHistoryRecords.value[activeTab.value].slice(0, 20)
  }

  // 保存到localStorage
  saveQueryHistoryToLocalStorage()
}
</script>

<style lang="scss" scoped>
/* 修改 data-query-container 样式 */
.data-query-container {
  width: 100%;
  /* 修改为固定高度，使用 100vh 或者固定像素值 */
  height: 100vh !important; /* 使用视口高度 */
  /* 或者使用 calc 计算高度，减去顶部导航栏的高度 */
  /* height: calc(100vh - 60px) !important; */ /* 假设顶部导航栏高度为60px */
  overflow: hidden; /* 防止内容溢出 */
  background: #f5f5f5;
  font-family: Consolas, monospace;
  display: flex;
  flex-direction: column;
}

/* 确保内部容器也适应高度 */
.left-panel, .right-panel {
  height: 100%;
  overflow: hidden; /* 内部使用滚动条 */
}

/* 如果内部需要滚动，可以在特定组件添加滚动 */
.database-tree-content, .query-result-content {
  overflow-y: auto;
}

// 左侧面板样式
.left-panel {
  height: 100%;
  background: #ffffff;
  border-right: 1px solid #e8e8e8;
  overflow: hidden;
}

// 右侧面板样式
.right-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #ffffff;
}

// 元数据面板样式
.metadata-panel {
  height: 100%;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

// 编辑器面板样式
.editor-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
}

// 顶部SQL编辑器面板样式
.top-panel {
  height: 100%;
  background: #ffffff;
  border-bottom: 1px solid #e8e8e8;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

// 底部查询结果面板样式
.bottom-panel {
  height: 100%;
  background: #ffffff;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

// 全局面板分割样式调整
:deep(.split) {
  // 分隔条样式
  .resizer {
    background-color: #d9d9d9;
    transition: all 0.3s ease;

    &:hover {
      background-color: #1890ff;
    }
  }

  // 水平分隔条样式
  &.horizontal .resizer {
    background-color: #d9d9d9;

    &:hover {
      background-color: #1890ff;
    }
  }
}

.query-results {
  max-height: 400px;
  overflow-y: auto;
}
</style>
