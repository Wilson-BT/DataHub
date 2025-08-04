<script setup lang="ts">
import { computed } from 'vue';
import type { Component } from 'vue';
import { useAppStore } from '@/store/modules/app';
import { useThemeStore } from '@/store/modules/theme';
import { loginModuleRecord } from '@/constants/app';
import PwdLogin from './modules/pwd-login.vue';
import ResetPwd from './modules/reset-pwd.vue';
import BindWechat from './modules/bind-wechat.vue';

defineOptions({ name: 'LoginPage' });

interface Props {
  /** The login module */
  module?: UnionKey.LoginModule;
}

const props = defineProps<Props>();

const appStore = useAppStore();
const themeStore = useThemeStore();

interface LoginModule {
  label: string;
  component: Component;
}

const moduleMap: Record<UnionKey.LoginModule, LoginModule> = {
  'pwd-login': {
    label: loginModuleRecord['pwd-login'],
    component: PwdLogin
  },
  // 'reset-pwd': {
  //   label: loginModuleRecord['reset-pwd'],
  //   component: ResetPwd
  // },
  // 'bind-wechat': {
  //   label: loginModuleRecord['bind-wechat'],
  //   component: BindWechat
  // }
};

const activeModule = computed(() => {
  const active = props.module || 'pwd-login';
  return moduleMap[active];
});

const bgStyle = computed(() => {
  // 蓝色渐变背景，与datahub-web保持一致
  const bgColor = 'linear-gradient(to bottom right, #667eea 0%, #764ba2 100%)';
  
  return {
    background: bgColor
  };
});
</script>

<template>
  <div class="login-page" :style="bgStyle">
    <!-- 波浪动画背景 -->
    <icon-local-background class="waves-background" />
    
    <div class="login-container">
      <div class="login-card">
        <!-- 左侧图片 -->
        <div class="left-img">
          <img src="/left_img_1.png" alt="Login Image" />
        </div>
        
        <!-- 右侧登录表单 -->
        <div class="right-form">
          <header class="logo-header">
            <img src="/DataHubLogo.png" alt="DataHub Logo" class="datahub-logo" />
          </header>
          
          <main class="pt-24px">
            <div class="pt-24px">
              <component :is="activeModule.component" />
            </div>
          </main>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  overflow: hidden;
}

.waves-background {
  position: fixed;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  opacity: 0.6;
  overflow: hidden;
}

/* 波浪动画样式 */
.waves-background :deep(.waves) {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 200%;
  height: 100px;
  animation: wave 10s linear infinite;
}

@keyframes wave {
  0% {
    transform: translateX(0);
  }
  100% {
    transform: translateX(-50%);
  }
}

.login-container {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  padding: 20px;
}

.login-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 1000px;
  max-width: 95vw;
  padding: 45px;
  background: rgba(240, 245, 255, 0.9);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 15px;
  backdrop-filter: blur(15px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
  opacity: 0;
  transform: translateY(30px);
  animation: fadeInUp 0.6s ease-out 0.2s forwards;
}

.left-img {
  width: 50%;
  opacity: 0;
  transform: translateX(-60px);
  animation: slideInLeft 0.7s ease-out 0.4s forwards;
}

.left-img img {
  width: 100%;
  height: auto;
  border-radius: 10px;
}

.right-form {
  width: 45%;
}

.logo-header {
  width: 100%;
  position: relative;
}

.datahub-logo {
  width: 100%;
  height: auto;
  object-fit: contain;
  transform: translate(-15px, 10px);
  transition: transform 0.3s ease;
}

@keyframes fadeInUp {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideInLeft {
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

/* 响应式设计 - 简化版 */
@media (max-width: 768px) {
  .login-card {
    width: 95vw;
    padding: 24px;
    flex-direction: column;
    min-height: auto;
  }
  
  .left-img {
    display: none;
  }
  
  .right-form {
    width: 100%;
  }
  
  .datahub-logo {
    transform: translate(0, 0);
    max-width: 280px;
    margin: 0 auto;
  }
}
</style>
