# DataHub UI 数据源弹窗组件迁移指南

## 概述

本指南说明如何在 `datahub-ui` 中使用与 `datahub-web` 完全一致的数据源编辑弹窗和用户授权弹窗组件。这些组件已经完全移植，界面设计和接口调用方式保持一模一样，确保平滑迁移。

## 组件文件结构

```
datahub-ui/src/
├── service/api/
│   └── datasource.ts                         # 数据源API接口（与datahub-web完全一致）
├── views/system-settings/datasource-management/
│   ├── index.vue                             # 数据源管理主页面
│   └── components/
│       ├── data-source-edit-dialog.vue      # 数据源编辑弹窗
│       ├── data-source-authorization-dialog.vue # 用户授权弹窗
│       └── user-transfer.vue                 # 用户穿梭框组件
└── components/common/
    ├── DataSourceEditDialog.vue             # 兼容性组件（引用system-settings下的组件）
    └── DataSourceAuthorizationDialog.vue    # 兼容性组件（引用system-settings下的组件）
```

## 组件迁移完成

✅ **所有数据源相关组件已成功迁移到 `@/views/system-settings/datasource-management/components/` 目录下**

### 迁移的组件列表：

1. **data-source-edit-dialog.vue** - 数据源编辑弹窗
2. **data-source-authorization-dialog.vue** - 用户授权弹窗  
3. **user-transfer.vue** - 用户穿梭框组件

### 向后兼容性

为了保持向后兼容，`src/components/common/` 目录下仍保留了相关组件的引用，这些组件会自动使用新位置的实现。

## 组件特性

### 1. 数据源编辑弹窗 (data-source-edit-dialog.vue)

**特性对比：**
- ✅ 界面布局：与原组件完全一致
- ✅ 字段配置：支持所有原有字段（名称、类型、Host、端口、用户名、密码、数据库、JDBC参数、描述）
- ✅ 表单验证：使用相同的验证规则
- ✅ 数据库类型：支持 MYSQL、STARROCKS、DORIS
- ✅ 功能按钮：取消、测试连接、保存
- ✅ 样式风格：header样式与授权弹窗保持一致

**使用方法：**
```vue
<template>
  <DataSourceEditDialog ref="editRef" @refresh="fetchData" />
</template>

<script setup>
// 推荐使用新路径
import DataSourceEditDialog from '@/views/system-settings/datasource-management/components/data-source-edit-dialog.vue'

// 或者使用兼容路径（会自动重定向到新位置）
// import DataSourceEditDialog from '@/components/common/DataSourceEditDialog.vue'

const editRef = ref()

// 添加数据源
const handleAdd = () => {
  editRef.value?.showEdit()
}

// 编辑数据源
const handleEdit = (row) => {
  const entity = JSON.parse(row.originParams)
  entity.id = row.id
  editRef.value?.showEdit(entity)
}
</script>
```

### 2. 用户授权弹窗 (data-source-authorization-dialog.vue)

**特性对比：**
- ✅ 界面设计：与原组件完全一致，包括header图标、标题、副标题
- ✅ 穿梭框功能：支持用户搜索、批量选择、管理员自动选中
- ✅ 用户头像：圆形头像显示用户名首字母，渐变背景
- ✅ 管理员标识：roleId为1的用户自动显示"管理员"标签且不可取消选择
- ✅ 数据加载：并行加载已授权和未授权用户列表
- ✅ 保存逻辑：确保管理员用户始终包含在授权列表中

**使用方法：**
```vue
<template>
  <DataSourceAuthorizationDialog
    v-model:visible="showAuthDialog"
    :data-source-id="currentAuthDataSource?.id"
    :data-source-name="currentAuthDataSource?.name"
    @success="handleAuthSuccess"
  />
</template>

<script setup>
// 推荐使用新路径
import DataSourceAuthorizationDialog from '@/views/system-settings/datasource-management/components/data-source-authorization-dialog.vue'

// 或者使用兼容路径（会自动重定向到新位置）
// import DataSourceAuthorizationDialog from '@/components/common/DataSourceAuthorizationDialog.vue'

const showAuthDialog = ref(false)
const currentAuthDataSource = ref(null)

// 打开授权弹窗
const handleAuthorization = (row) => {
  currentAuthDataSource.value = row
  showAuthDialog.value = true
}

// 授权成功回调
const handleAuthSuccess = () => {
  console.log('授权保存成功')
  // 可选：刷新列表
}
</script>
```

### 3. 用户穿梭框 (user-transfer.vue)

**特性对比：**
- ✅ 穿梭框布局：左右面板，支持搜索过滤
- ✅ 用户项样式：头像 + 用户名 + 管理员标签
- ✅ 管理员处理：自动禁用操作，视觉上保持选中状态
- ✅ 按钮样式：自定义渐变色按钮，支持hover效果
- ✅ 数据绑定：支持双向绑定和change事件

## API接口

### 数据源管理接口 (datasource.ts)

所有接口与 `datahub-web` 保持完全一致：

```typescript
// 基础CRUD操作
getList(params)              // 获取数据源列表
doInsert(data)              // 新增数据源
doEdit(data)                // 编辑数据源  
doDelete(data)              // 删除数据源
doTest(data)                // 测试连接

// 授权管理接口
getAuthUsers(params)        // 获取已授权用户列表
getUnAuthedUsers(params)    // 获取未授权用户列表
saveDataSourceAuthorization(data) // 保存数据源授权配置
```

## 迁移完成确认

✅ **数据源编辑弹窗** - 已迁移到 `system-settings/datasource-management/components/`
✅ **用户授权弹窗** - 已迁移到 `system-settings/datasource-management/components/`  
✅ **用户穿梭框组件** - 已迁移到 `system-settings/datasource-management/components/`
✅ **保持向后兼容** - `components/common/` 下的组件仍可正常使用
✅ **路径引用更新** - 推荐使用新的组件路径
✅ **功能完整性** - 所有功能与 `datahub-web` 保持一致

## 推荐使用方式

### 新项目或新文件
直接使用新路径：
```typescript
import DataSourceEditDialog from '@/views/system-settings/datasource-management/components/data-source-edit-dialog.vue'
import DataSourceAuthorizationDialog from '@/views/system-settings/datasource-management/components/data-source-authorization-dialog.vue'
```

### 现有项目
可以继续使用现有路径，组件会自动重定向：
```typescript
import DataSourceEditDialog from '@/components/common/DataSourceEditDialog.vue'
import DataSourceAuthorizationDialog from '@/components/common/DataSourceAuthorizationDialog.vue'
```

## 注意事项

1. **组件路径变更**：推荐逐步迁移到新的组件路径
2. **功能保持一致**：所有组件功能与 `datahub-web` 完全一致
3. **样式统一**：确保与原设计保持一致
4. **类型安全**：使用 TypeScript 确保类型安全

通过这次迁移，数据源相关组件现在统一管理在 `system-settings` 模块下，结构更加清晰，便于维护和扩展。 