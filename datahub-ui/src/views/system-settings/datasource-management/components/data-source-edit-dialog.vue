<template>
  <ElDialog
    v-model="dialogFormVisible"
    width="580px"
    append-to-body
    @close="close"
    class="datasource-edit-dialog"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    destroy-on-close
    draggable
  >
    <template #header>
      <div class="dialog-header">
        <div class="header-icon">
          <ElIcon><Setting /></ElIcon>
        </div>
        <div class="header-content">
          <h3 class="header-title">{{ title }}</h3>
          <p class="header-subtitle">配置数据源连接信息和参数</p>
        </div>
      </div>
    </template>
    <ElForm 
      ref="formRef" 
      label-width="100px" 
      :model="form" 
      size="large" 
      :rules="rules"
    >
      <ElFormItem label="数据源名称" prop="name">
        <ElInput v-model.trim="form.name" class="my-input" clearable />
      </ElFormItem>
      <ElFormItem label="数据库类型" prop="type">
        <ElSelect v-model.trim="form.type" class="my-input" clearable>
          <ElOption 
            v-for="item in dataSourceTypeList" 
            :key="item.value" 
            :label="item.label" 
            :value="item.value" 
          />
        </ElSelect>
      </ElFormItem>
      <ElFormItem label="Host地址" prop="host">
        <ElInput v-model.trim="form.host" class="my-input" clearable />
      </ElFormItem>
      <ElFormItem label="端口号" prop="port">
        <ElInput v-model.trim="form.port" class="my-input" clearable />
      </ElFormItem>
      <ElFormItem label="用户名" prop="userName">
        <ElInput v-model.trim="form.userName" class="my-input" clearable />
      </ElFormItem>
      <ElFormItem label="密码" prop="password">
        <ElInput v-model.trim="form.password" class="my-input" clearable type="password" />
      </ElFormItem>
      <ElFormItem label="数据库名称" prop="database">
        <ElInput v-model.trim="form.database" clearable />
      </ElFormItem>
      <ElFormItem label="JDBC参数" prop="other">
        <ElInput v-model.trim="form.other" class="textarea-input" clearable type="textarea" :autosize="{ minRows: 2, maxRows: 6 }" placeholder='如：{"key":"value"}' />
      </ElFormItem>
      <ElFormItem label="数据源描述" prop="note">
        <ElInput v-model.trim="form.note" class="textarea-input" clearable type="textarea" :autosize="{ minRows: 2, maxRows: 6 }"/>
      </ElFormItem>
    </ElForm>

    <template #footer>
      <ElSpace>
        <ElButton @click="close">取消</ElButton>
        <ElButton type="warning" @click="test" :loading="testLoading">测试连接</ElButton>
        <ElButton type="primary" @click="save" :loading="saveLoading">保存</ElButton>
      </ElSpace>
    </template>
  </ElDialog>
</template>

<script setup lang="ts">
import { ref, reactive, nextTick } from 'vue';
import { Setting } from '@element-plus/icons-vue';
import type { FormInstance, FormRules } from 'element-plus';
import { doInsert, doEdit, doTest, DataSourceParam } from '@/service/api/datasource';

defineOptions({
  name: 'DataSourceEditDialog'
});

interface DataSourceForm extends DataSourceParam {
  id?: number;
}

const emit = defineEmits<{
  refresh: []
}>();

// 数据源类型列表
const dataSourceTypeList = [
  { label: 'MySQL', value: 'MYSQL' },
  { label: 'StarRocks', value: 'STARROCKS' },
  { label: 'Doris', value: 'DORIS' }
];

// 响应式数据
const formRef = ref<FormInstance>();
const dialogFormVisible = ref(false);
const title = ref('');
const testLoading = ref(false);
const saveLoading = ref(false);

const form = reactive<DataSourceForm>({
  name: '',
  type: '',
  host: '',
  port: '',
  userName: '',
  password: '',
  database: '',
  other: '', // 这里改为字符串
  note: ''
});

// 工具方法
function otherObjToJson(obj: Record<string, string> = {}): string {
  try {
    return Object.keys(obj).length ? JSON.stringify(obj, null, 2) : '';
  } catch {
    return '';
  }
}

function otherJsonToObj(str: string): Record<string, string> {
  if (!str || !str.trim()) return {};
  try {
    return JSON.parse(str);
  } catch {
    window.$message?.error('JDBC参数请填写合法的JSON对象，如 {"key":"value"}');
    return {};
  }
}

// 表单验证规则
const rules: FormRules<DataSourceForm> = {
  name: [{ required: true, message: '请输入数据源名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择数据库类型', trigger: 'change' }],
  host: [{ required: true, message: '请输入Host地址', trigger: 'blur' }],
  port: [{ required: true, message: '请输入端口号', trigger: 'blur' }],
  userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  database: [{ required: true, message: '请输入数据库名称', trigger: 'blur' }]
};

// 方法
const showEdit = (row?: any) => {
  dialogFormVisible.value = true;
  
  nextTick(() => {
    if (row) {
      title.value = '编辑数据源';
      Object.assign(form, {
        id: row.id,
        name: row.name,
        type: row.type,
        host: row.host,
        port: row.port,
        userName: row.userName,
        password: row.password,
        database: row.database,
        other: otherObjToJson(row.other || {}), // 对象转JSON字符串
        note: row.note || ''
      });
      
      console.log('填充后的表单数据:', { ...form });
    } else {
      title.value = '添加数据源';
      resetForm();
    }
  });
};

const resetForm = () => {
  Object.assign(form, {
    id: undefined,
    name: '',
    type: '',
    host: '',
    port: '',
    userName: '',
    password: '',
    database: '',
    other: '', // 字符串
    note: ''
  });
};

const close = () => {
  formRef.value?.clearValidate();
  formRef.value?.resetFields();
  dialogFormVisible.value = false;
  emit('refresh');
};

const test = async () => {
  if (!formRef.value) return;
  
  const valid = await formRef.value.validate().catch(() => false);
  if (!valid) return;
  
  testLoading.value = true;
  
  try {
    const params = {
      ...form,
      other: otherJsonToObj(form.other), // JSON字符串转对象
      id: form.id || 0
    };
    
    // 调用测试连接API
    const { data } = await doTest(params);

    if (data === 'SUCCESS') {
      window.$message?.success('连接测试成功');
    } else {
      window.$message?.error('连接测试失败，请检查配置参数');
    }
  } catch (error) {
    console.error('连接测试失败:', error);
    window.$message?.error('连接测试失败，请检查配置参数');
  } finally {
    testLoading.value = false;
  }
};

const save = async () => {
  if (!formRef.value) return;
  
  const valid = await formRef.value.validate().catch(() => false);
  if (!valid) return;
  
  saveLoading.value = true;
  
  try {
    const params = {
      ...form,
      other: otherJsonToObj(form.other), // JSON字符串转对象
      id: form.id ? Number(form.id) : undefined
    };
    
    // 调用保存API
    const { data } = await (form.id ? doEdit(params) : doInsert(params));
    
    if (data) {
      window.$message?.success(title.value === '编辑数据源' ? '更新成功' : '添加成功');
      close();
    } else {
      window.$message?.error('保存失败，请重试');
    }
  } catch (error) {
    console.error('保存失败:', error);
    window.$message?.error('保存失败，请重试');
  } finally {
    saveLoading.value = false;
  }
};

// 暴露方法给父组件
defineExpose({
  showEdit
});
</script>

<style lang="scss" scoped>
.dialog-header {
  display: flex;
  align-items: center;
  gap: 16px;
  width: 100%;
  box-sizing: border-box;

  .header-icon {
    width: 48px;
    height: 48px;
    background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 20px;
    flex-shrink: 0;
    box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  }

  .header-content {
    flex: 1;

    .header-title {
      margin: 0 0 4px 0;
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      line-height: 1.4;
    }

    .header-subtitle {
      margin: 0;
      font-size: 14px;
      color: #606266;
      line-height: 1.4;
    }
  }
}

.my-input {
  font-size: 14px !important;
  height: 40px; // 控制输入框宽度
}

.textarea-input {
  font-size: 14px !important;
  width: 100%;
  height: auto !important;
}

// 统一输入框和选择框的高度
:deep(.el-input__wrapper),
:deep(.el-select .el-input__wrapper) {
  height: 38px !important;
  line-height: 38px !important;
  padding: 0 11px;
}

// textarea输入框特殊处理
:deep(.textarea-input .el-input__wrapper) {
  height: auto !important;
  line-height: normal !important;
  min-height: 38px;
}

// 紧凑行距
:deep(.el-form-item) {
  margin-bottom: 16px !important; // 默认24px，改小一点
}

// 按钮样式
:deep(.el-button) {
  border-radius: 6px;
  font-weight: 500;
  padding: 10px 16px;
  
  &.el-button--primary {
    background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
    border: none;
    
    &:hover {
      opacity: 0.9;
      transform: translateY(-1px);
      box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
    }
  }
  
  &.el-button--warning {
    background: linear-gradient(135deg, #e6a23c 0%, #f56c6c 100%);
    border: none;
    color: white;
    
    &:hover {
      opacity: 0.9;
      transform: translateY(-1px);
      box-shadow: 0 4px 12px rgba(230, 162, 60, 0.4);
    }
  }
}
</style>

<style>
/* 数据源编辑弹窗样式 */
.datasource-edit-dialog,
.datasource-edit-dialog .el-dialog {
  /* 共享的基础样式 */
  border-radius: 8px !important;
  overflow: hidden !important;
  max-height: 80vh !important; /* 最大高度为视口高度的80% */
}

.datasource-edit-dialog {
  padding: 0px !important;
}

/* 弹窗主体样式 */
.datasource-edit-dialog .el-dialog {
  display: flex !important;
  flex-direction: column !important;
}

/* 弹窗内容区域 */
.datasource-edit-dialog .el-dialog__body {
  padding: 25px 35px 0px 30px !important;
  overflow-y: auto !important; /* 允许内容滚动 */
  flex: 1 !important;
}

/* 弹窗头部 */
.datasource-edit-dialog .el-dialog__header {
  padding: 15px 25px 10px 25px !important;
  background: linear-gradient(135deg, #f8fafe 0%, #f2f5fc 100%) !important;
  border-bottom: 1px solid #e8ecf2 !important;
  border-radius: 8px 8px 0 0 !important;
  margin: 0 !important;
  width: 100% !important;
  box-sizing: border-box !important;
}

/* 弹窗底部 */
.datasource-edit-dialog .el-dialog__footer {
  padding: 5px 30px 20px 30px !important;
}
</style> 