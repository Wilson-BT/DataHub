# DataHub 路由系统说明文档

## 📁 目录结构概览

```
src/router/
├── index.ts                 # 路由系统主入口
├── routes/                  # 路由配置目录
│   ├── index.ts            # 自定义路由配置
│   └── builtin.ts          # 内置路由配置
├── guard/                   # 路由守卫目录
│   ├── index.ts            # 守卫集合管理
│   ├── route.ts            # 核心路由守卫
│   ├── progress.ts         # 进度条守卫
│   └── title.ts            # 页面标题守卫
└── elegant/                 # 自动路由生成目录
    ├── routes.ts           # 自动生成的路由配置 ⚠️
    ├── imports.ts          # 自动生成的组件导入 ⚠️
    └── transform.ts        # 路由转换工具 ⚠️
```

> ⚠️ **注意**：`elegant/` 目录下的文件由 `@elegant-router/vue` 插件自动生成，请勿手动修改！

## 🔧 核心文件说明

### 1. `index.ts` - 路由系统主入口

**功能**：
- 创建 Vue Router 实例
- 配置路由历史模式（hash/history/memory）
- 设置路由守卫
- 导出 setupRouter 函数供 main.ts 使用

**关键特性**：
- 支持多种历史模式：hash、history、memory
- 集成路由守卫系统
- 使用内置路由配置

### 2. `routes/` - 路由配置目录

#### `routes/index.ts` - 自定义路由配置

**功能**：
- 定义 customRoutes 数组（手动配置的特殊路由）
- 合并自动生成的路由和自定义路由
- 创建静态路由和认证路由
- 提供路由权限分离逻辑

**路由类型**：
- 自动生成路由：基于 `/src/views/` 目录结构自动创建
- 自定义路由：需要特殊配置的路由（如异常页面）
- 常量路由：无需认证即可访问的路由
- 认证路由：需要登录和权限验证的路由

#### `routes/builtin.ts` - 内置路由配置

**功能**：
- 定义系统必需的内置路由
- 提供根路由和404路由配置
- 创建内置 Vue 路由实例

**内置路由**：
- `ROOT_ROUTE`: 根路由，重定向到首页
- `NOT_FOUND_ROUTE`: 404路由，捕获所有未匹配的路径

### 3. `guard/` - 路由守卫目录

#### `guard/index.ts` - 守卫集合管理

**功能**：统一创建和管理所有路由守卫

**执行顺序**：
1. Progress Guard (beforeEach) - 开始显示进度条
2. Route Guard (beforeEach) - 认证和权限检查
3. Title Guard (afterEach) - 设置页面标题
4. Progress Guard (afterEach) - 隐藏进度条

#### `guard/route.ts` - 核心路由守卫

**功能**：
- 用户认证检查（登录状态验证）
- 权限验证（角色权限检查）
- 路由重定向逻辑
- 初始化路由数据

**重定向规则**：
- 已登录访问登录页 → 跳转到首页
- 常量路由 → 直接允许访问
- 未登录访问认证路由 → 跳转到登录页
- 权限不足 → 跳转到403页面
- 正常访问 → 继续路由流程

#### `guard/progress.ts` - 进度条守卫

**功能**：
- 在路由切换时显示顶部进度条
- 使用 NProgress 库
- 自动管理进度条的显示和隐藏

#### `guard/title.ts` - 页面标题守卫

**功能**：
- 根据路由信息动态设置页面标题
- 支持国际化标题显示
- 使用 @vueuse/core 的 useTitle 功能

### 4. `elegant/` - 自动路由生成目录

#### `elegant/routes.ts` - 自动生成的路由配置

**功能**：
- 基于 `/src/views/` 目录结构自动生成路由配置
- 支持嵌套路由、动态路由、权限路由
- 自动处理路由元信息（meta）

**生成规则**：
- 文件夹结构 → 路由层级结构
- 文件名 → 路由名称和路径
- `[param]` 文件名 → 动态路由参数
- `index.vue` → 默认子路由

#### `elegant/imports.ts` - 自动生成的组件导入

**功能**：
- 自动导入所有布局组件（layouts）
- 自动导入所有页面组件（views）
- 使用懒加载优化性能

**组件类型**：
- `layouts`: 布局组件，定义页面的整体结构
- `views`: 页面组件，具体的业务页面内容

#### `elegant/transform.ts` - 路由转换工具

**功能**：
- 将 elegant-router 格式的路由转换为 Vue Router 格式
- 处理布局和视图组件的组合映射
- 支持单层和多层路由结构转换

**转换特性**：
- 单层路由：直接转换为 Vue Router 格式
- 多层路由：处理父子路由关系
- 动态路由：自动添加 props: true
- 重定向：自动设置到第一个子路由

## 🔄 工作流程

```mermaid
graph TD
    A[页面组件 /src/views/] --> B[elegant-router 插件扫描]
    B --> C[生成 elegant/routes.ts]
    B --> D[生成 elegant/imports.ts]
    B --> E[生成 elegant/transform.ts]
    
    F[自定义路由 routes/index.ts] --> G[合并路由配置]
    C --> G
    H[内置路由 routes/builtin.ts] --> G
    
    G --> I[创建 Vue Router 实例]
    I --> J[应用路由守卫]
    J --> K[最终路由系统]
```

## 🛡️ 权限控制

### 路由权限级别

1. **常量路由** (`constant: true`)
   - 无需认证即可访问
   - 如：登录页、错误页

2. **认证路由** (默认)
   - 需要登录后才能访问
   - 如：大部分业务页面

3. **权限路由** (`roles: ['R_ADMIN']`)
   - 需要特定角色权限才能访问
   - 如：系统管理页面

### 权限验证流程

1. 检查路由是否为常量路由
2. 验证用户登录状态（token）
3. 检查用户角色权限
4. 执行相应的跳转或拦截

## 🎯 最佳实践

### 1. 页面组件开发

```typescript
// 推荐的页面组件结构
// src/views/user/profile/index.vue

<template>
  <div>用户资料页面</div>
</template>

<script setup lang="ts">
// 页面逻辑
</script>
```

### 2. 动态路由

```typescript
// 动态路由文件命名
// src/views/user/[id].vue → /user/:id

<template>
  <div>用户详情: {{ userId }}</div>
</template>

<script setup lang="ts">
const props = defineProps<{
  id: string
}>()

const userId = computed(() => props.id)
</script>
```

### 3. 路由元信息配置

```typescript
// 在 build/plugins/router.ts 中配置
onRouteMetaGen(routeName) {
  const key = routeName as RouteKey;
  
  const meta: Partial<RouteMeta> = {
    title: key,
    i18nKey: `route.${key}` as App.I18n.I18nKey
  };

  // 设置特定路由的配置
  if (key === 'user-profile') {
    meta.roles = ['R_USER'];
    meta.keepAlive = true;
  }

  return meta;
}
```

## 🚨 注意事项

1. **不要修改自动生成的文件**
   - `elegant/` 目录下的所有文件都是自动生成的
   - 手动修改会在下次生成时被覆盖

2. **路由命名规范**
   - 文件夹和文件名使用 kebab-case
   - 避免使用特殊字符和空格

3. **权限配置**
   - 确保权限角色与后端保持一致
   - 测试各种权限场景

4. **性能优化**
   - 利用路由懒加载特性
   - 合理使用 keepAlive 缓存

## 🔧 常见问题

### Q: 如何添加新的页面？
A: 在 `/src/views/` 目录下创建对应的 `.vue` 文件，路由会自动生成。

### Q: 如何设置页面权限？
A: 在 `build/plugins/router.ts` 的 `onRouteMetaGen` 函数中配置 `roles` 属性。

### Q: 如何自定义路由配置？
A: 在 `src/router/routes/index.ts` 的 `customRoutes` 数组中添加配置。

### Q: 路由守卫的执行顺序是什么？
A: Progress → Route → Title，其中 Progress 和 Title 还有 afterEach 钩子。

---

**更新时间**: 2024年1月
**维护者**: DataHub 开发团队 