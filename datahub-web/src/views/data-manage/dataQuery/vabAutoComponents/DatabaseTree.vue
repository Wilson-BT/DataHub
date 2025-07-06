<template>
  <!-- 数据库树组件容器 -->
  <div class="database-tree">
    <!-- 树形结构头部 -->
    <div class="tree-header">
      <!-- 数据源区域（左侧） -->
      <div class="datasource-section">
        <!-- 数据源图标 -->
        <el-icon class="datasource-icon">
          <Grid />
        </el-icon>
        <!-- 数据源筛选框 -->
        <el-select
          v-model="selectedDataSourceId"
          placeholder="请选择StarRocks数据源"
          size="default"
          style="width: 170px; font-size: 14px;"
          @change="handleDataSourceChange"
          :loading="dataSourceLoading"
          title="请选择StarRocks数据源"
        >
          <el-option
            v-for="item in dataSourceList"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </div>

      <!-- 刷新按钮（右侧） -->
      <el-button
        link
        size="default"
        @click="refreshTree"
        title="刷新"
      >
        <el-icon style="font-size: 16px;" :class="{ 'rotating': loading }"><Refresh /></el-icon>
      </el-button>
    </div>

    <!-- 搜索框 -->
    <div class="tree-search">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索表名..."
        size="default"
        clearable
        style="font-size: 14px;"
      >
        <template #prefix>
          <el-icon style="font-size: 14px;"><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <!-- 树形结构内容区 -->
    <div class="tree-content">
      <el-tree
        ref="treeRef"
        :data="filteredTreeData"
        :props="treeProps"
        node-key="id"
        :default-expanded-keys="currentExpandedKeys"
        :expand-on-click-node="false"
        :highlight-current="true"
        lazy
        :load="handleLazyLoad"
        @node-click="handleNodeClick"
        @node-expand="handleNodeExpand"
        @node-collapse="handleNodeCollapse"
        v-loading="loading"
        class="tree-content"
      >
        <!-- 自定义树节点内容 -->
        <template #default="{ node, data }">
          <div
            class="tree-node"
            :class="`tree-node-${data.type}`"
          >
            <!-- 节点图标 -->
            <div class="node-icon">
              <el-icon v-if="data.type === 'catalog'">
                <FolderOpened v-if="node.expanded" />
                <Folder v-else />
              </el-icon>
              <el-icon v-else-if="data.type === 'database'">
                <Coin />
              </el-icon>
              <el-icon v-else-if="data.type === 'category'">
                <Grid v-if="data.label === '表'" />
                <View v-else-if="data.label === '视图'" />
              </el-icon>
              <el-icon v-else-if="data.type === 'table'">
                <Grid />
              </el-icon>
              <el-icon v-else-if="data.type === 'view'">
                <View />
              </el-icon>
            </div>
            <!-- 节点标签 -->
            <el-tooltip
              v-if="(data.type === 'table' || data.type === 'view') && data.comment"
              :content="data.comment"
              placement="top"
              :show-after="500"
              effect="light"
              :max-width="300"
              popper-class="table-comment-tooltip"
            >
              <span
                class="node-label"
                :class="{
                  'has-hover-action': (data.type === 'table' || data.type === 'view')
                }"
              >
                {{ data.label }}
              </span>
            </el-tooltip>
            <span
              v-else
              class="node-label"
              :class="{
                'has-hover-action': (data.type === 'table' || data.type === 'view')
              }"
              :title="data.label"
            >
              {{ data.label }}
            </span>
            <!-- 表/视图节点的悬浮操作按钮 -->
            <div
              v-if="data.type === 'table' || data.type === 'view'"
              class="node-actions-float"
            >
              <el-button
                link
                size="small"
                @click.stop="showMetadataExplorer(data)"
                title="元数据探查"
                class="metadata-btn"
              >
                <el-icon><InfoFilled /></el-icon>
              </el-button>
            </div>
          </div>
        </template>
        <!-- 空状态 -->
        <template #empty>
          <div class="tree-empty">
            <el-icon><Grid /></el-icon>
            <span>暂无表名/视图</span>
          </div>
        </template>
      </el-tree>
    </div>
  </div>
</template>

<script lang="ts" setup>
import {
  Coin,
  Folder,
  FolderOpened,
  Grid,
  InfoFilled,
  Refresh,
  Search,
  View
} from '@element-plus/icons-vue'
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import {
  getCatalogList as fetchCatalogList,
  getDatabaseList,
  getTablesAndViews,
  type TreeNode
} from '/@/api/dataQuery'
import { getDataSourceList, type DataSourceInfo } from '/@/api/datasourceManagement'
import { $baseMessage } from '/@/hooks'

// ==================== 组件事件定义 ====================
const emit = defineEmits<{
  'table-select': [tableInfo: any]  // 表选择事件
  'show-metadata': [tableInfo: any] // 显示元数据探查器事件
  'catalog-list-change': [catalogs: any[]] // catalog列表变化事件
}>()

// ==================== 响应式状态 ====================
// 加载状态
const loading = ref(false)
// 数据源加载状态
const dataSourceLoading = ref(false)
// 数据源列表
const dataSourceList = ref<DataSourceInfo[]>([])
// 当前选中的数据源ID
const selectedDataSourceId = ref<string>('')
// 搜索关键词
const searchKeyword = ref('')
// 树组件引用
const treeRef = ref()

// 用户真实的展开状态（不受搜索影响）
const userExpandedKeys = ref<string[]>([])

/**
 * 当前树组件应该使用的展开状态
 * 在搜索时，自动展开包含搜索结果的节点
 */
const currentExpandedKeys = computed(() => {
  if (searchKeyword.value) {
    // 搜索时：返回搜索所需的展开keys + 用户原有的展开keys
    const searchKeys = getParentKeys(filteredTreeData.value)
    return Array.from(new Set([...userExpandedKeys.value, ...searchKeys]))
  } else {
    // 非搜索时：返回用户真实的展开状态
    return userExpandedKeys.value
  }
})

// 树形配置
const treeProps = {
  children: 'children',
  label: 'label',
  isLeaf: (data: any) => {
    // 动态判断是否为叶子节点
    if (data.type === 'table' || data.type === 'view') {
      return true  // 表和视图是叶子节点
    }
    if (data.type === 'category') {
      // 分类节点：如果有children且不为空，则不是叶子节点
      return !(data.children && data.children.length > 0)
    }
    return false  // catalog、database不是叶子节点
  }
}

// ==================== 数据状态 ====================
/**
 * 树形数据
 * 从API获取，支持懒加载
 */
const treeData = ref<TreeNode[]>([])

// 过滤后的树形数据
const filteredTreeData = computed(() => {
  if (!searchKeyword.value) return treeData.value
  return filterTreeKeepParent(treeData.value, searchKeyword.value)
})

function filterTreeKeepParent(nodes: TreeNode[], keyword: string): TreeNode[] {
  return nodes.map((node: TreeNode) => {
    if (node.children) {
      const filteredChildren = filterTreeKeepParent(node.children, keyword)
      // 只有当子节点有匹配项时，才保留父节点
      if (filteredChildren.length > 0) {
        return { ...node, children: filteredChildren }
      }
      return null
    }
    // 过滤叶子节点（表/视图）
    if (node.type === 'table' || node.type === 'view') {
      if (node.label.toLowerCase().includes(keyword.toLowerCase())) {
        return node
      }
      return null
    }
    // 其他类型节点（catalog、database、category）保留，但要看是否有匹配的子节点
    return node
  }).filter((node): node is TreeNode => node !== null)
}

// ==================== 数据源相关方法 ====================
/**
 * 加载数据源列表,只能在组件挂载时调用
 */
const loadDataSourceList = async () => {
  dataSourceLoading.value = true
  try {
    const { data } = await getDataSourceList()
    dataSourceList.value = data
    // 如果有数据源，默认选择第一个
    if (data.length > 0 && !selectedDataSourceId.value) {
      selectedDataSourceId.value = data[0].id
    }
    console.log('数据源列表加载成功', data)
  } catch (error) {
    console.error('加载数据源列表失败:', error)
    $baseMessage('加载数据源列表失败', 'error')
    dataSourceList.value = []
  } finally {
    dataSourceLoading.value = false
  }
}

/**
 * 数据源变化处理
 */
const handleDataSourceChange = async (datasourceId: string) => {
  console.log('数据源切换到:', datasourceId)
  // 清空用户展开状态
  userExpandedKeys.value = []
  // 注意：不在这里调用loadTreeData()，让watch监听器来处理，避免重复请求
}

// ==================== 懒加载相关方法 ====================
/**
 * 初始化加载catalog列表
 * 
 * 该方法的工作原理：
 * 1. 首先检查是否已选择数据源(selectedDataSourceId)，如果没有选择则清空树数据并返回
 * 2. 如果选择了数据源，则调用fetchCatalogList API获取该数据源下的所有catalog
 * 3. 请求成功后，将返回的catalog数据设置为树的根节点数据(treeData)
 * 4. 同时通过emit触发'catalog-list-change'事件，将catalog列表传递给父组件
 *    这使父组件(如dataQuery/index.vue)能够获取到catalog列表并更新相关UI组件
 * 5. 如果请求失败，捕获错误并显示错误消息，同时清空树数据
 * 
 * 这是树形结构的第一层数据加载，后续的数据库和表将通过懒加载方式获取
 */
const loadCatalogList = async () => {
  if (!selectedDataSourceId.value) {
    treeData.value = []
    return;
  }

  try {
    const response = await fetchCatalogList(selectedDataSourceId.value)
    if (response && response.data) {
      treeData.value = response.data
      console.log('Catalog列表加载成功', response.data)
      
      // 触发catalog列表变化事件，将catalog列表传递给父组件
      emit('catalog-list-change', response.data)
    }
  } catch (error) {
    console.error('加载Catalog列表失败:', error)
    $baseMessage('加载Catalog列表失败', 'error')
    treeData.value = []
  }
}

// ==================== 事件处理方法 ====================
/**
 * 节点点击事件
 */
const handleNodeClick = (data: TreeNode) => {
  if (data.type === 'table' || data.type === 'view') {
    const completeTableInfo = {
      id: data.id,
      label: data.label,
      type: data.type as 'table' | 'view',
      tableName: data.label,
      dataSourceId: selectedDataSourceId.value,
      catalog: data.catalog,
      catalogType: getCurrentCatalogType(data.catalog),
      database: data.database,
      category: data.category
    }
    
    console.log('点击表节点，传递完整信息:', completeTableInfo)
    
    // 发射包含完整信息的事件
    emit('table-select', completeTableInfo)
  }
}

/**
 * 懒加载处理方法 - Element Plus树组件专用
 * 根据节点路径分析catalog、database信息
 */
const handleLazyLoad = async (node: any, resolve: (data: TreeNode[]) => void) => {
  const data = node.data as TreeNode
  try {
    if (data.type === 'catalog') {
      // 加载数据库列表
      if (!selectedDataSourceId.value) {
        resolve([])
        return
      }
      const { data: databases } = await getDatabaseList(selectedDataSourceId.value, data.label)
      resolve(databases)
      console.log('数据库列表加载成功', databases)
    } else if (data.type === 'database') {
      // 通过节点路径分析catalog信息
      const catalogNode = findParentByType(node, 'catalog')
      const catalogName = catalogNode?.data?.label
      const catalogType = catalogNode?.data?.catalogType
      if (!selectedDataSourceId.value || !catalogName) {
        resolve([])
        return
      }
      const { data: tables } = await getTablesAndViews(
        selectedDataSourceId.value,
        catalogName,
        data.label,
        catalogType || ''
      )
      resolve(tables)
      console.log('表和视图列表加载成功', tables)
    } else if (data.type === 'category') {
      // 处理分类节点（表/视图分类）
      // 关键修复：如果后端已经返回了children数据，直接使用
      if (data.children && Array.isArray(data.children) && data.children.length > 0) {
        console.log('分类节点已有子数据，直接返回:', data.children)
        resolve(data.children)
      } else {
        // 如果没有children数据，返回空数组
        console.log('分类节点无子数据')
        resolve([])
      }
    } else {
      // 其他类型节点不需要懒加载
      resolve([])
    }
  } catch (error) {
    console.error('懒加载失败:', error)
    $baseMessage('加载数据失败', 'error')
    resolve([])
  }
}

/**
 * 通过节点类型向上查找父节点
 */
const findParentByType = (node: any, targetType: string): any => {
  let currentNode = node.parent
  while (currentNode) {
    if (currentNode.data?.type === targetType) {
      return currentNode
    }
    currentNode = currentNode.parent
  }
  return null
}

/**
 * 节点展开事件 - 记录展开状态
 */
const handleNodeExpand = async (data: TreeNode) => {
  // 记录用户展开状态
  if (!userExpandedKeys.value.includes(data.id)) {
    userExpandedKeys.value.push(data.id)
  }
}

/**
 * 节点收缩事件
 */
const handleNodeCollapse = (data: TreeNode) => {
  const index = userExpandedKeys.value.indexOf(data.id)
  if (index > -1) {
    userExpandedKeys.value.splice(index, 1)
  }
}

/**
 * 刷新树形结构
 */
const refreshTree = async () => {
  if (!selectedDataSourceId.value) {
    $baseMessage('请先选择数据源', 'warning')
    return
  }
  loading.value = true
  try {
    // 清空所有缓存的数据
    treeData.value = []
    userExpandedKeys.value = []
    // 重新加载catalog列表
    await loadCatalogList()
    $baseMessage('数据库树刷新成功', 'success')
  } catch (error) {
    console.error('刷新数据库树失败:', error)
    $baseMessage('刷新数据库树失败', 'error')
  } finally {
    loading.value = false
  }
}

const showMetadataExplorer = (tableData: TreeNode) => {
  // 检查是否选择了数据源
  if (!selectedDataSourceId.value) {
    $baseMessage('请先选择数据源', 'warning')
    return
  }
  
  try {
    // 构建完整的表信息，直接从TreeNode中获取catalog、database、category信息
    const tableInfo = {
      id: tableData.id,
      label: tableData.label,
      type: tableData.type as 'table' | 'view',
      tableName: tableData.label,
      dataSourceId: selectedDataSourceId.value,
      catalog: tableData.catalog,
      catalogType: getCurrentCatalogType(tableData.catalog), // 需要通过catalog名称获取catalogType
      database: tableData.database,
      category: tableData.category
    }
    
    // 发射show-metadata事件给父组件
    emit('show-metadata', tableInfo)
  } catch (error) {
    console.error('构建表信息失败:', error)
    $baseMessage('获取表信息失败', 'error')
  }
}

// 根据catalog名称获取catalogType
const getCurrentCatalogType = (catalogName?: string) => {
  if (!catalogName) return ''
  
  // 在treeData中查找对应的catalog节点
  const catalogNode = treeData.value.find(node => node.label === catalogName && node.type === 'catalog')
  return catalogNode?.catalogType || ''
}

// 获取包含匹配项的父级节点键
const getParentKeys = (nodes: TreeNode[]): string[] => {
  const keys: string[] = []
  const traverse = (items: TreeNode[]) => {
    items.forEach(item => {
      // 只展开非叶子节点（catalog, database, category）
      if (item.type === 'catalog' || item.type === 'database' || item.type === 'category') {
        keys.push(item.id)
      }
      if (item.children) {
        traverse(item.children)
      }
    })
  }
  traverse(nodes)
  return keys
}

// 组件挂载
onMounted(async () => {
  // 初次进入不自动展开任何层级，保持全部收起状态
  userExpandedKeys.value = []
  // 先加载数据源列表
  await loadDataSourceList()
  // 注意：这里不再手动调用loadTreeData，让watch来处理
})

// 监听数据源变化
watch(selectedDataSourceId, async (newId, oldId) => {
  // 只有当数据源ID真正发生变化时才重新加载
  if (newId && newId !== oldId) {
    loading.value = true
    try {
      await loadCatalogList()
    } catch (error) {
      console.error('切换数据源失败:', error)
      $baseMessage('切换数据源失败', 'error')
    } finally {
      loading.value = false
    }
  }
})

watch(filteredTreeData, () => {
  nextTick(() => {
    if (treeRef.value) {
      // 保持 expandedKeys 的维护逻辑
    }
  })
})

/**
 * 对外暴露的方法 - 获取当前Catalog列表
 * 供父组件调用，用于主动获取catalog列表
 */
/**
 * 对外暴露的方法 - 获取当前Catalog列表
 * 该方法供父组件调用，用于主动获取数据库目录列表
 * 
 * 工作原理：
 * 1. 如果树形数据已加载（treeData不为空），则直接返回现有数据并触发catalog-list-change事件
 * 2. 如果树形数据为空，则调用loadCatalogList()方法加载数据，并返回空数组
 * 
 * 在父组件index.vue中，通过ref引用调用此方法获取目录列表，用于SQL编辑器中的数据源选择
 * 父组件通过监听catalog-list-change事件来更新catalogList和selectedCatalog状态
 */
const getCatalogList = () => {
  if (treeData.value && treeData.value.length > 0) {
    emit('catalog-list-change', treeData.value)
    return treeData.value
  } else {
    loadCatalogList()
    return []
  }
}

/**
 * 获取数据源标签
 * @param dataSourceId 数据源ID
 * @returns 数据源标签名称
 */
const getDataSourceLabel = (dataSourceId: string): string | null => {
  if (!dataSourceId) return null
  
  const source = dataSourceList.value.find(source => source.id === dataSourceId)
  return source ? source.name : null
}

// 暴露组件方法给父组件
defineExpose({
  getCatalogList,
  selectedDataSourceId,
  getDataSourceLabel
})
</script>

<style lang="scss" scoped>
.database-tree {
  width: 100%;
  min-width: 0;
  height: 100%;
  display: flex;
  flex-direction: column;
  font-family: Consolas, monospace;
  background: transparent;
}

.tree-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 8px;
  border-bottom: 1px solid #e8e8e8;
  background: #fafafa;
  flex-shrink: 0;
  min-height: 48px;

  // 数据源区域样式
  .datasource-section {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  // 数据源图标样式
  .datasource-icon {
    color: #1890ff;
    font-size: 18px;
    flex-shrink: 0;
    transition: color 0.3s ease;

    &:hover {
      color: #40a9ff;
    }
  }

  // 数据源筛选框样式
  :deep(.el-select) {
    .el-input__wrapper {
      background: #ffffff;
      border: 1px solid rgba(0, 0, 0, 0.15);
      border-radius: 6px;
      font-size: 13px;

      &:hover {
        border-color: rgba(24, 144, 255, 0.4);
      }

      &.is-focus {
        border-color: #1890ff;
        box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.1);
      }
    }
  }

  // 刷新按钮样式
  :deep(.el-button) {
    padding: 4px;
    background: #d4edda;
    border: 1px solid #c3e6cb;
    color: #155724;
    border-radius: 6px;
    transition: all 0.3s ease;

    &:hover {
      background: #c3e6cb;
      transform: translateY(-1px);
      box-shadow: 0 4px 12px rgba(0, 150, 0, 0.3);
    }
  }
}

.tree-search {
  padding: 6px 10px;
  border-bottom: 1px solid #f0f0f0;
  flex-shrink: 0;

  :deep(.el-input) {
    .el-input__wrapper {
      background: #ffffff;
      border: 1px solid rgba(0, 0, 0, 0.2);
      border-radius: 8px;
      box-shadow: none;
      height: 30px;

      &:hover {
        border-color: rgba(24, 144, 255, 0.4);
      }

      &.is-focus {
        border-color: #1890ff;
        box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
      }
    }

    .el-input__inner {
      color: #000000;
      font-size: 13px;
      font-family: Consolas, monospace;

      &::placeholder {
        color: rgba(0, 0, 0, 0.5);
      }
    }

    .el-input__prefix {
      .el-icon {
        color: rgba(0, 0, 0, 0.6);
      }
    }
  }
}

.tree-content {
  flex: 1 1 auto;
  width: 100%;
  min-width: 0;
  padding: 6px 2px;
  overflow-y: auto;
  background: #fff;
}

.tree-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: #909399;
  font-size: 14px;
  font-family: Consolas, monospace;

  .el-icon {
    font-size: 32px;
    margin-bottom: 12px;
    color: #c0c4cc;
  }
}

.tree-node {
  display: flex;
  align-items: center;
  width: 100%;
  min-width: 0;
  position: relative;
  box-sizing: border-box;
  font-size: 14px;
  font-family: Consolas, monospace;

  .node-icon {
    margin-right: 4px;
    display: flex;
    align-items: center;
    flex-shrink: 0;

    .el-icon {
      font-size: 16px;
      transition: all 0.3s ease;
    }
  }

  .node-label {
    flex: 1 1 auto;
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    color: rgba(0, 0, 0, 0.9);
    font-weight: 500;
    font-family: Consolas, monospace;
    padding-right: 8px;

    // 表/视图节点的悬浮效果
    &.has-hover-action {
      padding-right: 8px; // 默认显示更多字符
    }
  }

  .node-actions-float {
    position: absolute;
    right: 8px;
    top: 50%;
    transform: translateY(-50%);
    z-index: 2;
    background: transparent;
    display: flex;
    align-items: center;
    opacity: 0;
    visibility: hidden;
  }

  // 鼠标悬浮到整行时显示按钮并调整label padding
  &:hover {
    .node-actions-float {
      opacity: 1;
      visibility: visible;
    }

    .node-label.has-hover-action {
      padding-right: 40px; // 悬浮时为按钮预留空间
    }
  }

    .metadata-btn {
      padding: 2px 4px !important;
      font-size: 12px;
    background: rgba(24, 144, 255, 0.25) !important;
    border: 1px solid rgba(24, 144, 255, 0.6) !important;
      color: #1890ff !important;
      border-radius: 4px;
      transition: all 0.2s ease;

      &:hover {
      background: rgba(24, 144, 255, 0.5) !important;
        border-color: #1890ff !important;
      color: #ffffff !important;
      transform: scale(1.1);
      box-shadow: 0 2px 8px rgba(24, 144, 255, 0.4);
      }

      .el-icon {
        font-size: 12px;
      }
  }

  // 不同类型节点的样式
  &.tree-node-catalog {
    .node-icon .el-icon {
      color: #faad14;
    }
  }

  &.tree-node-database {
    .node-icon .el-icon {
      color: #1890ff;
    }
  }

  &.tree-node-category {
    .node-icon .el-icon {
      color: #52c41a;
    }
  }

  &.tree-node-table {
    .node-icon .el-icon {
      color: #faad14;
    }
  }

  &.tree-node-view {
    .node-icon .el-icon {
      color: #f759ab;
    }
  }
}

// 强制 Element Plus Tree 组件宽度自适应
:deep(.el-tree) {
  width: 100% !important;
  min-width: 0 !important;
  font-family: Consolas, monospace;

  .el-tree-node {
    width: 100% !important;
    min-width: 0 !important;
  }

  .el-tree-node__content {
    width: 100% !important;
    min-width: 0 !important;
    box-sizing: border-box !important;
    padding-right: 0 !important; // 去除默认右边距
  }

  .el-tree-node__label {
    width: 100% !important;
    min-width: 0 !important;
    font-family: Consolas, monospace;
  }

  // 添加树形结构箭头颜色样式
  .el-tree-node__expand-icon {
    color: #1890ff !important;

    &:hover {
      color: #40a9ff !important;
    }

    &.is-leaf {
      color: transparent !important;
    }
  }

  .el-tree-node__expand-icon.expanded {
    color: #1890ff !important;
    transform: rotate(90deg);
  }
}

// 刷新按钮旋转动画
.rotating {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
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

// 表注释提示样式
:global(.table-comment-tooltip) {
  max-width: 350px !important;
  font-family: Consolas, monospace;
  line-height: 1.5;
  font-size: 13px;
  padding: 10px 12px;
  
  .el-tooltip__content {
    white-space: pre-wrap !important;
  }
}
</style>
