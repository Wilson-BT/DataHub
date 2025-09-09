<template>
  <!-- SQL编辑器组件容器 -->
  <div class="dataworks-sql-editor" @click="handleGlobalClick" @keydown.ctrl.s.prevent="saveCurrentTabTitle">
    <!-- 标签页区域 - 支持多个查询标签页 -->
    <div class="editor-tabs-container">
      <div class="tabs-wrapper">
        <!-- 标签页项 -->
        <div
          v-for="tab in tabs"
          :key="tab.id"
          class="tab-item"
          :class="{ active: tab.id === activeTab }"
          @click="switchTab(tab.id)"
        >
          <span class="tab-icon">SQL</span>
          <!-- 标签标题 - 可编辑 -->
          <span
            v-if="editingTabId !== tab.id"
            class="tab-title"
            @dblclick.stop="startEditing(tab.id)"
          >
            {{ tab.title }}
          </span>
          <!-- 编辑标题输入框 -->
          <input
            v-else
            ref="tabTitleInput"
            v-model="editingTabTitle"
            class="tab-title-input"
            @blur="saveTabTitle"
            @keyup.enter="saveTabTitle"
            @keyup.esc="cancelEditing"
            @click.stop
          />
          <el-icon
            class="tab-close"
            @click.stop="closeTab(tab.id)"
            v-if="tabs.length > 1"
          >
            <Close />
          </el-icon>
        </div>
        <!-- 添加新标签页按钮 -->
        <el-dropdown trigger="click" placement="bottom" @command="handleAddTabCommand">
          <div class="tab-add" title="新建查询">
            <el-icon><Plus /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="new">新建笔记</el-dropdown-item>
              <el-dropdown-item command="history">加载历史笔记</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- 工具栏区域 -->
    <div class="editor-toolbar-container">
      <!-- 工具栏左侧 - 操作按钮 -->
      <div class="toolbar-left">
        <!-- 运行SQL按钮 -->
        <el-tooltip
          content="运行SQL（选中部分文本时仅执行选中的SQL）"
          placement="bottom"
          effect="light"
          :show-after="300"
        >
          <div class="icon-button run-button" :class="{ disabled: executing }" @click="executeSql">
            <el-icon><CaretRight /></el-icon>
            <span class="button-text">运行</span>
          </div>
        </el-tooltip>
        <!-- 停止执行按钮 -->
        <el-tooltip content="停止执行" placement="bottom" effect="light" :show-after="300">
          <div class="icon-button stop-icon" :class="{ disabled: !executing }" @click="stopExecution">
            <el-icon><VideoPause /></el-icon>
          </div>
        </el-tooltip>
        <!-- 保存按钮 -->
        <el-tooltip content="保存当前SQL" placement="bottom" effect="light" :show-after="300">
          <div class="icon-button save-button" :class="{ disabled: noteSaving }" @click="saveFile">
            <el-icon v-if="noteSaving"><Loading /></el-icon>
            <el-icon v-else><DocumentCopy /></el-icon>
          </div>
        </el-tooltip>
        <!-- 格式化SQL按钮 -->
        <el-tooltip content="格式化SQL代码" placement="bottom" effect="light" :show-after="300">
          <div class="icon-button format-button" @click="formatSql">
            <el-icon><Operation /></el-icon>
          </div>
        </el-tooltip>
        <!-- 查询历史按钮 -->
        <el-tooltip
          :content="showingHistory ? '返回查询结果' : '查看查询历史'"
          placement="bottom"
          effect="light"
          :show-after="300"
        >
          <div
            class="icon-button history-button"
            :class="{ 'active': showingHistory }"
            @click="toggleQueryHistory"
          >
            <el-icon><List /></el-icon>
          </div>
        </el-tooltip>
      </div>

      <!-- 工具栏右侧 - 目录选择器 -->
      <div class="toolbar-right">
        <!-- Catalog选择器 -->
        <el-tooltip
          content="Catalog选择"
          placement="top"
          effect="light"
          :enterable="false"
          :show-after="300"
        >
          <el-dropdown trigger="click" placement="bottom" @command="handleCatalogCommand">
            <div class="catalog-select-box">
              <span class="catalog-select-label">{{ getCurrentCatalogLabel() }}</span>
              <el-icon class="el-icon--right">
                <arrow-down />
              </el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu class="catalog-dropdown-menu">
                <el-dropdown-item
                  v-for="item in catalogListOptions"
                  :key="item.value"
                  :command="item.value"
                  :class="{ 'is-active': currentCatalog === item.value }"
                >
                  {{ item.label }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-tooltip>

        <!-- Database选择器 -->
        <el-tooltip
          content="数据库筛选器"
          placement="top"
          effect="light"
          :enterable="false"
          :show-after="300"
        >
          <el-dropdown trigger="click" placement="bottom" @command="handleDatabaseCommand">
            <div class="catalog-select-box">
              <span class="catalog-select-label">{{ getCurrentDatabaseLabel() }}</span>
              <el-icon class="el-icon--right">
                <arrow-down />
              </el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu class="catalog-dropdown-menu">
                <el-dropdown-item
                  v-for="item in databaseListOptions"
                  :key="item.value"
                  :command="item.value"
                  :class="{ 'is-active': currentDatabase === item.value }"
                >
                  {{ item.label }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-tooltip>

        <!-- Limit选择器 -->
        <el-tooltip
          content="结果限制条数"
          placement="top"
          effect="light"
          :enterable="false"
          :show-after="300"
        >
          <el-dropdown trigger="click" placement="bottom" @command="handleLimitCommand">
            <div class="limit-select-box">
              <span class="limit-select-label"><span class="limit-keyword">Limit:</span> {{ currentLimit }}</span>
              <el-icon class="el-icon--right">
                <arrow-down />
              </el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu class="limit-dropdown-menu">
                <el-dropdown-item
                  v-for="limit in limitOptions"
                  :key="limit"
                  :command="limit"
                  :class="{ 'is-active': currentLimit === limit }"
                >
                  {{ limit }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-tooltip>
      </div>
    </div>

    <!-- 编辑器主体区域 - 使用VabEditor组件 -->
    <div class="editor-main-container">
      <SqlCodeEditor
        ref="vabEditorRef"
        v-model="currentTabContent"
        language="sql"
        :show-status-bar="true"
        @cursor-position-change="onCursorPositionChange"
        @execute-sql="onExecuteSql"
        @change="handleEditorChange"
      />
    </div>

    <!-- 历史笔记选择弹窗组件 -->
    <HistoryNoteDialog
      v-model:visible="historyDialogVisible"
      :data-source-id="props.dataSourceId || ''"
      @apply-note="applyHistoryNote"
      @delete-note="handleNoteDeleted"
    />
  </div>
</template>

<script lang="ts" setup>
/* eslint-disable */
import { ref, computed, watch, nextTick, onMounted, onBeforeUnmount } from 'vue'
import {
  Close,
  Plus,
  CaretRight,
  DocumentCopy,
  Operation,
  VideoPause,
  List,
  ArrowDown,
  Loading
} from '@element-plus/icons-vue'
import { format } from 'sql-formatter'
import SqlCodeEditor from '@/components/common/sql-code-editor.vue'
import HistoryNoteDialog from './history-note-dialog.vue'
import { saveNote, getLatestNote, getNotesByTabIds, closeSession, getDatabaseNameList, type NoteItem } from '@/service/api/data-query'
import { useAuthStore } from '@/store/modules/auth'

// ==================== Props 和 Emits 定义 ====================
interface Props {
  tabs: TabItem[]
  activeTab: string
  executing?: boolean
  showingHistory: boolean
  currentLine?: number
  dataSourceId?: string
  catalogList?: Array<{ label: string; value: string }>
  // dbNameList?: Array<{ label: string; value: string }>
  selectedCatalog?: string
  selectedDatabase?: string
  limit?: number
}

const props = withDefaults(defineProps<Props>(), {
  tabs: () => [],
  activeTab: '',
  executing: false,
  showingHistory: false,
  currentLine: 1,
  dataSourceId: '',
  catalogList: () => [],
  // dbNameList: () => [],
  selectedCatalog: '',
  limit: 100
})

const emit = defineEmits<{
  'update:tabs': [tabs: TabItem[]]
  'update:activeTab': [activeTab: string]
  'update:selected-catalog': [catalog: string]
  'update:selected-database': [database: string]
  'update:limit': [limit: number]
  'execute-sql': [sql: string, limit: number]
  'toggle-history': []
  'stop-execution': []
}>()

// ==================== 数据结构定义 ====================
/**
 * 标签页数据结构定义
 */
interface TabItem {
  id: string        // 标签页唯一ID
  title: string     // 标签页标题
  content: string   // SQL内容
  isActive: boolean // 是否激活
}

/**
 * localStorage存储的tab项目（精简版）
 */
interface TabStorageItem {
  id: string
  title: string
  lastModified: number
}

/**
 * 用户特定数据源的完整存储结构
 */
interface UserDataSourceTabs {
  activeTabId: string
  tabs: TabStorageItem[]
  catalog?: string
  database?: string
  limit?: number
}

// ==================== 响应式状态 ====================
// 当前选中的catalog、database和limit
const currentCatalog = ref(props.selectedCatalog || '')
const currentDatabase = ref('')
const currentLimit = ref(props.limit || 100)
const currentLine = ref(props.currentLine || 1)
const executing = ref(props.executing || false)

// 限制条数选项
const limitOptions = [100, 500, 1000]

// catalog列表选项
const catalogListOptions = computed(() => {
  return props.catalogList
})

// database列表选项
const databaseListOptions = ref<Array<{ label: string; value: string }>>([])

// 标签重命名相关状态
const editingTabId = ref<string | null>(null)
const editingTabTitle = ref('')
const tabTitleInput = ref<HTMLInputElement[]>([])

// 编辑器实例引用（用 ref 获取 defineExpose 方法）
const vabEditorRef = ref()

// Note相关状态
const noteSaving = ref(false)
const historyDialogVisible = ref(false)

// ==================== 辅助工具函数 ====================
/**
 * 获取存储key
 * @param userId 用户ID
 * @param dataSourceId 数据源ID
 * @returns 存储key
 */
const getStorageKey = (userId: string, dataSourceId: string): string => {
  return `datahub_sql_editor_${userId}_${dataSourceId}`
}

/**
 * 获取当前活跃tab
 * @param data 存储数据
 * @returns 活跃的tab项目或null
 */
const getActiveTab = (data: UserDataSourceTabs): TabStorageItem | null => {
  return data.tabs.find(tab => tab.id === data.activeTabId) || null
}

/**
 * 从localStorage加载标签页数据
 * @returns 用户数据源的标签页数据或null
 */
const loadTabsFromLocalStorage = (): UserDataSourceTabs | null => {
  try {
    const authStore = useAuthStore()
    const userId = authStore.userInfo?.id

    if (!userId || !props.dataSourceId) {
      console.warn('缺少用户ID或数据源ID，无法从localStorage加载')
      return null
    }
    const storageKey = getStorageKey(String(userId), props.dataSourceId)
    console.log(`正在从localStorage加载storageKey: ${storageKey}`)
    const savedData = localStorage.getItem(storageKey)

    if (!savedData) {
      console.log(`localStorage中没有数据: ${storageKey}`)
      return null
    }

    const parsedData = JSON.parse(savedData) as UserDataSourceTabs
    console.log(`从localStorage加载数据: ${storageKey}`, parsedData)
    return parsedData

  } catch (error) {
    console.error('从localStorage加载失败:', error)
    return null
  }
}

/**
 * 直接用有效的标签页ID重设localStorage
 * @param validTabIds 有效的标签页ID数组
 */
const resetLocalStorageWithValidTabs = (validTabIds: string[]) => {
  try {
    const authStore = useAuthStore()
    const userId = authStore.userInfo?.id

    if (!userId || !props.dataSourceId) {
      console.warn('缺少用户ID或数据源ID，无法重设localStorage')
      return
    }

    const storageKey = getStorageKey(userId.toString(), props.dataSourceId)
    const savedData = loadTabsFromLocalStorage()

    if (validTabIds.length === 0) {
      // 如果没有有效tabs，删除整个存储
      localStorage.removeItem(storageKey)
      console.log(`已清空localStorage: ${storageKey}`)
      return
    }

    // 只保留有效的tabs，并保持原有的顺序和时间戳
    const validTabs = savedData?.tabs.filter(tab => validTabIds.includes(tab.id)) || []

    // 检查当前活跃tab是否还有效
    let newActiveTabId = validTabIds[0] // 默认使用第一个有效tab
    if (savedData?.activeTabId && validTabIds.includes(savedData.activeTabId)) {
      newActiveTabId = savedData.activeTabId // 如果原来的活跃tab还有效，继续使用
    }

    // 重新构建localStorage数据
    const updatedData: UserDataSourceTabs = {
      activeTabId: newActiveTabId,
      tabs: validTabs,
      catalog: savedData?.catalog || currentCatalog.value,
      database: savedData?.database || currentDatabase.value,
      limit: savedData?.limit || currentLimit.value
    }

    localStorage.setItem(storageKey, JSON.stringify(updatedData))
    console.log(`已用有效tabs重设localStorage: ${storageKey}`, updatedData)

  } catch (error) {
    console.error('重设localStorage失败:', error)
  }
}

/**
 * 生成唯一的标签页ID
 * @returns 基于数据源ID、用户ID和时间戳的标签页ID
 */
const generateTabId = () => {
  const authStore = useAuthStore()
  const userInfo = authStore.userInfo
  const userId = userInfo?.id

  if (!userId) {
    console.warn('用户信息未加载，无法生成正确的tabId')
    // 可以抛出错误或等待用户信息加载
    throw new Error('用户信息未加载')
  }

  const timestamp = Date.now()
  return `note-${userId}-${timestamp}`
}

// ==================== 计算属性 ====================
/**
 * 当前激活的标签页对象
 */
const currentTab = computed(() => {
  return props.tabs.find(tab => tab.id === props.activeTab) || null
})

/**
 * 当前标签页内容
 * 双向绑定，修改时会更新标签页数组
 */
const currentTabContent = computed({
  get: () => currentTab.value?.content || '',
  set: (value: string) => {
    if (currentTab.value) {
      const updatedTabs = props.tabs.map(tab => tab.id === props.activeTab ? { ...tab, content: value } : tab)
      emit('update:tabs', updatedTabs)
    }
  }
})

/**
 * 生成格式化的时间标题
 * @returns 格式化为 yyyy-MM-dd HH:mm:ss.sss 的时间字符串
 */
const generateTimeTitle = () => {
  const now = new Date()

  // 获取年月日
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')

  // 获取时分秒毫秒
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  const milliseconds = String(now.getMilliseconds()).padStart(3, '0')

  // 组合成格式化的时间字符串
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}.${milliseconds}`
}

// ==================== 编辑器事件处理 ====================
/**
 * 执行SQL事件处理
 */
const onExecuteSql = () => {
  executeSql()
}

/**
 * 光标位置变化事件处理
 * @param position 光标位置信息
 */
const onCursorPositionChange = (position: any) => {
  if (position) {
    currentLine.value = position.lineNumber
  }
}

/**
 * 处理编辑器内容变化
 */
const handleEditorChange = (value: string) => {
  // 内容变化时保存到本地存储
  saveTabsToLocalStorage()
}

// ==================== 标签重命名相关方法 ====================
/**
 * 开始编辑标签标题
 * @param tabId 要编辑的标签页ID
 */
const startEditing = (tabId: string) => {
  const tab = props.tabs.find(t => t.id === tabId)
  if (tab) {
    editingTabId.value = tabId
    editingTabTitle.value = tab.title
    nextTick(() => {
      // 找到当前编辑的输入框
      const inputElements = tabTitleInput.value
      if (inputElements && inputElements.length > 0) {
        // 通常只有一个输入框在编辑状态，取第一个
        const currentInput = inputElements[0]
        if (currentInput) {
          currentInput.focus()
          currentInput.select()
        }
      }
    })
  }
}

/**
 * 保存标签标题
 */
const saveTabTitle = () => {
  if (editingTabId.value && editingTabTitle.value.trim()) {
    const updatedTabs = props.tabs.map(tab =>
      tab.id === editingTabId.value
        ? { ...tab, title: editingTabTitle.value.trim() }
        : tab
    )
    emit('update:tabs', updatedTabs)

    // 保存到本地存储
    saveTabsToLocalStorage()
  }
  editingTabId.value = null
}

/**
 * 取消编辑
 */
const cancelEditing = () => {
  editingTabId.value = null
}

/**
 * 处理全局点击事件，用于取消编辑
 */
const handleGlobalClick = () => {
  if (editingTabId.value) {
    saveTabTitle()
  }
}

/**
 * 保存当前标签标题 (用于Ctrl+S快捷键)
 */
const saveCurrentTabTitle = () => {
  if (editingTabId.value) {
    saveTabTitle()
  } else {
    saveFile()
  }
}

// ==================== 标签页操作 ====================
/**
 * 切换标签页
 * @param tabId 目标标签页ID
 */
const switchTab = (tabId: string) => {
  emit('update:activeTab', tabId)

  // 保存到本地存储
  saveTabsToLocalStorage()
}

/**
 * 添加新标签页
 */
const addNewTab = () => {
  const newTabId = generateTabId()
  const newTab: TabItem = {
    id: newTabId,
    title: generateTimeTitle(),
    content: '',
    isActive: true
  }

  const updatedTabs = [...props.tabs, newTab]
  emit('update:tabs', updatedTabs)
  emit('update:activeTab', newTabId)

  // 保存到本地存储
  saveTabsToLocalStorage()
}

// 事件处理函数
const closeTab = async (tabId: string) => {
  if (props.tabs.length <= 1) {
    window.$message?.success('至少需要保留一个标签页')
    return
  }

  // 关闭标签页对应的session
  try {
    await closeSession(tabId)
    console.log(`已释放标签页 ${tabId} 的session`)
  } catch (error) {
    console.warn(`释放标签页 ${tabId} 的session失败:`, error)
  }

  const tabIndex = props.tabs.findIndex(tab => tab.id === tabId)
  const updatedTabs = props.tabs.filter(tab => tab.id !== tabId)

  if (tabId === props.activeTab) {
    const newActiveIndex = Math.min(tabIndex, updatedTabs.length - 1)
    emit('update:activeTab', updatedTabs[newActiveIndex].id)
  }

  emit('update:tabs', updatedTabs)

  // 保存到本地存储
  saveTabsToLocalStorage()
}

/**
 * 获取当前编辑器中选中的文本
 * @returns 选中的文本，如果没有选中则返回空字符串
 */
const getSelectedText = () => {
  // 尝试从编辑器中获取选中文本
  if (vabEditorRef.value) {
    // 尝试使用 getSelectedText 方法
    const text = vabEditorRef.value.getSelectedText()
    console.log('从 getSelectedText 方法获取的文本:', text)
    return text || ''
  }

  console.log('未能获取选中的文本')
  return ''
}

const executeSql = async () => {
  if (executing.value) return

  // 直接在执行时获取选中文本
  const selectedSql = getSelectedText().trim()
  console.log('执行SQL前获取的选中文本:', selectedSql)

  // 获取要执行的SQL语句：如果有选中文本则使用选中文本，否则使用全部内容
  const sqlToExecute = selectedSql || currentTabContent.value.trim()

  if (!sqlToExecute) {
    window.$message?.warning('请输入SQL语句')
    return
  }

  executing.value = true
    // 如果有选中文本，显示提示
  if (selectedSql) {
    console.log('执行选中的SQL:', selectedSql)
    window.$message?.success('正在执行选中的SQL')
  } else {
    window.$message?.success('正在执行全部SQL')
  }

  // 注意：这里不再重置executing状态，而是由父组件在查询完成后负责重置
  emit('execute-sql', sqlToExecute, currentLimit.value)
}

const formatSql = () => {
  if (!currentTabContent.value.trim()) {
    window.$message?.warning('没有可格式化的SQL语句')
    return
  }
  try {
    const formatted = format(currentTabContent.value, {
      language: 'sql',
      // uppercase: false,
      linesBetweenQueries: 2,
      indentStyle: 'standard',
      keywordCase: 'preserve',
      identifierCase: 'preserve',
      functionCase: 'preserve'
    })
    if (vabEditorRef.value) {
      const currentPosition = vabEditorRef.value.getPosition()
      const scrollPosition = vabEditorRef.value.getScrollTop()
      vabEditorRef.value.setValue(formatted)
      if (currentPosition) {
        vabEditorRef.value.setPosition(currentPosition)
      }
      vabEditorRef.value.setScrollTop(scrollPosition)
      vabEditorRef.value.layout()
    }
    window.$message?.success('SQL格式化完成')
  } catch (error) {
    console.error('格式化错误:', error)
    window.$message?.error('SQL格式化失败，请检查语法')
  }
}

const stopExecution = async () => {
  if (!executing.value) return

  try {
    // 调用后端接口停止SQL执行
    const { stopSqlExecution } = await import('@/service/api/data-query')
    const stopped = await stopSqlExecution(props.activeTab)
    if (stopped) {
      window.$message?.success('已停止执行')
    } else {
      window.$message?.warning('停止执行请求已发送')
    }
  } catch (error) {
    console.error('停止SQL执行失败:', error)
    window.$message?.warning('停止执行请求已发送，但可能需要等待当前查询完成')
  } finally {
    // 重置编辑器执行状态
    executing.value = false
    
    // 通知父组件停止执行，重置查询结果loading状态
    emit('stop-execution')
  }
}

const saveFile = async () => {
  if (!props.dataSourceId) {
    window.$message?.warning('请先选择数据源')
    return
  }

  if (!currentTabContent.value.trim()) {
    window.$message?.warning('没有可保存的内容')
    return
  }

  noteSaving.value = true
  try {
    const noteData: NoteItem = {
      title: currentTab.value?.title || generateTimeTitle(),
      content: currentTabContent.value,
      dataSourceId: props.dataSourceId,
      tabId: currentTab.value?.id || ''
    }
    console.log('保存笔记数据:', noteData)
    const { error } = await saveNote(noteData)
    if (!error) {
      window.$message?.success(`保存成功`)
      // 更新当前标签页的ID和标题（如果是新保存的）
      if (currentTab.value) {
        const updatedTabs = props.tabs.map(tab =>
          tab.id === props.activeTab
            ? {
                ...tab,
                title: noteData.title // 使用保存时的标题
              }
            : tab
        )
        emit('update:tabs', updatedTabs)
      }
    }
  } catch (error) {
    console.error('保存失败:', error)
    window.$message?.error('保存失败，请重试')
  } finally {
    noteSaving.value = false
  }
}

/**
 * 处理添加标签页命令
 * @param command 命令类型
 */
const handleAddTabCommand = (command: string) => {
  if (command === 'new') {
    addNewTab()
  } else if (command === 'history') {
    showHistoryDialog()
  }
}

/**
 * 显示历史笔记对话框
 */
const showHistoryDialog = () => {
  if (!props.dataSourceId) {
    window.$message?.warning('请先选择数据源')
    return
  }

  historyDialogVisible.value = true
}

/**
 * 应用历史笔记
 * @param note 要应用的笔记
 */
const applyHistoryNote = (note: any) => {
  if (!note) return

  try {
    // 检查是否已经有该笔记的标签页
    const existingTabIndex = props.tabs.findIndex(tab => tab.id === note.tabId)

    if (existingTabIndex !== -1) {
      // 如果已存在，直接激活该标签页
      emit('update:activeTab', props.tabs[existingTabIndex].id)
      window.$message?.success('已切换到现有笔记')
    } else {
      // 如果不存在，创建新标签页
      const newTab: TabItem = {
        id: note.tabId,
        title: note.title,
        content: note.content,
        isActive: true
      }
      const updatedTabs = [...props.tabs, newTab]
      emit('update:tabs', updatedTabs)
      emit('update:activeTab', note.tabId)
      window.$message?.success('笔记应用成功')
    }
  } catch (error) {
    console.error('应用笔记失败:', error)
    window.$message?.error('应用笔记失败')
  }
}

/**
 * 处理笔记删除事件
 * @param noteId 被删除的笔记ID
 */
const handleNoteDeleted = (tabId: string) => {
  // 检查是否有对应的标签页需要关闭
  const tabIndex = props.tabs.findIndex(tab => tab.id === tabId)

  if (tabIndex !== -1) {
    // 找到要删除的标签页
    const tabToDelete = props.tabs[tabIndex]
    const isActiveTab = tabToDelete.id === props.activeTab
    const isOnlyTab = props.tabs.length === 1

    // 从标签页数组中移除该标签页
    const updatedTabs = props.tabs.filter(tab => tab.id !== tabId)

    if (isOnlyTab) {
      // 如果只有一个标签页且是要删除的标签页，创建新的替代标签页
      const newTabId = generateTabId()
      const newTab: TabItem = {
        id: newTabId,
        title: generateTimeTitle(),
        content: '',
        isActive: true
      }

      emit('update:tabs', [newTab])
      emit('update:activeTab', newTabId)
      window.$message?.info('已删除笔记对应的标签页，并创建了新的标签页')
    } else {
      // 如果有多个标签页
      emit('update:tabs', updatedTabs)
      if (isActiveTab) {
        // 如果删除的是当前活跃标签页，切换到其他标签页
        const newActiveIndex = Math.min(tabIndex, updatedTabs.length - 1)
        emit('update:activeTab', updatedTabs[newActiveIndex].id)
        // window.$message?.info('已删除笔记对应的标签页，并切换到其他标签页')
      } else {
        window.$message?.info('已删除笔记对应的标签页')
      }
    }
    // 保存到本地存储
    nextTick(() => {
      saveTabsToLocalStorage()
    })
  }
}

/**
 * 获取当前选中的Catalog标签
 * @returns 当前选中的Catalog标签
 */
const getCurrentCatalogLabel = () => {
  const selectedOption = catalogListOptions.value?.find(
    option => option.value === currentCatalog.value
  )
  return selectedOption ? selectedOption.label : '请选择CatalogName'
}

/**
 * 获取当前选中的Database标签
 * @returns 当前选中的Database标签
 */
const getCurrentDatabaseLabel = () => {
  const selectedOption = databaseListOptions.value?.find(
    option => option.value === currentDatabase.value
  )
  return selectedOption ? selectedOption.label : ''
}

/**
 * 处理Database下拉菜单选择命令
 * @param command 选中的Database值
 */
const handleDatabaseCommand = (command: string) => {
  currentDatabase.value = command
  emit('update:selected-database', command)
  // 保存到本地存储
  saveTabsToLocalStorage()
}

/**
 * 处理Limit下拉菜单选择命令
 * @param command 选中的Limit值
 */
const handleLimitCommand = (command: number) => {
  currentLimit.value = command

  // 保存到本地存储
  saveTabsToLocalStorage()
}

// ==================== localStorage 相关函数 ====================
/**
 * 保存标签页数据到localStorage（按用户和数据源分层）
 */
const saveTabsToLocalStorage = () => {
  try {
    const authStore = useAuthStore()
    const userId = authStore.userInfo?.id

    if (!userId || !props.dataSourceId) {
      console.warn('缺少用户ID或数据源ID，无法保存到localStorage')
      return
    }

    // 构造存储key
    const storageKey = getStorageKey(userId.toString(), props.dataSourceId)

    // 只存储必要的tab信息
    const tabsToStore: TabStorageItem[] = props.tabs.map(tab => ({
      id: tab.id,
      title: tab.title,
      lastModified: Date.now()
    }))

    const dataToStore: UserDataSourceTabs = {
      activeTabId: props.activeTab,
      tabs: tabsToStore,
      catalog: currentCatalog.value,
      database: currentDatabase.value,
      limit: currentLimit.value
    }

    localStorage.setItem(storageKey, JSON.stringify(dataToStore))
    console.log(`已保存到localStorage: ${storageKey}`, dataToStore)

  } catch (error) {
    console.error('保存到localStorage失败:', error)
  }
}


/**
 * 智能初始化标签页数据
 * 优先从后端加载缓存的tab内容，如果没有则加载最新笔记
 */
const initializeTabsFromBackend = async () => {
  if (!props.dataSourceId) {
    return
  }
  try {
    // 1. 从localStorage获取缓存的tab数据
    const savedData = loadTabsFromLocalStorage()
    console.log('从localStorage加载tab数据:', savedData)

    let cachedTabIds: string[] = []
    if (savedData && savedData.tabs.length > 0) {
      cachedTabIds = savedData.tabs
        .filter(tab => tab.id.startsWith('note-')) // 只获取笔记类型的tab
        .map(tab => tab.id)
    }
    console.log('cachedTabIds:',cachedTabIds)
    if (cachedTabIds.length > 0) {
      // 2. 如果有缓存的tab ID列表，批量请求后端获取内容
      console.log('从缓存的tab ID列表加载笔记:', cachedTabIds)
      const { data, error } = await getNotesByTabIds(cachedTabIds, Number(props.dataSourceId))
      if (error){
        window.$message?.error(error.message)
        return
      }
      const notes = data || []

      if (notes.length > 0) {
        // 3. 根据后端返回的数据创建tab
        const validTabs: TabItem[] = notes.map(note => ({
          id: note.tabId,
          title: note.title,
          content: note.content,
          isActive: false
        }))

        // 4. 直接用有效的tab ID重设localStorage
        const validTabIds = validTabs.map(tab => tab.id)
        resetLocalStorageWithValidTabs(validTabIds)
        console.log('成功重设缓存:', loadTabsFromLocalStorage())
        // 5. 设置活跃tab
        let activeTabId = validTabs[0]?.id
        if (savedData?.activeTabId && validTabIds.includes(savedData.activeTabId)) {
          activeTabId = savedData.activeTabId
        }
        // 6. 更新组件状态
        emit('update:tabs', validTabs)
        emit('update:activeTab', activeTabId)

        console.log(`成功加载 ${validTabs.length} 个缓存的笔记tab`)
        return
      }
    }

    // 7. 如果没有有效的缓存tab或后端没有返回数据，则加载最新笔记
    console.log('没有有效的缓存tab，加载最新笔记')
    await loadLatestNoteAsTab()

  } catch (error) {
    console.error('初始化tab失败:', error)
    // 出错时创建一个空的默认tab
    await createDefaultTab()
  }
}

/**
 * 加载最新笔记作为tab
 */
const loadLatestNoteAsTab = async () => {
  try {
    const response = await getLatestNote(Number(props.dataSourceId))
    const latestNote = response.data
    // console.log("latestNote:",latestNote)
    if (latestNote) {
      const newTab: TabItem = {
        id: latestNote.tabId,
        title: latestNote.title,
        content: latestNote.content,
        isActive: true
      }
      console.log("newTab:",newTab)
      emit('update:tabs', [newTab])
      emit('update:activeTab', newTab.id)
      // console.log('成功加载最新笔记作为tab')
    } else {
      // 如果没有最新笔记，创建默认空tab
      await createDefaultTab()
    }
  } catch (error) {
    console.error('加载最新笔记失败:', error)
    await createDefaultTab()
  }
}

/**
 * 创建默认空tab
 */
const createDefaultTab = async () => {
  const defaultTab: TabItem = {
    id: generateTabId(),
    title: generateTimeTitle(),
    content: '',
    isActive: true
  }

  emit('update:tabs', [defaultTab])
  emit('update:activeTab', defaultTab.id)
  console.log('创建默认空tab')
}

/**
 * 从localStorage加载UI状态（不包含tab内容）
 */
const loadUIStateFromLocalStorage = () => {
  try {
    const savedData = loadTabsFromLocalStorage()

    if (savedData) {
      // 从新的存储结构中加载catalog和limit
      if (savedData.catalog && catalogListOptions.value?.some(option => option.value === savedData.catalog)) {
        emit('update:selected-catalog', savedData.catalog)
      }

      if (savedData.limit && typeof savedData.limit === 'number' && !isNaN(savedData.limit)) {
        emit('update:limit', savedData.limit)
      }
    }
  } catch (error) {
    console.error('从localStorage加载UI状态失败:', error)
  }
}

const handleCatalogCommand = async (command: string) => {
  currentCatalog.value = command
  emit('update:selected-catalog', command)

  // 清空当前database选择
  currentDatabase.value = ''
  databaseListOptions.value = []

  // 如果选择了catalog，自动查询database列表
  if (command && props.dataSourceId) {
    await initDatabaseList(command, props.dataSourceId);
  }

  // 保存到本地存储
  saveTabsToLocalStorage()
}
// 切换查询历史显示/隐藏函数
const toggleQueryHistory = () => {
  emit('toggle-history')
}

// ==================== 监听器和生命周期 ====================
// 监听activeTab变化，更新编辑器内容
watch(() => props.activeTab, () => {
  nextTick(() => {
    if (vabEditorRef.value) {
      vabEditorRef.value.setValue(currentTabContent.value)
      vabEditorRef.value.focus()
    }
  })
})

// 监听selectedCatalog变化
watch([() => props.selectedCatalog, () => props.dataSourceId], ([newCatalog, newDataSourceId], [oldCatalog, oldDataSourceId]) => {
  if (newCatalog) {
    currentCatalog.value = newCatalog
  }
  if (newCatalog && newDataSourceId) {
    // 如果catalog发生了变化，清空当前database选择
    if (newCatalog !== oldCatalog) {
      currentDatabase.value = ''
      databaseListOptions.value = []
    }
    console.log("开始初始化数据库列表:", newCatalog, newDataSourceId)
    initDatabaseList(newCatalog, newDataSourceId)
  }
}, { immediate: true })

// 监听历史笔记弹窗关闭
watch(() => historyDialogVisible.value, (visible) => {
  // 弹窗关闭时的处理逻辑可以在这里添加
})

/**
 * 初始化数据库列表
 * @param catalog 选中的Catalog
 * @param dataSourceId 数据源ID
 */
const initDatabaseList = async (catalog: string, dataSourceId: string) => {
  console.log('开始初始化database')
  if (!catalog || !dataSourceId) return;

  try {
    console.log('初始化数据库列表, dataSourceId:', dataSourceId, 'catalog:', catalog);
    const { data, error } = await getDatabaseNameList(dataSourceId, catalog);

    if (error) {
      console.error('获取数据库列表失败:', error);
      window.$message?.error(`获取数据库列表失败: ${error.message}`);
      return;
    }

    console.log('获取到的数据库列表:', data);

    if (data && data.length > 0) {
      // 转换为下拉选项格式
      databaseListOptions.value = data.filter(dbName => dbName !== '_statistics_').map(dbName => ({
        label: dbName,
        value: dbName
      }));

      console.log('转换后的数据库选项:', databaseListOptions.value);

      // 默认选中第一个database，如果没有已选中的database
      if (!currentDatabase.value) {
        currentDatabase.value = databaseListOptions.value[0].value;
        emit('update:selected-database', currentDatabase.value);
        console.log('默认选中的数据库:', currentDatabase.value);
      }
    } else {
      console.warn('获取到的数据库列表为空');
    }
  } catch (error) {
    console.error('获取数据库列表失败:', error);
    window.$message?.error('获取数据库列表失败');
  }
};

// 组件挂载
onMounted(() => {
  // VabEditor组件会自动初始化
  // 加载UI状态（catalog、limit等）
  loadUIStateFromLocalStorage()
  // 添加页面卸载事件监听器，保存编辑器内容
  window.addEventListener('beforeunload', saveTabsToLocalStorage)
  console.log("selectedCatalog:",props.selectedCatalog)
  console.log("dataSourceId:",props.dataSourceId)
  // 如果已有selectedCatalog和dataSourceId，初始化数据库列表
  if (props.selectedCatalog && props.dataSourceId) {
    initDatabaseList(props.selectedCatalog, props.dataSourceId)
  }
})

// 监听数据源变化，智能初始化标签页
watch(() => props.dataSourceId, (newDataSourceId, oldDataSourceId) => {
  // 确保用户ID和数据源ID都存在才进行初始化
  if (newDataSourceId && newDataSourceId !== oldDataSourceId) {
    console.log('开始初始化标签页，数据源ID:', newDataSourceId)
    // 延迟初始化，确保catalog已经设置
    nextTick(() => {
      initializeTabsFromBackend()
    })
  } else {
    console.warn('数据源ID尚未设置，等待数据源选择后再初始化标签页')
  }
}, { immediate: true })

// 组件卸载
onBeforeUnmount(() => {
  // 保存编辑器内容到localStorage
  saveTabsToLocalStorage()
  // 移除页面卸载事件监听器
  window.removeEventListener('beforeunload', saveTabsToLocalStorage)
})

// 暴露组件属性和方法，供父组件访问
defineExpose({
  executing,
  executeSql,
  stopExecution,
  formatSql
})
</script>

<style lang="scss" scoped>
.dataworks-sql-editor {
  display: flex;
  flex-direction: column;
  height: 100%;
  width: 100%;
  background: #ffffff;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

// 编辑器主体容器
.editor-main-container {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  position: relative;
  height: calc(100% - 84px); /* 减去标签页和工具栏的高度 */

  /* 确保编辑器内容区域正确显示 */
  :deep(.vab-editor) {
    height: 100%;
    display: flex;
    flex-direction: column;

    .editor-container {
      flex: 1;
      min-height: 0;
      position: relative;
      overflow: hidden;
    }

    .cm-editor {
      height: 100% !important;
    }
  }
}

// 标签页区域
.editor-tabs-container {
  background: #f9f9f9;
  border-bottom: 1px solid #eaeaea;
  padding: 8px 8px 0;

  .tabs-wrapper {
    display: flex;
    overflow-x: auto;
    white-space: nowrap;
    scrollbar-width: thin;

    &::-webkit-scrollbar {
      height: 3px;
    }

    &::-webkit-scrollbar-thumb {
      background-color: rgba(0, 0, 0, 0.1);
      border-radius: 3px;
    }

    .tab-item {
      display: flex;
      align-items: center;
      padding: 0 12px;
      height: 36px;
      background: transparent;
      border: none;
      margin-right: 4px;
      border-top-left-radius: 6px;
      border-top-right-radius: 6px;
      cursor: pointer;
      user-select: none;
      position: relative;
      transition: all 0.2s ease;

      &:hover {
        background: rgba(0, 0, 0, 0.03);
      }

      &.active {
        background: #ffffff;
        box-shadow: 0 -2px 6px rgba(0, 0, 0, 0.03);

        &::after {
          content: '';
          position: absolute;
          bottom: 0;
          left: 0;
          right: 0;
          height: 2px;
          background: #1890ff;
          border-radius: 2px 2px 0 0;
        }
      }

      .tab-icon {
        font-size: 10px;
        color: #1890ff;
        margin-right: 8px;
        background: rgba(24, 144, 255, 0.08);
        padding: 1px 4px;
        border-radius: 3px;
        display: flex;
        align-items: center;
        justify-content: center;
        height: 16px;
        font-weight: 500;
      }

      .tab-title {
        font-size: 13px;
        max-width: 140px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        display: flex;
        align-items: center;
        height: 100%;
        color: #606060;
        letter-spacing: 0.2px;

        &:hover {
          color: #1890ff;
        }
      }

      &.active .tab-title {
        color: #1890ff;
        font-weight: 500;
      }

      .tab-title-input {
        font-size: 13px;
        width: 140px;
        height: 24px;
        border: 1px solid #1890ff;
        border-radius: 4px;
        padding: 0 6px;
        outline: none;
        background: #fff;
        margin: auto 0;
        box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.1);
      }

      .tab-close {
        margin-left: 8px;
        font-size: 14px;
        color: #bbb;
        opacity: 0.6;
        transition: all 0.2s;
        border-radius: 50%;
        width: 16px;
        height: 16px;
        display: flex;
        align-items: center;
        justify-content: center;

        &:hover {
          color: #f56c6c;
          background: rgba(245, 108, 108, 0.1);
          opacity: 1;
        }
      }
    }

    .tab-add {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 32px;
      height: 36px;
      cursor: pointer;
      color: #909090;
      border-radius: 6px;
      transition: all 0.2s;

      &:hover {
        color: #1890ff;
        background: rgba(24, 144, 255, 0.05);
      }
    }
  }
}

// 工具栏区域
.editor-toolbar-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 16px;
  height: 48px;
  background: #fafafa;
  border-bottom: 1px solid #e8e8e8;
  position: relative; /* 确保定位正确 */
  z-index: 10; /* 确保按钮不被其他元素覆盖 */
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 100%; /* 确保高度占满 */
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 10px;

  .catalog-select-box, .limit-select-box {
    display: flex;
    align-items: center;
    background: #ffffff;
    border-radius: 4px;
    padding: 0 10px;
    height: 32px;
    cursor: pointer;
    user-select: none;
    font-size: 13px;
    color: #606266;
    border: 1px solid #e4e7ed;
    box-sizing: border-box;

    &:hover {
      background: #f5f7fa;
    }

    .catalog-select-label,.database-select-label, .limit-select-label {
      flex: 1;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      line-height: 30px; /* 32px高度减去边框2px */
      display: flex;
      align-items: center;
    }

    .limit-keyword {
      color: #1890ff;
      font-weight: 600;
      margin-right: 3px;
    }

    .el-icon--right {
      margin-left: 5px;
      font-size: 12px;
    }
  }

  .limit-select-box {
    width: 108px;
    padding: 0 10px;
  }

  .catalog-select-box {
    width: 180px;
    font-size: 14px;

    .catalog-select-label {
      font-weight: 500;
    }
  }

  .catalog-dropdown-menu, .limit-dropdown-menu {
    min-width: 150px;

    .is-active {
      color: var(--el-color-primary);
      font-weight: bold;
    }
  }
}

// 图标按钮样式
.icon-button {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 32px;
  cursor: pointer;
  transition: all 0.2s ease;
  position: relative;
  border: 1px solid transparent;
  background: #ffffff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  padding: 0 10px;
  min-width: 32px;

  .el-icon {
    font-size: 16px;
    transition: all 0.2s ease;
  }

  .button-text {
    font-size: 12px;
    font-weight: 500;
    margin-left: 6px;
    transition: all 0.2s ease;
    white-space: nowrap;
  }

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
  }

  &.disabled {
    opacity: 0.5;
    cursor: not-allowed;
    background: #f5f5f5;

    &:hover {
      transform: none;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
    }
  }

  &.active {
    background: linear-gradient(135deg, #ff6b6b 0%, #ee5a52 100%);
    color: white;
    border-color: #ff6b6b;

    .el-icon, .button-text {
      color: white;
    }

    &:hover {
      background: linear-gradient(135deg, #ff7979 0%, #f55a4e 100%);
      box-shadow: 0 3px 12px rgba(255, 107, 107, 0.3);
    }
  }

  // 运行按钮保持圆角矩形
  &.run-button {
    border-radius: 6px;
  }

  // 其他按钮使用圆形
  &.stop-icon,
  &.save-button,
  &.format-button,
  &.history-button {
    border-radius: 50%;
    width: 26x;
    height: 26px;
    padding: 0;
    min-width: 26px;
  }
}

// 运行按钮特殊样式
.run-button {
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  border-color: #1890ff;
  color: white;
  padding: 0 14px;

  .el-icon {
    color: #ffffff;
    margin-right: 6px;
  }

  .button-text {
    color: #ffffff;
    font-size: 12px;
    font-weight: 500;
  }

  &:hover {
    background: linear-gradient(135deg, #40a9ff 0%, #1890ff 100%);
    box-shadow: 0 3px 12px rgba(24, 144, 255, 0.3);
  }

  &.disabled {
    background: #d9d9d9;
    border-color: #d9d9d9;

    .el-icon, .button-text {
      color: #ffffff;
    }

    &:hover {
      background: #d9d9d9;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
    }
  }
}

// 停止按钮样式
.stop-icon {
  background: #ffffff;
  border-color: #ff4d4f;

  .el-icon {
    color: #ff4d4f;
  }

  &:hover {
    background: #ff4d4f;

    .el-icon {
      color: #ffffff;
    }
  }

  &.disabled {
    border-color: #d9d9d9;

    .el-icon {
      color: #d9d9d9;
    }

    &:hover {
      background: #ffffff;

      .el-icon {
        color: #d9d9d9;
      }
    }
  }
}

// 保存按钮样式
.save-button {
  background: #ffffff;
  border-color: #52c41a;

  .el-icon {
    color: #52c41a;
  }

  .button-text {
    color: #52c41a;
  }

  &:hover {
    background: #52c41a;

    .el-icon, .button-text {
      color: #ffffff;
    }
  }

  &.disabled {
    border-color: #d9d9d9;

    .el-icon, .button-text {
      color: #d9d9d9;
    }

    &:hover {
      background: #ffffff;

      .el-icon, .button-text {
        color: #d9d9d9;
      }
    }
  }
}

// 格式化按钮样式
.format-button {
  background: #ffffff;
  border-color: #722ed1;

  .el-icon {
    color: #722ed1;
  }

  .button-text {
    color: #722ed1;
  }

  &:hover {
    background: #722ed1;

    .el-icon, .button-text {
      color: #ffffff;
    }
  }
}

// 历史按钮样式
.history-button {
  background: #ffffff;
  border-color: #fa8c16;

  .el-icon {
    color: #fa8c16;
  }

  .button-text {
    color: #fa8c16;
  }

  &:hover {
    background: #fa8c16;

    .el-icon, .button-text {
      color: #ffffff;
    }
  }

  &.active {
    background: linear-gradient(135deg, #fa8c16 0%, #d46b08 100%);
    border-color: #fa8c16;

    .el-icon, .button-text {
      color: white;
    }

    &:hover {
      background: linear-gradient(135deg, #ffa940 0%, #fa8c16 100%);
      box-shadow: 0 3px 12px rgba(250, 140, 22, 0.3);
    }
  }
}

// 目录选择器样式
.catalog-select-box {
  display: flex;
  align-items: center;
  background: #ffffff;
  border-radius: 4px;
  padding: 0 10px;
  height: 32px;
  cursor: pointer;
  user-select: none;
  font-size: 14px;
  color: #606266;
  width: 180px;
  border: 1px solid #e4e7ed;
  box-sizing: border-box;

  &:hover {
    background: #f5f7fa;
  }

  .catalog-select-label {
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    line-height: 30px; /* 32px高度减去边框2px */
    display: flex;
    align-items: center;
    font-weight: 500;
  }

  .el-icon--right {
    margin-left: 5px;
    font-size: 12px;
  }
}

// 设置下拉菜单选中项样式
:deep(.el-dropdown-menu__item.is-active) {
  color: #1890ff;
  font-weight: 500;
  background-color: #e6f7ff;
}
</style>

<style>
/* 全局样式，确保下拉菜单在下方展开 */
.catalog-select-dropdown {
  margin-top: 4px !important;
}

.el-dropdown__popper {
  transform-origin: center top !important;
}

/* 增加下拉菜单样式 */
.catalog-dropdown-menu {
  min-width: 180px !important;
  padding: 8px 0 !important;
  max-height: 400px !important;
  overflow-y: auto !important;
}

.catalog-dropdown-menu .el-dropdown-menu__item {
  font-size: 15px !important;
  line-height: 36px !important;
  height: 36px !important;
  padding: 0 16px !important;
  margin-bottom: 4px !important;
}

/* 自定义tooltip样式 */
.el-tooltip__popper.is-light {
  border: 1px solid #e4e7ed !important;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1) !important;
  font-size: 14px !important;
  font-weight: 500 !important;
}
</style>
