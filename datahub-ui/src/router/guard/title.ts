/**
 * 页面标题路由守卫
 * 
 * 功能说明：
 * 1. 根据路由信息动态设置页面标题
 * 2. 支持国际化标题显示
 * 3. 提供更好的 SEO 和用户体验
 * 
 * 技术实现：
 * - 使用 @vueuse/core 的 useTitle 功能
 * - 从路由 meta 信息获取标题配置
 * - 支持 i18nKey 国际化和 title 直接设置两种方式
 * 
 * 标题优先级：
 * 1. i18nKey: 国际化标题键名（优先使用）
 * 2. title: 直接设置的标题文本（备选方案）
 */

import { useTitle } from '@vueuse/core';
import type { Router } from 'vue-router';
import { $t } from '@/locales';

/**
 * 创建页面标题路由守卫
 * 
 * 功能：
 * - 监听路由切换完成事件
 * - 自动更新浏览器标签页标题
 * - 支持多语言标题显示
 * 
 * 工作流程：
 * 1. 路由切换完成后触发 afterEach 钩子
 * 2. 从目标路由的 meta 信息中提取标题配置
 * 3. 根据配置类型决定标题内容：
 *    - 如果有 i18nKey，使用国际化函数 $t() 获取翻译
 *    - 否则直接使用 title 字段的值
 * 4. 使用 useTitle 更新页面标题
 * 
 * 路由 meta 配置示例：
 * ```typescript
 * meta: {
 *   i18nKey: 'route.home',  // 国际化键名（推荐）
 *   title: 'Home Page'      // 直接标题（备选）
 * }
 * ```
 * 
 * 注意事项：
 * - 使用 afterEach 钩子，确保路由已完全切换
 * - i18nKey 优先级高于 title
 * - 标题更新是响应式的，语言切换时会自动更新
 * 
 * @param router Vue Router 实例
 */
export function createDocumentTitleGuard(router: Router) {
  router.afterEach(to => {
    // 从路由 meta 中提取标题配置
    const { i18nKey, title } = to.meta;

    // 确定最终的页面标题
    // 优先使用国际化标题，否则使用直接设置的标题
    const documentTitle = i18nKey ? $t(i18nKey) : title;

    // 更新浏览器标签页标题
    useTitle(documentTitle);
  });
}
