<template>
  <div class="metadata-explorer-inline">
    <div class="inline-header">
      <div class="header-left">
        <el-icon class="header-icon"><InfoFilled /></el-icon>
        <h3 class="dialog-title">
          元数据探查 - {{ tableInfo?.database }}.{{ tableInfo?.tableName }}
          <el-button 
            size="small" 
            type="primary" 
            link 
            class="copy-table-name-btn"
            @click="copyTableName"
          >
            <el-icon><DocumentCopy /></el-icon>
          </el-button>
        </h3>
      </div>
      <div class="header-actions">
        <el-button 
          :icon="Close" 
          circle 
          size="small"
          @click="handleClose"
        />
      </div>
    </div>

    <div class="metadata-content">
      <el-tabs v-model="activeTab" class="metadata-tabs" @tab-click="handleTabClick">
        <!-- 表结构 -->
        <el-tab-pane label="表结构" name="structure">
          <div class="tab-content">
            <div class="content-header">
              <div class="content-title">
                <el-icon><Grid /></el-icon>
                <span>字段信息</span>
                <el-tag size="small" type="info">共 {{ tableColumns.length }} 个字段</el-tag>
              </div>
            </div>
            <div class="structure-wrapper" ref="structureWrapperRef">
              <el-table 
                :data="tableColumns" 
                stripe 
                border 
                class="structure-table"
                v-loading="structureLoading"
                :max-height="tableMaxHeight"
                style="width: 100%"
              >
                <el-table-column prop="columnName" label="字段名" min-width="120" />
                <el-table-column prop="dataType" label="数据类型" min-width="120" />
                <el-table-column prop="nullable" label="可空" width="80" align="center">
                  <template #default="{ row }">
                    <el-tag :type="row.nullable ? 'success' : 'danger'" size="small">
                      {{ row.nullable ? '是' : '否' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="isPrimaryKey" label="主键" width="80" align="center">
                  <template #default="{ row }">
                    <el-icon v-if="row.isPrimaryKey" color="#f56c6c"><Key /></el-icon>
                    <span v-else>-</span>
                  </template>
                </el-table-column>
                <el-table-column prop="defaultValue" label="默认值" min-width="60" />
                <el-table-column prop="comment" label="注释" min-width="250" show-overflow-tooltip>
                  <template #default="{ row }">
                    <div class="comment-cell">{{ row.comment }}</div>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-tab-pane>

        <!-- 建表语句 -->
        <el-tab-pane label="建表语句" name="ddl">
          <div class="tab-content">
            <div class="content-header">
              <div class="content-title">
                <el-icon><Document /></el-icon>
                <span>DDL语句</span>
              </div>
              <div class="content-actions">
                <el-button 
                  size="small" 
                  class="copy-btn"
                  @click="copyDDL"
                >
                  <el-icon><DocumentCopy /></el-icon>
                  复制
                </el-button>
              </div>
            </div>
            <div class="ddl-wrapper">
              <SqlCodeEditor
                v-model="ddlStatement"
                :loading="ddlLoading"
                language="sql"
                :read-only="true"
                class="ddl-editor"
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- 数据预览 -->
        <el-tab-pane label="数据预览" name="preview">
          <div class="tab-content">
            <div class="content-header">
              <div class="content-title">
                <el-icon><View /></el-icon>
                <span>数据预览</span>
                <el-tag 
                  size="small" 
                  :type="previewData.length > 0 ? 'success' : 'info'"
                >
                  {{ previewData.length > 0 ? `共 ${previewData.length} 条记录` : '暂无数据' }}
                </el-tag>
              </div>
              <div class="content-actions">
                <el-button 
                  size="small" 
                  class="refresh-btn"
                  @click="refreshPreview"
                >
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
              </div>
            </div>
            <div class="preview-wrapper" ref="previewWrapperRef">
              <el-table 
                :data="previewData" 
                stripe 
                border 
                class="data-preview-table"
                v-loading="previewLoading"
                :max-height="previewMaxHeight"
                style="width: 100%"
                :empty-text="previewData.length === 0 && !previewLoading ? '暂无数据' : ''"
              >
                <el-table-column 
                  v-for="column in previewColumns"
                  :key="column.prop"
                  :prop="column.prop"
                  :label="column.label"
                  :min-width="column.minWidth"
                  show-overflow-tooltip
                />
              </el-table>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
        </div>
      </div>
</template>

<script lang="ts" setup>
import { ref, computed, watch, nextTick, onMounted, onUpdated, onBeforeUnmount } from 'vue'
import { 
  InfoFilled, 
  Close, 
  Grid, 
  Document, 
  DocumentCopy, 
  View, 
  Refresh,
  Key
} from '@element-plus/icons-vue'
import { getTableStructure, getTableDDL, getTablePreview } from '@/service/api/data-query'


interface TableInfo {
  id: string
  label: string
  type: 'table' | 'view'
  catalog?: string
  catalogType?: string
  database?: string
  category?: string
  tableName?: string
  dataSourceId?: string
}

interface TableColumn {
  columnName: string
  dataType: string
  nullable: boolean
  isPrimaryKey: boolean
  defaultValue: string
  comment: string
}

interface PreviewColumn {
  prop: string
  label: string
  minWidth?: number
}

const props = defineProps<{
  modelValue: boolean
  tableInfo: TableInfo | null
  inlineMode?: boolean
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'close': []
}>()

// 响应式数据 当用户点击关闭按钮时，组件通过设置 visible.value = false 告知父组件更新 showMetadataExplorer
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const activeTab = ref('structure')
const structureLoading = ref(false)
const ddlLoading = ref(false)
const previewLoading = ref(false)

// 表结构数据
const tableColumns = ref<TableColumn[]>([])

// DDL语句
const ddlStatement = ref('')

// 数据预览
const previewData = ref<any[]>([])
const previewColumns = ref<PreviewColumn[]>([])

// 表格容器引用和最大高度
const structureWrapperRef = ref<HTMLElement | null>(null)
const tableMaxHeight = ref<number>(400)

// 数据预览容器引用和最大高度
const previewWrapperRef = ref<HTMLElement | null>(null)
const previewMaxHeight = ref<number>(400)

// 更新表格最大高度
const updateTableMaxHeight = () => {
  nextTick(() => {
    if (structureWrapperRef.value) {
      const wrapperHeight = structureWrapperRef.value.clientHeight
      // 将表格最大高度设置为容器高度的95%
      tableMaxHeight.value = Math.floor(wrapperHeight * 0.95)
    }
  })
}

// 更新预览表格最大高度
const updatePreviewMaxHeight = () => {
  nextTick(() => {
    if (previewWrapperRef.value) {
      const wrapperHeight = previewWrapperRef.value.clientHeight
      // 将表格最大高度设置为容器高度的95%
      previewMaxHeight.value = Math.floor(wrapperHeight * 0.95)
    }
  })
}

// 方法
const handleClose = () => {
  visible.value = false // 通过修改visible触发set函数，进而emit事件
  emit('close')  // 同时发送额外的close事件
}

const handleTabClick = (tab: any) => {
  const tabName = tab.props.name
  
  if (tabName === 'structure' && tableColumns.value.length === 0) {
    loadTableStructure()
  } else if (tabName === 'ddl') {
    // DDL总是重新加载，确保显示当前表的建表语句
    loadDDLStatement()
  } else if (tabName === 'preview' && previewData.value.length === 0) {
    loadDataPreview()
  }
  
  // 根据当前标签页更新相应表格高度
  if (tabName === 'structure') {
    setTimeout(updateTableMaxHeight, 100)
  } else if (tabName === 'preview') {
    setTimeout(updatePreviewMaxHeight, 100)
  }
}

// 在组件挂载时初始化数据
onMounted(() => {
  // 初始化时计算表格高度
  setTimeout(() => {
    if (activeTab.value === 'structure') {
      updateTableMaxHeight()
    } else if (activeTab.value === 'preview') {
      updatePreviewMaxHeight()
    }
  }, 100)
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
  
  // 如果已经有表信息，直接加载表结构
  if (props.tableInfo) {
    loadTableStructure()
  }
})

// 组件更新后重新计算高度
onUpdated(() => {
  if (activeTab.value === 'structure') {
    updateTableMaxHeight()
  } else if (activeTab.value === 'preview') {
    updatePreviewMaxHeight()
  }
})

// 窗口大小变化处理
const handleResize = () => {
  if (activeTab.value === 'structure') {
    updateTableMaxHeight()
  } else if (activeTab.value === 'preview') {
    updatePreviewMaxHeight()
  }
}

// 组件卸载前移除事件监听
onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
})

const loadTableStructure = async () => {
  if (!props.tableInfo) {
    return;
  }
  
  structureLoading.value = true;
  
  // 记录详细的API参数
  const apiParams = {
      dataSourceId: props.tableInfo.dataSourceId || '1',
      catalog: props.tableInfo.catalog,
      catalogType: props.tableInfo.catalogType,
      database: props.tableInfo.database || '',
      tableName: props.tableInfo.tableName || ''
  };
  
  try {
    // 调用真实API
    const response = await getTableStructure(apiParams);
    
    if (response.data && response.data.columns) {
      // 转换API返回的数据格式到组件需要的格式
      tableColumns.value = response.data.columns.map((col: any) => ({
        columnName: col.name,
        dataType: col.type,
        nullable: col.nullable,
        isPrimaryKey: col.isPrimaryKey || false,
        defaultValue: col.defaultValue || '',
        comment: col.comment || ''
      }));
    } else {
      // 使用模拟数据作为fallback
      tableColumns.value = [
        {
          columnName: 'id',
          dataType: 'bigint',
          nullable: false,
          isPrimaryKey: true,
          defaultValue: '',
          comment: '主键ID'
        },
        {
          columnName: 'name',
          dataType: 'varchar(255)',
          nullable: true,
          isPrimaryKey: false,
          defaultValue: 'NULL',
          comment: '名称'
        }
      ];
    }
    
    // 数据加载完成后更新表格高度
    nextTick(updateTableMaxHeight);
  } catch (err: any) {
    console.error('获取表结构失败');
    window.$message?.error('获取表结构失败');
    // 使用模拟数据作为fallback
    tableColumns.value = [
      {
        columnName: 'id',
        dataType: 'bigint',
        nullable: false,
        isPrimaryKey: true,
        defaultValue: '',
        comment: '主键ID'
      },
      {
        columnName: 'name',
        dataType: 'varchar(255)',
        nullable: true,
        isPrimaryKey: false,
        defaultValue: 'NULL',
        comment: '名称'
      }
    ];
  } finally {
    structureLoading.value = false;
    // 加载完成后再次更新表格高度
    setTimeout(updateTableMaxHeight, 100);
  }
}

const loadDDLStatement = async () => {
  if (!props.tableInfo) return
  
  ddlLoading.value = true
  try {
    // 调用真实API
    const response = await getTableDDL({
      dataSourceId: props.tableInfo.dataSourceId || '1',
      catalog: props.tableInfo.catalog,
      database: props.tableInfo.database || '',
      tableName: props.tableInfo.tableName || ''
    })
    
    if (response.data && response.data.ddl) {
      ddlStatement.value = response.data.ddl
    } 
  } catch (error) {
    console.error('获取DDL语句失败:', error)
    window.$message?.error('获取DDL语句失败');
  } finally {
    ddlLoading.value = false
  }
}

const loadDataPreview = async () => {
  if (!props.tableInfo) return
  
  previewLoading.value = true
  try {
    // 调用真实API
    const response = await getTablePreview({
      dataSourceId: props.tableInfo.dataSourceId || '1',
      catalog: props.tableInfo.catalog,
      database: props.tableInfo.database || '',
      tableName: props.tableInfo.tableName || '',
      limit: 100
    })
    
    if (response.data && response.data.columns && response.data.rows) {
      // 转换数据行格式
      const processedData = response.data.rows.map((row: any[], index: number) => {
        const rowData: any = { _index: index + 1 }
        response.data.columns.forEach((col: string, colIndex: number) => {
          rowData[col] = row[colIndex]
        })
        return rowData
      })
      
      // 创建一个离屏canvas用于精确测量文本宽度
      const canvas = document.createElement('canvas')
      const context = canvas.getContext('2d')
      if (context) {
        context.font = '14px "Helvetica Neue", Helvetica, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "微软雅黑", Arial, sans-serif'
      }

      const measureText = (text: string) => {
        return context ? context.measureText(text).width : text.length * 9
      }

      // 智能列宽配置：根据内容和表头精确计算最佳宽度
      previewColumns.value = response.data.columns.map((col: string, colIndex: number) => {
        // 1. 计算表头宽度
        let maxWidth = measureText(col)
        
        // 2. 遍历数据样本，计算内容最大宽度
        const sampleSize = Math.min(200, processedData.length) // 最多取200行样本
        for (let i = 0; i < sampleSize; i++) {
          const cellText = String(processedData[i][col] ?? '')
          const cellWidth = measureText(cellText)
          if (cellWidth > maxWidth) {
            maxWidth = cellWidth
          }
        }
        
        // 3. 最终宽度 = 内容最大宽度 + 内边距
        const PADDING = 32 // 单元格左右内边距总和
        const calculatedWidth = Math.ceil(maxWidth + PADDING)
        
        return {
          prop: col,
          label: col,
          minWidth: Math.max(100, calculatedWidth) // 保证最小宽度为100px
        }
      })
      
      // 设置数据行
      previewData.value = processedData
      
      // 数据加载完成后更新表格高度
      nextTick(updatePreviewMaxHeight)
    } 
  } catch (error) {
    console.error('获取数据预览失败:', error)
    window.$message?.error('获取数据预览失败');
  } finally {
    previewLoading.value = false
    // 加载完成后再次更新表格高度
    setTimeout(updatePreviewMaxHeight, 100)
  }
}

// 现代复制函数 - 优先使用 Clipboard API，降级到 execCommand
const copyToClipboard = async (text: string): Promise<boolean> => {
  // 优先尝试 Clipboard API
  if (navigator.clipboard) {
    try {
      await navigator.clipboard.writeText(text)
      return true
    } catch (err) {
      console.warn('Clipboard API 失败，降级到 execCommand:', err)
    }
  }
  
  // 降级到 execCommand
  try {
    const textarea = document.createElement('textarea')
    textarea.value = text
    textarea.style.position = 'fixed'
    textarea.style.opacity = '0'
    document.body.appendChild(textarea)
    textarea.select()
    const successful = document.execCommand('copy')
    document.body.removeChild(textarea)
    return successful
  } catch (err) {
    console.error('execCommand 复制失败:', err)
    return false
  }
}

const copyDDL = async () => {
  if (!ddlStatement.value || ddlStatement.value.trim() === '') {
    window.$message?.warning('暂无DDL语句可复制')
    return
  }
  
  const success = await copyToClipboard(ddlStatement.value)
  if (success) {
    window.$message?.success('DDL语句已复制到剪贴板')
  } else {
    window.$message?.error('复制失败，请手动选择复制')
  }
}

const copyTableName = async () => {
  if (!props.tableInfo?.database || !props.tableInfo?.tableName) {
    window.$message?.warning('表信息不完整，无法复制')
    return
  }
  
  const fullTableName = props.tableInfo.catalog 
    ? `${props.tableInfo.catalog}.${props.tableInfo.database}.${props.tableInfo.tableName}`
    : `${props.tableInfo.database}.${props.tableInfo.tableName}`
  
  const success = await copyToClipboard(fullTableName)
  if (success) {
    window.$message?.success(`表名已复制: ${fullTableName}`)
  } else {
    window.$message?.error('复制失败，请手动选择复制')
  }
}

const refreshPreview = () => {
  previewData.value = []
  loadDataPreview()
}

// 清空所有数据的函数
const clearAllData = () => {
  tableColumns.value = []
  ddlStatement.value = ''
  previewData.value = []
  previewColumns.value = []
}

// 监听弹窗打开
watch(() => props.modelValue, (newValue) => {
  if (newValue && props.tableInfo) {
    // 默认加载表结构
    activeTab.value = 'structure'
    loadTableStructure()
  }
})

// 监听表信息变化，当切换到不同表时清空之前的数据
watch(() => props.tableInfo, (newTableInfo, oldTableInfo) => {
  if (newTableInfo && oldTableInfo && 
      (newTableInfo.id !== oldTableInfo.id || 
       newTableInfo.tableName !== oldTableInfo.tableName)) {
    // 切换到了不同的表，清空之前的数据
    clearAllData()
    // 如果当前已经打开弹窗，重新加载当前tab的数据
    if (props.modelValue) {
      if (activeTab.value === 'structure') {
        loadTableStructure()
      } else if (activeTab.value === 'ddl') {
        loadDDLStatement()
      } else if (activeTab.value === 'preview') {
        loadDataPreview()
      }
    }
  }
}, { deep: true })
</script>

<style lang="scss" scoped>
/* 添加在<style>标签内的顶部，以确保全局应用于整个组件 */
.metadata-explorer-inline {
  width: 100%;
  height: 100%;
    display: flex;
    flex-direction: column;
  background: #ffffff;
  position: relative;
  font-family: "Microsoft YaHei", "微软雅黑", Arial, sans-serif;
  
  .inline-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 16px;
  background-color: #f2f6fc;
  border-bottom: 1px solid #e4e7ed;
    flex-shrink: 0;

  .header-left {
    display: flex;
    align-items: center;
    gap: 8px;

    .header-icon {
      font-size: 18px;
      color: #409eff;
    }

    .dialog-title {
      margin: 0;
      font-size: 16px;
      font-weight: 700;
      color: #000000;
    }
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: 4px;

    .el-button {
      padding: 6px;
      font-size: 16px;
    }
  }
}
  
  .metadata-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    max-height: calc(100% - 52px); // 减去header高度

.metadata-tabs {
  flex: 1;
  display: flex;
  flex-direction: column;
      overflow: hidden;
      max-height: 100%;
  
  :deep(.el-tabs__header) {
    margin: 0;
    padding: 0;
    background-color: #ffffff;
    border-bottom: 1px solid #e4e7ed;
    flex-shrink: 0;

    .el-tabs__item {
      height: 40px;
      line-height: 40px;
      font-size: 14px;
      color: #606266;
      padding: 0 20px;

      &.is-active {
        color: #409eff;
        font-weight: 500;
      }
    }
  }

  :deep(.el-tabs__content) {
    flex: 1;
    overflow: hidden;
    display: flex;
    flex-direction: column;
        max-height: calc(100% - 41px); // 减去tabs header高度
  }

  :deep(.el-tab-pane) {
    flex: 1;
    overflow: hidden;
    display: flex;
    flex-direction: column;
        max-height: 100%;
      }
    }
  }
}

.tab-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  max-height: 100%;
}

.content-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid #e4e7ed;
  background-color: #f8f9fa;
  flex-shrink: 0;
  
  .content-title {
    display: flex;
    align-items: center;
    gap: 8px;
    
    .el-icon {
      font-size: 16px;
      color: #409eff;
    }
    
    span {
      font-size: 14px;
      font-weight: 500;
      color: #303133;
    }
    
    .el-tag {
      margin-left: 8px;
    }
  }
  
  .content-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

.table-wrapper {
  padding: 16px;
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  max-height: calc(100% - 49px); // 减去content-header高度
  
  .el-table {
    width: 100%;
    flex: 1;
    max-height: 100%;
  }
}

.ddl-wrapper {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  max-height: calc(100% - 49px); // 减去content-header高度
  
  .ddl-editor {
    flex: 1;
    min-height: 0;
    max-height: 100%;
    
    /* 控制编辑器水平滚动条宽度 */
    :deep(.cm-editor) {
      .cm-scroller {
        /* 设置滚动区域的宽度，减少左右边距 */
        padding: 0 !important;
        margin: 0 !important;
      }
      
      .cm-gutters {
        /* 调整代码行号区域宽度 */
        padding-right: 5px !important;
      }
      
      /* 调整水平滚动条宽度 */
      .cm-horizontalScrollbarWrapper {
        height: 8px !important; /* 减小滚动条高度 */
      }
      
      /* 限制编辑器内容区域的宽度，使其不要过宽 */
      .cm-content {
        max-width: calc(100% - 10px) !important;
      }
      
      /* 设置滚动条样式 - 方形滚动条 */
      ::-webkit-scrollbar {
        height: 8px !important; /* 水平滚动条高度 */
        width: 8px !important; /* 垂直滚动条宽度 */
      }
      
      ::-webkit-scrollbar-thumb {
        background-color: #c0c0c0 !important;
        border-radius: 0 !important; /* 去除圆角，使用方形 */
      }
      
      ::-webkit-scrollbar-track {
        background: #f1f1f1 !important;
        border-radius: 0 !important; /* 去除轨道圆角 */
  }
    }
  }
}

/* 调整 CodeMirror 编辑器整体宽度，与上下滚动区域宽度一致 */
:deep(.vab-editor),
  :deep(.cm-editor) {
  width: 100% !important;
  max-width: 100% !important;
  box-sizing: border-box !important;
  overflow-x: hidden !important; /* 防止整体出现水平滚动条 */
}

/* 确保水平滚动仅在代码内容区域生效 */
:deep(.cm-scroller) {
  overflow-x: auto !important;
  max-width: 100% !important;
}

/* 全局滚动条样式 - 方形滚动条 */
:deep(*::-webkit-scrollbar-thumb) {
  border-radius: 0 !important; /* 去除所有滚动条的圆角 */
}

:deep(*::-webkit-scrollbar-track) {
  border-radius: 0 !important; /* 去除所有滚动条轨道的圆角 */
}

.copy-table-name-btn {
  background: #e6f4ff !important;
  color: #1890ff !important;
  border-radius: 6px;
  padding: 2px 6px;
  margin-left: 8px;
  
  &:hover {
    background: #bae0ff !important;
    color: #1677ff !important;
  }
}

.copy-btn, .refresh-btn {
  background-color: #e6f1fc !important;
  border-color: #e6f1fc !important;
  color: #303133 !important;
  
  &:hover {
    background-color: #ecf5ff !important;
    border-color: #ecf5ff !important;
  }
  
  .el-icon {
    color: #409eff;
  }
}

.comment-cell {
  word-break: break-word;
  white-space: normal;
  line-height: 1.5;
}

// 数据预览表格容器样式
.preview-wrapper {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  max-height: calc(100% - 49px); // 减去content-header高度
  
.data-preview-table {
    width: 100%;
    // 在这里不设置固定高度，由max-height控制最大高度
    // 当内容少时会自动收缩到内容高度
    
  // 启用文本选择
  user-select: text !important;
  -webkit-user-select: text !important;
  -moz-user-select: text !important;
  -ms-user-select: text !important;
    
    // 确保表格内容适应并能滚动
    :deep(.el-table__body-wrapper) {
      overflow-y: auto;
    }
    
    // 当数据不够时不显示滚动条
    :deep(.el-scrollbar__wrap) {
      overflow-x: hidden;
    }
  
  :deep(.el-table__header-wrapper) {
    .el-table__header {
      th {
          // 表头背景色和边框样式
          background-color: #f5f7fa;
          
        // 确保表头文字不换行
        .cell {
            font-weight: 700;
            color: #303133;
          white-space: nowrap !important;
          overflow: hidden;
          text-overflow: ellipsis;
          padding: 0 8px;
        }
      }
    }
  }
  
  :deep(.el-table__body-wrapper) {
    .el-table__body {
      td {
        // 启用单元格文本选择
        user-select: text !important;
        -webkit-user-select: text !important;
        
        .cell {
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          padding: 0 8px;
          // 显示文本光标
          cursor: text !important;
          user-select: text !important;
          -webkit-user-select: text !important;
        }
      }
    }
  }
  
  // 覆盖Element Plus可能的禁用选择样式
  :deep(*) {
    user-select: text !important;
    -webkit-user-select: text !important;
    -moz-user-select: text !important;
    -ms-user-select: text !important;
  }
}
}

// 重构表结构表格容器的样式
.structure-wrapper {
  padding: 16px;
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;
  max-height: calc(100% - 49px); // 减去content-header高度
  
  .structure-table {
    width: 100%;
    // 在这里不设置固定高度，由max-height控制最大高度
    // 当内容少时会自动收缩到内容高度
    
    // 表头样式加黑加粗
    :deep(.el-table__header-wrapper) {
      .el-table__header {
        th {
          background-color: #f5f7fa;

          .cell {
            font-weight: 700;
            color: #303133;
            white-space: nowrap !important;
            overflow: hidden;
            text-overflow: ellipsis;
            padding: 0 8px;
          }
        }
      }
    }
    
    // 确保表格内容适应并能滚动
    :deep(.el-table__body-wrapper) {
      overflow-y: auto;
      }

    // 当数据不够时不显示滚动条
    :deep(.el-scrollbar__wrap) {
      overflow-x: hidden;
    }
  }
}
</style>

<!-- 
/**
 * ============================================================
 * 元数据探查功能完整调用链总结
 * ============================================================
 * 
 * 1. 触发点：用户点击表的元数据探查按钮
 * 
 * 2. DatabaseTree.vue：
 *    - showMetadataExplorer 函数被调用
 *    - 构造表信息对象 tableInfo（包含id、label、type、tableName等）
 *    - 通过 emit('show-metadata', tableInfo) 发送事件到父组件
 * 
 * 3. index.vue：
 *    - 接收事件，调用 handleShowMetadata 函数
 *    - 更新 selectedTableInfo.value = tableInfo
 *    - 设置 showMetadataExplorer.value = true
 *    - 通过条件渲染显示 MetadataExplorer 组件
 * 
 * 4. MetadataExplorer.vue：
 *    - 通过 props 接收 modelValue 和 tableInfo
 *    - 使用 computed 属性 visible 处理双向绑定
 *    - watch 监听 props.modelValue 变化
 *    - 当值为 true 时触发 loadTableStructure() 加载表结构
 * 
 * 5. API 调用：
 *    - 调用 getTableStructure API（在 dataQuery.ts 中定义）
 *    - 传递参数：dataSourceId、catalog、catalogType、database、tableName
 *    - 获取表结构数据
 * 
 * 6. 数据处理与展示：
 *    - 处理 API 返回的数据，转换为组件需要的格式
 *    - 将数据存储到 tableColumns.value 中
 *    - 根据需要进一步加载 DDL 或数据预览
 * 
 * 7. 关闭流程：
 *    - 用户点击关闭按钮，调用 handleClose 函数
 *    - visible.value = false 和 emit('close')
 *    - index.vue 接收关闭事件，设置 showMetadataExplorer.value = false
 *    - 元数据探查器被隐藏
 * 
 * 注意事项：
 * - 组件使用 watch 监听 tableInfo 变化，切换表时会清空并重新加载数据
 * - 不同标签页（结构、DDL、预览）按需加载数据，避免不必要的请求
 * - 使用 computed 属性和 emit 实现与父组件的双向通信
 */
-->

