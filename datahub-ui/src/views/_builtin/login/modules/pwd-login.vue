<script setup lang="ts">
import { computed, ref } from 'vue';
import { User, Lock } from '@element-plus/icons-vue';
import { $t } from '@/locales';
import { useRouterPush } from '@/hooks/common/router';
import { useForm, useFormRules } from '@/hooks/common/form';
import { useAuthStore } from '@/store/modules/auth';

defineOptions({ name: 'PwdLogin' });

const authStore = useAuthStore();
const { toggleLoginModule } = useRouterPush();
const { formRef, validate } = useForm();

interface FormModel {
  userName: string;
  password: string;
}

const model = ref<FormModel>({
  userName: 'admin',
  password: '12345678'
});

const rules = computed<Record<keyof FormModel, App.Global.FormRule[]>>(() => {
  // inside computed to make locale ref, if not apply i18n, you can define it without computed
  const { formRules } = useFormRules();

  return {
    userName: formRules.userName,
    password: formRules.pwd
  };
});

async function handleSubmit() {
  await validate();
  await authStore.login(model.value.userName, model.value.password);
}

type AccountKey = 'super' | 'admin' | 'user';

interface Account {
  key: AccountKey;
  label: string;
  userName: string;
  password: string;
}

</script>

<template>
  <ElForm ref="formRef" :model="model" :rules="rules" size="large" :show-label="false" @keyup.enter="handleSubmit">
    <ElFormItem prop="userName">
      <ElInput
        v-model="model.userName"
        clearable
        :placeholder="$t('page.login.common.userNamePlaceholder')"
        type="text"
      >
        <template #prefix>
          <ElIcon><User /></ElIcon>
        </template>
      </ElInput>
    </ElFormItem>
    <ElFormItem prop="password">
      <ElInput
        v-model="model.password"
        clearable
        :placeholder="$t('page.login.common.passwordPlaceholder')"
        show-password
        type="password"
      >
        <template #prefix>
          <ElIcon><Lock /></ElIcon>
        </template>
      </ElInput>
    </ElFormItem>
    <ElButton
      class="login-btn"
      :loading="authStore.loginLoading"
      type="primary"
      @click="handleSubmit"
    >
      {{ $t('common.confirm') }}
    </ElButton>
    <!-- <div class="forgot-password-container">
      <ElButton
        class="forgot-password-btn"
        text
        type="primary"
        @click="toggleLoginModule('reset-pwd')"
      >
        {{ $t('page.login.pwdLogin.forgetPassword') }}
      </ElButton>
    </div> -->
  </ElForm>
</template>

<style scoped>
.login-btn {
  width: 100%;
  height: 50px;
}

.forgot-password-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.forgot-password-btn {
  font-size: 14px;
  padding: 0;
  height: auto;
}
</style>
