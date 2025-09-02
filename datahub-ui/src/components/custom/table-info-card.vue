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
      <div class="card-content">
        <div  class="info-container">
          <div class="table-header">
            <div class="table-title">
              <el-icon class="title-icon">
                <Grid v-if="(tableType || tableInfo?.tableType) === 'table'" />
                <View v-else />
              </el-icon>
              <span class="title-text">{{ tableInfo?.tableName || tableName }}</span>

            </div>
          </div>

          <div class="info-row">
            <div class="info-item">
              <el-icon class="item-icon"><DataBoard /></el-icon>
              <div class="item-content">
                <span class="item-label">数据量</span>
                <span class="item-value">{{ formatDataSize(tableInfo?.dataLength) }}</span>
              </div>
            </div>
            <div class="info-item">
              <el-icon class="item-icon"><Grid /></el-icon>
              <div class="item-content">
                <span class="item-label">行数</span>
                <span class="item-value">{{ formatRowCount(tableInfo?.tableRows) }}</span>
              </div>
            </div>
          </div>

          <div class="info-row">
            <div class="info-item">
              <el-icon class="item-icon"><Clock /></el-icon>
              <div class="item-content">
                <span class="item-label">创建时间</span>
                <span class="item-value">{{ formatDate(tableInfo?.createTime) }}</span>
              </div>
            </div>
            <div class="info-item">
              <el-icon class="item-icon"><Refresh /></el-icon>
              <div class="item-content">
                <span class="item-label">更新时间</span>
                <span class="item-value">{{ formatDate(tableInfo?.updateTime) }}</span>
              </div>
            </div>
          </div>

          <div class="comment-section">
            <div class="comment-header">
              <el-icon class="comment-icon"><Document /></el-icon>
              <span class="comment-label">表注释</span>
            </div>
            <div class="comment-content">{{ tableInfo?.tableComment }}</div>
          </div>
        </div>
      </div>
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
  Refresh,
  View,
  Warning
} from '@element-plus/icons-vue'
import type { TableBasicInfo } from '@/service/api/data-query'

export type { TableBasicInfo }

interface Props {
  visible: boolean
  tableName: string
  tableType?: 'table' | 'view' // 新增：表类型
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
  (e: 'show-card'): void // 新增：延迟后显示卡片的事件
}

const props = withDefaults(defineProps<Props>(), {
  error: '',
  tableType: undefined
})

const emit = defineEmits<Emits>()

const cardRef = ref<HTMLElement>()

// 计算卡片位置样式
const cardStyle = computed(() => {
  const { x, y } = props.position

  // 获取视口尺寸
  const viewportWidth = window.innerWidth
  const viewportHeight = window.innerHeight

  // 卡片默认尺寸（需要更准确的估算，考虑表注释可能增加的高度）
  const cardWidth = 400
  let cardHeight = 280 // 基础高度

  cardHeight += Math.min(20 + 40, 100)

  // 计算水平位置 - 始终显示在行右侧
  let left = x + 10 // 显示在行右侧，稍微偏移

  // 水平位置调整 - 如果右侧空间不够，显示在左侧
  if (left + cardWidth > viewportWidth - 20) {
    left = x - cardWidth - 10
  }

  // 确保不超出左侧边界
  if (left < 10) {
    left = 10
  }

  // 垂直位置调整 - 卡片上方与行上方平齐
  let top = y

  // 计算卡片底部位置
  const cardBottom = top + cardHeight

  // 检查卡片是否会超出底部边界
  // 如果会超出，则将卡片向上调整，确保底部不被遮挡
  if (cardBottom > viewportHeight - 20) { // 留20px边距
    top = viewportHeight - cardHeight - 20
  }

  // 确保卡片不会超出视口顶部
  if (top < 10) { // 留10px边距
    top = 10
  }

  return {
    left: `${left}px`,
    top: `${top}px`,
    opacity: props.visible ? 1 : 0,
    visibility: props.visible ? 'visible' : 'hidden',
    transform: 'none',
    transition: 'none'
  }
})

// 格式化数据量（字节转换）
const formatDataSize = (bytes: number | undefined | null): string => {
  // 处理空值情况
  if (bytes === undefined || bytes === null || Number.isNaN(bytes)) {
    return '-'
  }
  
  if (bytes >= 1024 * 1024 * 1024) {
    return `${(bytes / (1024 * 1024 * 1024)).toFixed(1)} GB`
  } else if (bytes >= 1024 * 1024) {
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`
  } else if (bytes >= 1024) {
    return `${(bytes / 1024).toFixed(1)} KB`
  }
  return `${bytes} B`
}

// 格式化行数（完整显示）
const formatRowCount = (num: number | undefined | null): string => {
  // 处理空值情况
  if (num === undefined || num === null || Number.isNaN(num)) {
    return '-'
  }
  
  // 强制使用千分位格式
  return new Intl.NumberFormat('zh-CN').format(num)
}

// 格式化日期
const formatDate = (dateStr: string | undefined): string => {
  if (!dateStr) return '-'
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
  width: 400px;
  max-width: 90vw;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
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

  .card-content {
    padding: 24px;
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
      .table-header {
        margin-bottom: 20px;
        padding-bottom: 16px;
        border-bottom: 1px solid #f0f0f0;

        .table-title {
          display: flex;
          align-items: center;
          gap: 12px;

          .title-icon {
            color: #1890ff;
            font-size: 18px;
            flex-shrink: 0;
          }

          .title-text {
            font-size: 16px;
            font-weight: 600;
            color: #1a1a1a;
            flex: 1;
            min-width: 0;
            line-height: 1.4;
            word-break: break-all;
            max-height: 3.2em;
            overflow: hidden;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
          }

          .title-tag {
            flex-shrink: 0;
            font-size: 10px;
            padding: 2px 8px;
            font-weight: 600;
            border-radius: 6px;
          }
        }
      }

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
              font-size: 12px;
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
          padding: 8px 0;
          max-height: 60px;
          overflow-y: auto;
        }
      }
    }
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
    width: 350px;

    .card-content {
      padding: 20px;

      .info-container {
        .table-header {
          .table-title {
            .title-text {
              font-size: 14px;
            }

            .title-icon {
              font-size: 16px;
            }
          }
        }

        .info-row {
          gap: 12px;

          .info-item {
            padding: 10px;
          }
        }
      }
    }
  }
}
</style>
