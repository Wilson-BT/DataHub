# DataHub-UI 导航配置指南

## 📋 概述

本文档详细说明了如何在 DataHub-UI 项目中添加新的一级导航菜单，包括"数据治理"和"系统设置"两个新增的导航项。

## 🎯 已完成的工作

### 1. 页面组件创建

#### 数据治理页面
- **文件位置**: `src/views/data-governance/index.vue`
- **功能特性**:
  - 数据质量监控卡片
  - 数据标准管理卡片
  - 数据安全管理卡片
  - 数据血缘追踪卡片
  - 数据治理概览统计

#### 系统设置页面
- **文件位置**: `src/views/system-settings/index.vue`
- **功能特性**:
  - 用户管理卡片
  - 角色权限管理卡片
  - 系统监控卡片
  - 系统配置卡片
  - 系统状态实时监控

### 2. 路由配置

#### 自定义路由添加
在 `src/router/routes/index.ts` 中添加了两个新的自定义路由：

```typescript
const customRoutes: CustomRoute[] = [
  {
    name: 'data-governance',
    path: '/data-governance',
    component: 'layout.base$view.data-governance',
    meta: {
      title: 'data-governance',
      i18nKey: 'route.data-governance',
      icon: 'carbon:data-structured',
      order: 2
    }
  },
  {
    name: 'system-settings',
    path: '/system-settings',
    component: 'layout.base$view.system-settings',
    meta: {
      title: 'system-settings',
      i18nKey: 'route.system-settings',
      icon: 'carbon:settings',
      order: 8
    }
  }
];
```

#### 路由配置说明
- **name**: 路由名称，用于编程式导航
- **path**: URL路径
- **component**: 组件路径，使用 `layout.base$view.组件名` 格式
- **meta.title**: 路由标题
- **meta.i18nKey**: 国际化键名
- **meta.icon**: 菜单图标（使用 Iconify 图标）
- **meta.order**: 菜单显示顺序

### 3. 国际化配置

#### 中文配置
在 `src/locales/langs/zh-cn.ts` 中添加：
```typescript
route: {
  // ... 其他配置
  'data-governance': '数据治理',
  'system-settings': '系统设置',
  // ... 其他配置
}
```

#### 英文配置
在 `src/locales/langs/en-us.ts` 中添加：
```typescript
route: {
  // ... 其他配置
  'data-governance': 'Data Governance',
  'system-settings': 'System Settings',
  // ... 其他配置
}
```

## 📊 导航菜单顺序

当前的导航菜单显示顺序（按 order 值排序）：

1. **首页** (order: 1) - `home`
2. **数据治理** (order: 2) - `data-governance` ✨ 新增
3. **系统功能** (order: 3) - `function`
4. **文档** (order: 4) - `document`
5. **关于** (order: 10) - `about`
6. **系统设置** (order: 8) - `system-settings` ✨ 新增
7. **系统管理** (order: 9) - `manage`

## 🚀 如何使用

### 访问新页面
- 数据治理: `http://localhost:9527/data-governance`
- 系统设置: `http://localhost:9527/system-settings`

### 编程式导航
```typescript
// 在组件中使用
import { useRouter } from 'vue-router';

const router = useRouter();

// 跳转到数据治理
router.push('/data-governance');

// 跳转到系统设置
router.push('/system-settings');
```

## 🔧 自定义和扩展

### 添加子菜单
如果需要为数据治理或系统设置添加子菜单，可以在路由配置中添加 `children` 数组：

```typescript
{
  name: 'data-governance',
  path: '/data-governance',
  component: 'layout.base',
  meta: {
    title: 'data-governance',
    i18nKey: 'route.data-governance',
    icon: 'carbon:data-structured',
    order: 2
  },
  children: [
    {
      name: 'data-governance_quality',
      path: '/data-governance/quality',
      component: 'view.data-governance_quality',
      meta: {
        title: 'data-governance_quality',
        i18nKey: 'route.data-governance_quality',
        icon: 'carbon:data-quality',
        order: 1
      }
    }
  ]
}
```

### 修改图标
图标使用 Iconify 图标库，可以在 [Iconify](https://iconify.design/) 网站搜索合适的图标：

```typescript
// 常用图标示例
icon: 'carbon:data-structured',      // 数据结构图标
icon: 'carbon:settings',             // 设置图标
icon: 'carbon:user-management',      // 用户管理图标
icon: 'carbon:security',             // 安全图标
icon: 'carbon:dashboard',            // 仪表盘图标
```

### 权限控制
如果需要对特定角色显示菜单，可以在 meta 中添加 roles 配置：

```typescript
meta: {
  title: 'system-settings',
  i18nKey: 'route.system-settings',
  icon: 'carbon:settings',
  order: 8,
  roles: ['R_ADMIN', 'R_SUPER']  // 只有管理员和超级管理员可见
}
```

## 🎨 样式和主题

### 卡片样式
两个页面都使用了统一的卡片样式：
- 悬停效果：`transform: translateY(-2px)`
- 图标大小：48px
- 主题色：使用 CSS 变量 `var(--el-color-primary)`

### 响应式设计
使用 Element Plus 的栅格系统：
- 桌面端：每行4个卡片 (span="6")
- 移动端：可根据需要调整为每行2个或1个卡片

## 📝 注意事项

1. **路由生成**: 项目使用 elegant-router 自动生成路由，但自定义路由需要手动添加到 `customRoutes` 数组中。

2. **TypeScript 类型**: 添加新路由后可能会出现 TypeScript 类型错误，这是正常的，因为类型定义是自动生成的。

3. **图标加载**: 确保使用的图标在 Iconify 库中存在，否则可能显示为空白。

4. **国际化**: 每个新路由都需要在中英文语言文件中添加对应的翻译。

5. **权限验证**: 如果页面需要权限验证，记得在 meta 中添加 roles 配置。

## 🔄 后续扩展建议

1. **数据治理模块**:
   - 添加数据质量详情页
   - 添加数据标准配置页
   - 添加数据血缘图谱页
   - 添加数据安全策略页

2. **系统设置模块**:
   - 添加用户管理详情页
   - 添加角色权限配置页
   - 添加系统参数配置页
   - 添加系统监控详情页

3. **功能增强**:
   - 添加面包屑导航
   - 添加页面加载动画
   - 添加错误边界处理
   - 添加页面权限验证

通过以上配置，您已经成功在 DataHub-UI 项目中添加了"数据治理"和"系统设置"两个一级导航菜单！ 