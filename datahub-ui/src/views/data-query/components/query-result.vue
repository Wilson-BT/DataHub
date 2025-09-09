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
        <el-empty description="查询执行成功，未找到符合条件的数据记录" />
      </div>

      <!-- 结果展示区，v-else确保只有在有数据且状态正常时才渲染 -->
      <div v-else class="data-views">
        <!-- 表格视图 -->
        <div v-show="viewMode === 'table'" class="table-view-container">
          <DataQueryTable
            ref="dataQueryTableRef"
            :data="tableData"
            :columns="getTableColumns()"
            :auto-height="true"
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

  </div>
</template>

<script lang="ts" setup>
import { ref, computed, watch, onMounted, onUnmounted, h, nextTick } from 'vue'
import { 
  Grid, 
  Download, 
  ArrowDown,
  CircleClose
} from '@element-plus/icons-vue'
import DataQueryTable from '@/components/custom/data-query-table.vue'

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
const props = withDefaults(defineProps<{
  data: QueryData      // 查询结果数据
  loading?: boolean    // 加载状态
}>(), {
  loading: false       // 为loading提供默认值
})

// ==================== 组件事件定义 ====================
const emit = defineEmits<{
  'export': [data: QueryData]  // 导出事件
  'export-latest-history': []  // 导出最新历史记录事件
}>()

// ==================== 响应式状态 ====================
// 当前视图模式：表格、JSON或图表
const viewMode = ref<'table' | 'json' | 'chart'>('table')
// 单元格详情对话框可见状态
const cellDetailVisible = ref(false)
// 选中的单元格信息
const selectedCell = ref({
  column: '',  // 列名
  value: ''    // 值
})
// 表格引用
const dataQueryTableRef = ref<InstanceType<typeof DataQueryTable> | null>(null)

// ==================== 计算属性 ====================

// 这个组件已不再需要needScroll计算属性，由DataQueryTable组件内部处理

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

// 这个组件已不再需要tableColumns计算属性，由DataQueryTable组件内部处理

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

// ==================== 事件处理函数 ====================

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

const handleViewCommand = (command: string) => {
  viewMode.value = command as 'table' | 'json' | 'chart'
  
  if (command === 'chart') {
    window.$message?.info('图表视图功能开发中...')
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
 * 生成表格列配置
 * 转换为DataQueryTable组件需要的格式
 */
const getTableColumns = () => {
  if (!props.data.columns || !props.data.rows) return []
  
  return props.data.columns.map((colName, colIndex) => {
    const columnKey = `col_${colIndex}`
    return {
      key: columnKey,
      dataKey: columnKey,
      title: colName
    }
  })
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

// ==================== 生命周期钩子 ====================

// 监听数据变化，刷新表格
watch(
  () => props.data,
  () => {
    // 当表格数据发生变化时，刷新表格
    nextTick(() => {
      if (dataQueryTableRef.value) {
        dataQueryTableRef.value.refreshSize()
      }
    })
  },
  { deep: true }
)
</script>

<style lang="scss" scoped>
/* ==================== 基础布局 ==================== */
.query-result {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #ffffff;
  overflow: hidden;
  font-family: "Microsoft YaHei", "微软雅黑", sans-serif;
}

/* ==================== 头部区域 ==================== */
.result-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  border-bottom: 1px solid #e8e8e8;
  background: #fafafa;
  flex-shrink: 0;
  height: 46px;
  box-sizing: border-box;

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

/* ==================== 下拉菜单样式 ==================== */
:deep(.el-dropdown-menu) {
  .el-dropdown-menu__item {
    font-size: 14px;
    color: #000000;
    font-family: "Microsoft YaHei", "微软雅黑", sans-serif;
    
    &:hover {
      background-color: #f0f7ff;
      color: #1890ff;
    }
  }
}

/* ==================== 内容区域 ==================== */
.result-content {
  flex-grow: 1;
  overflow: hidden;
  position: relative;

  /* 数据视图容器 */
  .data-views {
    height: 100%;
    width: 100%;
    box-sizing: border-box;
    padding: 10px 10px 0 10px; /* 上、右、下、左边距，下边距为0 */
  }

  /* 空状态 */
  .empty-state {
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    border: 1px solid #e8e8e8;
    border-radius: 4px;
    background-color: #ffffff;
  }

  /* 错误状态 */
  .error-state {
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 0 20px;
    border: 1px solid #e8e8e8;
    border-radius: 4px;
    background-color: #ffffff;
    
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
  }

  /* 表格视图容器 */
  .table-view-container {
    height: 100%;
    width: 100%;
    position: relative;
    /* 移除灰色边框 */
  }

  /* JSON视图 */
  .json-container {
    height: 100%;
    overflow: auto;
    border: 1px solid #e8e8e8;
    border-radius: 4px;
    background-color: #ffffff;
    
    /* 自定义滚动条样式 */
    &::-webkit-scrollbar {
      width: 10px;
      height: 10px;
      transition: all 0.3s ease;
    }
    
    &::-webkit-scrollbar-thumb {
      background: #c1c1c1;
      border-radius: 6px;
      border: 2px solid #f1f1f1;
      transition: all 0.3s ease;
    }
    
    &::-webkit-scrollbar-track {
      background: #f1f1f1;
      border-radius: 6px;
    }

    .json-content {
      font-family: 'Consolas', 'JetBrains Mono', 'Fira Code', monospace;
      font-size: 14px;
      line-height: 1.6;
      color: #000000;
      padding: 16px;
      white-space: pre-wrap;
      word-break: break-all;
    }
  }

  /* 图表视图 */
  .chart-container {
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    border: 1px solid #e8e8e8;
    border-radius: 4px;
    background-color: #ffffff;

    .chart-placeholder {
      width: 100%;
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
}
</style>
