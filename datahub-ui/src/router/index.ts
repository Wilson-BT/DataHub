/**
 * 路由系统主入口文件
 * 
 * 功能说明：
 * 1. 创建 Vue Router 实例
 * 2. 配置路由历史模式（hash/history/memory）
 * 3. 设置路由守卫
 * 4. 导出 setupRouter 函数供 main.ts 使用
 * 
 * 技术特性：
 * - 支持多种历史模式：hash、history、memory
 * - 集成路由守卫系统
 * - 使用内置路由配置
 */

import type { App } from 'vue';
import {
  type RouterHistory,
  createMemoryHistory,
  createRouter,
  createWebHashHistory,
  createWebHistory
} from 'vue-router';
import { createBuiltinVueRoutes } from './routes/builtin';
import { createRouterGuard } from './guard';

// 从环境变量获取路由配置
const { VITE_ROUTER_HISTORY_MODE = 'history', VITE_BASE_URL } = import.meta.env;

/**
 * 路由历史模式映射表
 * - hash: 使用 URL hash 模式 (#/path)
 * - history: 使用 HTML5 History API 模式 (/path)
 * - memory: 使用内存模式（主要用于 SSR 或测试）
 */
const historyCreatorMap: Record<Env.RouterHistoryMode, (base?: string) => RouterHistory> = {
  hash: createWebHashHistory,
  history: createWebHistory,
  memory: createMemoryHistory
};

/**
 * 创建 Vue Router 实例
 * 
 * 配置说明：
 * - history: 根据环境变量选择历史模式
 * - routes: 使用内置路由配置（包含根路由和404路由）
 */
export const router = createRouter({
  history: historyCreatorMap[VITE_ROUTER_HISTORY_MODE](VITE_BASE_URL),
  routes: createBuiltinVueRoutes()
});

/**
 * 设置 Vue Router
 * 
 * 执行步骤：
 * 1. 将 router 实例注册到 Vue 应用
 * 2. 创建路由守卫（认证、权限、进度条、标题等）
 * 3. 等待路由准备完成
 * 
 * @param app Vue 应用实例
 */
export async function setupRouter(app: App) {
  app.use(router);
  createRouterGuard(router);
  await router.isReady();
}
