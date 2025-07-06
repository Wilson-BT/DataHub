<template>
  <vab-dialog v-model="dialogFormVisible" class="" append-to-body :title="title" width="500px" @close="close">
    <el-form ref="formRef" label-width="100px" :model="form" :rules="rules" size="large">
      <el-form-item label="项目名称" prop="projectName">
        <el-input v-model.trim="form.projectName" class="my-input" clearable />
      </el-form-item>
      <el-form-item label="项目描述" prop="description">
        <el-input v-model.trim="form.description" class="my-input" clearable type="textarea" />
      </el-form-item>
      <el-form-item label="管理员">
        <el-select
          v-model="form.adminUserNameList"
          value-key="userId"
          name="userName"
          clearable
          filterable
          multiple
          placeholder="请输入要选择的用户"
          remote
          size="large"
          :remote-method="searchUser"
        >
          <el-option v-for="item in userList" :key="item.userId" class="select_item" :label="item.userName" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="普通用户">
        <el-select
          v-model="form.generalUserNameList"
          value-key="userId"
          name="userName"
          clearable
          filterable
          multiple
          placeholder="请输入要选择的用户"
          remote
          :remote-method="searchUser"
          size="large"
        >
          <el-option v-for="item in userList" :key="item.userId" class="select_item" :label="item.userName" :value="item" />
        </el-select>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="close">取消</el-button>
      <el-button type="primary" @click="save">保存</el-button>
    </template>
  </vab-dialog>
</template>

<script lang="ts" setup>
import type { FormInstance } from 'element-plus'
import { doCreate, doEdit } from '/@/api/projectManagement'
import { search } from '/@/api/userManagement'

defineOptions({
  name: 'ProjectManagementEdit',
})

interface AdminUserSet {
  userId: number
  userName: string
  userCode: string
}

const edit = ref<boolean>(true)
const emit = defineEmits(['fetch-data'])
const formRef = ref<FormInstance>()

const form = reactive<any>({
  projectId: 0,
  projectName: '',
  description: '',
  projectAdminUserSet: [],
  projectGeneralUserSet: [],
  adminUserNameList: [],
  generalUserNameList: [],
})
const userList = reactive<Array<AdminUserSet>>([])
const rules = reactive<any>({
  projectName: [{ required: true, trigger: 'blur', message: '请输入数据源名称' }],
  description: [{ required: false, trigger: 'blur', message: '请输入描述信息' }],
  adminUserNameList: [{ required: true, trigger: 'blur', message: '请输入管理员身份' }],
  generalUserNameList: [{ required: false, trigger: 'blur', message: '请输入普通用户身份' }],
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
      // 把数组中的对象转成专用的数组
      form.adminUserNameList = row.projectAdminUserSet.map((item: any) => {
        return {
          userId: item.userId,
          value: item.userCode,
          label: item.userName,
        }
      })
      form.generalUserNameList = row.projectGeneralUserSet.map((item: any) => {
        return {
          userId: item.userId,
          value: item.userCode,
          label: item.userName,
        }
      })
      // form.generalUserNameList = row.projectGeneralUserSet
    } else {
      edit.value = false
      title.value = '添加'
    }
  })
}
const searchUser = async (condition: string) => {
  clear()
  const params = {
    userCode: condition,
  }
  const { data } = await search(params)
  // data 是个列表，需要使用data遍历出id 和 name，并赋值给userList，但是把data的id字段赋值给userList的userId
  data.forEach((item: any) => {
    userList.push({
      userId: Number(item.id),
      userCode: item.userCode,
      userName: item.userName,
    })
  })
}
defineExpose({
  showEdit,
})

const close = () => {
  formRef.value?.clearValidate()
  form.adminUserNameList = []
  form.generalUserNameList = []
  formRef.value?.resetFields()
  emit('fetch-data')
  dialogFormVisible.value = false
}
const clear = () => {
  userList.splice(0)
}

// 保存
const save = () => {
  formRef.value?.validate(async (valid: any) => {
    if (valid) {
      // console.log(form.adminUserNameList)
      const params = {
        ...form,
        projectId: Number(form.projectId),
        projectAdminUserSet: form.adminUserNameList.map((item: any) => {
          return {
            userId: item.userId,
            userCode: item.userCode ? item.userCode : item.value,
            userName: item.userName ? item.userName : item.label,
          }
        }),
        projectGeneralUserSet: form.generalUserNameList.map((item: any) => {
          return {
            userId: item.userId,
            userCode: item.userCode ? item.userCode : item.value,
            userName: item.userName ? item.userName : item.label,
          }
        }),
      }
      // console.log(params)
      const { msg }: any = await (title.value === '编辑' ? doEdit(params) : doCreate(params))
      await $baseMessage(msg, 'success', 'hey')
      await close()
    }
  })
}
</script>
<style>
.my-input {
  font-size: 14px !important; /* 设置你想要的字体大小 */
}
.select_item {
  height: 25px;
  line-height: 25px;
  font-size: 14px;
}
</style>
