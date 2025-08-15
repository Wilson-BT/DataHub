<template>
  <!-- 查询历史记录组件容器 -->
  <div class="query-history">
    <!-- 历史记录头部区域 -->
    <div class="history-header">
      <div class="history-info">
        <span class="history-title">
          <el-icon><Clock /></el-icon>
          查询历史记录
        </span>
        <span class="history-count" v-if="records.length > 0">
          共 {{ records.length }} 条记录
        </span>
      </div>
      
      <div class="history-actions">
        <el-button size="small" @click="clearHistory" title="清空历史">
          <el-icon><Delete /></el-icon>
          清空历史
        </el-button>
      </div>
    </div>

    <!-- 历史记录内容区域 -->
    <div class="history-content">
      <!-- 空状态展示 -->
      <div v-if="records.length === 0" class="empty-state">
        <el-empty description="暂无查询历史记录" />
      </div>

      <!-- 有历史记录时展示列表 -->
      <div v-else class="history-list">
        <div class="table-outer-container">
          <el-table
            :data="records"
            style="width: 100%"
            border
            stripe
            :show-overflow="false"
            :show-header-overflow="false"
            :header-cell-style="headerCellStyle"
            :cell-style="cellStyle"
          >
            <el-table-column prop="executeTime" label="执行时间" width="170" sortable>
              <template #default="scope">
                {{ formatDateTime(scope.row.executeTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="executionTime" label="耗时" width="70" sortable>
              <template #default="scope">
                {{ scope.row.executionTime }}ms
              </template>
            </el-table-column>
            <el-table-column prop="dataSourceLabel" label="数据源名称" width="150" />
            <el-table-column prop="dataSourceId" label="数据源ID" width="150" />
            <el-table-column prop="catalog" label="Catalog" width="160" />
            <el-table-column prop="database" label="Database" width="160" />
            <el-table-column prop="limit" label="Limit" width="80" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag
                  :type="scope.row.status === 'SUCCESS' ? 'success' : 'danger'"
                  effect="plain"
                >
                  {{ scope.row.status === 'SUCCESS' ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="sql" label="SQL语句" min-width="300" show-overflow-tooltip>
              <template #default="scope">
                <div class="sql-content" @click="showSqlDetail(scope.row)" title="点击查看完整SQL">
                  {{ scope.row.sql }}
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
  </div>
  
  <!-- SQL详情弹窗 -->
  <el-dialog
    v-model="sqlDialogVisible"
    title="SQL语句详情"
    width="50%"
    destroy-on-close
    :close-on-click-modal="false"
    draggable
  >
    <div class="sql-dialog-content">
      <div class="sql-info">
        <div class="info-item">
          <span class="label">执行时间:</span>
          <span class="value">{{ currentRecord ? formatDateTime(currentRecord.executeTime) : '' }}</span>
        </div>
        <div class="info-item">
          <span class="label">数据源:</span>
          <span class="value">{{ currentRecord?.dataSourceLabel }}</span>
        </div>
        <div class="info-item">
          <span class="label">状态:</span>
          <span class="value">
            <el-tag
              :type="currentRecord?.status === 'SUCCESS' ? 'success' : 'danger'"
              effect="plain"
              size="small"
            >
              {{ currentRecord?.status === 'SUCCESS' ? '成功' : '失败' }}
            </el-tag>
          </span>
        </div>
        <div class="info-item">
          <span class="label">执行耗时:</span>
          <span class="value">{{ currentRecord?.executionTime }}ms</span>
        </div>
      </div>
      
      <div class="sql-code-container">
        <div class="code-header">
          <span class="title">
            <el-icon><Document /></el-icon> SQL语句
          </span>
          <el-button
            type="primary"
            size="small"
            plain
            @click="copySqlToClipboard"
            title="复制SQL"
          >
            <el-icon><CopyDocument /></el-icon> 复制
          </el-button>
        </div>
        <pre class="sql-code">{{ currentRecord?.sql }}</pre>
      </div>
      
      <div v-if="currentRecord?.errorMsg" class="error-message">
        <div class="error-title">错误信息:</div>
        <pre class="error-content">{{ currentRecord.errorMsg }}</pre>
      </div>
    </div>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="sqlDialogVisible = false">关闭</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { Clock, Delete, Document, CopyDocument } from '@element-plus/icons-vue'
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

/**
 * 查询历史记录数据结构接口定义
 */
export interface QueryHistoryRecord {
  id: string               // 记录ID
  tabId: string            // 关联的标签页ID
  executeTime: number      // 执行时间戳
  executionTime: number    // 执行耗时(ms)
  dataSourceId: string     // 数据源ID
  dataSourceLabel: string  // 数据源名称
  catalog: string          // Catalog名称
  database: string         // Database名称
  sql: string              // 执行的SQL语句
  limit: number            // 查询限制条数
  status: 'SUCCESS' | 'FAILED' // 执行状态
  total: number            // 返回记录数
  errorMsg?: string        // 错误信息(如果失败)
}

// ==================== 组件属性定义 ====================
const props = defineProps<{
  records: QueryHistoryRecord[]  // 历史记录数组
  tabId?: string                 // 当前标签页ID
}>()

defineOptions({
  name: 'QueryHistory'
})

// ==================== 组件事件定义 ====================
const emit = defineEmits<{
  'clear': []                                  // 清空历史记录
}>()

// ==================== 响应式状态 ====================
// SQL详情弹窗显示状态
const sqlDialogVisible = ref(false)
// 当前选中的记录
const currentRecord = ref<QueryHistoryRecord | null>(null)

// 表格样式
const headerCellStyle = {
  background: '#f5f7fa',
  color: '#000000',
  fontWeight: 'bold',
  fontFamily: 'Microsoft YaHei, 微软雅黑, sans-serif'
}

const cellStyle = {
  color: '#000000',
  fontFamily: 'Microsoft YaHei, 微软雅黑, sans-serif'
}

// ==================== 方法 ====================
/**
 * 格式化日期时间
 */
const formatDateTime = (timestamp: number): string => {
  const date = new Date(timestamp)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  })
}

/**
 * 显示SQL详情弹窗
 */
const showSqlDetail = (record: QueryHistoryRecord) => {
  currentRecord.value = record
  sqlDialogVisible.value = true
}

/**
 * 复制SQL到剪贴板
 */
const copySqlToClipboard = () => {
  if (!currentRecord.value?.sql) return
  
  navigator.clipboard.writeText(currentRecord.value.sql)
    .then(() => {
      ElMessage({
        message: 'SQL已复制到剪贴板',
        type: 'success',
        duration: 2000
      })
    })
    .catch(() => {
      ElMessage({
        message: '复制失败，请手动复制',
        type: 'error'
      })
    })
}

/**
 * 清空历史记录
 */
const clearHistory = () => {
  ElMessageBox.confirm(
    '确定要清空所有查询历史记录吗？此操作不可恢复。',
    '清空确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    emit('clear')
  }).catch(() => {
    // 用户取消操作，不做任何处理
  })
}
</script>

<style lang="scss" scoped>
.query-history {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #ffffff;
  overflow: hidden;
  font-family: "Microsoft YaHei", "微软雅黑", sans-serif;
}

.history-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  border-bottom: 1px solid #e8e8e8;
  background: #fafafa;
  flex-shrink: 0;
  height: 46px; /* 设置固定高度 */
  box-sizing: border-box; /* 确保padding不会增加总高度 */

  .history-info {
    display: flex;
    align-items: center;
    gap: 12px;

    .history-title {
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

    .history-count {
      font-size: 12px;
      color: #666666;
      background: #f0f0f0;
      padding: 2px 8px;
      border-radius: 12px;
    }
  }

  .history-actions {
    display: flex;
    align-items: center;
    gap: 6px;

    :deep(.el-button) {
      font-size: 12px;
      font-weight: 500;
      border-radius: 6px;
      padding: 6px 12px;
      transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
      font-family: "Microsoft YaHei", "微软雅黑", sans-serif;
    }
  }
}

.history-content {
  flex-grow: 1;
  overflow: hidden;
  padding: 0;
  position: relative;

  .empty-state {
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .history-list {
    height: 100%;
    width: 100%;
    position: relative;
  }
  
  /* 表格外部容器 - 包含滚动条和表格 */
  .table-outer-container {
    height: 100%;
    width: 100%;
    position: relative;
    overflow: auto;
    
    /* 自定义滚动条样式 */
    &::-webkit-scrollbar {
      width: 12px;
      height: 12px;
    }
    
    &::-webkit-scrollbar-thumb {
      background: #c1c1c1;
      border-radius: 6px;
      border: 2px solid #f1f1f1;
    }
    
    &::-webkit-scrollbar-track {
      background: #f1f1f1;
      border-radius: 6px;
    }
    
    /* 水平滚动条 */
    &::-webkit-scrollbar-thumb:horizontal {
      background: #c1c1c1;
      border-radius: 6px;
      border: 2px solid #f1f1f1;
    }
    
    /* 垂直滚动条 */
    &::-webkit-scrollbar-thumb:vertical {
      background: #c1c1c1;
      border-radius: 6px;
      border: 2px solid #f1f1f1;
    }
    
    /* 确保滚动条位于表格外侧 */
    :deep(.el-table) {
      overflow: visible;
    }
  }

  .sql-content {
    font-family: 'Consolas', 'JetBrains Mono', 'Fira Code', monospace;
    font-size: 14px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    width: 100%;
    cursor: pointer;
    color: #1890ff;
    padding-right: 10px;
    box-sizing: border-box;
    
    &:hover {
      text-decoration: underline;
    }
  }
}

:deep(.el-table) {
  .cell {
    line-height: 1.5;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    font-size: 14px;
    font-family: "Microsoft YaHei", "微软雅黑", sans-serif;
  }

  .el-table__header th {
    height: 40px !important;
    font-weight: 600;
    color: #000000;
    font-size: 14px;
    font-family: "Microsoft YaHei", "微软雅黑", sans-serif;
  }

  .el-table__row {
    td {
      padding: 10px 12px;
      color: #000000;
      font-size: 14px;
      font-family: "Microsoft YaHei", "微软雅黑", sans-serif;
    }
  }
  
  /* 隐藏表格内置的滚动条 */
  .el-scrollbar__wrap {
    overflow: hidden !important;
    
    &::-webkit-scrollbar {
      display: none;
    }
  }
  
  /* 隐藏表格内部的所有滚动条 */
  .el-scrollbar__bar {
    display: none !important;
  }
  
  /* 表格边框样式 */
  border: 1px solid #e8e8e8;
}

// SQL详情弹窗样式
.sql-dialog-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
  
  .sql-info {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    padding: 12px;
    background-color: #f9f9f9;
    border-radius: 4px;
    font-family: "Microsoft YaHei", "微软雅黑", sans-serif;
    
    .info-item {
      display: flex;
      align-items: center;
      margin-right: 16px;
      
      .label {
        font-weight: 500;
        color: #606266;
        margin-right: 8px;
        font-size: 14px;
        font-family: "Microsoft YaHei", "微软雅黑", sans-serif;
      }
      
      .value {
        color: #303133;
        font-size: 14px;
        font-family: "Microsoft YaHei", "微软雅黑", sans-serif;
      }
    }
  }
  
  .sql-code-container {
    display: flex;
    flex-direction: column;
    border: 1px solid #e4e7ed;
    border-radius: 4px;
    overflow: hidden;
    
    .code-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 8px 12px;
      background-color: #f5f7fa;
      border-bottom: 1px solid #e4e7ed;
      
      .title {
        display: flex;
        align-items: center;
        font-weight: 500;
        
        .el-icon {
          margin-right: 6px;
          color: #409eff;
        }
      }
    }
    
    .sql-code {
      margin: 0;
      padding: 16px;
      background-color: #fafafa;
      color: #333;
      font-family: 'Consolas', 'JetBrains Mono', 'Fira Code', monospace;
      font-size: 14px;
      line-height: 1.6;
      white-space: pre-wrap;
      word-break: break-word;
      max-height: 400px;
      overflow-y: auto;
      border-radius: 0 0 4px 4px;
      
      /* 自定义滚动条样式 */
      &::-webkit-scrollbar {
        width: 12px;
        height: 12px;
      }
      
      &::-webkit-scrollbar-thumb {
        background: #c1c1c1;
        border-radius: 6px;
        border: 2px solid #f1f1f1;
      }
      
      &::-webkit-scrollbar-track {
        background: #f1f1f1;
        border-radius: 6px;
      }
    }
  }
  
  .error-message {
    border: 1px solid #fad2d2;
    border-radius: 4px;
    background-color: #fff2f2;
    overflow: hidden;
    
    .error-title {
      padding: 8px 12px;
      background-color: #fde2e2;
      color: #f56c6c;
      font-weight: 500;
    }
    
    .error-content {
      margin: 0;
      padding: 12px;
      color: #f56c6c;
      font-family: 'Consolas', 'JetBrains Mono', 'Fira Code', monospace;
      font-size: 14px;
      line-height: 1.5;
      white-space: pre-wrap;
      word-break: break-word;
      max-height: 200px;
      overflow-y: auto;
      
      /* 自定义滚动条样式 */
      &::-webkit-scrollbar {
        width: 12px;
        height: 12px;
      }
      
      &::-webkit-scrollbar-thumb {
        background: #c1c1c1;
        border-radius: 6px;
        border: 2px solid #f1f1f1;
      }
      
      &::-webkit-scrollbar-track {
        background: #f1f1f1;
        border-radius: 6px;
      }
    }
  }
}
</style> 