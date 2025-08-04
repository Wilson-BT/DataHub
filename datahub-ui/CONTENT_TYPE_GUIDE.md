# Content-Type 封装使用指南

## 概述

为了统一管理和复用HTTP请求中的Content-Type，我们将常用的Content-Type类型封装成常量，避免硬编码和拼写错误。

## 常量定义

### 位置
- datahub-ui: `src/constants/http.ts`
- datahub-web: `src/constants/http.ts`

### 可用常量

```typescript
export const CONTENT_TYPE = {
  /** JSON格式 */
  JSON: 'application/json',
  /** JSON格式(带字符集) */
  JSON_UTF8: 'application/json;charset=UTF-8',
  /** 表单格式 */
  FORM_URLENCODED: 'application/x-www-form-urlencoded',
  /** 表单格式(带字符集) */
  FORM_URLENCODED_UTF8: 'application/x-www-form-urlencoded;charset=UTF-8',
  /** 文件上传 */
  FORM_DATA: 'multipart/form-data',
  /** 文本格式 */
  TEXT_PLAIN: 'text/plain',
  /** XML格式 */
  XML: 'application/xml',
  /** HTML格式 */
  HTML: 'text/html'
} as const;
```

## 使用方式

### 1. 导入常量

```typescript
import { CONTENT_TYPE } from '@/constants';
// 或者
import { CONTENT_TYPE } from '/@/constants/http';
```

### 2. 在API请求中使用

#### 登录接口（表单格式）
```typescript
export function fetchLogin(data: LoginParams) {
  return request<Api.Auth.LoginToken>({
    url: '/login',
    method: 'post',
    headers: {
      'Content-Type': CONTENT_TYPE.FORM_URLENCODED
    },
    data
  });
}
```

#### 数据提交接口（JSON格式）
```typescript
export const doEdit = (data: any) => {
  return request({
    url: '/datasource/update',
    method: 'post',
    headers: {
      'Content-Type': CONTENT_TYPE.JSON_UTF8,
    },
    data,
  })
}
```

#### 文件上传接口
```typescript
export function uploadFile(formData: FormData) {
  return request({
    url: '/upload',
    method: 'post',
    headers: {
      'Content-Type': CONTENT_TYPE.FORM_DATA
    },
    data: formData
  });
}
```

### 3. 在请求配置中使用

```typescript
export const request = createFlatRequest({
  baseURL,
  headers: {
    'Content-Type': CONTENT_TYPE.JSON
  }
});
```

### 4. 在配置文件中使用

```typescript
export const requestConfig = {
  timeout: 60000,
  contentType: CONTENT_TYPE.JSON,
  successCode: [200, 0]
};
```

## 常用场景对应的Content-Type

| 场景 | 使用常量 | 说明 |
|---|---|---|
| 登录表单 | `CONTENT_TYPE.FORM_URLENCODED` | 表单提交，兼容性好 |
| JSON数据提交 | `CONTENT_TYPE.JSON` | 现代API常用格式 |
| 中文数据提交 | `CONTENT_TYPE.JSON_UTF8` | 包含中文时推荐 |
| 文件上传 | `CONTENT_TYPE.FORM_DATA` | 支持文件和表单混合 |
| 纯文本 | `CONTENT_TYPE.TEXT_PLAIN` | 简单文本数据 |
| XML数据 | `CONTENT_TYPE.XML` | XML格式数据 |

## 迁移指南

### 替换现有硬编码

**之前：**
```typescript
headers: {
  'Content-Type': 'application/json'
}
```

**之后：**
```typescript
headers: {
  'Content-Type': CONTENT_TYPE.JSON
}
```

### 批量替换建议

1. 搜索项目中的 `'Content-Type':`
2. 根据实际值选择对应的常量
3. 添加导入语句
4. 替换硬编码字符串

## 优势

1. **类型安全**：TypeScript编译时检查，避免拼写错误
2. **统一管理**：所有Content-Type在一个地方定义
3. **易于维护**：修改时只需要改一个地方
4. **代码提示**：IDE自动补全，提高开发效率
5. **语义化**：常量名称清晰表达用途

## 注意事项

1. 使用`as const`确保常量不可变
2. 根据后端要求选择合适的Content-Type
3. 文件上传时通常让浏览器自动设置Content-Type
4. GET请求通常不需要设置Content-Type

## 扩展

如需添加新的Content-Type，在`src/constants/http.ts`中添加：

```typescript
export const CONTENT_TYPE = {
  // ... 现有常量
  /** 新的格式 */
  NEW_FORMAT: 'application/new-format'
} as const;
``` 