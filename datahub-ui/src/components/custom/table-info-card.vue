<template>
  <Teleport to="body">
    <div
      v-if="visible"
      ref="cardRef"
      class="table-info-card"
      :style="cardStyle"
      @mouseenter="handleMouseEnter"
      @mouseleave="handleMouseLeave"
    >
      <!-- 卡片头部 -->
      <div class="card-header">
        <div class="header-left">
          <div class="table-icon-wrapper">
            <el-icon class="table-icon">
              <Grid v-if="tableInfo?.tableType === 'table'" />
              <View v-else />
            </el-icon>
          </div>
          <div class="table-info">
            <div class="table-name">{{ tableInfo?.tableName || tableName }}</div>
            <div class="table-type">{{ tableInfo?.tableType === 'table' ? '数据表' : '视图' }}</div>
          </div>
        </div>
        <div class="header-right">
          <el-tag
            :type="tableInfo?.tableType === 'table' ? 'primary' : 'success'"
            size="small"
            effect="light"
          >
            {{ tableInfo?.tableType === 'table' ? 'TABLE' : 'VIEW' }}
          </el-tag>
        </div>
      </div>

      <!-- 卡片内容 -->
      <div class="card-content">
        <div v-if="loading" class="loading-container">
          <el-icon class="loading-icon">
            <Loading />
          </el-icon>
          <span class="loading-text">正在加载表信息...</span>
        </div>

        <div v-else-if="error" class="error-container">
          <el-icon class="error-icon">
            <Warning />
          </el-icon>
          <span class="error-text">{{ error }}</span>
        </div>

        <div v-else-if="tableInfo" class="info-container">
          <div class="info-row">
            <div class="info-item">
              <el-icon class="item-icon"><DataBoard /></el-icon>
              <div class="item-content">
                <span class="item-label">数据量</span>
                <span class="item-value">{{ formatNumber(tableInfo.dataCount) }}</span>
              </div>
            </div>
            <div class="info-item">
              <el-icon class="item-icon"><Grid /></el-icon>
              <div class="item-content">
                <span class="item-label">行数</span>
                <span class="item-value">{{ formatNumber(tableInfo.rowCount) }}</span>
              </div>
            </div>
          </div>

          <div class="info-row">
            <div class="info-item full-width">
              <el-icon class="item-icon"><Clock /></el-icon>
              <div class="item-content">
                <span class="item-label">创建时间</span>
                <span class="item-value">{{ formatDate(tableInfo.createTime) }}</span>
              </div>
            </div>
          </div>

          <div v-if="tableInfo.comment" class="comment-section">
            <div class="comment-header">
              <el-icon class="comment-icon"><Document /></el-icon>
              <span class="comment-label">表注释</span>
            </div>
            <div class="comment-content">{{ tableInfo.comment }}</div>
          </div>
        </div>
      </div>

      <!-- 卡片箭头 -->
      <div class="card-arrow"></div>
    </div>
  </Teleport>
</template>

<script lang="ts" setup>
import { computed, ref } from 'vue'
import {
  Clock,
  DataBoard,
  Document,
  Grid,
  Loading,
  View,
  Warning
} from '@element-plus/icons-vue'

export interface TableBasicInfo {
  tableName: string
  dataCount: number
  rowCount: number
  createTime: string
  tableType: 'table' | 'view'
  comment?: string
}

interface Props {
  visible: boolean
  tableName: string
  tableInfo: TableBasicInfo | null
  loading: boolean
  error?: string
  position: {
    x: number
    y: number
  }
}

interface Emits {
  (e: 'mouse-enter'): void
  (e: 'mouse-leave'): void
}

const props = withDefaults(defineProps<Props>(), {
  error: ''
})

const emit = defineEmits<Emits>()

const cardRef = ref<HTMLElement>()

// 计算卡片位置样式
const cardStyle = computed(() => {
  const { x, y } = props.position
  
  // 获取视口尺寸
  const viewportWidth = window.innerWidth
  const viewportHeight = window.innerHeight
  
  // 卡片默认尺寸（估算）
  const cardWidth = 320
  const cardHeight = 200
  
  // 计算最佳位置
  let left = x + 15 // 默认显示在右侧
  let top = y - 10
  
  // 如果右侧空间不够，显示在左侧
  if (left + cardWidth > viewportWidth - 20) {
    left = x - cardWidth - 15
  }
  
  // 如果下方空间不够，向上调整
  if (top + cardHeight > viewportHeight - 20) {
    top = viewportHeight - cardHeight - 20
  }
  
  // 确保不超出视口顶部
  if (top < 20) {
    top = 20
  }
  
  return {
    left: `${Math.max(10, left)}px`,
    top: `${Math.max(10, top)}px`,
    transform: 'translateY(0)',
    opacity: props.visible ? 1 : 0,
    visibility: props.visible ? 'visible' : 'hidden'
  }
})

// 格式化数字
const formatNumber = (num: number): string => {
  if (num >= 1000000000) {
    return `${(num / 1000000000).toFixed(1)}B`
  } else if (num >= 1000000) {
    return `${(num / 1000000).toFixed(1)}M`
  } else if (num >= 1000) {
    return `${(num / 1000).toFixed(1)}K`
  }
  return num.toLocaleString()
}

// 格式化日期
const formatDate = (dateStr: string): string => {
  try {
    const date = new Date(dateStr)
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    })
  } catch {
    return dateStr
  }
}

// 鼠标事件处理
const handleMouseEnter = () => {
  emit('mouse-enter')
}

const handleMouseLeave = () => {
  emit('mouse-leave')
}
</script>

<style lang="scss" scoped>
.table-info-card {
  position: fixed;
  background: #ffffff;
  border: 1px solid #e8e8e8;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
  z-index: 9999;
  width: 320px;
  max-width: 90vw;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(8px);
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(135deg, rgba(255, 255, 255, 0.9) 0%, rgba(255, 255, 255, 0.8) 100%);
    border-radius: 12px;
    z-index: -1;
  }

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 16px 20px;
    border-bottom: 1px solid #f0f0f0;
    background: linear-gradient(135deg, #fafbfc 0%, #f5f7fa 100%);
    border-radius: 12px 12px 0 0;

    .header-left {
      display: flex;
      align-items: center;
      gap: 12px;
      flex: 1;
      min-width: 0;

      .table-icon-wrapper {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 40px;
        height: 40px;
        border-radius: 10px;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);

        .table-icon {
          color: #ffffff;
          font-size: 18px;
        }
      }

      .table-info {
        flex: 1;
        min-width: 0;

        .table-name {
          font-size: 16px;
          font-weight: 600;
          color: #1a1a1a;
          margin-bottom: 2px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .table-type {
          font-size: 12px;
          color: #8c8c8c;
          font-weight: 500;
        }
      }
    }

    .header-right {
      flex-shrink: 0;
    }
  }

  .card-content {
    padding: 20px;
    min-height: 120px;

    .loading-container,
    .error-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      height: 100px;
      gap: 12px;

      .loading-icon,
      .error-icon {
        font-size: 24px;
        color: #1890ff;
      }

      .error-icon {
        color: #ff4d4f;
      }

      .loading-text,
      .error-text {
        font-size: 14px;
        color: #8c8c8c;
      }
    }

    .loading-icon {
      animation: spin 1s linear infinite;
    }

    .info-container {
      .info-row {
        display: flex;
        gap: 16px;
        margin-bottom: 16px;

        &:last-child {
          margin-bottom: 0;
        }

        .info-item {
          display: flex;
          align-items: center;
          gap: 10px;
          flex: 1;
          padding: 12px;
          background: #f8f9fa;
          border-radius: 8px;
          border: 1px solid #e9ecef;
          transition: all 0.2s ease;

          &:hover {
            background: #e3f2fd;
            border-color: #90caf9;
            transform: translateY(-1px);
          }

          &.full-width {
            flex: none;
            width: 100%;
          }

          .item-icon {
            color: #1890ff;
            font-size: 16px;
            flex-shrink: 0;
          }

          .item-content {
            flex: 1;
            min-width: 0;

            .item-label {
              display: block;
              font-size: 12px;
              color: #8c8c8c;
              margin-bottom: 2px;
              font-weight: 500;
            }

            .item-value {
              display: block;
              font-size: 14px;
              color: #262626;
              font-weight: 600;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
            }
          }
        }
      }

      .comment-section {
        margin-top: 16px;
        padding-top: 16px;
        border-top: 1px solid #f0f0f0;

        .comment-header {
          display: flex;
          align-items: center;
          gap: 8px;
          margin-bottom: 8px;

          .comment-icon {
            color: #52c41a;
            font-size: 14px;
          }

          .comment-label {
            font-size: 13px;
            color: #8c8c8c;
            font-weight: 500;
          }
        }

        .comment-content {
          font-size: 13px;
          color: #595959;
          line-height: 1.5;
          padding: 8px 12px;
          background: #f6ffed;
          border: 1px solid #d9f7be;
          border-radius: 6px;
          max-height: 60px;
          overflow-y: auto;
        }
      }
    }
  }

  .card-arrow {
    position: absolute;
    left: -8px;
    top: 20px;
    width: 0;
    height: 0;
    border-top: 8px solid transparent;
    border-bottom: 8px solid transparent;
    border-right: 8px solid #ffffff;
    filter: drop-shadow(-1px 0 1px rgba(0, 0, 0, 0.1));
  }
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

// 响应式设计
@media (max-width: 768px) {
  .table-info-card {
    width: 280px;
    
    .card-header {
      padding: 12px 16px;
      
      .header-left {
        gap: 10px;
        
        .table-icon-wrapper {
          width: 36px;
          height: 36px;
          
          .table-icon {
            font-size: 16px;
          }
        }
        
        .table-info .table-name {
          font-size: 14px;
        }
      }
    }
    
    .card-content {
      padding: 16px;
      
      .info-container .info-row {
        gap: 12px;
        
        .info-item {
          padding: 10px;
        }
      }
    }
  }
}
</style>