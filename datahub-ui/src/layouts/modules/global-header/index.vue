<script setup lang="ts">
import { useFullscreen } from '@vueuse/core';
import { useAppStore } from '@/store/modules/app';
import { useThemeStore } from '@/store/modules/theme';
import { GLOBAL_HEADER_MENU_ID } from '@/constants/app';
import GlobalLogo from '../global-logo/index.vue';
import GlobalBreadcrumb from '../global-breadcrumb/index.vue';
// 注释掉不需要的组件导入
// import GlobalSearch from '../global-search/index.vue';
// import ThemeButton from './components/theme-button.vue';
import UserAvatar from './components/user-avatar.vue';

defineOptions({ name: 'GlobalHeader' });

interface Props {
  /** Whether to show the logo */
  showLogo?: App.Global.HeaderProps['showLogo'];
  /** Whether to show the menu toggler */
  showMenuToggler?: App.Global.HeaderProps['showMenuToggler'];
  /** Whether to show the menu */
  showMenu?: App.Global.HeaderProps['showMenu'];
}

defineProps<Props>();

const appStore = useAppStore();
const themeStore = useThemeStore();
// 保留但不使用全屏功能
const { isFullscreen, toggle } = useFullscreen();
</script>

<template>
  <DarkModeContainer class="h-full flex-y-center px-12px shadow-header">
    <GlobalLogo
      v-if="showLogo"
      class="h-full"
      :style="{
        width: appStore.siderCollapse
          ? themeStore.sider.collapsedWidth + 'px'
          : themeStore.sider.width + 'px',
        transition: 'width 0.3s ease-in-out'
      }"
    />
    <MenuToggler v-if="showMenuToggler" :collapsed="appStore.siderCollapse" @click="appStore.toggleSiderCollapse" />
    <div v-if="showMenu" :id="GLOBAL_HEADER_MENU_ID" class="h-full flex-y-center flex-1-hidden"></div>
    <div v-else class="h-full flex-y-center flex-1-hidden">
      <GlobalBreadcrumb v-if="!appStore.isMobile" class="ml-12px" />
    </div>
    <div class="h-full flex-y-center justify-end">
      <!-- 注释掉搜索按钮 -->
      <!-- <GlobalSearch /> -->

      <!-- 注释掉全屏按钮 -->
      <!-- <div>
        <FullScreen v-if="!appStore.isMobile" :full="isFullscreen" @click="toggle" />
      </div> -->

      <!-- 注释掉国际化按钮 -->
      <!-- <LangSwitch
        v-if="themeStore.header.multilingual.visible"
        :lang="appStore.locale"
        :lang-options="appStore.localeOptions"
        @change-lang="appStore.changeLocale"
      /> -->

      <!-- 注释掉主题切换按钮 -->
<!--      <ThemeSchemaSwitch-->
<!--        :theme-schema="themeStore.themeScheme"-->
<!--        :is-dark="themeStore.darkMode"-->
<!--        @switch="themeStore.toggleThemeScheme"-->
<!--      />-->

      <!-- 注释掉主题设置按钮 -->
      <!-- <div>
        <ThemeButton />
      </div> -->

      <!-- 保留用户头像 -->
      <UserAvatar />
    </div>
  </DarkModeContainer>
</template>

<style scoped></style>
