<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { Search, Plus, Delete, Key } from '@element-plus/icons-vue';
import RoleEditDialog from './components/role-edit-dialog.vue';
import { getRoleList, deleteRole } from '@/service/api/role';
import { ElMessage, ElMessageBox } from 'element-plus';

interface RoleData {
  id: number;
  roleName: string;
  roleType: string;
  remark: string;
  createTime: string;
  updateTime: string;
}

// 页面数据
const loading = ref(false);
const tableData = ref<RoleData[]>([]);
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
});

// 查询条件
const queryForm = reactive({
  roleName: '',
  pageNo: 1,
  pageSize: 10
});

// 选中的行
const selectedRows = ref<RoleData[]>([]);

// 判断是否为超级管理员角色
const isAdminRole = (row: RoleData) => {
  return row.roleType === 'ADMIN';
};

// 检查行是否可选择（超级管理员角色不可选择）
const checkSelectable = (row: RoleData) => {
  return !isAdminRole(row);
};

// 加载数据
const fetchData = async () => {
  loading.value = true;
  try {
    const { data } = await getRoleList({
      roleName: queryForm.roleName,
      pageNo: queryForm.pageNo,
      pageSize: queryForm.pageSize
    });
    tableData.value = data.list || [];
    pagination.total = data.total || 0;
  } catch (error) {
    console.error('获取角色列表失败:', error);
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
const handleSelectionChange = (rows: RoleData[]) => {
  selectedRows.value = rows;
};

// 查询
const handleQuery = () => {
  queryForm.pageNo = 1;
  fetchData();
};

// 组件引用
const roleEditDialogRef = ref();

// 添加角色
const handleAdd = () => {
  roleEditDialogRef.value?.open();
};

// 编辑角色
const handleEdit = (row: RoleData) => {
  roleEditDialogRef.value?.open(row);
};

// 删除角色
const handleDelete = (row: RoleData) => {
  // 超级管理员角色不能删除
  if (isAdminRole(row)) {
    window.$message?.warning('超级管理员角色不能删除');
    return;
  }

  window.$messageBox?.confirm(`确定要删除角色 ${row.roleName} 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const { data, error } = await deleteRole({ ids: row.id });
      if (error) {
        window.$message?.error('删除失败');
        return;
      }
      window.$message?.success('删除成功');
      fetchData();
    } catch (error) {
      console.error('删除角色失败:', error);
      window.$message?.error('删除失败');
    }
  }).catch(() => {
    // 取消删除操作
  });
};

// 批量删除角色
const handleBatchDelete = () => {
  if (selectedRows.value.length === 0) {
    window.$message?.warning('请选择要删除的角色');
    return;
  }

  ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 个角色吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = selectedRows.value.map(row => row.id);
      const { data, error } = await deleteRole({ ids });
      if (error) {
        window.$message?.error('批量删除失败');
        return;
      }
      window.$message?.success('批量删除成功');
      fetchData();
    } catch (error) {
      console.error('批量删除角色失败:', error);
      window.$message?.error('批量删除失败');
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
  <div class="role-management-container">
    <ElCard class="mb-16px">
      <template #header>
        <div class="card-header">
          <ElIcon class="mr-8px"><Key /></ElIcon>
          <span class="text-18px font-600">角色管理</span>
        </div>
      </template>

      <!-- 查询表单 -->
      <div class="query-form mb-16px">
        <ElRow :gutter="16">
          <ElCol :span="12">
            <ElSpace>
              <ElButton :icon="Plus" type="primary" @click="handleAdd">添加角色</ElButton>
              <ElButton :icon="Delete" type="danger" @click="handleBatchDelete" :disabled="!selectedRows.length">批量删除</ElButton>
            </ElSpace>
          </ElCol>
          <ElCol :span="12">
            <div class="flex justify-end">
              <ElForm inline :model="queryForm" @submit.prevent>
                <ElFormItem>
                  <ElInput
                    v-model.trim="queryForm.roleName"
                    clearable
                    placeholder="请输入角色名称"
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
        <ElTableColumn type="selection" width="55" :selectable="checkSelectable" />
        <ElTableColumn type="index" label="序号" width="80" align="center" />
        <ElTableColumn prop="roleName" label="角色名称" min-width="150" />
        <ElTableColumn prop="roleType" label="角色类型" min-width="120" />
        <ElTableColumn prop="remark" label="备注" min-width="200" show-overflow-tooltip />
        <ElTableColumn prop="updateTime" label="更新时间" min-width="180" show-overflow-tooltip />
        <ElTableColumn label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <ElTooltip
              :content="isAdminRole(row) ? '超级管理员角色不能编辑' : ''"
              :disabled="!isAdminRole(row)"
              placement="top"
            >
              <ElButton 
                link 
                type="primary"
                :disabled="isAdminRole(row)"
                @click="handleEdit(row)"
              >
                编辑
              </ElButton>
            </ElTooltip>
            <ElTooltip
              :content="isAdminRole(row) ? '超级管理员角色不能删除' : ''"
              :disabled="!isAdminRole(row)"
              placement="top"
            >
              <ElButton
                link
                type="danger"
                @click="handleDelete(row)"
                :disabled="isAdminRole(row)"
              >
                删除
              </ElButton>
            </ElTooltip>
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
    <RoleEditDialog ref="roleEditDialogRef" @success="fetchData" />
  </div>
</template>

<style scoped lang="scss">
.role-management-container {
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
