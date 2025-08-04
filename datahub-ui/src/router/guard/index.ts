/**
 * 路由守卫集合管理文件
 * 
 * 功能说明：
 * 1. 统一创建和管理所有路由守卫
 * 2. 确保守卫的执行顺序
 * 3. 提供路由守卫的统一入口
 * 
 * 守卫类型：
 * - Progress Guard: 进度条守卫，显示路由切换进度
 * - Route Guard: 核心路由守卫，处理认证和权限
 * - Title Guard: 标题守卫，动态设置页面标题
 * 
 * 执行顺序：
 * 1. Progress Guard (beforeEach) - 开始显示进度条
 * 2. Route Guard (beforeEach) - 认证和权限检查
 * 3. Title Guard (afterEach) - 设置页面标题
 * 4. Progress Guard (afterEach) - 隐藏进度条
 */

import type { Router } from 'vue-router';
import { createRouteGuard } from './route';
import { createProgressGuard } from './progress';
import { createDocumentTitleGuard } from './title';

/**
 * 创建路由守卫系统
 * 
 * 功能：
 * - 按顺序创建所有路由守卫
 * - 确保守卫之间的协调工作
 * - 提供完整的路由保护机制
 * 
 * 守卫说明：
 * 1. createProgressGuard: 创建进度条守卫
 *    - beforeEach: 路由开始时显示进度条
 *    - afterEach: 路由完成时隐藏进度条
 * 
 * 2. createRouteGuard: 创建核心路由守卫
 *    - 用户认证检查（登录状态验证）
 *    - 权限验证（角色权限检查）
 *    - 路由重定向逻辑
 *    - 初始化路由数据
 * 
 * 3. createDocumentTitleGuard: 创建页面标题守卫
 *    - 根据路由 meta 信息动态设置页面标题
 *    - 支持国际化标题
 * 
 * @param router Vue Router 实例
 */
export function createRouterGuard(router: Router) {
  createProgressGuard(router);
  createRouteGuard(router);
  createDocumentTitleGuard(router);
}
