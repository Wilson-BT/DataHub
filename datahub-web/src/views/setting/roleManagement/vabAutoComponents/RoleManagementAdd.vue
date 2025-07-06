<template>
  <vab-dialog v-model="dialogFormVisible" append-to-body top="15vh" :title="title" width="550px" @close="close">
    <el-form ref="formRef" label-width="80px" :model="form" :rules="rules">
      <el-form-item label="角色名称" prop="roleName">
        <el-input v-model="form.roleName" clearable />
      </el-form-item>
      <el-form-item label="菜单">
        <div class="vab-tree-border">
          <el-tree ref="treeRef" :data="list" :default-expanded-keys="[]" node-key="elementId" :props="defaultProps" show-checkbox />
        </div>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" clearable />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button type="primary" @click="save">保存</el-button>
    </template>
  </vab-dialog>
</template>

<script lang="ts" setup>
import type { FormInstance } from 'element-plus'
import { add } from "/@/api/roleManagement";
import { getList } from '/@/api/router'

defineOptions({
  name: 'RoleManagementAdd',
})

const defaultProps = reactive<any>({
  children: 'childElements',
  label: 'elementCnPath',
})

const emit = defineEmits(['fetch-data'])

const formRef = ref<FormInstance>()
const treeRef = ref<any>(null)
const form = reactive<any>({
  roleName: '',
  remark: '',
})
const rules = reactive<any>({
  roleName: [{ required: true, trigger: 'blur', message: '请输入角色名称' }],
  remark: [{ required: true, trigger: 'blur', message: '请输入注释' }],
})
const title = ref<string>('')
const dialogFormVisible = ref<boolean>(false)
const list = ref<any>([])

const showEdit = () => {
  dialogFormVisible.value = true
  nextTick(() => {
    title.value = '添加'
  })
}

defineExpose({
  showEdit,
})

const close = () => {
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  treeRef.value?.setCheckedKeys([])
  emit('fetch-data')
}

const fetchData = async () => {
  const { data } = await getList()
  list.value = data
}

const save = () => {
  formRef.value?.validate(async (valid: any) => {
    if (valid) {
      const tree = treeRef.value.getCheckedKeys()
      const treeObject = { moduleIdArray: tree }
      const { msg }: any = await add({
        ...form,
        ...treeObject,
      })
      await $baseMessage(msg, 'success', 'hey')
      await close()
      dialogFormVisible.value = false
    }
  })
}

onBeforeMount(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.vab-tree-border {
  width: 100%;
  height: 300px;
  padding: var(--el-padding);
  overflow-y: auto;
  border: 1px solid var(--el-border-color);
  border-radius: var(--el-border-radius-base);
}
</style>
