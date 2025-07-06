<template>
  <vab-dialog v-model="dialogFormVisible" append-to-body :title="title" width="500px" @close="close">
    <el-form ref="formRef" label-width="80px" :model="form" :rules="rules">
      <el-form-item label="用户编码" prop="userCode">
        <el-input v-model.trim="form.userCode" clearable :disabled="edit" />
      </el-form-item>
      <el-form-item label="用户名" prop="userName">
        <el-input v-model.trim="form.userName" clearable :disabled="edit" />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input v-model.trim="form.password" clearable type="password" />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model.trim="form.email" clearable />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model.trim="form.phone" clearable />
      </el-form-item>
      <el-form-item label="角色" prop="roleName">
        <el-select v-model="form.roleName" filterable placeholder="请选择绑定角色">
          <el-option v-for="item in roleList" :key="item.id" :label="item.roleName" :value="item.roleName" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button type="primary" @click="save">保存</el-button>
    </template>
  </vab-dialog>
</template>

<script lang="ts" setup>
import type { FormInstance } from 'element-plus'
import { doEdit, doInsert } from '/@/api/userManagement'
import { getRoleList } from '/@/api/roleManagement'

defineOptions({
  name: 'UserManagementEdit',
})


type Role = {
  id: number
  roleName: string
}
const edit = ref<boolean>(false)
const emit = defineEmits(['fetch-data'])
const formRef = ref<FormInstance>()
const form = reactive<any>({
  userCode: '',
  userName: '',
  password: '',
  phone: '',
  email: '',
  roleId: '',
  roleName: '',
})
const rules = reactive<any>({
  userCode: [{ required: true, trigger: 'blur', message: '请输入用户编码' }],
  userName: [{ required: true, trigger: 'blur', message: '请输入用户名' }],
  password: [{ required: true, trigger: 'blur', message: '请输入密码' }],
  email: [{ required: true, trigger: 'blur', message: '请输入邮箱' }],
  phone: [{ required: false, trigger: 'blur', message: '请输入手机号' }],
  roleName: [{ required: true, trigger: 'blur', message: '请选择角色' }],
})
const title = ref<string>('')
const roleList = ref<Array<Role>>([])
const dialogFormVisible = ref<boolean>(false)

const showEdit = (row: any) => {
  dialogFormVisible.value = true
  allRoles()
  // 等到上面的异步方法执行完成之后再执行下面的方法
  // 过滤出这个角色
  nextTick(() => {
    if (row) {
      title.value = '编辑'
      edit.value = true
      Object.assign(form, row)
    } else {
      edit.value = false
      title.value = '添加'
    }
  })
}
const allRoles = async () => {
  const resp = await getRoleList()
  roleList.value = resp.data
}

defineExpose({
  showEdit,
})

const close = () => {
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  emit('fetch-data')
}

const save = () => {
  formRef.value?.validate(async (valid: any) => {
    if (valid) {
      form.roleId = roleList.value.find((item: Role) => {
        return item.roleName === form.roleName
      })?.id
      const { msg }: any = await (title.value === '编辑' ? doEdit(form) : doInsert(form))
      await $baseMessage(msg, 'success', 'hey')
      await close()
      dialogFormVisible.value = false
    }
  })
}
</script>
