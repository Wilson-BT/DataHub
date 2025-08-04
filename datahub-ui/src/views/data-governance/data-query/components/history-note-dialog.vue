<template>
  <el-dialog
    v-model="dialogVisible"
    title="历史笔记"
    width="800px"
    :close-on-click-modal="false"
    destroy-on-close
  >
    <div class="history-dialog-content">
      <!-- 搜索框 -->
      <div class="search-box">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索笔记标题..."
          clearable
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>

      <!-- 历史笔记表格 -->
      <el-table
        :data="filteredNoteList"
        v-loading="loading"
        style="width: 100%"
        header-cell-class-name="table-header-cell"
      >
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column label="创建时间" width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.createTime">{{ row.createTime.replace(/"/g, '') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.updateTime">{{ row.updateTime.replace(/"/g, '') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button 
                type="danger" 
                size="small" 
                plain 
                @click.stop="handleDeleteNote(row)"
                :loading="row.deleting"
              >
                删除
              </el-button>
              <el-button 
                type="primary" 
                size="small" 
                @click.stop="handleApplyNote(row)"
              >
                应用
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页器 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalNotes"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
/* eslint-disable */
import { ref, computed, watch } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { getNoteHistory, deleteNote } from '@/service/api/data-query'

// 定义笔记项类型
interface NoteItem {
  id?: number
  title: string
  content: string
  dataSourceId: string
  tabId?: string
  createTime?: string
  updateTime?: string
  deleting?: boolean
}

// 组件属性定义
const props = defineProps<{
  visible: boolean
  dataSourceId: string
}>()

// 组件事件定义
const emit = defineEmits<{
  'update:visible': [visible: boolean]
  'apply-note': [note: NoteItem]
  'delete-note': [noteId: number]
}>()

// 响应式状态
const dialogVisible = computed({
  get: () => props.visible,
  set: (value) => emit('update:visible', value)
})
const loading = ref(false)
const noteList = ref<NoteItem[]>([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const totalNotes = ref(0)

// 过滤后的笔记列表
const filteredNoteList = computed(() => {
  if (!searchKeyword.value.trim()) {
    return noteList.value
  }

  const keyword = searchKeyword.value.toLowerCase()
  return noteList.value.filter(note =>
    note.title.toLowerCase().includes(keyword)
  )
})

// 加载历史笔记数据
const loadNoteHistory = async () => {
  if (!props.dataSourceId) {
    window.$message?.warning('请先选择数据源')
    return
  }

  loading.value = true
  // selectedNote.value = null

  try {
    const { data } = await getNoteHistory(Number(props.dataSourceId))
    noteList.value = data || []
    totalNotes.value = noteList.value.length
  } catch (error) {
    console.error('获取历史笔记失败:', error)
    window.$message?.error('获取历史笔记失败')
  } finally {
    loading.value = false
  }
}

// 处理选择笔记
// const handleSelectNote = (row: NoteItem) => {
//   selectedNote.value = row
// }

// 处理删除笔记
const handleDeleteNote = async (note: NoteItem) => {
  if (!note.id) return
  
  try {
    // 设置删除中状态  
    // 调用删除API
    const {error} = await deleteNote(note.id)
    
    // 从列表中移除
    if (!error){
        noteList.value = noteList.value.filter(item => item.id !== note.id)
        totalNotes.value = noteList.value.length
        
        window.$message?.success('笔记删除成功')
        // 通知父组件处理tab关闭逻辑
        emit('delete-note', note.tabId)
    } else {
      // 删除失败，恢复删除中状态
      window.$message?.error('删除笔记失败')
    }
  } catch (error) {
    console.error('删除笔记失败:', error)
    window.$message?.error('删除笔记失败')
  }
}

// 处理应用笔记
const handleApplyNote = async (note: NoteItem) => {
  if (!note.id) return
  
  try {
    // 获取完整的笔记内容
    // 发送应用事件
    emit('apply-note', note)
    dialogVisible.value = false
  } catch (error) {
    console.error('应用笔记失败:', error)
    window.$message?.error('应用笔记失败')
  }
}

// 处理分页大小变化
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
}

// 处理当前页变化
const handleCurrentChange = (page: number) => {
  currentPage.value = page
}

// 监听对话框可见性变化
watch(() => props.visible, (visible) => {
  if (visible) {
    loadNoteHistory()
    searchKeyword.value = ''
    // selectedNote.value = null
    currentPage.value = 1
  }
})
</script>

<style lang="scss" scoped>
.history-dialog-content {
  max-height: 600px;
  overflow-y: auto;
}

.search-box {
  margin-bottom: 16px;
}


.action-buttons {
  display: flex;
  justify-content: center;
  gap: 4px;
}

.pagination-container {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}


:deep(.el-dialog) {
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

:deep(.el-dialog__header) {
  border-bottom: 1px solid #e8e8e8;
  padding: 16px 20px;
  font-weight: bold;
}

:deep(.el-dialog__body) {
  padding: 20px;
}


:deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

:deep(.el-table__header-wrapper) {
  th {
    background-color: #f5f7fa;
    font-weight: 600;
    color: #606266;
  }
}

:deep(.table-header-cell) {
  background-color: #f5f7fa !important;
  color: #606266 !important;
}

:deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px #dcdfe6 inset;
  
  &:hover {
    box-shadow: 0 0 0 1px #c0c4cc inset;
  }
  
  &.is-focus {
    box-shadow: 0 0 0 1px var(--el-color-primary) inset;
  }
}
</style>