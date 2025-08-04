/**
 * 进度条路由守卫
 * 
 * 功能说明：
 * 1. 在路由切换时显示顶部进度条
 * 2. 提供视觉反馈，改善用户体验
 * 3. 自动管理进度条的显示和隐藏
 * 
 * 技术实现：
 * - 使用 NProgress 库显示进度条
 * - beforeEach: 路由开始切换时启动进度条
 * - afterEach: 路由切换完成时完成进度条
 * 
 * 使用场景：
 * - 页面跳转时的加载提示
 * - 异步路由组件加载时的等待提示
 * - 网络较慢时的用户体验优化
 */

import type { Router } from 'vue-router';

/**
 * 创建进度条路由守卫
 * 
 * 功能：
 * - 监听路由切换事件
 * - 自动控制进度条的显示状态
 * - 提供流畅的页面切换体验
 * 
 * 守卫逻辑：
 * 1. beforeEach 钩子：
 *    - 在路由开始切换时调用 NProgress.start()
 *    - 显示顶部进度条动画
 *    - 立即调用 next() 继续路由流程
 * 
 * 2. afterEach 钩子：
 *    - 在路由切换完成后调用 NProgress.done()
 *    - 完成并隐藏进度条
 *    - 无需调用 next()，因为路由已完成
 * 
 * 注意事项：
 * - NProgress 是全局对象，通过 window.NProgress 访问
 * - 使用可选链操作符 ?. 确保 NProgress 存在时才调用
 * - 进度条样式可通过 CSS 自定义
 * 
 * @param router Vue Router 实例
 */
export function createProgressGuard(router: Router) {
  // 路由开始切换时启动进度条
  router.beforeEach((_to, _from, next) => {
    window.NProgress?.start?.();
    next();
  });
  
  // 路由切换完成时完成进度条
  router.afterEach(_to => {
    window.NProgress?.done?.();
  });
}
