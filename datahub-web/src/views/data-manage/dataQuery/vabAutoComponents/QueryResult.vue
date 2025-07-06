<template>
  <!-- 查询结果组件容器 -->
  <div class="query-result">
    <!-- 结果头部区域 -->
    <div class="result-header">
      <!-- 结果信息区 -->
      <div class="result-info">
        <span class="result-title">
          <el-icon><Grid /></el-icon>
          查询结果
        </span>
        <!-- 记录数量信息 -->
        <span v-if="data.status !== 'FAILED' && data.total > 0" class="result-count">
          共 {{ data.total }} 条记录
        </span>
        <!-- 执行时间信息 -->
        <span v-if="data.executionTime" class="execution-time">
          执行时间: {{ data.executionTime }}ms
        </span>
      </div>
      
      <!-- 结果操作区 -->
      <div class="result-actions" v-if="data.status !== 'FAILED' && data.total > 0">
        <!-- 导出按钮下拉菜单 -->
        <el-dropdown @command="handleExportCommand">
          <el-button size="small" title="导出数据">
            <el-icon><Download /></el-icon>
            导出Excel
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="current">导出当前页结果</el-dropdown-item>
              <el-dropdown-item command="latest">导出SQL全量结果</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <!-- 视图切换下拉菜单 -->
        <el-dropdown @command="handleViewCommand">
          <el-button size="small">
            视图
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="table">表格视图</el-dropdown-item>
              <el-dropdown-item command="json">JSON视图</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- 结果内容区域 -->
    <div class="result-content" v-loading="loading">
      <!-- 失败状态展示 -->
      <div v-if="!loading && data.status === 'FAILED'" class="error-state">
        <div class="error-icon">
          <el-icon><CircleClose /></el-icon>
        </div>
        <div class="error-title">SQL执行失败</div>
        <div class="error-message">{{ data.errorMsg }}</div>
      </div>
      
      <!-- 空状态展示 -->
      <div v-else-if="!loading && data.status !== 'FAILED' && data.total === 0" class="empty-state">
        <el-empty description="执行成功，但未返回任何数据" />
        <!-- <div class="empty-execution-time" v-if="data.executionTime">
          查询耗时: {{ data.executionTime }}ms
        </div> -->
      </div>

      <!-- 结果展示区，v-else确保只有在有数据且状态正常时才渲染 -->
      <div v-else class="data-views">
        <!-- 表格视图 -->
        <div v-show="viewMode === 'table'" ref="tableContainerRef" class="table-container">
          <!-- 数据表格 -->
          <el-table-v2
            v-if="tableWidth > 0 && tableHeight > 0"
            :columns="tableColumns"
            :data="tableData"
            :width="tableWidth"
            :height="tableHeight"
            :row-height="30"
          :header-height="30"
            fixed
          />
        </div>

        <!-- JSON视图 -->
        <div v-show="viewMode === 'json'" class="json-container">
          <pre class="json-content">{{ formattedJson }}</pre>
        </div>

        <!-- 图表视图（待开发） -->
        <div v-show="viewMode === 'chart'" class="chart-container">
          <div class="chart-placeholder">
            <el-empty description="图表视图开发中..." />
          </div>
        </div>
      </div>
    </div>

    <!-- 单元格详情对话框 -->
    <el-dialog
      v-model="cellDetailVisible"
      title="单元格详情"
      width="50%"
      :before-close="handleCloseCellDetail"
    >
      <div class="cell-detail">
        <div class="detail-header">
          <strong>字段名:</strong> {{ selectedCell.column }}
        </div>
        <div class="detail-content">
          <el-input
            v-model="selectedCell.value"
            type="textarea"
            :rows="10"
            readonly
            placeholder="无数据"
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, watch, onMounted, onUnmounted, h } from 'vue'
import { 
  Grid, 
  Download, 
  ArrowDown,
  CircleClose
} from '@element-plus/icons-vue'
import { ElTableV2 } from 'element-plus'

/**
 * 查询数据结构接口定义
 */
interface QueryData {
  columns: string[]       // 列名数组
  rows: any[][]           // 二维数组数据
  total: number           // 总记录数
  executionTime: number   // 执行时间（毫秒）
  status: string          // 执行状态 'SUCCESS' 或 'FAILED'
  errorMsg: string        // 错误信息
}

// ==================== 组件属性定义 ====================
const props = defineProps<{
  data: QueryData      // 查询结果数据
  loading?: boolean    // 加载状态
}>()

// ==================== 组件事件定义 ====================
const emit = defineEmits<{
  'export': [data: QueryData]  // 导出事件
  'export-latest-history': []  // 导出最新历史记录事件
}>()

// ==================== 响应式状态 ====================
// 当前视图模式：表格、JSON或图表
const viewMode = ref<'table' | 'json' | 'chart'>('table')
// 当前页码
const currentPage = ref(1)
// 每页记录数
const pageSize = ref(20)
// 单元格详情对话框可见状态
const cellDetailVisible = ref(false)
// 选中的单元格信息
const selectedCell = ref({
  column: '',  // 列名
  value: ''    // 值
})
// 表格容器引用和尺寸
const tableContainerRef = ref<HTMLElement | null>(null)
const tableWidth = ref(0)
const tableHeight = ref(0)
let resizeObserver: ResizeObserver | null = null

// ==================== 计算属性 ====================


/**
 * 格式化表格数据以适应el-table-v2
 */
const tableData = computed(() => {
  if (!props.data.rows || !Array.isArray(props.data.rows)) {
    return []
  }
  return props.data.rows.map((row, rowIndex) => {
    const result: Record<string, any> = { id: rowIndex }
    props.data.columns.forEach((colName, colIndex) => {
      result[`col_${colIndex}`] = row[colIndex]
    })
    return result
  })
})

/**
 * 动态生成表格列
 */
const tableColumns = computed(() => {
  if (!props.data.columns || !props.data.rows) return []

  const sampleSize = 200 // 为提高性能，根据前200行数据计算宽度
  const dataSample = props.data.rows.slice(0, sampleSize)
  const PADDING = 32 // 单元格左右内边距总和

  // 创建一个离屏canvas用于精确测量文本宽度
  const canvas = document.createElement('canvas')
  const context = canvas.getContext('2d')
  if (context) {
    context.font = '14px "Helvetica Neue", Helvetica, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "微软雅黑", Arial, sans-serif'
  }

  const measureText = (text: string) => {
    return context ? context.measureText(text).width : text.length * 9
  }

  return props.data.columns.map((colName, colIndex) => {
    // 1. 计算表头宽度
    let maxWidth = measureText(colName)

    // 2. 遍历数据样本，计算内容最大宽度
    for (const row of dataSample) {
      const cellText = String(row[colIndex] ?? '')
      const cellWidth = measureText(cellText)
      if (cellWidth > maxWidth) {
        maxWidth = cellWidth
      }
    }

    // 3. 最终宽度 = 内容最大宽度 + 内边距
    const calculatedWidth = Math.ceil(maxWidth + PADDING)

    return {
      key: `col_${colIndex}`,
      dataKey: `col_${colIndex}`,
      title: colName,
      width: Math.max(100, calculatedWidth), // 保证最小宽度为100
      cellRenderer: ({ cellData }: { cellData: any }) =>
        h(
          'div',
          {
            class: 'cell-content',
            title: String(cellData ?? ''), // hover时显示完整内容
            onClick: () => handleCellClick(cellData, colName),
          },
          formatCellValue(cellData)
        ),
    }
  })
})

/**
 * 格式化的JSON数据
 * 用于JSON视图展示
 */
const formattedJson = computed(() => {
  if (!props.data.rows || !props.data.columns) return "{}";
  
  const jsonData = props.data.rows.slice(0, 100).map(row => {
    const item: any = {}
    props.data.columns.forEach((column, index) => {
      item[column] = row[index]
    })
    return item
  })
  return JSON.stringify(jsonData, null, 2)
})

/**
 * 格式化单元格值，确保正确显示
 * @param value 要格式化的值
 * @returns 格式化后的字符串
 */
const formatCellValue = (value: any): string => {
  // 处理null或undefined
  if (value === null || value === undefined) {
    return 'NULL'
  }
  // 其他所有类型直接转为字符串
  return String(value)
}

// 事件处理函数
const getRowKey = (row: any) => {
  return row._index
}

const handleCellClick = (value: any, column: string) => {
  const cellValue = String(value ?? '')
  if (cellValue.length > 50) {
    selectedCell.value = {
      column,
      value: cellValue
    }
    cellDetailVisible.value = true
  }
}

const handleCloseCellDetail = () => {
  cellDetailVisible.value = false
  selectedCell.value = { column: '', value: '' }
}

const handleSizeChange = (newSize: number) => {
  pageSize.value = newSize
  currentPage.value = 1
}

const handleCurrentChange = (newPage: number) => {
  currentPage.value = newPage
}

const handleViewCommand = (command: string) => {
  viewMode.value = command as 'table' | 'json' | 'chart'
  
  if (command === 'chart') {
    $baseMessage('图表视图功能开发中...','info','hey')
  }
}

/**
 * 处理导出命令
 * @param command 导出命令类型
 */
const handleExportCommand = (command: string) => {
  if (command === 'current') {
    // 导出当前查询结果
    exportCurrentData()
  } else if (command === 'latest') {
    // 导出最新历史记录
    exportLatestHistory()
  }
}

/**
 * 导出当前查询结果
 */
const exportCurrentData = () => {
  emit('export', props.data)
}

/**
 * 导出最新的历史记录
 */
const exportLatestHistory = () => {
  // 触发事件，让父组件处理导出最新历史记录
  emit('export-latest-history')
}



// 监听数据变化，重置分页
watch(
  () => props.data.total,
  () => {
    currentPage.value = 1
  }
)

// 监听表格容器尺寸变化
onMounted(() => {
  // 创建 ResizeObserver 实例
  resizeObserver = new ResizeObserver(entries => {
    for (const entry of entries) {
      tableWidth.value = entry.contentRect.width
      tableHeight.value = entry.contentRect.height
    }
  })
})

onUnmounted(() => {
  // 组件卸载时断开观察
  if (resizeObserver) {
    resizeObserver.disconnect()
  }
})

// 监视 tableContainerRef 的变化，当它从 null 变为一个元素时，开始观察
// 这样可以确保在 v-if/v-else 切换后，观察器能正确附加到元素上
watch(tableContainerRef, (newEl, oldEl) => {
  if (oldEl && resizeObserver) {
    resizeObserver.unobserve(oldEl)
  }
  if (newEl && resizeObserver) {
    resizeObserver.observe(newEl)
  }
})
</script>

<style lang="scss" scoped>
.query-result {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #ffffff;
  overflow: hidden;
}

.result-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  border-bottom: 1px solid #e8e8e8;
  background: #fafafa;
  flex-shrink: 0;

  .result-info {
    display: flex;
    align-items: center;
    gap: 12px;

    .result-title {
      display: flex;
      align-items: center;
      font-size: 14px;
      font-weight: 600;
      color: #000000;

      .el-icon {
        margin-right: 6px;
        color: #1890ff;
        font-size: 16px;
      }
    }

    .result-count {
      font-size: 12px;
      color: #666666;
      background: #f0f0f0;
      padding: 2px 8px;
      border-radius: 12px;
    }

    .execution-time {
      font-size: 12px;
      color: #52c41a;
      font-weight: 500;
    }
    
    .error-message {
      font-size: 12px;
      color: #f5222d;
      font-weight: 500;
      max-width: 400px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .result-actions {
    display: flex;
    align-items: center;
    gap: 6px;

    :deep(.el-button) {
      font-size: 12px;
      font-weight: 500;
      border-radius: 6px;
      padding: 6px 12px;
      transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

      &.el-button--primary {
        background: #1890ff;
        border: 1px solid #1890ff;
        color: #ffffff;

        &:hover {
          background: #40a9ff;
          border-color: #40a9ff;
        }
      }

      &:not(.el-button--primary) {
        background: #f5f5f5;
        border: 1px solid #d9d9d9;
        color: #333333;

        &:hover {
          background: #e6f7ff;
          border-color: #91d5ff;
          color: #1890ff;
        }
      }
    }
  }
}

.result-content {
  flex-grow: 1;
  overflow: hidden;
  position: relative;

  .data-views {
    height: 100%;
    width: 100%;
  }

  .empty-state {
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    
    .empty-execution-time {
      margin-top: 16px;
      font-size: 12px;
      color: #8c8c8c;
    }
  }

  .error-state {
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 0 20px;
    
    .error-icon {
      font-size: 48px;
      color: #ff4d4f;
      margin-bottom: 16px;
    }
    
    .error-title {
      font-size: 18px;
      font-weight: 600;
      color: #262626;
      margin-bottom: 12px;
    }
    
    .error-message {
      font-size: 14px;
      color: #ff4d4f;
      padding: 12px 16px;
      background: #fff1f0;
      border: 1px solid #ffccc7;
      border-radius: 4px;
      margin-bottom: 16px;
      max-width: 600px;
      word-break: break-word;
      text-align: center;
      font-family: Consolas, monospace;
    }
    
    .error-suggestion {
      font-size: 14px;
      color: #8c8c8c;
    }
  }

  .table-container {
    height: 100%;
    display: flex;
    flex-direction: column;

    :deep(.el-table) {
      flex: 1;
      background: transparent;
      border: none;
      
      .el-table__header-wrapper {
        th {
          background: #fafafa;
          color: #262626;
          font-weight: 500;
          border-bottom: 1px solid #e8e8e8;
        }
      }

      .el-table__body-wrapper {
        .el-table__row {
          &:hover {
            background: #f5f5f5;
          }
        }
      }

      .cell-content {
        cursor: text;
        transition: all 0.3s ease;
        
        &:hover {
          background-color: rgba(0, 0, 0, 0.03);
        }
      }

      .el-table__empty-block {
        background: transparent;
        
        .el-table__empty-text {
          color: rgba(0, 0, 0, 0.6);
        }
      }
    }

    .pagination-container {
      padding: 8px 12px;
      border-top: 1px solid #e8e8e8;
      background: #fafafa;

      :deep(.el-pagination) {
        justify-content: center;
        margin-top: 0;
        
        .el-pagination__total,
        .el-pagination__jump {
          color: #606266;
          margin: 0 3px;
        }

        .btn-prev,
        .btn-next,
        .el-pager li {
          background: #ffffff;
          border: 1px solid #d9d9d9;
          color: #606266;
          margin: 0 3px;
          border-radius: 4px;

          &:hover {
            background: #e6f7ff;
            border-color: #91d5ff;
            color: #1890ff;
          }

          &.is-active {
            background: #1890ff;
            border-color: #1890ff;
            color: #ffffff;
          }
        }
        
        .el-pager {
          margin: 0 5px;
        }
      }
      
      // 使用更强烈的选择器确保样式生效
      :deep(.el-pagination .el-pagination__sizes) {
        margin-right: 8px !important;
      }
      
      :deep(.el-pagination .el-select) {
        width: 90px !important;
      }
      
      :deep(.el-pagination .el-select .el-input) {
        width: 90px !important;
        margin-right: 8px !important;
        
        .el-input__wrapper {
          background: #ffffff;
          border: 1px solid #d9d9d9;
          
          .el-input__inner {
            color: #606266;
          }
        }
      }
    }
  }

  .json-container {
    height: 100%;
    overflow: auto;
    padding: 12px;

    .json-content {
      font-family: 'JetBrains Mono', 'Fira Code', 'Consolas', monospace;
      font-size: 13px;
      line-height: 1.6;
      color: #262626;
      background: #ffffff;
      border: 1px solid #e8e8e8;
      border-radius: 8px;
      padding: 16px;
      white-space: pre-wrap;
      word-break: break-all;
    }
  }

  .chart-container {
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;

    .chart-placeholder {
      width: 100%;
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
}

// 单元格详情对话框
.cell-detail {
  .detail-header {
    margin-bottom: 12px;
    font-size: 14px;
    color: #262626;
  }

  .detail-content {
    :deep(.el-textarea) {
      .el-textarea__inner {
        font-family: 'Consolas', monospace;
        font-size: 12px;
        line-height: 1.5;
      }
    }
  }
}

// 对话框样式
:deep(.el-dialog) {
  .el-dialog__header {
    padding: 16px 20px;
    border-bottom: 1px solid #e8e8e8;
  }

  .el-dialog__body {
    padding: 20px;
  }
}

// 深度选择器，用于el-table-v2的单元格样式
:deep(.cell-content) {
  width: 100%;
  height: 100%;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  padding: 4px 8px;
  display: flex;
  align-items: center;
  color: #303133;
  box-sizing: border-box;
}

// 添加表格边框样式
:deep(.el-table-v2) {
  border: 1px solid var(--el-border-color, #e0e0e0);
  border-radius: 4px;
  box-sizing: border-box;
  overflow: hidden; /* 防止边框溢出 */
  width: 100% !important; /* 确保表格宽度填满容器 */
}

:deep(.el-table-v2__header-cell) {
  color: #303133;
  background-color: #f5f7fa !important; /* 浅灰色背景 */
  box-sizing: border-box;
}

:deep(.el-table-v2__header-row) {
  background-color: #f5f7fa !important; /* 确保整行都有背景色 */
}

:deep(.el-table-v2__header-cell),
:deep(.el-table-v2__row-cell) {
  border-right: 1px solid var(--el-border-color, #e0e0e0);
  box-sizing: border-box;
}

/* 修复最后一列的右边框问题 */
:deep(.el-table-v2__row-cell:last-child),
:deep(.el-table-v2__header-cell:last-child) {
  border-right: none;
  padding-right: 1px; /* 确保内容填满单元格 */
  width: calc(100% + 1px) !important; /* 确保宽度填满 */
}

:deep(.el-table-v2__header-row),
:deep(.el-table-v2__row) {
  border-bottom: 1px solid var(--el-border-color, #e0e0e0);
}



:deep(.el-table-v2__main) {
  border-radius: 4px;
}
</style>

<!-- 添加一个全局样式，确保能覆盖Element Plus的默认样式 -->
<style>
/* 强制设置分页组件中选择器的宽度和边距 - 使用更高优先级选择器 */
.query-result .pagination-container .el-pagination .el-pagination__sizes {
  margin: 0 0px 0 10px !important;
  padding: 0 0px 0 2px !important;
  width: 110px !important;
  min-width: 110px !important;
  max-width: 110px !important;
}

</style>