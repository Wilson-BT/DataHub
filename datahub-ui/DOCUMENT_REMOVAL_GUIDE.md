# 文档模块删除完成指南

## 📋 已完成的删除工作

### 1. 路由配置删除 ✅
- 已从 `src/router/routes/index.ts` 中删除完整的 document 路由配置
- 删除了以下路由：
  - `/document` (主路由)
  - `/document/antd` (Ant Design Vue文档)
  - `/document/naive` (Naive UI文档)
  - `/document/element-plus` (Element Plus文档)
  - `/document/alova` (Alova文档)
  - `/document/project` (项目文档)
  - `/document/project-link` (项目文档外链)
  - `/document/unocss` (UnoCSS文档)
  - `/document/vite` (Vite文档)
  - `/document/vue` (Vue文档)

### 2. 国际化配置删除 ✅
- 已从 `src/locales/langs/zh-cn.ts` 中删除所有 document 相关的中文翻译
- 已从 `src/locales/langs/en-us.ts` 中删除所有 document 相关的英文翻译

### 3. 页面组件状态 ✅
- Document 路由使用的是 `iframe-page` 组件，不是独立的页面组件
- 无需删除具体的页面文件

## ⚠️ 需要手动处理的项目

### TypeScript 类型错误
当前存在 TypeScript 类型错误，这是因为以下自动生成的文件仍包含 document 相关的类型定义：

1. **`src/typings/elegant-router.d.ts`** - 包含 document 路由的类型定义
2. **`src/router/elegant/transform.ts`** - 包含 document 路由的转换映射
3. **`src/router/elegant/routes.ts`** - 可能包含 document 相关的生成路由

### 解决方案

#### 方法1：运行路由生成命令（推荐）
```bash
npm run gen-route
```
这将重新生成所有路由相关的类型文件，自动移除 document 相关的类型定义。

#### 方法2：手动清理（不推荐）
如果不想运行生成命令，可以手动编辑以下文件：

1. 编辑 `src/typings/elegant-router.d.ts`，删除所有 document 相关的类型
2. 编辑 `src/router/elegant/transform.ts`，删除 document 相关的映射
3. 编辑 `src/router/elegant/routes.ts`，删除 document 相关的路由

**注意**: 手动编辑可能导致其他问题，建议使用方法1。

## 🎯 删除效果

删除 document 模块后的导航菜单结构：

1. **首页** (order: 1) - `home`
2. **数据治理** (order: 2) - `data-governance` ✨
3. **系统功能** (order: 3) - `function`
4. ~~**文档** (order: 2) - `document`~~ ❌ 已删除
5. **关于** (order: 10) - `about`
6. **系统设置** (order: 8) - `system-settings` ✨
7. **系统管理** (order: 9) - `manage`

## 🔍 验证删除结果

### 1. 检查路由是否删除
启动项目后，以下URL应该返回404：
- `http://localhost:9527/document`
- `http://localhost:9527/document/vue`
- `http://localhost:9527/document/vite`
- 等所有 `/document/*` 路径

### 2. 检查菜单显示
- 左侧导航菜单中不应该显示"文档"菜单项
- 菜单顺序应该正确显示

### 3. 检查类型错误
运行 `npm run gen-route` 后：
- TypeScript 类型错误应该消失
- 项目应该能正常编译

## 📝 注意事项

1. **备份重要文档链接**: 如果团队需要快速访问某些文档，建议将重要的文档链接保存到其他地方（如README或内部文档系统）。

2. **iframe-page组件保留**: `iframe-page` 组件本身没有删除，如果将来需要添加其他外链页面，仍可以使用该组件。

3. **路由生成**: 由于项目使用 elegant-router 自动生成路由，建议在删除路由后运行 `npm run gen-route` 来更新类型定义。

4. **图标资源**: 删除的路由中使用的图标（如 `mdi:file-document-multiple-outline`、`logos:vue` 等）仍然可用，不会影响其他功能。

## 🚀 后续建议

1. **如果需要恢复**: 可以从git历史中恢复 document 相关的路由配置
2. **添加新的外链**: 如果需要添加新的外链页面，可以参考原有的 document 路由配置方式
3. **自定义文档页面**: 如果需要内置的文档页面而不是外链，可以创建新的 Vue 组件替代 iframe-page

## ✅ 完成状态

- [x] 删除路由配置
- [x] 删除国际化配置  
- [x] 确认无需删除页面组件
- [ ] 运行 `npm run gen-route` 更新类型定义（需要手动执行）

**总结**: 文档模块的核心删除工作已完成，只需要运行 `npm run gen-route` 命令来更新自动生成的类型文件即可彻底完成删除。 