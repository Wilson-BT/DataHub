<template>
  <div class="data-query-table-container" ref="tableContainerRef">
    <!-- 不显示自定义加载状态，使用父组件的加载状态 -->
    
    <!-- 表格内容 - 使用v-if确保在加载时完全从DOM中移除 -->
    <div v-if="!loading && isTableReady" class="scroll-container" :class="{
      'no-horizontal-scroll': !hasHorizontalScroll
    }">
      <!-- 表格内容容器，宽度可能超出滚动容器 -->
      <div class="table-content" :style="{ 
        width: `${totalTableWidth}px`, 
        height: `${totalTableHeight}px`,
        minWidth: hasHorizontalScroll ? 'auto' : '100%'
      }">
        <ElTableV2
          ref="tableRef"
          :columns="columnsWithWidth"
          :data="data"
          :width="totalTableWidth"
          :height="totalTableHeight"
          :header-height="40"
          :row-height="37"
          :fixed="true"
          :scrollbar-always-on="false"
          @column-resize="handleColumnResize"
        />
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick, h } from 'vue'
import { ElTableV2 } from 'element-plus'

// 定义组件的属性
interface Props {
  // 表格数据
  data: any[]
  // 表格列定义
  columns: {
    key: string
    dataKey: string
    title: string
    width?: number
  }[]
  // 表格高度，可选，不传则自适应容器
  height?: number | string
  // 是否自适应行高（根据实际行数显示）
  autoHeight?: boolean
  // 是否处于加载状态
  loading?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  data: () => [],
  columns: () => [],
  height: 'auto',
  autoHeight: false,
  loading: false
})

// 表格容器引用
const tableContainerRef = ref<HTMLElement | null>(null)
const tableRef = ref<InstanceType<typeof ElTableV2> | null>(null)

// 表格尺寸相关状态
const tableWidth = ref(0)
const tableHeight = ref(0)
const hasVerticalScroll = ref(false)
const hasHorizontalScroll = ref(false)
const userColumnWidths = ref<Record<string, number>>({})
const minColumnWidth = 150 // 最小列宽
const scrollbarWidth = 12 // 滚动条宽度

// 表格是否准备好显示
const isTableReady = ref(false)

// 控制是否使用自适应高度
const autoHeight = computed(() => props.autoHeight || props.data.length <= 10)

/**
 * 计算表格总宽度 - 决定是否需要水平滚动条
 * 
 * 逻辑说明:
 * 1. 没有列宽度信息时返回容器宽度
 * 2. 考虑垂直滚动条占用的空间
 * 3. 当内容宽度超过容器宽度时显示水平滚动条
 */
const totalTableWidth = computed(() => {
  // 如果还没有列宽信息，返回容器宽度
  if (columnsWithWidth.value.length === 0) {
    return tableWidth.value
  }
  
  // 计算所有列宽度总和
  const totalColumnsWidth = columnsWithWidth.value.reduce(
    (sum, col) => sum + (col.width || 0), 
    0
  )
  
  // 计算实际可用宽度（需考虑垂直滚动条）
  const availableWidth = hasVerticalScroll.value 
    ? tableWidth.value - scrollbarWidth 
    : tableWidth.value
  
  // 决定最终表格宽度
  // - 当列宽总和超过可用宽度时，使用列宽总和并显示水平滚动条
  // - 当列宽总和小于可用宽度时，使用可用宽度撑满容器
  return totalColumnsWidth > availableWidth ? totalColumnsWidth : availableWidth
})

// 计算表格总高度
const totalTableHeight = computed(() => {
  const contentHeight = props.data.length * 37 + 40 // 内容实际高度 (行高 * 行数 + 表头高度)
  
  if (autoHeight.value && props.data.length > 0) {
    // 自适应模式：返回内容实际高度
    return contentHeight
  }
  
  if (contentHeight > tableHeight.value) {
    // 内容超出容器时：返回内容实际高度，产生滚动条
    return contentHeight
  }
  
  // 其他情况：返回容器高度
  return tableHeight.value
})

// ResizeObserver实例
let resizeObserver: ResizeObserver | null = null
// 定义resize节流定时器
// let resizeTimer: ReturnType<typeof setTimeout> | null = null

// ==================== 计算属性 ====================

/**
 * 计算每列的实际宽度
 */
const columnsWithWidth = computed(() => {
  if (!props.columns || props.columns.length === 0 || tableWidth.value === 0) {
    return []
  }

  // 计算实际可用宽度（考虑垂直滚动条的影响）
  const availableWidth = hasVerticalScroll.value ? tableWidth.value - scrollbarWidth : tableWidth.value
  
  // 创建一个离屏canvas用于精确测量文本宽度
  const canvas = document.createElement('canvas')
  const context = canvas.getContext('2d')
  if (context) {
    context.font = '13px "Microsoft YaHei", "微软雅黑", sans-serif'
  }

  /**
   * 简化的文本宽度测量函数
   * 使用固定的字符宽度系数，针对不同类型文本进行调整
   */
  /**
   * 测量文本宽度的函数 - 参考CSDN文章实现
   * 根据不同字符类型计算合适的宽度
   * 
   * @param text 需要测量的文本
   * @param isBold 是否为粗体
   * @returns 计算后的像素宽度
   */
  const measureText = (text: string, isBold = false): number => {
    if (!text) return 0
    
    const str = String(text)
    
    // 初始宽度
    let flexWidth = 0
    
    // 遍历字符串中的每个字符
    for (const char of str) {
      if (char >= 'A' && char <= 'Z') {
        // 英文字符分配8个单位宽度
        flexWidth += 9
      } else if (char >= 'a' && char <= 'z') {
        // 小写英文字符分配8个单位宽度
        flexWidth += 8
      } else if (char >= '\u4e00' && char <= '\u9fa5') {
        // 中文字符分配20个单位宽度
        flexWidth += 14
      } else if (char >= '0' && char <= '9') {
        // 其他字符(数字)分配7个单位宽度
        flexWidth += 8
      } else {
        //符号等
        flexWidth += 5
      }
    }
    
    // 特殊内容类型判断和调整
    // const isUrl = str.indexOf('http') === 0
    const hasBrackets = str.indexOf('[') >= 0 || str.indexOf('【') >= 0
    
    // URL需要额外空间
    // if (isUrl) {
    //   flexWidth = Math.max(flexWidth, str.length * 7 )
    // }
    
    // 带括号的内容需要额外空间
    if (hasBrackets) {
      flexWidth += 25
    }
    
    // 粗体文本需要额外空间
    if (isBold) {
      flexWidth *= 1.15
    }
    
    // 添加内边距
    const padding = 24
    
    // 设置最小宽度
    const minWidth = 30
    
    // 返回计算后的宽度(向上取整)
    return Math.max(Math.ceil(flexWidth) + padding, minWidth)
  }

      /**
     * 计算每列的最优宽度
     * 只采样前100行数据，使用最大宽度确保内容不换行
     */
  const columnsInfo = props.columns.map((col, index) => {
    // 检查用户自定义宽度
    if (userColumnWidths.value[col.key]) {
      return {
        ...col,
        width: userColumnWidths.value[col.key]
      }
    }
    
    // 计算表头宽度
    const headerWidth = measureText(col.title, true) // 表头加粗
    
    // 初始化最大内容宽度
    let maxContentWidth = 0
    
    // 采样数据行数
    const sampleSize = Math.min(props.data.length, 80) // 最多取前50行
    
    // 遍历采样数据计算最大宽度
    for (let i = 0; i < sampleSize; i++) {
      const row = props.data[i]
      if (!row || row[col.dataKey] === undefined) continue
      
      const cellText = String(row[col.dataKey] ?? '')
      
      // 计算单元格内容宽度
      const cellWidth = measureText(cellText)
      
      // 更新最大宽度
      if (cellWidth > maxContentWidth) {
        maxContentWidth = cellWidth
      }
    }
    
    // 最终宽度 = 表头宽度与最大内容宽度的较大值
    let finalWidth = Math.max(headerWidth, maxContentWidth)
    
    // 确保至少有最小宽度
    finalWidth = Math.max(minColumnWidth, finalWidth)
    
    return {
      ...col,
      width: finalWidth
    }
  })

  // 计算总宽度
  const totalWidth = columnsInfo.reduce((sum, col) => sum + (col.width || 0), 0)

  // 检查是否需要水平滚动条 - 不再考虑列数，只看内容宽度
  hasHorizontalScroll.value = totalWidth > availableWidth

  // 处理列宽分配逻辑 - 优先确保内容完全显示
  if (totalWidth <= availableWidth) {
    // 总宽度小于等于可用宽度时，使用计算出的列宽
    return columnsInfo.map((col) => ({
      ...col,
      cellRenderer: ({ cellData }: { cellData: any }) => renderCell(cellData, col.title)
    }))
  } else {
    // 总宽度超出可用宽度时，需要创建水平滚动条
    // 返回原始计算的列宽，保证所有内容都可见
    return columnsInfo.map((col, index) => {
      // 保持原始计算的宽度，不做缩减
      const adjustedWidth = col.width || 0;
      
      return {
        ...col,
        width: adjustedWidth,
        cellRenderer: ({ cellData }: { cellData: any }) => renderCell(cellData, col.title)
      }
    })
  }
})

// ==================== 方法 ====================

/**
 * 单元格渲染函数
 * 根据内容类型应用不同的样式和行为
 * 
 * @param cellData 单元格数据
 * @param columnTitle 列标题
 * @returns 渲染的虚拟DOM节点
 */
const renderCell = (cellData: any, columnTitle: string) => {
  // 格式化单元格内容
  const valueStr = formatCellValue(cellData)
  
  // === 内容类型检测 ===
  const contentTypes = {
    isUrl: valueStr.indexOf('http') === 0,
    hasSpecialFormat: 
      valueStr.indexOf('[') >= 0 || 
      valueStr.indexOf('【') >= 0 ||
      valueStr.indexOf(']') >= 0 || 
      valueStr.indexOf('】') >= 0,
    isEmpty: !valueStr || valueStr === 'NULL'
  }
  
  // === 样式类名构建 ===
  // 根据内容类型添加相应的CSS类
  const classNames = ['cell-content']
  
  if (contentTypes.isUrl) {
    classNames.push('url-content')
  }
  
  if (contentTypes.hasSpecialFormat) {
    classNames.push('formatted-content')
  }
  
  if (contentTypes.isEmpty) {
    classNames.push('empty-content')
  }
  
  // === 内联样式 ===
  // 关键样式确保内容不换行且完整显示
  const style = {
    whiteSpace: 'nowrap',
    overflow: 'visible',
    width: '100%',
    textOverflow: 'clip',
    wordBreak: 'keep-all',
    wordWrap: 'normal'
  }
  
  // === 渲染单元格 ===
  return h(
    'div',
    {
      class: classNames.join(' '),
      title: valueStr, // hover提示显示完整内容
      style
    },
    valueStr
  )
}

/**
 * 格式化单元格值
 */
const formatCellValue = (value: any): string => {
  if (value === null || value === undefined) {
    return 'NULL'
  }
  return String(value)
}

/**
 * 处理列宽调整
 */
const handleColumnResize = (column: any, width: number) => {
  // 确保列宽不小于最小值
  const finalWidth = Math.max(width, minColumnWidth)
  
  // 更新用户调整后的列宽记录
  userColumnWidths.value[column.key] = finalWidth
}

/**
 * 表格尺寸计算与更新
 * 处理表格容器尺寸变化、滚动条状态和响应式布局
 */
const updateTableSize = () => {
  // 容器引用检查
  if (!tableContainerRef.value) return
  
  // === 步骤1: 容器尺寸测量 ===
  const { width, height } = tableContainerRef.value.getBoundingClientRect()
  tableWidth.value = width
  
  // === 步骤2: 表格高度计算 ===
  // 根据props.height决定表格高度
  tableHeight.value = props.height === 'auto' 
    ? height 
    : (typeof props.height === 'number' 
        ? props.height 
        : parseInt(props.height))
  
  // === 步骤3: 垂直滚动条状态检测 ===
  // 计算内容总高度
  const contentHeight = props.data.length * 37 + 40 // 行高 * 行数 + 表头高度
  
  // 内容高度超过容器时显示垂直滚动条
  hasVerticalScroll.value = contentHeight > tableHeight.value
  
  // === 步骤4: 水平滚动条状态检测 ===
  // 计算列宽总和
  const totalColumnsWidth = columnsWithWidth.value.length > 0
    ? columnsWithWidth.value.reduce((sum, col) => sum + (col.width || 0), 0)
    : props.columns.reduce(
        (sum, col) => sum + (userColumnWidths.value[col.key] || minColumnWidth), 
        0
      )
  
  // 考虑垂直滚动条占用的宽度
  const availableWidth = hasVerticalScroll.value 
    ? width - scrollbarWidth 
    : width
  
  // 内容宽度超过可用宽度时显示水平滚动条
  hasHorizontalScroll.value = totalColumnsWidth > availableWidth
}

// ==================== 生命周期钩子 ====================

// 监听表格容器尺寸变化
onMounted(() => {
  nextTick(() => {
    updateTableSize()
    
    // 创建 ResizeObserver 实例
    resizeObserver = new ResizeObserver(() => {
      // 避免频繁触发计算
      // if (resizeTimer) {
      //   clearTimeout(resizeTimer)
      // }
      updateTableSize()
    })
    
    // 观察表格容器尺寸变化
    if (tableContainerRef.value) {
      resizeObserver.observe(tableContainerRef.value)
    }
  })
})

// 组件卸载时清理
onUnmounted(() => {
  if (resizeObserver) {
    resizeObserver.disconnect()
  }
  
  // if (resizeTimer) {
  //   clearTimeout(resizeTimer)
  // }
})

// 监听数据变化，重新计算表格尺寸
watch(
  () => props.data,
  (newData) => {
    // 如果数据为空，设置表格未准备好
    if (!newData || newData.length === 0) {
      isTableReady.value = false
      return
    }
    // 先设置表格未准备好，避免过渡状态显示
    isTableReady.value = false
    // 延迟设置表格准备好状态
    nextTick(() => {
      updateTableSize()
      // 数据变化后，短暂延迟再次计算表格尺寸
      // 这样可以确保在DOM渲染完毕后正确计算
      updateTableSize()
      // 最后设置表格准备好显示
      isTableReady.value = true
    })
  },
  { deep: true }
)

// 监听列定义变化，重新计算表格尺寸
watch(
  () => props.columns,
  () => {
    userColumnWidths.value = {} // 清空用户调整的列宽
    nextTick(() => {
      updateTableSize()
    })
  },
  { deep: true }
)

// 监听垂直滚动条状态变化，重新计算表格宽度
watch(hasVerticalScroll, () => {
  nextTick(() => {
    updateTableSize()
  })
})

// 监听加载状态变化
watch(
  () => props.loading,
  (newLoading) => {
    if (newLoading) {
      // 进入加载状态，立即设置表格未准备好
      isTableReady.value = false
      // 清空数据缓存
      userColumnWidths.value = {}
      tableWidth.value = 0
      tableHeight.value = 0
    } else {
      // 加载完成后，延迟设置表格准备好状态
      // 确保所有DOM操作和数据处理完成后再显示表格
      // setTimeout(() => {
      // 重新计算表格尺寸
      // 设置表格准备好显示
      updateTableSize()
      isTableReady.value = true
    }
  },
  { immediate: true } // 组件初始化时也执行一次
)

// 公开给父组件的方法
defineExpose({
  // 重置列宽
  resetColumnWidth() {
    userColumnWidths.value = {}
    nextTick(updateTableSize)
  },
  // 刷新表格尺寸
  refreshSize() {
    nextTick(updateTableSize)
  },
  // 设置加载状态
  setLoading(isLoading: boolean) {
    // 这个方法可以被父组件调用来控制表格的加载状态
    // 例如：tableRef.value?.setLoading(true)
    if (isLoading) {
      // 立即设置表格未准备好
      isTableReady.value = false
      // 清空缓存数据
      userColumnWidths.value = {}
      tableWidth.value = 0
      tableHeight.value = 0
    } else {
      // 加载完成后延迟重新计算尺寸
      // setTimeout(() => {
      updateTableSize()
      // 设置表格准备好显示
      isTableReady.value = true
    }
    return isLoading
  },
  
  // 强制重新渲染表格
  forceRender() {
    // 先隐藏表格
    isTableReady.value = false
    // 清空缓存
    userColumnWidths.value = {}
    updateTableSize()
    isTableReady.value = true    
  }
})
</script>

<style lang="scss" scoped>
.data-query-table-container {
  width: 100%;
  height: 100%;
  position: relative;
  box-sizing: border-box;
  background-color: #ffffff;
  /* 移除灰色边框 */
  overflow: hidden; /* 防止内容溢出 */
  
  /* 外层滚动容器 */
  .scroll-container {
    width: 100%;
    height: 100%;
    overflow: auto; /* 启用滚动 */
    position: relative;
    
    /* 当不需要水平滚动时隐藏水平滚动条 */
    &.no-horizontal-scroll {
      overflow-x: hidden;
    }
    
    /* 表格内容容器 */
    .table-content {
      position: relative;
      min-height: 100%; /* 至少填满容器高度 */
      box-sizing: border-box;
    }
    
    /* 自定义滚动条样式 */
    &::-webkit-scrollbar {
      width: 12px !important;
      height: 12px !important;
    }
    
    &::-webkit-scrollbar-thumb {
      background-color: #c1c1c1 !important;
      border-radius: 0 !important; /* 直角滚动条 */
      -webkit-border-radius: 0 !important;
      -moz-border-radius: 0 !important;
      border: none !important; /* 移除内边框 */
      box-shadow: none !important;
      outline: 1px solid #c1c1c1 !important; /* 添加外轮廓 */
    }
    
    &::-webkit-scrollbar-track {
      background-color: #f1f1f1 !important;
      border-radius: 0 !important; /* 直角滚动条 */
      border: none !important;
    }
    
    /* 根据需要显示或隐藏滚动条 */
    &.no-horizontal-scroll::-webkit-scrollbar:horizontal {
      display: none;
    }
  }
}

/* 自定义表格样式 - 使用更强的选择器 */
:deep(.el-table-v2),
:deep(.el-table-v2__row),
:deep(.el-table-v2__header-row) {
  font-family:  Helvetica, "PingFang SC", "Hiragino Sans GB", sans-serif;
  font-size: 14px;
  border-left: 0.7px solid #e8e8e8 !important;
  border-right: 0.7px solid #e8e8e8 !important;
  // border-bottom: 0.7px solid #e8e8e8 !important;
  color: #242222;
   /* 确保表格边框完整 */
  /* 隐藏表格内置的滚动条，使用外部容器的滚动条 */
  &::-webkit-scrollbar {
    display: none !important;
    width: 0 !important;
    height: 0 !important;
  }
  
  /* 禁止溢出滚动 */
  overflow: visible !important;
  
  /* 禁用表格内部滚动 */
  .el-scrollbar__wrap {
    overflow: visible !important;
  }
  
  /* 隐藏虚拟滚动条 */
  .el-virtual-scrollbar {
    display: none !important;
    opacity: 0 !important;
    width: 0 !important;
    height: 0 !important;
  }
  
  /* 表头样式 */
  .el-table-v2__header-cell {
    background-color: transparent !important; /* 移除背景色 */
    border-right: 0.7px solid #e8e8e8 !important;
    color: #242222;
    height: 40px; /* 减小高度 */
    padding: 0 12px; /* 减小内边距 */
    display: flex;
    align-items: center;
    cursor: text; /* 鼠标悬浮时显示为文本选择光标 */
    user-select: text; /* 允许文本选择 */
    
  }
  
  /* 表体单元格样式 */
  .el-table-v2__cell {
    color: #000000;
    font-size: 14px; /* 缩小字体 */
    padding: 0 10px; /* 减小内边距 */
    
  }
  
  /* 表格行样式 */
  /* 表格行样式 - 禁用悬浮效果 */
  // /* 强制所有单元格显示边框 */
  .el-table-v2__row-cell {
    border-right:0.7px solid #e8e8e8 !important;
  }
  
}

/* 全局禁用表格行悬浮效果 */
:deep(.el-table-v2__row:hover),
:deep(.el-table-v2__row:hover .el-table-v2__cell) {
  background-color: transparent !important;
}

/* 确保所有表头单元格都有顶部边框 */
:deep(.el-table-v2__header-row) {
  border-top: 0.7px solid #e8e8e8 !important;
}

/* 全局移除左侧边框 */
:deep(.el-table-v2) {
  border-left: none !important;
}
</style> 