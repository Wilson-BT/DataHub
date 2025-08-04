<script setup lang="ts">
import type { RouteKey } from '@elegant-router/types';
import { useRouter } from 'vue-router';
import { GLOBAL_HEADER_MENU_ID, GLOBAL_SIDER_MENU_ID } from '@/constants/app';
import { useAppStore } from '@/store/modules/app';
import { useThemeStore } from '@/store/modules/theme';
import { useRouterPush } from '@/hooks/common/router';
import FirstLevelMenu from '../components/first-level-menu.vue';
import { useMenu, useMixMenuContext } from '../../../context';
import MenuItem from '../components/menu-item.vue';

defineOptions({
  name: 'HorizontalMixMenu'
});

const appStore = useAppStore();
const router = useRouter();
const themeStore = useThemeStore();
const { routerPushByKeyWithMetaQuery } = useRouterPush();
const { allMenus, childLevelMenus, activeFirstLevelMenuKey, setActiveFirstLevelMenuKey } = useMixMenuContext();
const { selectedKeyDummy, handleSelect } = useMenu();

function handleSelectMixMenu(menu: App.Global.Menu) {
  setActiveFirstLevelMenuKey(menu.key);

  if (!menu.children?.length) {
    // 没有子菜单的情况，直接导航
    routerPushByKeyWithMetaQuery(menu.routeKey);
  } else {
    // 有子菜单的情况，使用路径导航以触发路由守卫重定向
    console.log(`[混合菜单导航] 检测到有子菜单的一级菜单: ${menu.key}, 使用路径导航触发重定向`);
    const routes = router.getRoutes();
    const targetRoute = routes.find((route: any) => route.name === menu.routeKey);
    
    if (targetRoute) {
      router.push(targetRoute.path);
    } else {
      // 兜底方案，使用原来的逻辑
      routerPushByKeyWithMetaQuery(menu.routeKey);
    }
  }
}
</script>

<template>
  <Teleport :to="`#${GLOBAL_HEADER_MENU_ID}`">
    <ElMenu
      ellipsis
      class="w-full"
      mode="horizontal"
      :default-active="selectedKeyDummy"
      @select="val => handleSelect(val as RouteKey)"
    >
      <MenuItem v-for="item in childLevelMenus" :key="item.key" :item="item" :index="item.key" />
    </ElMenu>
  </Teleport>
  <Teleport :to="`#${GLOBAL_SIDER_MENU_ID}`">
    <FirstLevelMenu
      :menus="allMenus"
      :active-menu-key="activeFirstLevelMenuKey"
      :sider-collapse="appStore.siderCollapse"
      :dark-mode="themeStore.darkMode"
      :theme-color="themeStore.themeColor"
      @select="handleSelectMixMenu"
      @toggle-sider-collapse="appStore.toggleSiderCollapse"
    />
  </Teleport>
</template>

<style scoped></style>
