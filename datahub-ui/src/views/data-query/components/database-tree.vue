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
      <div class="search-container">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索已展开的表名..."
          size="default"
          clearable
          style="font-size: 14px;"
          @keydown.enter="handleSearch"
          @clear="handleSearchClear"
        >
          <template #prefix>
            <el-icon style="font-size: 14px;"><Search /></el-icon>
          </template>
        </el-input>
        <div class="search-button" @click="handleSearch">
          <el-icon><Search /></el-icon>
          <span class="button-text">搜索</span>
        </div>
      </div>
      <!-- 搜索提示信息 -->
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
              v-if="(data.type === 'table' || data.type === 'view') && data.tableComment"
              :content="data.tableComment"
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
                @mouseenter="(event) => handleTableHover(event, data)"
                @mouseleave="handleTableLeave"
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
              @mouseenter="(event) => handleTableHover(event, data)"
              @mouseleave="handleTableLeave"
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

    <!-- 悬浮表信息卡片 -->
    <TableInfoCard
      :visible="hoverCardVisible"
      :table-name="currentHoverTable"
      :table-type="currentHoverData?.type === 'table' || currentHoverData?.type === 'view' ? currentHoverData.type : undefined"
      :table-info="hoverCardData"
      :loading="hoverCardLoading"
      :error="hoverCardError"
      :position="hoverCardPosition"
      @mouse-enter="handleCardMouseEnter"
      @mouse-leave="handleCardMouseLeave"
      @show-card="handleShowCard"
    />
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
import { computed, onMounted, ref, watch } from 'vue'
import {
  getCatalogList as fetchCatalogList,
  getDatabaseList,
  getTablesAndViews,
  searchTables,
  getTableBasicInfo,
  type TreeNode
} from '@/service/api/data-query'
import { getDataSourceList, type DataSourceInfo } from '@/service/api/datasource'
import TableInfoCard from '@/components/custom/table-info-card.vue'
import type { TableBasicInfo } from '@/service/api/data-query'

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

// ==================== 悬浮卡片状态 ====================
// 悬浮卡片显示状态
const hoverCardVisible = ref(false)
// 悬浮卡片数据
const hoverCardData = ref<TableBasicInfo | null>(null)
// 悬浮卡片加载状态
const hoverCardLoading = ref(false)
// 悬浮卡片错误信息
const hoverCardError = ref('')
// 悬浮卡片位置
const hoverCardPosition = ref({ x: 0, y: 0 })
// 当前悬浮的表名
const currentHoverTable = ref('')
// 当前悬浮的表数据
const currentHoverData = ref<TreeNode | null>(null)
// 悬浮延迟定时器
let hoverTimer: NodeJS.Timeout | null = null
// 隐藏延迟定时器
let hideTimer: NodeJS.Timeout | null = null

// 用户真实的展开状态（不受搜索影响）
const userExpandedKeys = ref<string[]>([])

/**
 * 当前树组件应该使用的展开状态
 * 在搜索模式下，自动展开包含搜索结果的节点
 */
const currentExpandedKeys = computed(() => {
  if (isSearchMode.value && searchResults.value.length > 0) {
    // 搜索时：返回搜索所需的展开keys + 用户原有的展开keys
    const searchKeys = getParentKeys(searchResults.value)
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

// 搜索结果数据
const searchResults = ref<TreeNode[]>([])
// 是否处于搜索模式
const isSearchMode = ref(false)
// 保存原始树形结构
const originalTreeData = ref<TreeNode[]>([])
// 缓存已加载的节点数据，避免重复请求
const nodeDataCache = ref<Map<string, TreeNode[]>>(new Map())

// 过滤后的树形数据
const filteredTreeData = computed(() => {
  // 只在搜索模式下返回搜索结果，否则返回原始树数据
  if (isSearchMode.value) {
    return searchResults.value
  }
  return treeData.value
})

// 当treeData变化时，保存原始树形结构
watch(() => treeData.value, (newData) => {
  if (!isSearchMode.value) {
    // 深拷贝保存原始树形结构，确保包含所有已加载的子节点数据
    originalTreeData.value = JSON.parse(JSON.stringify(newData))
  }
}, { deep: true })

// /**
//  * 获取已加载的数据库数量
//  */
// const getLoadedDatabaseCount = (): number => {
//   let count = 0
//   nodeDataCache.value.forEach((value, key) => {
//     if (key.startsWith('database_')) {
//       count++
//     }
//   })
//   console.log('已加载的数据库数量:', count, '缓存键:', Array.from(nodeDataCache.value.keys()).filter(k => k.startsWith('database_')))
//   return count
// }

/**
 * 统计搜索结果中匹配的表和视图数量
 */
const countMatchedTables = (nodes: TreeNode[]): number => {
  let count = 0
  const traverse = (items: TreeNode[]) => {
    items.forEach(item => {
      if (item.type === 'table' || item.type === 'view') {
        count++
      }
      if (item.children) {
        traverse(item.children)
      }
    })
  }
  traverse(nodes)
  return count
}

/**
 * 调试函数：直接搜索缓存中的所有表名
 */
const debugSearchInCache = (keyword: string): TreeNode[] => {
  const results: TreeNode[] = []

  nodeDataCache.value.forEach((cachedData, cacheKey) => {
    if (cacheKey.startsWith('database_')) {
      console.log('检查缓存键:', cacheKey, '数据:', cachedData)

      // 递归搜索所有子节点
      const searchInNode = (node: TreeNode) => {
        if (node.type === 'table' || node.type === 'view') {
          if (node.label && node.label.toLowerCase().includes(keyword.toLowerCase())) {
            console.log('找到匹配项:', node)
            results.push(node)
          }
        }
        if (node.children && Array.isArray(node.children)) {
          node.children.forEach(searchInNode)
        }
      }

      cachedData.forEach(searchInNode)
    }
  })

  return results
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
    originalTreeData.value = []
    return;
  }

  try {
    const response = await fetchCatalogList(Number(selectedDataSourceId.value))
    if (response && response.data) {
      treeData.value = response.data
      console.log('Catalog列表加载成功', response.data)

      // 如果不是搜索模式，保存原始树形结构
      if (!isSearchMode.value) {
        originalTreeData.value = treeData.value
      }

      // 触发catalog列表变化事件，将catalog列表传递给父组件
      emit('catalog-list-change', response.data)
    }
  } catch (error) {
    console.error('加载Catalog列表失败:', error)
    window.$message?.error('加载Catalog列表失败')
    treeData.value = []
    originalTreeData.value = []
  }
}

/**
 * 构建完整的树形结构（包含所有已加载的数据）
 * 用于本地搜索，将缓存中的数据合并到树形结构中
 */
const buildCompleteTreeData = (): TreeNode[] => {
  const completeTree = JSON.parse(JSON.stringify(treeData.value))

  // 遍历每个catalog节点
  completeTree.forEach((catalogNode: TreeNode) => {
    // 检查是否有缓存的catalog数据（database列表）
    const catalogCacheKey = `catalog_${selectedDataSourceId.value}_${catalogNode.label}`
    if (nodeDataCache.value.has(catalogCacheKey)) {
      const cachedDatabases = nodeDataCache.value.get(catalogCacheKey)!

      // 为每个database节点添加缓存的表数据
      cachedDatabases.forEach((databaseNode: TreeNode) => {
        const databaseCacheKey = `database_${selectedDataSourceId.value}_${catalogNode.label}_${databaseNode.label}`
        if (nodeDataCache.value.has(databaseCacheKey)) {
          const cachedTables = nodeDataCache.value.get(databaseCacheKey)!
          // 将缓存的表数据设置为database节点的children
          databaseNode.children = cachedTables
        }
      })

      // 将处理后的database列表设置为catalog节点的children
      catalogNode.children = cachedDatabases
    }
  })

  return completeTree
}

/**
 * 在树形结构中搜索表名和视图名
 * @param tree 完整的树形结构
 * @param keyword 搜索关键词
 * @returns 包含匹配节点的树形结构
 */
const searchInTree = (tree: TreeNode[], keyword: string): TreeNode[] => {
  const result: TreeNode[] = []

  tree.forEach((node: TreeNode) => {
    if (node.type === 'catalog') {
      // 递归搜索catalog的子节点
      const filteredChildren = searchInTree(node.children || [], keyword)
      if (filteredChildren.length > 0) {
        result.push({
          ...node,
          children: filteredChildren
        })
      }
    } else if (node.type === 'database') {
      // 递归搜索database的子节点
      const filteredChildren = searchInTree(node.children || [], keyword)
      if (filteredChildren.length > 0) {
        result.push({
          ...node,
          children: filteredChildren
        })
      }
    } else if (node.type === 'category') {
      // 搜索category下的表/视图
      const filteredChildren = searchInTree(node.children || [], keyword)
      if (filteredChildren.length > 0) {
        result.push({
          ...node,
          children: filteredChildren
        })
      }
    } else if (node.type === 'table' || node.type === 'view') {
      // 直接匹配表名或视图名
      if (node.label && node.label.toLowerCase().includes(keyword.toLowerCase())) {
        result.push({ ...node })
      }
    }
  })

  return result
}

// 搜索按钮点击事件
const handleSearch = async () => {
  // 如果搜索关键词为空，恢复原始树形结构
  if (!searchKeyword.value || searchKeyword.value.trim() === '') {
    window.$message?.warning('未输入搜索词，返回原始结构')
    isSearchMode.value = false
    // 恢复原始树形结构
    if (originalTreeData.value.length > 0) {
      treeData.value = JSON.parse(JSON.stringify(originalTreeData.value))
    }
    // 如果没有保存的原始树，则重新加载
    await loadCatalogList()
    return
  }

  // 关键词长度检查
  if (searchKeyword.value.length < 5) {
    window.$message?.warning('请输入至少5个字符进行搜索')
    return
  }

  // 检查是否选择了数据源
  if (!selectedDataSourceId.value) {
    window.$message?.warning('请先选择数据源')
    return
  }

  // 执行全局搜索（在所有catalog下的所有database中搜索）
  isSearchMode.value = true
  loading.value = true

  try {
    console.log('开始全局搜索，数据源:', selectedDataSourceId.value, '关键词:', searchKeyword.value)

    // 调用后端API进行全局搜索，不指定catalog参数，搜索所有catalog
    const { data: searchResult } = await searchTables({
      dataSourceId: selectedDataSourceId.value,
      keyword: searchKeyword.value
    })

    if (!searchResult || searchResult.length === 0) {
      window.$message?.info(`未找到匹配的表名或视图名`)
      searchResults.value = []
    } else {
      searchResults.value = searchResult
      console.log('全局搜索成功，找到匹配项:', searchResult)
      window.$message?.success(`找到 ${countMatchedTables(searchResult)} 个匹配的表/视图`)
    }
  } catch (error) {
    console.error('全局搜索失败:', error)
    window.$message?.error(`搜索失败: ${error instanceof Error ? error.message : '未知错误'}`)
    searchResults.value = []
  } finally {
    loading.value = false
  }
}

// 搜索清空事件处理
const handleSearchClear = async () => {
  console.log('搜索框已清空，恢复原始树形结构')
  isSearchMode.value = false
  searchResults.value = []

  // 直接恢复原始树形结构，不重新加载
  if (originalTreeData.value.length > 0) {
    treeData.value = JSON.parse(JSON.stringify(originalTreeData.value))
    console.log('恢复原始树形结构成功')
  } else {
    console.log('没有保存的原始树形结构，重新加载catalog列表')
    await loadCatalogList()
  }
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
    window.$message?.error('加载数据源列表失败')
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
  // 清空节点数据缓存，因为不同数据源的数据不同
  nodeDataCache.value.clear()
  console.log('已清空节点数据缓存')
  // 注意：不在这里调用loadTreeData()，让watch监听器来处理，避免重复请求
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

  // 在搜索模式下，如果节点已经有children数据，直接返回，否则尝试从缓存获取
  if (isSearchMode.value) {
    if (data.children && data.children.length > 0) {
      console.log('搜索模式下，节点已有子数据，直接返回')
      resolve(data.children)
      return
    }
    // 如果是database节点，尝试从缓存获取
    if (data.type === 'database') {
      const catalogNode = findParentByType(node, 'catalog')
      const catalogName = catalogNode?.data?.label
      if (catalogName) {
        const cacheKey = `database_${selectedDataSourceId.value}_${catalogName}_${data.label}`
        if (nodeDataCache.value.has(cacheKey)) {
          console.log('搜索模式下从缓存加载database数据')
          const cachedData = nodeDataCache.value.get(cacheKey)!
          resolve(cachedData)
          return
        }
      }
    }
    console.log('搜索模式下跳过懒加载')
    resolve([])
    return
  }

  try {
    if (data.type === 'catalog') {
      // 生成缓存键
      const cacheKey = `catalog_${selectedDataSourceId.value}_${data.label}`

      // 检查缓存
      if (nodeDataCache.value.has(cacheKey)) {
        console.log('从缓存加载catalog下的数据库列表', data.label)
        const cachedData = nodeDataCache.value.get(cacheKey)!
        resolve(cachedData)
        return
      }

      // 加载数据库列表
      if (!selectedDataSourceId.value) {
        resolve([])
        return
      }
      console.log('懒加载：正在加载catalog下的数据库列表', data.label)
      const { data: databases } = await getDatabaseList(selectedDataSourceId.value, data.label)

      // 缓存数据
      nodeDataCache.value.set(cacheKey, databases)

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

      // 生成缓存键
      const cacheKey = `database_${selectedDataSourceId.value}_${catalogName}_${data.label}`

      // 检查缓存
      if (nodeDataCache.value.has(cacheKey)) {
        console.log('从缓存加载database下的表和视图', data.label)
        const cachedData = nodeDataCache.value.get(cacheKey)!
        resolve(cachedData)
        return
      }

      console.log('懒加载：正在加载database下的表和视图', data.label)
      const { data: tables } = await getTablesAndViews(
        selectedDataSourceId.value,
        catalogName,
        data.label,
        catalogType || ''
      )

      // 缓存数据
      nodeDataCache.value.set(cacheKey, tables)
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
    window.$message?.error('加载数据失败')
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
    window.$message?.warning('请先选择数据源')
    return
  }
  loading.value = true
  try {
    // 清空所有缓存的数据
    treeData.value = []
    userExpandedKeys.value = []
    // 重新加载catalog列表
    await loadCatalogList()
  } catch (error) {
    console.error('刷新数据库树失败:', error)
    window.$message?.error('刷新数据库树失败')
  } finally {
    loading.value = false
  }
}

const showMetadataExplorer = (tableData: TreeNode) => {
  // 检查是否选择了数据源
  if (!selectedDataSourceId.value) {
    window.$message?.warning('请先选择数据源')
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
    window.$message?.error('获取表信息失败')
  }
}

// 根据catalog名称获取catalogType
const getCurrentCatalogType = (catalogName?: string) => {
  if (!catalogName) return ''

  // 在treeData中查找对应的catalog节点
  const catalogNode = treeData.value.find(node => node.label === catalogName && node.type === 'catalog')
  return catalogNode?.catalogType || ''
}

// ==================== 悬浮卡片相关方法 ====================
/**
 * 处理表/视图节点鼠标悬浮事件
 */
const handleTableHover = (event: MouseEvent, data: TreeNode) => {
  // 只对表和视图节点启用悬浮卡片
  if (data.type !== 'table' && data.type !== 'view') return

  // 清除之前的隐藏定时器
  if (hideTimer) {
    clearTimeout(hideTimer)
    hideTimer = null
  }

  // 如果当前已经是同一个表，不重复处理
  if (currentHoverTable.value === data.label && hoverCardVisible.value) return

  // 设置当前悬浮的表名和数据
  currentHoverTable.value = data.label
  currentHoverData.value = data

  // 计算卡片位置 - 位于行右侧，卡片顶部与行顶部平齐
  const rect = (event.target as HTMLElement).getBoundingClientRect()
  hoverCardPosition.value = {
     x: rect.right + window.scrollX, // 显示在元素右侧，加上水平滚动偏移
    y: rect.top + window.scrollY // 卡片顶部与行顶部平齐，加上垂直滚动偏移
  }

  // 清除之前的悬浮定时器
  if (hoverTimer) {
    clearTimeout(hoverTimer)
  }

  // 设置延迟显示定时器
  hoverTimer = setTimeout(() => {
    hoverCardVisible.value = true
    loadTableInfo(data)
    hoverTimer = null
  }, 300) // 500ms延迟
}

/**
 * 处理表/视图节点鼠标离开事件
 */
const handleTableLeave = () => {
  // 清除悬浮定时器，取消延迟显示
  if (hoverTimer) {
    clearTimeout(hoverTimer)
    hoverTimer = null
  }

  // 立即隐藏卡片
  hoverCardVisible.value = false
  resetCardData()
}

/**
 * 处理卡片延迟显示事件
 */
const handleShowCard = () => {
  if (currentHoverData.value) {
    hoverCardVisible.value = true
    loadTableInfo(currentHoverData.value)
  }
}

/**
 * 处理卡片鼠标进入事件
 */
const handleCardMouseEnter = () => {
  // 清除隐藏定时器，保持卡片显示
  if (hideTimer) {
    clearTimeout(hideTimer)
    hideTimer = null
  }
}

/**
 * 处理卡片鼠标离开事件
 */
const handleCardMouseLeave = () => {
  // 立即隐藏卡片
  hoverCardVisible.value = false
  resetCardData()
}

/**
 * 重置卡片数据
 */
const resetCardData = () => {
  hoverCardData.value = null
  hoverCardLoading.value = false
  hoverCardError.value = ''
  currentHoverTable.value = ''
  currentHoverData.value = null
}

/**
 * 加载表信息
 */
const loadTableInfo = async (tableData: TreeNode) => {
  try {
    hoverCardLoading.value = true
    hoverCardError.value = ''

    // 检查必要参数
    if (!selectedDataSourceId.value || !tableData.catalog || !tableData.database) {
      throw new Error('缺少必要的查询参数')
    }

    // 调用API获取表基本信息
    const response = await getTableBasicInfo({
      datasourceId: selectedDataSourceId.value,
      catalog: tableData.catalog,
      database: tableData.database,
      tableName: tableData.label
    })

    if (response?.data) {
      hoverCardData.value = response.data
    } else {
      throw new Error('获取表信息失败：返回数据为空')
    }
  } catch (error) {
    console.error('加载表信息失败:', error)
    hoverCardError.value = error instanceof Error ? error.message : '获取表信息失败'
    hoverCardData.value = null
  } finally {
    hoverCardLoading.value = false
  }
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
      window.$message?.error('切换数据源失败')
    } finally {
      loading.value = false
    }
  }
})

// watch(filteredTreeData, () => {
//   nextTick(() => {
//     if (treeRef.value) {
//       // 保持 expandedKeys 的维护逻辑
//     }
//   })
// })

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

  const dataSource = dataSourceList.value.find(item => item.id === dataSourceId)
  return dataSource ? dataSource.name : null
}

// 暴露组件方法给父组件
defineExpose({
  getCatalogList,
  selectedDataSourceId,
  getDataSourceLabel
})
</script>

<style lang="scss" scoped>
/* 修改整个组件的基础字体 */
.database-tree {
  width: 100%;
  min-width: 0;
  height: 100%;
  display: flex;
  flex-direction: column;
  font-family: "Microsoft YaHei", "微软雅黑", Arial, sans-serif;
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

  .search-container {
    display: flex;
    align-items: center;
    gap: 8px;

    .el-input {
      flex-grow: 1;
    }

    .search-button {
      background: #1890ff;
      border-radius: 4px;
      padding: 0 10px;
      height: 30px;
      display: flex;
      align-items: center;
      cursor: pointer;
      white-space: nowrap;

      .el-icon {
        color: #ffffff;
        margin-right: 4px;
        font-size: 14px;
      }

      .button-text {
        color: #ffffff;
        font-size: 12px;
        font-weight: 500;
      }

      &:hover {
        background: #40a9ff;
      }
    }
  }

  .search-tip {
    display: flex;
    align-items: center;
    gap: 4px;
    margin-top: 4px;
    padding: 4px 8px;
    background: #f6ffed;
    border: 1px solid #b7eb8f;
    border-radius: 4px;
    font-size: 12px;
    color: #52c41a;

    .el-icon {
      font-size: 12px;
    }
  }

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

    /* 修改搜索框内字体 */
    .el-input__inner {
      color: #000000;
      font-size: 13px;
      font-family: "Microsoft YaHei", "微软雅黑", Arial, sans-serif;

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
  // font-family: Consolas, monospace;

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

  /* 修改树节点字体 */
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
    transition: all 0.2s ease;

    // 表/视图节点的悬浮效果
    &.has-hover-action {
      padding-right: 8px; // 默认显示更多字符
      cursor: pointer;

      &:hover {
        color: #1890ff;
        background: rgba(24, 144, 255, 0.05);
        padding: 2px 3px;
        border-radius: 4px;
      }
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

/* 强制 Element Plus Tree 组件宽度自适应 */
:deep(.el-tree) {
  width: 100% !important;
  min-width: 0 !important;
  // font-family: Consolas, monospace;

  .el-tree-node {
    width: 100% !important;
    min-width: 0 !important;
  }

  .el-tree-node__content {
    width: 100% !important;
    min-width: 0 !important;
    box-sizing: border-box !important;
    padding-right: 0 !important; // 去除默认右边距
    height: 30px !important; // 增加节点高度，从默认的26px增加到32px
    line-height: 32px !important; // 对应调整行高
    padding-top: 2px !important; // 增加上内边距
    padding-bottom: 2px !important; // 增加下内边距
  }

  /* 修改树形结构内部字体 */
  .el-tree-node__label {
    width: 100% !important;
    min-width: 0 !important;
    // font-family: Consolas, monospace;
    // font-family: "Microsoft YaHei", "微软雅黑", Arial, sans-serif;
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

/* 表注释提示样式 */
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
