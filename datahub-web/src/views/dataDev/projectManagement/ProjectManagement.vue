<template>
  <div class="project-management-container auto-height-container">
    <vab-query-form>
      <vab-query-form-left-panel>
        <el-button :icon="Plus" type="primary" @click="handleAdd">添加</el-button>
<!--        <el-button :icon="Delete" type="danger" @click="handleDelete">删除</el-button>-->
      </vab-query-form-left-panel>
      <vab-query-form-right-panel>
        <el-form inline :model="queryForm" @submit.prevent>
          <el-form-item>
            <el-input v-model="queryForm.name" clearable placeholder="请输入项目名称" />
          </el-form-item>
          <el-form-item>
            <el-button :icon="Search" :loading="listLoading" native-type="submit" type="primary" @click="queryData">查询</el-button>
          </el-form-item>
        </el-form>
      </vab-query-form-right-panel>
    </vab-query-form>

    <el-table ref="tableRef" v-loading="listLoading" border :data="list">
      <el-table-column type="index" width="55" label="序号" align="center" />
      <el-table-column align="center" label="项目名称" min-width="40" prop="projectName" />
      <el-table-column align="center" label="项目描述" min-width="60" prop="description" sortable />
      <el-table-column align="center" label="用户数" min-width="20" prop="userCount" sortable>
      </el-table-column>
      <el-table-column align="center" label="创建时间" min-width="60" prop="createTime" sortable />
      <el-table-column align="center" label="项目负责人" min-width="50" sortable>
        <template #default="{ row }">
          {{ merge(row.projectAdminUserSet) }}
        </template>
      </el-table-column>
      <el-table-column align="center" fixed="right" label="操作" min-width="50">
        <template #default="{ row }">
          <el-button text type="primary" @click="pushRouter(row)" :disabled="allowVisit(row)">进入项目</el-button>
          <el-button text type="primary" @click="handleEdit(row)" :disabled="allowEdit(row)">编辑</el-button>
          <el-button text type="danger" @click="handleDelete(row)" :disabled="allowEdit(row)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty>
        <el-empty class="vab-data-empty" description="暂无数据" />
      </template>
    </el-table>
    <vab-pagination
      :current-page="queryForm.pageNo"
      :page-size="queryForm.pageSize"
      :total="total"
      @current-change="handleCurrentChange"
      @size-change="handleSizeChange"
    />
    <project-management-edit ref="editRef" @fetch-data="fetchData" />
  </div>
</template>

<script lang="ts" setup>
import { Delete, Plus, Search } from '@element-plus/icons-vue'
import type { TableInstance } from 'element-plus'
import { doDelete, getList } from '/@/api/projectManagement'
import { useVisitProjectStore } from "/@/store/modules/visitProject";

const router = useRouter()
const visitProjectStore = useVisitProjectStore()
defineOptions({
  name: 'ProjectManagement',
})

const allowVisit = (row: any) => {
  return row.projectRole === 'ADMIN' || row.projectRole === 'GENERAL'
}
const allowEdit = (row: any) => {
  return row.projectRole === 'ADMIN'
}

const editRef = ref<any>(null)
const tableRef = ref<TableInstance>()
const list = ref<any>([])
const listLoading = ref<boolean>(true)
const total = ref<number>(0)

interface AdminUserSet {
  userCode: string
  userName: string
}
const queryForm = reactive<any>({
  pageNo: 1,
  pageSize: 20,
})

onActivated(() => {
  tableRef.value?.doLayout()
})

const fetchData = async () => {
  listLoading.value = true
  const { data } = await getList(queryForm)
  list.value = data.list
  total.value = data.total
  listLoading.value = false
}

const handleSizeChange = (value: number) => {
  queryForm.pageNo = 1
  queryForm.pageSize = value
  fetchData()
}

const handleCurrentChange = (value: number) => {
  queryForm.pageNo = value
  fetchData()
}

const queryData = () => {
  queryForm.pageNo = 1
  fetchData()
}

const merge = (value?: AdminUserSet[]) => {
  // 将 value 的 userName 属性使用逗号连接成一个字符串
  return value?.map((item) => item.userName).join(',')
}

const handleAdd = () => {
  editRef.value.showEdit()
}

const handleEdit = (row = {}) => {
  editRef.value.showEdit(row)
}

const handleDelete = (row: any) => {
  $baseConfirm('您确定要删除当前项吗', null, async () => {
    const { msg }: any = await doDelete({ projectId: Number(row.projectId) })
    $baseMessage(msg, 'success', 'hey')
    await fetchData()
  })
}
const pushRouter = async (row: any) => {
  // 将项目Id存放到store里面
  await visitProjectStore.setRecentVisitProject(row.projectId)
  console.log(visitProjectStore.getRecentVisitProject)
  await router.push({
    name: 'RealTimeTask',
    // path: '/data-develop/offline-etl/job-develop',
    params: {
      projectId: row.projectId,
    },
  })
}

onBeforeMount(() => {
  fetchData()
})
</script>
