<template>
  <el-dialog
    v-model="dialogVisible"
    width="800px"
    class="authorization-dialog"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    :show-close="false"
    draggable
    destroy-on-close
  >
    <template #header>
      <div class="dialog-header">
        <div class="header-icon">
          <el-icon><Lock /></el-icon>
        </div>
        <div class="header-content">
          <h3 class="header-title">数据源授权</h3>
          <p class="header-subtitle">管理用户对数据源的访问权限</p>
        </div>
      </div>
    </template>

    <div class="dialog-body">
      <div v-loading="loading" class="transfer-container">
        <user-transfer
          v-model="selectedUserIds"
          :user-list="userList"
          @change="handleTransferChange"
        />
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel">取消</el-button>
        <el-button 
          type="primary" 
          :loading="saveLoading"
          @click="handleSave"
        >
          保存授权
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { computed, ref, watch } from 'vue'
import UserTransfer from './UserTransfer.vue'
import { getAuthUsers, getUnAuthedUsers, saveDataSourceAuthorization } from '/@/api/datasourceManagement'

interface User {
  id: number | string
  name: string
  roleId?: number
}

const props = defineProps<{
  visible: boolean
  dataSourceId?: number | string
  dataSourceName?: string
}>()

const emits = defineEmits<{
  'update:visible': [value: boolean]
  'success': []
}>()

const dialogVisible = computed({
  get: () => props.visible,
  set: (value) => emits('update:visible', value)
})

const loading = ref(false)
const saveLoading = ref(false)
const userList = ref<User[]>([])
const selectedUserIds = ref<(number | string)[]>([])
const originalSelectedIds = ref<(number | string)[]>([])

// 加载用户列表和已授权用户
const loadData = async () => {
  loading.value = true
  try {
    // 并行加载未授权用户和已授权用户
    const [unAuthedUsersRes, authedUsersRes] = await Promise.all([
      getUnAuthedUsers({ dataSourceId: props.dataSourceId }),
      getAuthUsers({ dataSourceId: props.dataSourceId })
    ])

    // 处理未授权用户列表
    const unAuthedUsers = (unAuthedUsersRes.data || []).map((user: any) => ({
      id: user.id || user.userId,
      name: user.name || user.userName || user.username || `用户${user.id || user.userId}`,
      roleId: user.roleId
    }))

    // 处理已授权用户列表  
    const authedUsers = (authedUsersRes.data || []).map((user: any) => ({
      id: user.id || user.userId,
      name: user.name || user.userName || user.username || `用户${user.id || user.userId}`,
      roleId: user.roleId
    }))

    // 合并所有用户作为可选列表
    userList.value = [...unAuthedUsers, ...authedUsers]
    
    // 设置已授权用户ID列表，包括roleId为1的用户（管理员默认授权）
    const authorizedUserIds = authedUsers.map((user: User) => user.id)
    const adminUserIds = userList.value.filter(user => user.roleId === 1).map(user => user.id)
    
    // 合并已授权用户和管理员用户
    const allSelectedIds = [...new Set([...authorizedUserIds, ...adminUserIds])]
    selectedUserIds.value = allSelectedIds
    originalSelectedIds.value = [...allSelectedIds]
    
    console.log('数据加载完成 - 详细信息:', {
      userList: userList.value,
      selectedUserIds: selectedUserIds.value,
      adminUserIds,
      authorizedUserIds
    })
  } catch (error) {
    console.error('加载授权数据失败:', error)
    ElMessage.error('加载数据失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 监听弹窗显示，加载数据（必须在loadData函数定义之后）
watch(() => props.visible, (visible) => {
  if (visible && props.dataSourceId) {
    loadData()
  }
}, { immediate: true })

// 穿梭框变化处理
const handleTransferChange = (value: (number | string)[], direction: string, movedKeys: (number | string)[]) => {
  // 确保管理员用户（roleId为1）始终在选中状态
  const adminUserIds = userList.value.filter(user => user.roleId === 1).map(user => user.id)
  
  // 如果试图移除管理员用户，则自动加回来
  const finalValue = [...new Set([...value, ...adminUserIds])]
  
  // 如果最终值与当前值不同，更新selectedUserIds
  if (JSON.stringify(finalValue.sort()) !== JSON.stringify(value.sort())) {
    selectedUserIds.value = finalValue
  }
  
  console.log('授权变化:', { value, direction, movedKeys, finalValue })
}

// 保存授权
const handleSave = async () => {
  saveLoading.value = true
  try {
    // 确保管理员用户（roleId为1）始终包含在授权列表中
    const adminUserIds = userList.value.filter(user => user.roleId === 1).map(user => user.id)
    const finalUserIds = [...new Set([...selectedUserIds.value, ...adminUserIds])]
    // finalUserIds 同一变成 Number 格式

    const saveData = {
      dataSourceId: Number(props.dataSourceId),
      userIds: finalUserIds.map((id: number | string) => Number(id))
    }
    
    await saveDataSourceAuthorization(saveData)
    $baseMessage('授权保存成功','success','hey')
    emits('success')
    handleCancel()
  } catch (error) {
    console.error('保存授权失败:', error)
    $baseMessage('授权保存失败','error','hey')
  } finally {
    saveLoading.value = false
  }
}

// 取消操作
const handleCancel = () => {
  // 重置选择状态
  selectedUserIds.value = [...originalSelectedIds.value]
  dialogVisible.value = false
}
</script>

<style scoped>
.authorization-dialog :deep(.el-dialog) {
  border-radius: 12px;
  overflow: hidden;
}

.authorization-dialog :deep(.el-dialog__header) {
  padding: 0;
  margin: 0;
  border-bottom: none;
}

.authorization-dialog :deep(.el-dialog__body) {
  padding: 0 24px 24px 24px;
}

.authorization-dialog :deep(.el-dialog__footer) {
  padding: 0 24px 24px 24px;
  border-top: 1px solid #ebeef5;
  margin-top: 20px;
}

.dialog-header {
  background: #f5f7fa;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  position: relative;
  color: #303133;
  cursor: move;
  user-select: none;
  border-bottom: 1px solid #ebeef5;
}

.header-icon {
  width: 48px;
  height: 48px;
  background: #e4e7ed;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #dcdfe6;
  flex-shrink: 0;
}

.header-icon .el-icon {
  font-size: 24px;
  color: #606266;
}

.header-content {
  flex: 1;
}

.header-title {
  margin: 0 0 4px 0;
  font-size: 20px;
  font-weight: 600;
  line-height: 1.2;
  color: #303133;
}

.header-subtitle {
  margin: 0;
  font-size: 14px;
  line-height: 1.4;
  color: #909399;
}



.dialog-body {
  padding-top: 40px;
}

.transfer-container {
  min-height: 400px;
  border-radius: 8px;
  border: 1px solid #ebeef5;
  padding: 16px 28px 16px 30px;
  background: #fafafa;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 20px;
}

.dialog-footer .el-button {
  padding: 10px 24px;
  border-radius: 6px;
  font-weight: 500;
  font-size: 14px;
}

.dialog-footer .el-button--primary {
  /* 使用Element Plus默认的primary颜色 */
}
</style> 