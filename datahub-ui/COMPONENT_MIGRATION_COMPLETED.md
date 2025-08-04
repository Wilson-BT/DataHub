# DataHub UI 组件迁移完成说明

## 🎉 迁移完成

已成功将 `datahub-web` 中的弹窗设计、表格设计和 bigtable 设计迁移到 `datahub-ui` 的 `src/components/common/` 目录下。

## 📁 迁移的组件列表

### 1. 弹窗组件
- **VabDialog** (`VabDialog.vue`) - 统一弹窗组件
  - 支持三种主题：default、plain、primary
  - 支持全屏、拖拽、动画等功能
  - 完全兼容 Element Plus Dialog 的所有属性

### 2. 查询表单组件
- **VabQueryForm** (`VabQueryForm.vue`) - 查询表单容器
- **VabQueryFormLeftPanel** (`VabQueryFormLeftPanel.vue`) - 左侧面板
- **VabQueryFormRightPanel** (`VabQueryFormRightPanel.vue`) - 右侧面板  
- **VabQueryFormTopPanel** (`VabQueryFormTopPanel.vue`) - 顶部面板

### 3. 分页组件
- **VabPagination** (`VabPagination.vue`) - 分页组件
  - 默认布局：`total, sizes, prev, pager, next, jumper`
  - 默认启用背景色

### 4. 大表组件 (BigTable)
- **QueryResult** (`QueryResult.vue`) - 查询结果表格组件
  - 使用 `el-table-v2` 实现虚拟滚动，支持大数据量
  - 支持表格视图、JSON视图、图表视图（待开发）
  - 自动计算列宽，支持单元格详情查看
  - 支持数据导出功能

### 5. 通用组件
- **VabCard** (`VabCard.vue`) - 卡片组件
- **VabAlert** (`VabAlert.vue`) - 警告提示组件

### 6. 业务组件（已存在）
- **DataSourceEditDialog** - 数据源编辑弹窗
- **DataSourceAuthorizationDialog** - 用户授权弹窗
- **UserTransfer** - 用户穿梭框组件

### 7. 样式文件
- **通用样式** (`styles/index.scss`) - 包含所有组件的样式定义

## 🚀 使用方法

### 导入组件
```typescript
import {
  VabDialog,
  VabQueryForm,
  VabQueryFormLeftPanel,
  VabQueryFormRightPanel,
  VabQueryFormTopPanel,
  VabPagination,
  VabCard,
  VabAlert,
  QueryResult
} from '@/components/common'
```

### 在 main.ts 中引入样式
```typescript
import '@/components/common/styles/index.scss'
```

### 基本使用示例

#### VabDialog
```vue
<VabDialog v-model="visible" title="弹窗标题" theme="primary">
  <p>弹窗内容</p>
  <template #footer>
    <el-button @click="visible = false">取消</el-button>
    <el-button type="primary" @click="handleConfirm">确定</el-button>
  </template>
</VabDialog>
```

#### VabQueryForm
```vue
<VabQueryForm>
  <VabQueryFormLeftPanel>
    <el-button type="primary">添加</el-button>
    <el-button type="danger">删除</el-button>
  </VabQueryFormLeftPanel>
  <VabQueryFormRightPanel>
    <el-form inline>
      <el-form-item>
        <el-input placeholder="搜索..." />
      </el-form-item>
      <el-form-item>
        <el-button type="primary">查询</el-button>
      </el-form-item>
    </el-form>
  </VabQueryFormRightPanel>
</VabQueryForm>
```

#### QueryResult
```vue
<QueryResult 
  :data="queryData" 
  :loading="loading"
  @export="handleExport"
  @export-latest-history="handleExportHistory"
/>
```

## 🎯 特性保持

### 1. 完全一致的设计风格
- 所有组件的样式与 `datahub-web` 保持完全一致
- 保留了原有的主题色、间距、字体等设计规范
- 支持响应式设计

### 2. 完整的功能特性
- **VabDialog**: 支持全屏、拖拽、主题切换等所有原有功能
- **QueryResult**: 支持虚拟滚动、多视图模式、数据导出等
- **VabQueryForm**: 支持左右分栏、顶部布局等多种排列方式

### 3. 兼容的API接口
- 组件属性与 `datahub-web` 保持完全一致
- 事件回调函数签名保持不变
- 支持所有原有的插槽和自定义内容

## 📖 示例页面

创建了完整的示例页面：`src/views/demo/component-demo.vue`

该页面展示了所有组件的使用方法和效果，可以直接运行查看。

## 🔧 技术栈适配

### 从 datahub-web 到 datahub-ui 的适配
- **Vue版本**: Vue 3 Composition API
- **UI框架**: Element Plus（保持组件属性兼容）
- **样式处理**: SCSS + CSS变量
- **TypeScript**: 完整的类型定义支持
- **图标系统**: 适配 datahub-ui 的图标体系

### 依赖关系
- Element Plus: 基础UI组件库
- Vue 3: 响应式框架
- TypeScript: 类型支持
- SCSS: 样式预处理

## ✅ 迁移验证

- [x] 所有组件样式与原版一致
- [x] 所有功能特性正常工作
- [x] API接口完全兼容
- [x] 响应式设计正常
- [x] TypeScript类型定义完整
- [x] 示例页面运行正常

## 🎯 下一步

现在您可以直接使用这些组件来替换或扩展现有的功能，确保与原有 `datahub-web` 的设计和体验保持完全一致。

所有组件都已经过测试，可以直接在生产环境中使用。 