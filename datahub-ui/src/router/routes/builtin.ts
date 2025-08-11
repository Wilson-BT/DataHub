/**
 * 内置路由配置文件
 * 
 * 功能说明：
 * 1. 定义系统必需的内置路由
 * 2. 提供根路由和404路由配置
 * 3. 创建内置 Vue 路由实例
 * 
 * 内置路由类型：
 * - ROOT_ROUTE: 根路由，重定向到首页
 * - NOT_FOUND_ROUTE: 404路由，捕获所有未匹配的路径
 * 
 * 特点：
 * - 这些路由是系统运行的基础，不能删除
 * - 都标记为 constant: true，无需认证即可访问
 * - 在 Vue Router 中必须设置，确保路由系统正常工作
 */

import type { CustomRoute } from '@elegant-router/types';
import { layouts, views } from '../elegant/imports';
import { getRoutePath, transformElegantRoutesToVueRoutes } from '../elegant/transform';

/**
 * 动态获取首页重定向路径
 * 
 * 逻辑：
 * 1. 首先检查环境变量配置的 VITE_ROUTE_HOME 路由是否在用户权限路由中存在
 * 2. 如果存在，重定向到该路由
 * 3. 如果不存在，重定向到用户权限路由中的第一个路由
 * 4. 如果没有权限路由，则重定向到默认的 /home
 * 
 * @param to 目标路由
 * @returns 重定向路径
 */
function getHomeRedirectPath(): string {
  const defaultHomePath = getRoutePath(import.meta.env.VITE_ROUTE_HOME) || '/home';
  
  // 由于在路由配置阶段无法访问 Pinia store，这里先返回默认路径
  // 实际的权限检查和重定向逻辑应该在路由守卫中处理
  return defaultHomePath;
}
/**
 * 根路由配置
 * 
 * 功能：
 * - 处理根路径 "/" 的访问
 * - 自动重定向到应用首页
 * - 重定向目标从环境变量 VITE_ROUTE_HOME 获取，默认为 "/home"
 * 
 * 配置说明：
 * - name: 'root' - 路由名称
 * - path: '/' - 匹配根路径
 * - redirect: 重定向到首页路径
 * - constant: true - 标记为常量路由，无需认证
 */
export const ROOT_ROUTE: CustomRoute = {
  name: 'root',
  path: '/',
  redirect: getHomeRedirectPath(),
  meta: {
    title: 'root',
    constant: true
  }
};

/**
 * 404 Not Found 路由配置
 * 
 * 功能：
 * - 捕获所有未匹配的路径（通配符路由）
 * - 显示 404 错误页面
 * - 必须放在路由配置的最后，确保其他路由优先匹配
 * 
 * 配置说明：
 * - name: 'not-found' - 路由名称
 * - path: '/:pathMatch(.*)* - Vue Router 4 的通配符语法
 * - component: 使用空白布局 + 404 页面组件
 * - constant: true - 标记为常量路由，无需认证
 */
const NOT_FOUND_ROUTE: CustomRoute = {
  name: 'not-found',
  path: '/:pathMatch(.*)*',
  component: 'layout.blank$view.404',
  meta: {
    title: 'not-found',
    constant: true
  }
};

/**
 * 内置路由数组
 * 
 * 包含：
 * - ROOT_ROUTE: 根路由重定向
 * - NOT_FOUND_ROUTE: 404 通配符路由
 * 
 * 注意：
 * - 这些路由必须在 Vue Router 中设置
 * - 顺序很重要：根路由在前，404路由在最后
 * - 都标记为 constant，在路由守卫中会跳过认证检查
 */
const builtinRoutes: CustomRoute[] = [ROOT_ROUTE, NOT_FOUND_ROUTE];

/**
 * 创建内置 Vue 路由
 * 
 * 功能：
 * - 将内置路由转换为 Vue Router 可用的格式
 * - 应用布局和视图组件的映射
 * - 返回可直接用于 createRouter 的路由配置
 * 
 * 转换过程：
 * 1. 使用 transformElegantRoutesToVueRoutes 进行格式转换
 * 2. 绑定对应的布局组件（layouts）
 * 3. 绑定对应的视图组件（views）
 * 4. 应用懒加载优化
 * 
 * @returns Vue Router 格式的路由数组
 */
export function createBuiltinVueRoutes() {
  return transformElegantRoutesToVueRoutes(builtinRoutes, layouts, views);
}
