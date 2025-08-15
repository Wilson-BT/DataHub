<template>
  <div class="datasource-management-container">
    <ElCard class="mb-16px">
      <template #header>
        <div class="card-header">
          <ElIcon class="mr-8px"><DataBoard /></ElIcon>
          <span class="text-18px font-600">数据源管理</span>
        </div>
      </template>

      <!-- 查询表单 -->
      <div class="query-form mb-16px">
        <ElRow :gutter="16">
          <ElCol :span="12">
            <ElSpace>
              <ElButton :icon="Plus" type="primary" @click="handleAdd">添加数据源</ElButton>
              <ElButton
                :icon="Delete"
                type="danger"
                :disabled="!authStore.isAdmin"
                @click="handleBatchDelete"
              >批量删除</ElButton>
            </ElSpace>
          </ElCol>
          <ElCol :span="12">
            <div class="flex justify-end">
              <ElForm inline :model="queryForm" @submit.prevent>
                <ElFormItem>
                  <ElInput
                    v-model.trim="queryForm.name"
                    clearable
                    placeholder="请输入数据源名称"
                    style="width: 200px;"
                  />
                </ElFormItem>
                <ElFormItem>
                  <ElButton
                    :icon="Search"
                    :loading="listLoading"
                    type="primary"
                    @click="queryData"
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
        ref="tableRef"
        v-loading="listLoading"
        border
        :data="list"
        @selection-change="setSelectRows"
      >
        <ElTableColumn type="selection" width="38" />
        <ElTableColumn align="center" label="序号" width="55">
          <template #default="{ $index }">
            {{ $index + 1 }}
          </template>
        </ElTableColumn>
        <ElTableColumn align="center" label="数据源名称" min-width="100" prop="name" />
        <ElTableColumn align="center" label="数据源类型" min-width="70" prop="type">
          <template #default="{ row }">
            <ElTag :type="getDataSourceTypeColor(row.type)" effect="light" class="db-type-tag">
              {{ getDataSourceTypeName(row.type) }}
            </ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn align="center" label="用户名" min-width="80" prop="detail.userName" show-overflow-tooltip />
        <ElTableColumn align="center" label="数据库地址" min-width="200" prop="detail.address" show-overflow-tooltip />
        <ElTableColumn align="center" label="备注" min-width="180" prop="note" show-overflow-tooltip />
        <ElTableColumn align="center" label="修改时间" min-width="140" prop="updateTime" show-overflow-tooltip />
        <ElTableColumn align="center" label="操作" min-width="100">
          <template #default="{ row }">
            <div class="action-buttons">
              <ElTooltip :content="canEdit(row) ? '编辑数据源' : '无编辑权限'" placement="top">
                <ElButton
                  :icon="Edit"
                  type="primary"
                  size="small"
                  circle
                  :disabled="!canEdit(row)"
                  @click="handleEdit(row)"
                />
              </ElTooltip>
              <ElTooltip content="用户授权" placement="top">
                <ElButton
                  :icon="Key"
                  type="success"
                  size="small"
                  circle
                  :disabled="!canEdit(row)"
                  @click="handleAuthorization(row)"
                />
              </ElTooltip>
              <ElTooltip content="测试连接" placement="top">
                <ElButton
                  :icon="Link"
                  type="warning"
                  size="small"
                  circle
                  @click="handleTestConnection(row)"
                />
              </ElTooltip>
              <ElTooltip content="删除数据源" placement="top">
                <ElButton
                  :icon="Delete"
                  type="danger"
                  size="small"
                  circle
                  :disabled="!canEdit(row)"
                  @click="handleDelete(row)"
                />
              </ElTooltip>
            </div>
          </template>
        </ElTableColumn>
        <template #empty>
          <ElEmpty description="暂无数据源" />
        </template>
      </ElTable>

      <!-- 分页 -->
      <div class="pagination-container mt-16px">
        <ElPagination
          v-model:current-page="queryForm.pageNo"
          v-model:page-size="queryForm.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          background
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </ElCard>

    <!-- 数据源编辑弹窗 -->
    <DataSourceEditDialog
      ref="editDialogRef"
      @refresh="fetchData"
    />

    <!-- 用户授权弹窗 -->
    <DataSourceAuthorizationDialog
      v-model:visible="showAuthDialog"
      :data-source-id="currentAuthDataSource?.id"
      :data-source-name="currentAuthDataSource?.name"
      @success="handleAuthSuccess"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import {
  DataBoard,
  Delete,
  Edit,
  Key,
  Link,
  Plus,
  Search
} from '@element-plus/icons-vue';
import { doDelete, doTest, getList } from '@/service/api/datasource';
import type { DataSourceInfo } from '@/service/api/datasource';
import { useAuthStore } from '@/store/modules/auth';
import DataSourceEditDialog from './components/data-source-edit-dialog.vue';
import DataSourceAuthorizationDialog from './components/data-source-authorization-dialog.vue';

defineOptions({
  name: 'DatasourceManagement'
});

interface DataSourceType extends DataSourceInfo {
  detail: {
    userName: string;
    password: string;
    address: string;
    jdbcUrl: string;
    driverClassName: string;
  };
}

// 获取用户权限信息
const authStore = useAuthStore();
const currentUserId = computed(() => authStore.userInfo.id);

// 响应式数据
const tableRef = ref();
const editDialogRef = ref();
const list = ref<DataSourceType[]>([]);
const listLoading = ref(false);
const total = ref(0);
const selectRows = ref<DataSourceType[]>([]);

const canEdit = (row: DataSourceType) => {
  // 如果是管理员或者是数据源创建者，则可以编辑
  // 如果没有创建者ID，默认允许编辑
  return authStore.isAdmin || Number(row.createUser) === currentUserId.value;
};

// 查询表单
const queryForm = reactive({
  pageNo: 1,
  pageSize: 20,
  name: ''
});

// 授权相关状态
const showAuthDialog = ref(false);
const currentAuthDataSource = ref<DataSourceType | null>(null);

// 方法
const setSelectRows = (value: DataSourceType[]) => {
  selectRows.value = value;
};

const getDataSourceTypeColor = (type: string): "primary" | "success" | "warning" | "info" | "danger" => {
  const colorMap: Record<string, "primary" | "success" | "warning" | "info" | "danger"> = {
    'MYSQL': 'primary',
    'STARROCKS': 'success',
    'DORIS': 'warning'
  };
  return colorMap[type] || 'info';
};

const getDataSourceTypeName = (type: string): string => {
  const nameMap: Record<string, string> = {
    'MYSQL': 'MySQL',
    'STARROCKS': 'StarRocks',
    'DORIS': 'Doris'
  };
  return nameMap[type] || type;
};

const handleAdd = () => {
  editDialogRef.value?.showEdit();
};

const handleEdit = (row: DataSourceType) => {
  try {
    // 解析originParams
    const originParamsStr = row.originParams || '{}';
    const entity = JSON.parse(originParamsStr);
    // 确保ID存在
    entity.id = row.id;
    // 确保名称存在
    entity.name = row.name;
    // 确保类型存在
    entity.type = row.type;
    // 确保备注存在
    entity.note = row.note || '';
    // 如果other为空，则设置为空对象
    entity.other = entity.other || {};

    editDialogRef.value?.showEdit(entity);
  } catch (error) {
    console.error('解析数据源配置失败:', error);
    window.$message?.error('解析数据源配置失败');
  }
};

const handleAuthorization = (row: DataSourceType) => {
  currentAuthDataSource.value = row;
  showAuthDialog.value = true;
};

const handleTestConnection = async (row: DataSourceType) => {
  try {
    console.log('测试连接数据源:', row);

    // 解析originParams
    const originParamsStr = row.originParams || '{}';
    console.log('测试连接originParams:', originParamsStr);

    const entity = JSON.parse(originParamsStr);
    console.log('解析后的测试连接参数:', entity);

    // 确保ID存在
    entity.id = row.id;

    // 使用实际的API调用
    const { data } = await doTest(entity);
    console.log('测试连接响应:', data);

    if (data === 'SUCCESS') {
      window.$message?.success('连接测试成功');
    } else {
      window.$message?.error('连接测试失败');
    }
  } catch (error) {
    console.error('连接测试失败:', error);
    window.$message?.error('连接测试失败');
  }
};

const handleDelete = async (row: DataSourceType) => {
  try {
    await window.$messageBox?.confirm('您确定要删除当前数据源吗？', '确认删除', {
      type: 'warning'
    });

    // 使用实际的API调用
    const { data } = await doDelete({ ids: String(row.id) });

    if (data) {
      window.$message?.success('删除成功');
      await fetchData();
    } else {
      window.$message?.error('删除失败');
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error);
      window.$message?.error('删除失败');
    }
  }
};

const handleBatchDelete = async () => {
  if (selectRows.value.length === 0) {
    window.$message?.warning('请先选择要删除的数据源');
    return;
  }

  try {
    await window.$messageBox?.confirm(`您确定要删除选中的 ${selectRows.value.length} 个数据源吗？`, '确认删除', {
      type: 'warning'
    });

    // 使用实际的API调用
    const ids = selectRows.value.map(row => row.id).join(',');
    const { data } = await doDelete({ ids });

    if (data) {
      window.$message?.success('批量删除成功');
      await fetchData();
    } else {
      window.$message?.error('批量删除失败');
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error);
      window.$message?.error('批量删除失败');
    }
  }
};

const handleSizeChange = (value: number) => {
  queryForm.pageNo = 1;
  queryForm.pageSize = value;
  fetchData();
};

const handleCurrentChange = (value: number) => {
  queryForm.pageNo = value;
  fetchData();
};

const queryData = () => {
  queryForm.pageNo = 1;
  fetchData();
};

const handleAuthSuccess = () => {
  window.$message?.success('授权保存成功');
  showAuthDialog.value = false;
};

// 获取数据
const fetchData = async () => {
  listLoading.value = true;

  try {
    // 使用实际的API调用
    const { data } = await getList(queryForm);
    console.log('数据源列表原始响应:', data);

    const responseData = data || {};
    const dataList = responseData.list || [];
    console.log('数据源列表数据:', dataList);

    list.value = dataList.map((item: any) => {
      console.log('处理数据源项:', item);

      // 解析连接参数
      try {
        item.detail = JSON.parse(item.connectionParams || '{}');
        console.log('解析后的连接参数:', item.detail);

        // 确保originParams存在且为字符串
        if (!item.originParams) {
          // 如果originParams不存在，尝试构建一个
          const originParams = {
            host: item.detail.address?.split(':')[0] || '',
            port: item.detail.address?.split(':')[1] || '',
            userName: item.detail.userName || '',
            password: item.detail.password || '',
            database: item.detail.database || '',
            other: item.detail.other || {}
          };
          item.originParams = JSON.stringify(originParams);
          console.log('构建的originParams:', item.originParams);
        }
      } catch (e) {
        console.error('解析连接参数失败:', e);
        item.detail = {};
      }
      return item;
    });

    total.value = responseData.total || 0;
  } catch (error) {
    console.error('获取数据源列表失败:', error);
    window.$message?.error('获取数据源列表失败');
    list.value = [];
    total.value = 0;
  } finally {
    listLoading.value = false;
  }
};

// 生命周期
onMounted(() => {
  fetchData();
});
</script>

<style lang="scss" scoped>
.datasource-management-container {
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

.db-type-tag {
  padding: 4px 8px;
  border-radius: 4px;
  font-weight: 500;
  font-size: 13px;
  min-width: 80px;
}

.pagination-container {
  display: flex;
  justify-content: center;
}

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

/* 禁用状态 */
.action-buttons .el-button--primary.is-disabled {
  background-color: var(--el-color-primary-light-5) !important;
  border-color: var(--el-color-primary-light-5) !important;
}

.action-buttons .el-button--success.is-disabled {
  background-color: var(--el-color-success-light-5) !important;
  border-color: var(--el-color-success-light-5) !important;
}

.action-buttons .el-button--danger.is-disabled {
  background-color: var(--el-color-danger-light-5) !important;
  border-color: var(--el-color-danger-light-5) !important;
}

/* 禁用状态 */
.action-buttons .el-button.is-disabled {
  opacity: 0.6 !important;
  cursor: not-allowed !important;
}

:deep(.el-table) {
  .el-button.is-circle {
    width: 32px;
    height: 32px;
  }
}
</style>
