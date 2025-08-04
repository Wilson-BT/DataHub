<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑用户' : '添加用户'"
    width="500px"
    destroy-on-close
    :close-on-click-modal="false"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="80px"
      size="default"
    >
      <el-form-item label="用户编码" prop="userCode">
        <el-input v-model.trim="form.userCode" placeholder="请输入用户编码" :disabled="isEdit" />
      </el-form-item>
      <el-form-item label="用户名" prop="userName">
        <el-input v-model.trim="form.userName" placeholder="请输入用户名" />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input v-model.trim="form.password" placeholder="请输入密码" type="password" />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model.trim="form.email" placeholder="请输入邮箱" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model.trim="form.phone" placeholder="请输入手机号" />
      </el-form-item>
      <el-form-item label="角色" prop="roleId">
        <el-select v-model="form.roleId" placeholder="请选择角色" style="width: 100%">
          <el-option
            v-for="item in roleOptions"
            :key="item.id"
            :label="item.roleName"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="loading">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage } from 'element-plus';
import { addUser, updateUser } from '@/service/api/user';
import { getRoleNameList } from '@/service/api/role';

defineOptions({
  name: 'UserEditDialog'
});

// 定义表单数据类型
interface UserForm {
  id?: number;
  userCode: string;
  userName: string;
  password: string;
  email: string;
  phone: string;
  roleId: number | string;
  roleName?: string;
}

// 定义角色选项类型
interface RoleOption {
  id: number;
  roleName: string;
}

// 定义组件属性
const props = defineProps<{
  onSuccess?: () => void;
}>();

// 定义组件事件
const emit = defineEmits(['success']);

// 响应式数据
const dialogVisible = ref(false);
const isEdit = ref(false);
const loading = ref(false);
const formRef = ref<FormInstance>();
const roleOptions = ref<RoleOption[]>([]);

// 表单数据
const form = reactive<UserForm>({
  userCode: '',
  userName: '',
  password: '',
  email: '',
  phone: '',
  roleId: ''
});

// 表单验证规则
const rules = reactive<FormRules<UserForm>>({
  userCode: [
    { required: true, message: '请输入用户编码', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  userName: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: !isEdit.value, message: '请输入密码', trigger: 'blur' },
    { pattern: /^\w{6,25}$/, message: '长度在 6 到 20 个字符，只能为数字、字母、下划线', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  roleId: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
});

// 获取角色列表
const fetchRoleList = async () => {
  try {
    const { data } = await getRoleNameList();
    console.log('获取角色列表:', data);
    roleOptions.value = data || [];
    // 确保每个角色选项的ID是数字类型
    roleOptions.value = roleOptions.value.map(role => ({
      ...role,
      id: Number(role.id)
    }));
  } catch (error) {
    console.error('获取角色列表失败:', error);
  }
};

// 重置表单
const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields();
  }
  Object.assign(form, {
    userCode: '',
    userName: '',
    password: '',
    email: '',
    phone: '',
    roleId: ''
  });
};

// 打开弹窗
const open = async (row?: any) => {
  dialogVisible.value = true;
  resetForm();
  // 先获取角色列表
  await fetchRoleList();

  if (row) {
    isEdit.value = true;
    console.log('编辑用户:', row);

    // 编辑模式，先填充基本表单
    Object.assign(form, {
      id: row.id,
      userCode: row.userCode,
      userName: row.userName,
      password: '', // 编辑时不显示密码
      email: row.email,
      phone: row.phone,
      // 暂时不设置roleId，下面会处理
      roleId: row.roleId
    });

    // // 处理角色选择
    // if (roleOptions.value.length > 0 && row.roleId) {
    //   // 优先尝试通过roleName匹配角色
    //     // 如果没有roleName但有roleId
    //     const roleId = Number(row.roleId);
    //     const roleById = roleOptions.value.find(role => Number(role.id) === roleId);
    //     if (roleById) {
    //       console.log('通过roleId匹配到角色:', roleById);
    //       form.roleId = roleById.id;
    //     } else {
    //       form.roleId = row.roleId;
    //     }
    // } else {
    //   console.warn('角色列表为空，使用原始roleId:', row.roleId);
    //   form.roleId = row.roleId;
    // }
  } else {
    isEdit.value = false;
  }
};

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (!valid) return;

    loading.value = true;
    try {
      const api = isEdit.value ? updateUser : addUser;
      await api(form);

      // 提示成功
      ElMessage.success(isEdit.value ? '更新成功' : '添加成功');

      // 关闭弹窗并刷新列表
      dialogVisible.value = false;
      if (props.onSuccess) {
        props.onSuccess();
      }
      emit('success');
    } catch (error) {
      console.error(isEdit.value ? '更新用户失败:' : '添加用户失败:', error);
      window.$message?.error(isEdit.value ? '更新失败' : '添加失败');
    } finally {
      loading.value = false;
    }
  });
};

// 暴露方法给父组件
defineExpose({
  open
});
</script>

<style scoped>
.el-dialog :deep(.el-dialog__body) {
  padding-top: 10px;
  padding-bottom: 0;
}
</style>
