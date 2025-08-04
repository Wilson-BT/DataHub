/**
 * 自定义路由配置文件
 * 
 * 功能说明：
 * 1. 定义 customRoutes 数组（手动配置的特殊路由）
 * 2. 合并自动生成的路由和自定义路由
 * 3. 创建静态路由和认证路由
 * 4. 提供路由权限分离逻辑
 * 
 * 路由类型：
 * - 自动生成路由：基于 /src/views/ 目录结构自动创建
 * - 自定义路由：需要特殊配置的路由（如异常页面）
 * - 常量路由：无需认证即可访问的路由
 * - 认证路由：需要登录和权限验证的路由
 * 
 * @link https://github.com/soybeanjs/elegant-router?tab=readme-ov-file#custom-route
 */

import type { CustomRoute, ElegantConstRoute, ElegantRoute } from '@elegant-router/types';
import { generatedRoutes } from '../elegant/routes';
import { layouts, views } from '../elegant/imports';
import { transformElegantRoutesToVueRoutes } from '../elegant/transform';

/**
 * 自定义路由配置数组
 * 
 * 用途：定义需要特殊配置的路由，如：
 * - 异常页面路由（403、404、500）
 * - 需要特殊权限的路由
 * - 复杂的嵌套路由结构
 * 
 * 注意：
 * - 普通页面路由会由 elegant-router 自动生成，无需在此配置
 * - 此处配置的路由会与自动生成的路由合并
 */
const customRoutes: CustomRoute[] = [
  // {
  //   name: 'exception',
  //   path: '/exception',
  //   component: 'layout.base',
  //   meta: {
  //     title: 'exception',
  //     i18nKey: 'route.exception',
  //     icon: 'ant-design:exception-outlined',
  //     order: 4
  //   },
  //   children: [
  //     {
  //       name: 'exception_403',
  //       path: '/exception/403',
  //       component: 'view.403',
  //       meta: {
  //         title: 'exception_403',
  //         i18nKey: 'route.exception_403',
  //         icon: 'ic:baseline-block'
  //       }
  //     },
  //     {
  //       name: 'exception_404',
  //       path: '/exception/404',
  //       component: 'view.404',
  //       meta: {
  //         title: 'exception_404',
  //         i18nKey: 'route.exception_404',
  //         icon: 'ic:baseline-web-asset-off'
  //       }
  //     },
  //     {
  //       name: 'exception_500',
  //       path: '/exception/500',
  //       component: 'view.500',
  //       meta: {
  //         title: 'exception_500',
  //         i18nKey: 'route.exception_500',
  //         icon: 'ic:baseline-wifi-off'
  //       }
  //     }
  //   ]
  // }
];

/**
 * 创建静态路由配置
 * 
 * 功能：将所有路由（自定义 + 自动生成）分类为：
 * - constantRoutes: 常量路由（无需认证，如登录页、错误页）
 * - authRoutes: 认证路由（需要登录和权限验证）
 * 
 * 分类依据：
 * - 如果路由的 meta.constant 为 true，则为常量路由
 * - 否则为认证路由
 * 
 * @returns 包含常量路由和认证路由的对象
 */
export function createStaticRoutes() {
  const constantRoutes: ElegantRoute[] = [];
  const authRoutes: ElegantRoute[] = [];

  // 合并自定义路由和自动生成的路由
  [...customRoutes, ...generatedRoutes].forEach(item => {
    if (item.meta?.constant) {
      constantRoutes.push(item);
    } else {
      authRoutes.push(item);
    }
  });

  return {
    constantRoutes,
    authRoutes
  };
}

/**
 * 获取认证后的 Vue 路由
 * 
 * 功能：将 elegant-router 格式的路由转换为 Vue Router 可用的格式
 * 
 * 转换过程：
 * 1. 处理布局组件和视图组件的映射
 * 2. 转换路由结构为 Vue Router 格式
 * 3. 应用懒加载和代码分割
 * 
 * @param routes Elegant 格式的路由数组
 * @returns Vue Router 格式的路由数组
 */
export function getAuthVueRoutes(routes: ElegantConstRoute[]) {
  return transformElegantRoutesToVueRoutes(routes, layouts, views);
}
