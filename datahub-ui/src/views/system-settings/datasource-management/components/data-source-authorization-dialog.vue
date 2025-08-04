<template>
  <ElDialog
    v-model="dialogVisible"
    width="800px"
    class="authorization-dialog"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    destroy-on-close
    draggable
  >
    <template #header>
      <div class="dialog-header">
        <div class="header-icon">
          <ElIcon><Lock /></ElIcon>
        </div>
        <div class="header-content">
          <h3 class="header-title">数据源授权</h3>
          <p class="header-subtitle">管理用户对 "{{ dataSourceName }}" 数据源的访问权限</p>
        </div>
      </div>
    </template>

    <div class="dialog-body">
      <div v-loading="loading" class="transfer-container">
        <UserTransfer
          v-model="selectedUserIds"
          :user-list="allUsers"
          @change="handleTransferChange"
        />
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <ElButton @click="handleCancel">取消</ElButton>
        <ElButton 
          type="primary" 
          :loading="saveLoading"
          @click="handleSave"
        >
          保存授权
        </ElButton>
      </div>
    </template>
  </ElDialog>
</template>

<script setup lang="ts">
import { Lock } from '@element-plus/icons-vue';
import { computed, ref, watch } from 'vue';
import UserTransfer from './user-transfer.vue';
import { getAuthUsers, getUnAuthedUsers, saveDataSourceAuthorization } from '@/service/api/datasource';

interface User {
  id: number | string;
  name: string;
  roleId?: number;
}

const props = defineProps<{
  visible: boolean;
  dataSourceId?: number | string;
  dataSourceName?: string;
}>();

const emits = defineEmits<{
  'update:visible': [value: boolean];
  'success': [];
}>();

const dialogVisible = computed({
  get: () => props.visible,
  set: (value) => emits('update:visible', value)
});

const loading = ref(false);
const saveLoading = ref(false);
const allUsers = ref<User[]>([]);
const authorizedUsers = ref<User[]>([]);
const selectedUserIds = ref<(string | number)[]>([]);
const originalSelectedIds = ref<(string | number)[]>([]);

// 监听数据源变化，重新加载用户数据
watch(
  () => props.dataSourceId,
  (newId) => {
    if (newId && props.visible) {
      loadUsers();
    }
  },
  { immediate: true }
);

// 监听弹窗显示状态
watch(
  () => props.visible,
  (visible) => {
    if (visible && props.dataSourceId) {
      loadUsers();
    }
  }
);

const loadUsers = async () => {
  if (!props.dataSourceId) return;

  loading.value = true;
  
  try {
    // 并行加载未授权用户和已授权用户
    const [unAuthedUsersRes, authedUsersRes] = await Promise.all([
      getUnAuthedUsers({ dataSourceId: props.dataSourceId }),
      getAuthUsers({ dataSourceId: props.dataSourceId })
    ]);

    // 处理未授权用户列表
    const unAuthedUsers = (unAuthedUsersRes.data || []).map((user: any) => ({
      id: user.id || user.userId,
      name: user.name || user.userName || user.username || `用户${user.id || user.userId}`,
      roleId: user.roleId
    }));

    // 处理已授权用户列表  
    const authedUsers = (authedUsersRes.data || []).map((user: any) => ({
      id: user.id || user.userId,
      name: user.name || user.userName || user.username || `用户${user.id || user.userId}`,
      roleId: user.roleId
    }));

    // 合并所有用户作为可选列表
    allUsers.value = [...unAuthedUsers, ...authedUsers];
    
    // 设置已授权用户ID列表，包括roleId为1的用户（管理员默认授权）
    const authorizedUserIds = authedUsers.map((user: User) => user.id);
    const adminUserIds = allUsers.value.filter(user => user.roleId === 1).map(user => user.id);
    
    // 合并已授权用户和管理员用户
    const allSelectedIds = [...new Set([...authorizedUserIds, ...adminUserIds])];
    selectedUserIds.value = allSelectedIds;
    originalSelectedIds.value = [...allSelectedIds];
    
    console.log('数据加载完成 - 详细信息:', {
      allUsers: allUsers.value,
      selectedUserIds: selectedUserIds.value,
      adminUserIds,
      authorizedUserIds
    });
  } catch (error) {
    console.error('加载用户数据失败:', error);
    window.$message?.error('加载用户数据失败');
  } finally {
    loading.value = false;
  }
};

const handleTransferChange = (value: (string | number)[], direction: string, movedKeys: (string | number)[]) => {
  // 确保管理员用户（roleId为1）始终在选中状态
  const adminUserIds = allUsers.value.filter(user => user.roleId === 1).map(user => user.id);
  
  // 如果试图移除管理员用户，则自动加回来
  const finalValue = [...new Set([...value, ...adminUserIds])];
  
  // 如果最终值与当前值不同，更新selectedUserIds
  if (JSON.stringify(finalValue.sort()) !== JSON.stringify(value.sort())) {
    selectedUserIds.value = finalValue;
  }
  
  console.log('授权变化:', { value, direction, movedKeys, finalValue });
};

const handleCancel = () => {
  // 重置选择状态
  selectedUserIds.value = [...originalSelectedIds.value];
  dialogVisible.value = false;
};

const handleSave = async () => {
  if (!props.dataSourceId) return;

  saveLoading.value = true;
  
  try {
    // 确保管理员用户（roleId为1）始终包含在授权列表中
    const adminUserIds = allUsers.value.filter(user => user.roleId === 1).map(user => user.id);
    const finalUserIds = [...new Set([...selectedUserIds.value, ...adminUserIds])];
    
    const saveData = {
      dataSourceId: Number(props.dataSourceId),
      userIds: finalUserIds.map((id: number | string) => Number(id))
    };
    
    const { data } = await saveDataSourceAuthorization(saveData);
    
    if (data) {
      emits('success');
      dialogVisible.value = false;
    } else {
      window.$message?.error('保存授权配置失败');
    }
  } catch (error) {
    window.$message?.error('保存授权配置失败');
  } finally {
    saveLoading.value = false;
  }
};
</script>

<style lang="scss" scoped>
// 弹窗头部样式
:deep(.el-dialog__header) {
  background: linear-gradient(135deg, #f8fafe 0%, #f2f5fc 100%);
  border-bottom: 1px solid #e8ecf2;
  border-radius: 8px 8px 0 0;
  padding: 20px 24px;
  margin: 0;
}

.dialog-header {
  display: flex;
  align-items: center;
  gap: 16px;

  .header-icon {
    width: 48px;
    height: 48px;
    background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 20px;
    flex-shrink: 0;
    box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
  }

  .header-content {
    flex: 1;

    .header-title {
      margin: 0 0 4px 0;
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      line-height: 1.4;
    }

    .header-subtitle {
      margin: 0;
      font-size: 14px;
      color: #606266;
      line-height: 1.4;
    }
  }
}

// 弹窗内容区域样式
:deep(.el-dialog__body) {
  background: #ffffff;
}

// 弹窗底部样式
:deep(.el-dialog__footer) {
  background: #fafbfc;
  border-top: 1px solid #e8ecf2;
  border-radius: 0 0 8px 8px;
  padding: 16px 24px;
}

// 关闭按钮样式
:deep(.el-dialog__headerbtn) {
  .el-dialog__close {
    color: #606266;
    font-size: 18px;
    
    &:hover {
      color: #409eff;
    }
  }
}

.dialog-body {
  padding: 20px 24px;

  .transfer-container {
    min-height: 300px;
    display: flex;
    justify-content: center;
    align-items: flex-start;
    width: 100%;
    
    :deep(.el-transfer) {
      .el-transfer-panel {
        border: 1px solid #ebeef5;
        border-radius: 6px;
        
        .el-transfer-panel__header {
          background: #f8f9fa;
          border-bottom: 1px solid #ebeef5;
          padding: 12px 15px;
          
          .el-transfer-panel__header-left {
            font-weight: 500;
          }
        }
        
        .el-transfer-panel__body {
          padding: 10px 0;
        }
        
        .el-transfer-panel__list {
          .el-transfer-panel__item {
            padding: 8px 15px;
            
            &:hover {
              background: #f5f7fa;
            }
            
            .el-transfer-panel__item-label {
              font-size: 14px;
              padding-left: 8px;
            }
          }
        }
      }
      
      .el-transfer__buttons {
        padding: 0 20px;
        
        .el-button {
          display: block;
          margin: 0 0 10px 0;
          
          &:last-child {
            margin-bottom: 0;
          }
        }
      }
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin: 0;
}

// 按钮样式
:deep(.el-button) {
  border-radius: 6px;
  font-weight: 500;
  padding: 10px 20px;
  
  &.el-button--primary {
    background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
    border: none;
    
    &:hover {
      opacity: 0.9;
      transform: translateY(-1px);
      box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
    }
  }
}
</style> 