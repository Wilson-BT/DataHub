<template>
  <el-transfer
    v-model="selectedUsers"
    :data="transferData"
    filterable
    filter-placeholder="搜索用户"
    :titles="['未授权用户', '已授权用户']"
    :format="{
      noChecked: '${total}',
      hasChecked: '${checked}/${total}',
    }"
    class="user-transfer"
    @change="handleChange"
  >
    <template #default="{ option }">
      <div class="user-item">
        <span class="user-avatar">{{ option.label.slice(0, 1) }}</span>
        <span class="user-name">
          {{ option.label }}
          <span v-if="getUserByKey(option.key)?.roleId === 1" class="admin-tag">管理员</span>
        </span>
      </div>
    </template>
  </el-transfer>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface User {
  id: number | string
  name: string
  roleId?: number
}

interface TransferOption {
  key: number | string
  label: string
  disabled?: boolean
}

const props = defineProps<{
  modelValue: (number | string)[]
  userList: User[]
}>()

const emits = defineEmits<{
  'update:modelValue': [value: (number | string)[]]
  change: [value: (number | string)[], direction: string, movedKeys: (number | string)[]]
}>()

const selectedUsers = computed({
  get: () => props.modelValue,
  set: (value) => emits('update:modelValue', value)
})

const transferData = computed<TransferOption[]>(() => {
  const data = props.userList.map(user => {
    const option = {
      key: user.id,
      label: user.name,
      disabled: user.roleId === 1 // roleId为1的用户（管理员）不可操作
    }
    if (user.roleId === 1) {
      console.log('管理员用户设置:', user, '→', option)
    }
    return option
  })
  console.log('Transfer数据:', { 
    userList: props.userList, 
    transferData: data,
    selectedUsers: props.modelValue 
  })
  return data
})

// 根据key获取用户信息
const getUserByKey = (key: number | string): User | undefined => {
  return props.userList.find(user => user.id === key)
}

const handleChange = (value: (number | string)[], direction: string, movedKeys: (number | string)[]) => {
  emits('change', value, direction, movedKeys)
}
</script>

<style scoped>
/* 穿梭框主容器样式 */
.user-transfer {
  width: 680px;
  max-width: 100%;
}

/* 穿梭框面板样式 */
.user-transfer :deep(.el-transfer-panel) {
  width: 300px;
  height: 100%;
}

.user-transfer :deep(.el-transfer-panel__body) {
  height: 400px;
}

/* 搜索过滤器样式 */
.user-transfer :deep(.el-transfer-panel__filter) {
  padding: 15px;
  box-sizing: border-box;
}

.user-transfer :deep(.el-transfer-panel__filter .el-input) {
  width: 100%;
}

.user-transfer :deep(.el-transfer-panel__filter .el-input__inner) {
  caret-color: #409eff;
}

.user-transfer :deep(.el-transfer-panel__filter .el-input__inner):focus {
  caret-color: #409eff;
}

/* 穿梭框项目样式 */
.user-transfer :deep(.el-transfer-panel__item) {
  height: 44px !important;
  display: block !important;
  padding: 0 !important;
  margin: 0 !important;
  border: none !important;
  box-sizing: border-box !important;
  line-height: 44px !important;
}

/* 复选框基础样式 */
.user-transfer :deep(.el-checkbox) {
  width: 100% !important;
  height: 44px !important;
  display: block !important;
  margin: 0 !important;
  padding: 0 15px !important;
  line-height: 44px !important;
  box-sizing: border-box !important;
}

.user-transfer :deep(.el-checkbox__input) {
  display: inline-block !important;
  margin-right: 8px !important;
  vertical-align: middle !important;
  position: relative !important;
  top: 0 !important;
}

.user-transfer :deep(.el-checkbox__inner) {
  width: 16px !important;
  height: 16px !important;
  margin: 0 !important;
  vertical-align: middle !important;
  border-radius: 2px !important;
  border: 1px solid #DCDFE6 !important;
}

.user-transfer :deep(.el-checkbox__label) {
  display: inline-block !important;
  padding: 0 !important;
  margin: 0 !important;
  line-height: 44px !important;
  vertical-align: middle !important;
  overflow: hidden !important;
  text-overflow: ellipsis !important;
  white-space: nowrap !important;
  max-width: calc(100% - 40px) !important;
}

/* 复选框勾选标记样式 */
.user-transfer :deep(.el-checkbox__inner::after) {
  height: 8px !important;
  width: 3px !important;
  left: 5px !important;
  top: 2px !important;
}

/* 选中状态的复选框样式 */
.user-transfer :deep(.el-checkbox.is-checked .el-checkbox__inner::after) {
  transform: rotate(45deg) scaleY(1) !important;
  top: 2px !important;
  left: 5px !important;
  border-width: 1px !important;
}

/* 禁用状态的复选框样式（管理员用户） */
.user-transfer :deep(.el-checkbox.is-disabled) {
  opacity: 0.8;
}

.user-transfer :deep(.el-checkbox.is-disabled .el-checkbox__inner) {
  background-color: #409eff !important;
  border-color: #409eff !important;
  cursor: not-allowed;
}

.user-transfer :deep(.el-checkbox.is-disabled .el-checkbox__inner::after) {
  border-color: #ffffff !important;
  transform: rotate(45deg) scaleY(1) !important;
  top: 2px !important;
  left: 5px !important;
  height: 8px !important;
  width: 3px !important;
}

.user-transfer :deep(.el-checkbox.is-disabled .el-checkbox__label) {
  color: #606266 !important;
  cursor: not-allowed;
}

/* 用户项目样式 */
.user-item {
  display: inline-block;
  width: 100%;
  height: auto;
  padding: 0;
  margin: 0;
  box-sizing: border-box;
  vertical-align: middle;
}

.user-avatar {
  display: inline-block;
  width: 28px;
  height: 28px;
  margin-right: 8px;
  font-size: 12px;
  font-weight: 600;
  color: #ffffff;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  text-align: center;
  line-height: 28px;
  text-transform: uppercase;
  vertical-align: middle;
}

.user-name {
  display: inline-block;
  font-size: 14px;
  font-weight: normal;
  color: #303133;
  line-height: 1.2;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin: 0;
  padding: 0;
  vertical-align: middle;
  max-width: calc(100% - 40px);
}

.admin-tag {
  display: inline-block;
  margin-left: 6px;
  padding: 2px 6px;
  background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
  color: #ffffff;
  font-size: 10px;
  border-radius: 10px;
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;
  box-shadow: 0 1px 3px rgba(64, 158, 255, 0.3);
}

/* 穿梭框按钮样式 */
.user-transfer :deep(.el-transfer__buttons) {
  padding: 0 20px;
  position: relative !important;
}

.user-transfer :deep(.el-transfer__button) {
  display: block;
  margin: 0 auto 8px;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 14px;
  
  &:not(:disabled) {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-color: #667eea;
    color: #ffffff;
    
    &:hover {
      opacity: 0.9;
      transform: translateY(-1px);
      box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
    }
  }
}

/* 调整按钮顺序 */
.user-transfer :deep(.el-transfer__button:nth-child(1)) {
  transform: translateY(40px) !important; /* 第一个按钮（向左）向下移动 */
}

.user-transfer :deep(.el-transfer__button:nth-child(2)) {
  transform: translateY(-40px) !important; /* 第二个按钮（向右）向上移动 */
}
</style> 