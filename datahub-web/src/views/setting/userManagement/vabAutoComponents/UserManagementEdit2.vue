<template>
  <vab-dialog v-model="dialogFormVisible" append-to-body :title="title" width="500px" @close="close">
    <el-form ref="formRef" label-width="80px" :model="form" :rules="rules">
      <el-form-item label="用户编码">
        <el-input v-model.trim="form.userCode" clearable :disabled="edit" />
      </el-form-item>
      <el-form-item label="用户名" prop="userName">
        <el-input v-model.trim="form.userName" clearable />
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
      <el-form-item label="角色">
        <el-input v-model="form.roleName" :disabled="edit" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button type="primary" @click="save">保存</el-button>
    </template>
  </vab-dialog>
</template>

<script lang="ts" setup>
import type { FormInstance } from 'element-plus'
import { doEdit, userDetail } from '/@/api/userManagement'

defineOptions({
  name: 'UserManagementEdit2',
})
const edit = ref<boolean>(true)
const emit = defineEmits(['fetch-data'])
const formRef = ref<FormInstance>()
const form = reactive<any>({
  userCode: '',
  userName: '',
  password: '',
  phone: '',
  email: '',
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
const dialogFormVisible = ref<boolean>(false)

const showEdit = () => {
  dialogFormVisible.value = true
  // 等到上面的异步方法执行完成之后再执行下面的方法
  showDetail()
  // 过滤出这个角色
  nextTick(() => {
    title.value = '个人信息'
    edit.value = true
  })
}
const showDetail = async () => {
  const { data }: any = await userDetail()
  Object.assign(form, data)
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
      const { msg }: any = await doEdit(form)
      await $baseMessage(msg, 'success', 'hey')
      await close()
      dialogFormVisible.value = false
    }
  })
}
</script>
