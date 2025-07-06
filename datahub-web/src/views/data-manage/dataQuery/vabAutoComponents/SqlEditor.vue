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
        <div class="tab-add" @click="addNewTab" title="新建查询">
          <el-icon><Plus /></el-icon>
        </div>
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
        <div class="icon-button stop-icon" :class="{ disabled: !executing }" @click="stopExecution" title="停止">
          <el-icon><VideoPause /></el-icon>
        </div>
        <!-- 保存按钮 -->
        <div class="icon-button save-icon" @click="saveFile" title="保存">
          <el-icon><DocumentCopy /></el-icon>
        </div>
        <!-- 格式化SQL按钮 -->
        <div class="icon-button format-icon" @click="formatSql" title="格式化">
          <el-icon><Operation /></el-icon>
        </div>
        <!-- 查询历史按钮 -->
        <div 
          class="icon-button history-icon" 
          :class="{ 'active': showingHistory }" 
          @click="toggleQueryHistory" 
          :title="showingHistory ? '查询结果' : '查询历史'"
        >
          <el-icon><List /></el-icon>
        </div>
      </div>
      
      <!-- 工具栏右侧 - 目录选择器 -->
      <div class="toolbar-right">
        <!-- Catalog选择器 -->
        <el-tooltip
          content="CatalogName选择器"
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
      <VabEditor 
        ref="vabEditorRef"
        v-model="currentTabContent"
        language="sql"
        :show-status-bar="true"
        @cursor-position-change="onCursorPositionChange"
        @execute-sql="onExecuteSql"
        @change="handleEditorChange"
      />
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, watch, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { 
  Close, 
  Plus, 
  CaretRight, 
  DocumentCopy, 
  Operation,
  VideoPause,
  List,
  ArrowDown
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { format } from 'sql-formatter'
import VabEditor from '/@vab/components/VabEditor/index.vue'
/**
 * 标签页数据结构定义
 */
interface TabItem {
  id: string        // 标签页唯一ID
  title: string     // 标签页标题
  content: string   // SQL内容
  isActive: boolean // 是否激活
}

// ==================== 组件属性定义 ====================
const props = defineProps<{
  tabs: TabItem[]     // 标签页数组
  activeTab: string   // 当前激活的标签页ID
  catalogList?: { label: string; value: string }[] // Catalog列表
  selectedCatalog?: string // 当前选中的Catalog
  limit?: number      // 查询结果限制条数
  showingHistory?: boolean // 是否显示历史记录视图
}>()

// ==================== 组件事件定义 ====================
const emit = defineEmits<{
  'update:tabs': [tabs: TabItem[]]             // 更新标签页数组
  'update:activeTab': [activeTab: string]      // 更新当前激活的标签页
  'execute-sql': [sql: string, limit: number]  // 执行SQL，在父组件 data-manage/dataQuery/index.vue 中的 handleExecuteSql 方法接收
  'update:selected-catalog': [catalog: string] // 更新选中的Catalog
  'update:limit': [limit: number]              // 更新限制条数
  'toggle-history': []                         // 切换历史记录视图
}>()

// ==================== 响应式状态 ====================
// SQL执行状态
const executing = ref(false)
// 当前光标所在行
const currentLine = ref(1)
// 当前选中的catalog
const currentCatalog = computed({
  get: () => props.selectedCatalog || '',
  set: (value: string) => {
    emit('update:selected-catalog', value)
  }
})

// 查询结果限制条数
const currentLimit = computed({
  get: () => props.limit || 100,
  set: (value: number) => {
    emit('update:limit', value)
  }
})

// 限制条数选项
const limitOptions = [100, 500, 1000]

// catalog列表选项
const catalogListOptions = computed(() => {
  return props.catalogList 
})

// 标签重命名相关状态
const editingTabId = ref<string | null>(null)
const editingTabTitle = ref('')
const tabTitleInput = ref<HTMLInputElement | null>(null)

// 编辑器实例引用（用 ref 获取 defineExpose 方法）
const vabEditorRef = ref()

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
      const updatedTabs = props.tabs.map(tab => tab.id === props.activeTab ? { ...tab, content: value }: tab)
      emit('update:tabs', updatedTabs)
    }
  }
})

// 不再需要标签页计数器，使用时间戳生成标签页ID

/**
 * 生成唯一的标签页ID
 * @returns 基于时间戳的标签页ID
 */
const generateTabId = () => {
  return `tab-${Date.now()}`
}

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
  saveTabsToLocalStorage();
}

// ==================== 标签重命名相关方法 ====================
/**
 * 开始编辑标签标题
 * @param tabId 要编辑的标签ID
 */
const startEditing = (tabId: string) => {
  const tab = props.tabs.find(t => t.id === tabId)
  if (tab) {
    editingTabId.value = tabId
    editingTabTitle.value = tab.title
    
    // 使用nextTick确保DOM已更新后再聚焦输入框
    nextTick(() => {
      // 只在 tabTitleInput.value 是原生 input 元素时才聚焦和选中，防止类型错误
      const el = tabTitleInput.value
      if (el instanceof HTMLInputElement) {
        el.focus()
        el.select()
      }
    })
  }
}

/**
 * 保存标签标题
 */
const saveTabTitle = () => {
  if (editingTabId.value) {
    const newTitle = editingTabTitle.value.trim() || generateTimeTitle()
    
    const updatedTabs = props.tabs.map(tab => 
      tab.id === editingTabId.value 
        ? { ...tab, title: newTitle }
        : tab
    )
    
    emit('update:tabs', updatedTabs)
    editingTabId.value = null
    
    // 保存到本地存储
    saveTabsToLocalStorage();
  }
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
  saveTabsToLocalStorage();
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
  saveTabsToLocalStorage();
}

// 事件处理函数
const closeTab = (tabId: string) => {
  if (props.tabs.length <= 1) {
    ElMessage.warning('至少需要保留一个标签页')
    return
  }
  
  const tabIndex = props.tabs.findIndex(tab => tab.id === tabId)
  const updatedTabs = props.tabs.filter(tab => tab.id !== tabId)
  
  if (tabId === props.activeTab) {
    const newActiveIndex = Math.min(tabIndex, updatedTabs.length - 1)
    emit('update:activeTab', updatedTabs[newActiveIndex].id)
  }
  
  emit('update:tabs', updatedTabs)
  
  // 保存到本地存储
  saveTabsToLocalStorage();
}

/**
 * 获取当前编辑器中选中的文本
 * @returns 选中的文本，如果没有选中则返回空字符串
 */
const getSelectedText = () => {
  // 尝试从编辑器中获取选中文本
  if (vabEditorRef.value) {
    // 尝试使用 getSelectedText 方法
    const text = vabEditorRef.value.getSelectedText();
    console.log('从 getSelectedText 方法获取的文本:', text);
    return text || '';
  }
  
  console.log('未能获取选中的文本');
  return '';
}

const executeSql = async () => {
  if (executing.value) return
  
  // 直接在执行时获取选中文本
  const selectedSql = getSelectedText().trim();
  console.log('执行SQL前获取的选中文本:', selectedSql);
  
  // 获取要执行的SQL语句：如果有选中文本则使用选中文本，否则使用全部内容
  const sqlToExecute = selectedSql || currentTabContent.value.trim()
  
  if (!sqlToExecute) {
    $baseMessage('请输入SQL语句','warning','hey')
    return
  }
  
  executing.value = true
  try {
    // 如果有选中文本，显示提示
    if (selectedSql) {
      console.log('执行选中的SQL:', selectedSql);
      $baseMessage('正在执行选中的SQL','success','hey')
    } else {
      $baseMessage('正在执行全部SQL','success','hey')
    }
    
    // 注意：这里不再重置executing状态，而是由父组件在查询完成后负责重置
    emit('execute-sql', sqlToExecute, currentLimit.value)
  } catch (error) {
    console.error('SQL执行出错:', error)
  }
}

const formatSql = () => {
  if (!currentTabContent.value.trim()) {
    ElMessage.warning('没有可格式化的SQL语句')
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
    ElMessage.success('SQL格式化完成')
  } catch (error) {
    console.error('格式化错误:', error)
    ElMessage.error('SQL格式化失败，请检查语法')
  }
}

const stopExecution = () => {
  if (!executing.value) return
  
  executing.value = false
  ElMessage.success('已停止执行')
}

const saveFile = () => {
  ElMessage.info('保存功能开发中...')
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
 * 处理Catalog下拉菜单选择命令
 * @param command 选中的Catalog值
 */
const handleCatalogCommand = (command: string) => {
  currentCatalog.value = command
  
  // 保存到本地存储
  saveTabsToLocalStorage();
}

/**
 * 处理Limit下拉菜单选择命令
 * @param command 选中的Limit值
 */
const handleLimitCommand = (command: number) => {
  currentLimit.value = command
  
  // 保存到本地存储
  saveTabsToLocalStorage();
}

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
watch(() => props.selectedCatalog, (newCatalog) => {
  if (newCatalog) {
    currentCatalog.value = newCatalog
  }
})

// 组件挂载
onMounted(() => {
  // VabEditor组件会自动初始化
  
  // 从localStorage加载保存的标签页数据
  loadTabsFromLocalStorage();
  
  // 添加页面卸载事件监听器，保存编辑器内容
  window.addEventListener('beforeunload', saveTabsToLocalStorage);
})

// 组件卸载
onBeforeUnmount(() => {
  // VabEditor组件会自动清理
  
  // 保存编辑器内容到localStorage
  saveTabsToLocalStorage();
  
  // 移除页面卸载事件监听器
  window.removeEventListener('beforeunload', saveTabsToLocalStorage);
})

// 暴露组件属性和方法，供父组件访问
defineExpose({
  executing,
  executeSql,
  stopExecution,
  formatSql,

})

/**
 * 保存标签页数据到localStorage
 */
const saveTabsToLocalStorage = () => {
  try {
    // 保存标签页数据
    localStorage.setItem('datahub_sql_editor_tabs', JSON.stringify(props.tabs));
    // 保存当前活动标签页ID
    localStorage.setItem('datahub_sql_editor_active_tab', props.activeTab);
    // 保存当前选中的catalog
    if (currentCatalog.value) {
      localStorage.setItem('datahub_sql_editor_catalog', currentCatalog.value);
    }
    // 保存当前limit值
    localStorage.setItem('datahub_sql_editor_limit', currentLimit.value.toString());
  } catch (error) {
    console.error('保存编辑器内容到localStorage失败:', error);
  }
}

/**
 * 从localStorage加载标签页数据
 */
const loadTabsFromLocalStorage = () => {
  try {
    // 加载标签页数据
    // 从localStorage获取保存的标签页数据字符串
    const savedTabsStr = localStorage.getItem('datahub_sql_editor_tabs');
    if (savedTabsStr) {
      // 将JSON字符串解析为TabItem数组对象
      const savedTabs = JSON.parse(savedTabsStr) as TabItem[];
      // 验证解析后的数据是否为有效的标签页数组
      if (savedTabs && Array.isArray(savedTabs) && savedTabs.length > 0) {
        // 通过emit事件更新父组件中的标签页数据
        emit('update:tabs', savedTabs);
        
        // 从localStorage加载上次激活的标签页ID
        const savedActiveTab = localStorage.getItem('datahub_sql_editor_active_tab');
        // 确认该ID在当前标签页列表中存在，才进行激活
        if (savedActiveTab && savedTabs.some(tab => tab.id === savedActiveTab)) {
          // 通过emit事件更新父组件中的激活标签页
          emit('update:activeTab', savedActiveTab);
        }
      }
    }
    
    // 加载当前选中的catalog
    const savedCatalog = localStorage.getItem('datahub_sql_editor_catalog');
    if (savedCatalog && catalogListOptions.value?.some(option => option.value === savedCatalog)) {
      emit('update:selected-catalog', savedCatalog);
    }
    
    // 加载当前limit值
    const savedLimit = localStorage.getItem('datahub_sql_editor_limit');
    if (savedLimit && !isNaN(Number(savedLimit))) {
      emit('update:limit', Number(savedLimit));
    }
  } catch (error) {
    console.error('从localStorage加载编辑器内容失败:', error);
  }
}

// 切换查询历史显示/隐藏函数
const toggleQueryHistory = () => {
  emit('toggle-history')
}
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
    
    .catalog-select-label, .limit-select-label {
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
  width: 28px;
  height: 28px;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;

  .el-icon {
    font-size: 16px;
    font-weight: bold;
  }

  &:hover {
    transform: translateY(-1px);
  }

  &.disabled {
    opacity: 0.4;
    cursor: not-allowed;
    
    &:hover {
      transform: none;
    }
  }
  
  &.active {
    background: #f56c6c;
    color: white;
    border-radius: 4px;
    
    &:hover {
      background: #f78989;
    }
  }
}

// 运行按钮特殊样式
.run-button {
  background: #1890ff;
  border-radius: 4px;
  width: auto !important;
  padding: 0 12px;
  height: 28px;
  display: flex;
  align-items: center;
  
  .el-icon {
    color: #ffffff;
    margin-right: 4px;
  }
  
  .button-text {
    color: #ffffff;
    font-size: 12px;
    font-weight: 500;
  }
  
  .execution-mode {
    color: rgba(255, 255, 255, 0.8);
    font-size: 11px;
    margin-left: 4px;
    font-weight: normal;
    opacity: 0;
    transition: opacity 0.2s ease;
  }
  
  .execution-mode-active {
    opacity: 1;
  }
  
  &:hover {
    background: #40a9ff;
  }
  
  &.disabled {
    background: #d9d9d9;
    
    .el-icon, .button-text, .execution-mode {
      color: #ffffff;
    }
  }
}

.stop-icon {
  .el-icon {
    color: #333333;
  }
  
  &:hover .el-icon {
    color: #555555;
  }
  
  &.disabled .el-icon {
    color: #666666;
  }
  
  // 运行状态时暂停按钮：红色圆形背景，白色竖线
  &:not(.disabled) {
    .el-icon {
      background: #ff4d4f;
      color: #ffffff;
      border-radius: 50%;
      width: 20px;
      height: 20px;
      display: flex;
      align-items: center;
      justify-content: center;
    }
    
    &:hover .el-icon {
      background: #ff7875;
      color: #ffffff;
    }
  }
}

.save-icon {
  .el-icon {
    color: #000000 !important;
  }
  
  &:hover .el-icon {
    color: #333333 !important;
  }
}

.format-icon {
  .el-icon {
    color: #000000 !important;
  }
  
  &:hover .el-icon {
    color: #333333 !important;
  }
}

.more-icon {
  .el-icon {
    color: #000000 !important;
  }
  
  &:hover .el-icon {
    color: #333333 !important;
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