<template>
  <div class="user-management-container auto-height-container">
    <vab-query-form>
      <vab-query-form-left-panel :span="12">
        <el-button :icon="Plus" type="primary" @click="handleAdd">添加</el-button>
        <el-button :icon="Delete" type="danger" @click="handleDelete">批量删除</el-button>
      </vab-query-form-left-panel>
      <vab-query-form-right-panel :span="12">
        <el-form inline :model="queryForm" @submit.prevent>
          <el-form-item>
            <el-input v-model.trim="queryForm.name" clearable placeholder="请输入数据源名" />
          </el-form-item>
          <el-form-item>
            <el-button :icon="Search" :loading="listLoading" type="primary" @click="queryData">查询</el-button>
          </el-form-item>
        </el-form>
      </vab-query-form-right-panel>
    </vab-query-form>

    <el-table ref="tableRef" v-loading="listLoading" border :data="list" @selection-change="setSelectRows">
      <el-table-column type="selection" width="38" />
      <el-table-column align="center" label="序号" width="55">
        <template #default="{ $index }">
          {{ $index + 1 }}
        </template>
      </el-table-column>
      <el-table-column align="center" label="数据源名称" min-width="120" prop="name" />
      <el-table-column align="center" label="数据源类型" min-width="100" prop="type" />
      <el-table-column align="center" label="用户名" min-width="80" prop="detail.userName" show-overflow-tooltip />
      <el-table-column align="center" label="数据库地址" min-width="170" prop="detail.address" show-overflow-tooltip />

      <el-table-column align="center" label="备注" min-width="155" prop="note" />

      <el-table-column align="center" label="修改时间" min-width="160" prop="updateTime" show-overflow-tooltip />
      <el-table-column align="center" label="操作" min-width="100">
        <template #default="{ row }">
          <div class="action-buttons">
            <el-tooltip content="编辑数据源" placement="top">
              <el-button 
                :icon="Edit" 
                type="primary" 
                size="small" 
                circle
                @click="handleEdit(row)"
              />
            </el-tooltip>
            <el-tooltip content="用户授权" placement="top">
              <el-button 
                :icon="Key" 
                type="success" 
                size="small" 
                circle
                @click="handleAuthorization(row)"
              />
            </el-tooltip>
            <el-tooltip content="删除数据源" placement="top">
              <el-button 
                :icon="Delete" 
                type="danger" 
                size="small" 
                circle
                @click="handleDelete(row)"
              />
            </el-tooltip>
          </div>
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
    <data-source-managent-edit ref="editRef" @fetch-data="fetchData" />
    <data-source-authorization-dialog
      v-model:visible="showAuthDialog"
      :data-source-id="currentAuthDataSource?.id"
      :data-source-name="currentAuthDataSource?.name"
      @success="handleAuthSuccess"
    />
  </div>
</template>

<script lang="ts" setup>
import { Delete, Edit, Key, Plus, Search } from '@element-plus/icons-vue'
import type { TableInstance } from 'element-plus'
import DataSourceAuthorizationDialog from './vabAutoComponents/DataSourceAuthorizationDialog.vue'
import { doDelete, getList } from '/@/api/datasourceManagement'

defineOptions({
  name: 'DataSourceManagement',
})

interface DataSourceType {
  id: number
  name: string
  type: string
  note: string
  originParams: string
  detail: {
    userName: string
    password: string
    address: string
    jdbcUrl: string
    driverClassName: string
  }
}
const tableRef = ref<TableInstance>()
const editRef = ref<any>(null)

const list = ref<DataSourceType[]>([])
const listLoading = ref<boolean>(true)

const total = ref<number>(0)
const selectRows = ref<any>([])
const queryForm = reactive<any>({
  pageNo: 1,
  pageSize: 20,
  name: '',
})

// 授权相关状态
const showAuthDialog = ref<boolean>(false)
const currentAuthDataSource = ref<DataSourceType | null>(null)

const setSelectRows = (value: string) => {
  selectRows.value = value
}

const handleAdd = () => {
  editRef.value.showEdit()
}

const handleEdit = (row: any = {}) => {
  // 原生的配置
  const entity = JSON.parse(row.originParams)
  entity.id = row.id
  editRef.value.showEdit(entity)
}

// 处理授权操作
const handleAuthorization = (row: DataSourceType) => {
  currentAuthDataSource.value = row
  showAuthDialog.value = true
}

// 授权成功回调
const handleAuthSuccess = () => {
  // 可以在这里刷新列表或显示成功提示
  console.log('授权保存成功')
}

const handleDelete = (row: any = {}) => {
  if (row.id) {
    $baseConfirm('您确定要删除当前项吗', null, async () => {
      const { msg }: any = await doDelete({ ids: row.id })
      $baseMessage(msg, 'success', 'hey')
      await fetchData()
    })
  } else {
    if (selectRows.value.length > 0) {
      const ids = selectRows.value.map((item: { id: any }) => item.id).join(',')
      $baseConfirm('您确定要删除选中项吗', null, async () => {
        const { msg }: any = await doDelete({ ids })
        $baseMessage(msg, 'success', 'hey')
        await fetchData()
      })
    } else {
      $baseMessage('您未选中任何行', 'warning', 'hey')
    }
  }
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

const fetchData = async () => {
  listLoading.value = true
  const { data } = await getList(queryForm)
  list.value = data.list
  list.value.forEach((item: any) => {
    item.detail = JSON.parse(item.connectionParams)
  })
  total.value = data.total
  listLoading.value = false
}

onActivated(() => {
  tableRef.value?.doLayout()
})

onBeforeMount(() => {
  fetchData()
})
</script>

<style scoped>
.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  align-items: center;
}

.action-buttons .el-button {
  margin: 0;
  transition: all 0.3s ease;
}

/* 确保按钮颜色正确重置 */
.action-buttons .el-button--primary {
  background-color: var(--el-color-primary) !important;
  border-color: var(--el-color-primary) !important;
  color: var(--el-color-white) !important;
}

.action-buttons .el-button--success {
  background-color: var(--el-color-success) !important;
  border-color: var(--el-color-success) !important;
  color: var(--el-color-white) !important;
}

.action-buttons .el-button--danger {
  background-color: var(--el-color-danger) !important;
  border-color: var(--el-color-danger) !important;
  color: var(--el-color-white) !important;
}

/* hover状态 */
.action-buttons .el-button--primary:hover {
  background-color: var(--el-color-primary-light-3) !important;
  border-color: var(--el-color-primary-light-3) !important;
}

.action-buttons .el-button--success:hover {
  background-color: var(--el-color-success-light-3) !important;
  border-color: var(--el-color-success-light-3) !important;
}

.action-buttons .el-button--danger:hover {
  background-color: var(--el-color-danger-light-3) !important;
  border-color: var(--el-color-danger-light-3) !important;
}
</style>
