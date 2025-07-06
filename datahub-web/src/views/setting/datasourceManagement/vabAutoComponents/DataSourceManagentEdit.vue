<template>
  <vab-dialog v-model="dialogFormVisible" append-to-body :title="title" width="600px" @close="close" theme="default" class="datasource-edit-dialog">
    <el-form ref="formRef" label-width="100px" :model="form" size="large" :rules="rules">
      <el-form-item label="数据源名称" prop="name">
        <el-input v-model.trim="form.name" class="my-input" clearable />
      </el-form-item>
      <el-form-item label="数据库类型" prop="type">
        <el-select v-model.trim="form.type" class="my-input" clearable>
          <el-option v-for="item in dataSourceTypeList" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="Host地址" prop="host">
        <el-input v-model.trim="form.host" class="my-input" clearable />
      </el-form-item>
      <el-form-item label="端口号" prop="port">
        <el-input v-model.trim="form.port" class="my-input" clearable />
      </el-form-item>
      <el-form-item label="用户名" prop="userName">
        <el-input v-model.trim="form.userName" class="my-input" clearable />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input v-model.trim="form.password" class="my-input" clearable type="password" />
      </el-form-item>
      <el-form-item label="数据库名称" prop="database">
        <el-input v-model.trim="form.database" clearable />
      </el-form-item>
      <el-form-item label="JDBC参数" prop="other">
        <el-input v-model.trim="form.other" class="my-input" clearable type="textarea" />
      </el-form-item>
      <el-form-item label="数据源描述" prop="note">
        <el-input v-model.trim="form.note" class="my-input" clearable type="textarea" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="close">取消</el-button>
      <el-button type="primary" @click="test">测试连接</el-button>
      <el-button type="primary" @click="save">保存</el-button>
    </template>
  </vab-dialog>
</template>

<script lang="ts" setup>
import type { FormInstance } from 'element-plus'
import { doEdit, doInsert, doTest } from '/@/api/datasourceManagement'

defineOptions({
  name: 'DataSourceManagentEdit',
})

type Role = {
  id: number
  roleName: string
}
const dataSourceTypeList = [
  {
    label: 'MYSQL',
    value: 'MYSQL',
  },
  {
    label: 'STARROCKS',
    value: 'STARROCKS',
  },
  {
    label: 'DORIS',
    value: 'DORIS',
  },
]
const edit = ref<boolean>(true)
const emit = defineEmits(['fetch-data'])
const formRef = ref<FormInstance>()
const form = reactive<any>({
  id: '',
  name: '',
  type: '',
  host: '',
  port: '',
  userName: '',
  password: '',
  database: '',
  other: '',
  note: '',
})
const rules = reactive<any>({
  name: [{ required: true, trigger: 'blur', message: '请输入数据源名称' }],
  type: [{ required: true, trigger: 'blur', message: '请选择数据库类型' }],
  host: [{ required: true, trigger: 'blur', message: '请输入IP地址' }],
  port: [{ required: true, trigger: 'blur', message: '请输入端口号' }],
  userName: [{ required: true, trigger: 'blur', message: '请输入用户名' }],
  password: [{ required: true, trigger: 'blur', message: '请输入密码' }],
  database: [{ required: true, trigger: 'blur', message: '请输入数据库名称' }],
  other: [{ required: false, trigger: 'blur', message: '请输入JDBC参数，采用json格式' }],
  note: [{ required: false, trigger: 'blur', message: '请输入备注' }],
})
const title = ref<string>('')
const dialogFormVisible = ref<boolean>(false)

const showEdit = (row: any) => {
  dialogFormVisible.value = true
  // 等到上面的异步方法执行完成之后再执行下面的方法
  // 过滤出这个角色
  nextTick(() => {
    if (row) {
      console.log(row)
      title.value = '编辑'
      Object.assign(form, row)
    } else {
      edit.value = false
      title.value = '添加'
    }
  })
}

defineExpose({
  showEdit,
})

const close = () => {
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  formRef.value?.resetFields()
  emit('fetch-data')
  dialogFormVisible.value = false
}

const save = () => {
  formRef.value?.validate(async (valid: any) => {
    if (valid) {
      const params = {
        ...form,
        other: form.other ? JSON.parse(form.other) : null,
        id: Number(form.id),
      }
      const { msg }: any = await (title.value === '编辑' ? doEdit(params) : doInsert(params))
      await $baseMessage(msg, 'success', 'hey')
      await close()
    }
  })
}
const test = () => {
  formRef.value?.validate(async (valid: any) => {
    if (valid) {
      const params = {
        ...form,
        other: form.other ? JSON.parse(form.other) : null,
        id: form.id ? Number(form.id) : 0,
      }
      console.log(params)
      const { msg }: any = await doTest(params)
      await $baseMessage(msg, 'success', 'hey')
    }
  })
}
</script>
<style scoped>
.my-input {
  font-size: 14px !important; /* 设置你想要的字体大小 */
}
</style>

<style>
/* 自定义数据源编辑弹窗header样式，与授权弹窗保持一致 */
.datasource-edit-dialog .el-dialog__header {
  background: #f5f7fa !important;
  color: #303133 !important;
  border-bottom: 1px solid #ebeef5 !important;
}

.datasource-edit-dialog .el-dialog__title {
  color: #303133 !important;
}

.datasource-edit-dialog .el-dialog__headerbtn .el-dialog__close {
  color: #606266 !important;
}

.datasource-edit-dialog .el-dialog__headerbtn .el-dialog__fullscreen {
  color: #606266 !important;
}

/* 更高权重的选择器 */
.el-dialog.datasource-edit-dialog .el-dialog__header {
  background: #f5f7fa !important;
  color: #303133 !important;
  border-bottom: 1px solid #ebeef5 !important;
}

.el-dialog.datasource-edit-dialog.vab-dialog-default .el-dialog__header {
  background: #f5f7fa !important;
  color: #303133 !important;
  border-bottom: 1px solid #ebeef5 !important;
}
</style>
