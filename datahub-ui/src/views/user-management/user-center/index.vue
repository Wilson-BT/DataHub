<template>
  <div class="user-center-container">
    <ElCard class="mb-16px">
      <template #header>
        <div class="card-header">
          <ElIcon class="mr-8px"><UserFilled /></ElIcon>
          <span class="text-18px font-600">个人中心</span>
        </div>
      </template>

      <div class="user-info-section">
        <div class="user-avatar">
          <ElAvatar :size="100" :icon="UserFilled" />
        </div>
        <div class="user-details">
          <h2>{{ userInfo.userName || '未登录' }}</h2>
          <p>角色：{{ roleInfo }}</p>
          <p>邮箱：{{ userInfo.email || '未设置' }}</p>
          <p>手机：{{ userInfo.phone || '未设置' }}</p>
        </div>
      </div>

      <ElDivider />

      <div class="password-section">
        <h3>修改密码</h3>
        <ElForm :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
          <ElFormItem label="原密码" prop="oldPassword">
            <ElInput v-model="passwordForm.oldPassword" type="password" show-password style="width: 300px" />
          </ElFormItem>

          <ElFormItem label="新密码" prop="newPassword">
            <ElInput v-model="passwordForm.newPassword" type="password" show-password style="width: 300px" />
          </ElFormItem>

          <ElFormItem label="确认密码" prop="confirmPassword">
            <ElInput v-model="passwordForm.confirmPassword" type="password" show-password style="width: 300px" />
          </ElFormItem>

          <ElFormItem>
            <ElButton type="primary" @click="changePassword">修改密码</ElButton>
          </ElFormItem>
        </ElForm>
      </div>
    </ElCard>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { UserFilled } from '@element-plus/icons-vue';
import type { FormInstance, FormRules } from 'element-plus';
import { useAuthStore } from '@/store/modules/auth';
import { updatePassword, type UpdatePasswordRequest } from '@/service/api/user';

defineOptions({
  name: 'UserCenter'
});

const authStore = useAuthStore();
const userInfo = ref(authStore.userInfo || {});

// 计算角色信息
const roleInfo = computed(() => {
  return userInfo.value.roles?.length > 0 ? userInfo.value.roles.join(', ') : '未知';
});

// 密码表单
const passwordFormRef = ref<FormInstance>();
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
});

// 密码表单验证规则
const passwordRules = reactive<FormRules>({
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ]
});

// 修改密码
const changePassword = async () => {
  if (!passwordFormRef.value) return;

  const valid = await passwordFormRef.value.validate();
  if (valid) {
    // 调用修改密码API
    // const requestData: UpdatePasswordRequest = {
    //   oldPassword: passwordForm.oldPassword,
    //   newPassword: passwordForm.newPassword
    // };

    const { error } = await updatePassword(passwordForm.oldPassword, passwordForm.newPassword);

    if (!error) {
      window.$message?.success('密码修改成功');
      // 清空表单
      passwordForm.oldPassword = '';
      passwordForm.newPassword = '';
      passwordForm.confirmPassword = '';
      passwordFormRef.value?.resetFields();
    } else {
      window.$message?.error(error.message || '密码修改失败');
    }
  }
};

// 页面加载时获取用户信息
onMounted(() => {
  // 可以在这里调用API获取更详细的用户信息
  if (authStore.isLogin) {
    userInfo.value = authStore.userInfo;
  }
});
</script>

<style scoped lang="scss">
.user-center-container {
  padding: 16px;
}

.card-header {
  display: flex;
  align-items: center;
}

.user-info-section {
  display: flex;
  align-items: center;
  padding: 20px 0;

  .user-avatar {
    margin-right: 30px;
  }

  .user-details {
    h2 {
      margin-top: 0;
      margin-bottom: 10px;
      font-size: 24px;
    }

    p {
      margin: 5px 0;
      color: #606266;
    }
  }
}

.settings-section, .password-section {
  padding: 10px 0;

  h3 {
    margin-bottom: 20px;
    font-size: 18px;
    font-weight: 500;
  }
}
</style>
