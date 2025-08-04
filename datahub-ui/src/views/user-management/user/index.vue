<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { Search, Plus, Delete, UserFilled } from '@element-plus/icons-vue';
import UserEditDialog from './components/user-edit-dialog.vue';
import { getUserList, deleteUser } from '@/service/api/user';
import { ElMessage, ElMessageBox } from 'element-plus';

interface UserData {
  id: number;
  userCode: string;
  userName: string;
  email: string;
  phone: string;
  roleName: string;
  updateTime: string;
}

// 页面数据
const loading = ref(false);
const tableData = ref<UserData[]>([]);
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
});

// 查询条件
const queryForm = reactive({
  userName: '',
  pageNo: 1,
  pageSize: 10
});

// 选中的行
const selectedRows = ref<UserData[]>([]);

// 加载数据
const fetchData = async () => {
  loading.value = true;
  try {
    const { data } = await getUserList({
      userName: queryForm.userName,
      pageNo: queryForm.pageNo,
      pageSize: queryForm.pageSize
    });
    tableData.value = data.list || [];
    pagination.total = data.total || 0;
  } catch (error) {
    console.error('获取用户列表失败:', error);
  } finally {
    loading.value = false;
  }
};

// 页码变化
const handleCurrentChange = (page: number) => {
  queryForm.pageNo = page;
  fetchData();
};

// 每页条数变化
const handleSizeChange = (size: number) => {
  queryForm.pageSize = size;
  queryForm.pageNo = 1;
  fetchData();
};

// 选择行变化
const handleSelectionChange = (rows: UserData[]) => {
  selectedRows.value = rows;
};

// 查询
const handleQuery = () => {
  queryForm.pageNo = 1;
  fetchData();
};

// 组件引用
const userEditDialogRef = ref();

// 添加用户
const handleAdd = () => {
  userEditDialogRef.value?.open();
};

// 编辑用户
const handleEdit = (row: UserData) => {
  userEditDialogRef.value?.open(row);
};

// 删除用户
const handleDelete = (row: UserData) => {
  ElMessageBox.confirm(`确定要删除用户 ${row.userName} 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteUser(row.id.toString());
      ElMessage.success('删除成功');
      fetchData();
    } catch (error) {
      console.error('删除用户失败:', error);
      ElMessage.error('删除失败');
    }
  }).catch(() => {
    // 取消删除操作
  });
};

// 批量删除用户
const handleBatchDelete = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的用户');
    return;
  }

  ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 个用户吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = selectedRows.value.map(row => row.id);
      // 把id用逗号拼接
      const idsStr = ids.join(',')
      console.log('idsStr', idsStr);
      await deleteUser(idsStr);
      ElMessage.success('批量删除成功');
      fetchData();
    } catch (error) {
      console.error('批量删除用户失败:', error);
      ElMessage.error('批量删除失败');
    }
  }).catch(() => {
    // 取消删除操作
  });
};

// 页面加载时获取数据
onMounted(() => {
  fetchData();
});
</script>

<template>
  <div class="user-management-container">
    <ElCard class="mb-16px">
      <template #header>
        <div class="card-header">
          <ElIcon class="mr-8px"><UserFilled /></ElIcon>
          <span class="text-18px font-600">用户管理</span>
        </div>
      </template>

      <!-- 查询表单 -->
      <div class="query-form mb-16px">
        <ElRow :gutter="16">
          <ElCol :span="12">
            <ElSpace>
              <ElButton :icon="Plus" type="primary" @click="handleAdd">添加用户</ElButton>
              <ElButton :icon="Delete" type="danger" @click="handleBatchDelete" :disabled="!selectedRows.length">批量删除</ElButton>
            </ElSpace>
          </ElCol>
          <ElCol :span="12">
            <div class="flex justify-end">
              <ElForm inline :model="queryForm" @submit.prevent>
                <ElFormItem>
                  <ElInput
                    v-model.trim="queryForm.userName"
                    clearable
                    placeholder="请输入用户名"
                    style="width: 200px;"
                  />
                </ElFormItem>
                <ElFormItem>
                  <ElButton
                    :icon="Search"
                    :loading="loading"
                    type="primary"
                    @click="handleQuery"
                  >
                    查询
                  </ElButton>
                </ElFormItem>
              </ElForm>
            </div>
          </ElCol>
        </ElRow>
      </div>

      <!-- 数据表格 -->
      <ElTable
        v-loading="loading"
        border
        :data="tableData"
        @selection-change="handleSelectionChange"
      >
        <ElTableColumn type="selection" width="55" />
        <ElTableColumn type="index" label="序号" width="80" align="center" />
        <ElTableColumn prop="userCode" label="用户编码" min-width="120" />
        <ElTableColumn prop="userName" label="用户名" min-width="120" />
        <ElTableColumn prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <ElTableColumn prop="phone" label="手机号" min-width="150" show-overflow-tooltip />
        <ElTableColumn prop="roleName" label="角色" min-width="120" />
        <ElTableColumn prop="updateTime" label="更新时间" min-width="180" show-overflow-tooltip />
        <ElTableColumn label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <ElButton link type="primary" @click="handleEdit(row)">编辑</ElButton>
            <ElButton link type="danger" @click="handleDelete(row)">删除</ElButton>
          </template>
        </ElTableColumn>
      </ElTable>

      <!-- 分页 -->
      <div class="pagination-container mt-16px">
        <ElPagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </ElCard>
    <UserEditDialog ref="userEditDialogRef" @success="fetchData" />
  </div>
</template>

<style scoped lang="scss">
.user-management-container {
  padding: 16px;
}

.card-header {
  display: flex;
  align-items: center;
}

.query-form {
  .el-form-item {
    margin-bottom: 0;
  }
}

.pagination-container {
  display: flex;
  justify-content: center;
}
</style>
