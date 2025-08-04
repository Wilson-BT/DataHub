# DataHub-UI 请求返回值判断机制分析

## 概述

DataHub-UI 使用了一套完整的请求返回值判断机制，通过环境变量配置和多层次的状态码判断来处理不同的响应情况。

## 核心判断逻辑

### 1. 响应数据结构

所有后端响应都遵循统一的数据结构：

```typescript
// src/typings/app.d.ts
type Response<T = unknown> = {
  /** 后端服务响应码 */
  code: string;
  /** 后端服务响应消息 */
  msg: string;
  /** 后端服务响应数据 */
  data: T;
};
```

### 2. 成功判断机制

#### 主要判断函数
```typescript
// src/service/request/index.ts
isBackendSuccess(response) {
  // 当后端响应码是"0000"(默认)时，表示请求成功
  // 可以通过修改.env文件中的VITE_SERVICE_SUCCESS_CODE来改变此逻辑
  return String(response.data.code) === import.meta.env.VITE_SERVICE_SUCCESS_CODE;
}
```

#### 环境变量配置
```typescript
// src/typings/vite-env.d.ts
readonly VITE_SERVICE_SUCCESS_CODE: string;
```

**默认成功码**: 通常为 `"0"` 或 `"0000"`

### 3. 失败处理机制

当 `isBackendSuccess` 返回 `false` 时，会触发 `onBackendFail` 回调：

```typescript
async onBackendFail(response, instance) {
  const authStore = useAuthStore();
  const responseCode = String(response.data.code);
  
  // 1. 直接登出码处理
  const logoutCodes = import.meta.env.VITE_SERVICE_LOGOUT_CODES?.split(',') || [];
  if (logoutCodes.includes(responseCode)) {
    authStore.resetStore(); // 直接登出
    return null;
  }
  
  // 2. 模态框登出码处理
  const modalLogoutCodes = import.meta.env.VITE_SERVICE_MODAL_LOGOUT_CODES?.split(',') || [];
  if (modalLogoutCodes.includes(responseCode)) {
    // 显示确认对话框后登出
    window.$messageBox?.confirm(response.data.msg, '错误', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'error'
    }).then(() => {
      authStore.resetStore();
    });
    return null;
  }
  
  // 3. Token过期码处理
  const expiredTokenCodes = import.meta.env.VITE_SERVICE_EXPIRED_TOKEN_CODES?.split(',') || [];
  if (expiredTokenCodes.includes(responseCode)) {
    authStore.resetStore(); // 直接登出（已移除refreshToken功能）
  }
  
  return null;
}
```

### 4. 环境变量配置说明

```typescript
// src/typings/vite-env.d.ts
interface ImportMeta {
  /** 成功状态码 */
  readonly VITE_SERVICE_SUCCESS_CODE: string;
  
  /** 直接登出状态码（用逗号分隔） */
  readonly VITE_SERVICE_LOGOUT_CODES: string;
  
  /** 模态框登出状态码（用逗号分隔） */
  readonly VITE_SERVICE_MODAL_LOGOUT_CODES: string;
  
  /** Token过期状态码（用逗号分隔） */
  readonly VITE_SERVICE_EXPIRED_TOKEN_CODES: string;
}
```

## 状态码处理流程图

```
HTTP请求 → 后端响应
    ↓
检查 response.data.code
    ↓
是否等于 VITE_SERVICE_SUCCESS_CODE?
    ↓ 是                    ↓ 否
返回 data.data          触发 onBackendFail
    ↓                       ↓
业务逻辑处理            检查状态码类型
                           ↓
                    ┌─────────────────┐
                    │  状态码判断      │
                    └─────────────────┘
                           ↓
        ┌─────────────────────────────────┐
        │                                 │
        ↓                                 ↓
直接登出码                           模态框登出码
LOGOUT_CODES                     MODAL_LOGOUT_CODES
        ↓                                 ↓
    直接登出                         显示确认框
    resetStore()                      ↓ 确认
                                  resetStore()
                                      ↓
                              Token过期码
                           EXPIRED_TOKEN_CODES
                                      ↓
                              直接登出(无刷新)
                              resetStore()
```

## 实际配置示例

### 环境变量配置（.env文件）
```bash
# 成功状态码
VITE_SERVICE_SUCCESS_CODE=0

# 直接登出状态码
VITE_SERVICE_LOGOUT_CODES=401,403

# 模态框登出状态码
VITE_SERVICE_MODAL_LOGOUT_CODES=4001,4002

# Token过期状态码
VITE_SERVICE_EXPIRED_TOKEN_CODES=4003,4004
```

### 后端响应示例

#### 成功响应
```json
{
  "code": "0",
  "msg": "操作成功",
  "data": {
    "id": 1,
    "name": "用户名"
  }
}
```

#### 失败响应
```json
{
  "code": "401",
  "msg": "用户未登录",
  "data": null
}
```

#### Token过期响应
```json
{
  "code": "4003",
  "msg": "Token已过期，请重新登录",
  "data": null
}
```

## 数据转换机制

### 成功时的数据转换
```typescript
transformBackendResponse(response) {
  return response.data.data; // 只返回data字段的内容
}
```

### API调用示例
```typescript
// 调用API
const result = await fetchUserInfo();
// result 直接是 response.data.data 的内容
// 不包含 code 和 msg 字段
```

## 错误处理机制

### 网络错误处理
```typescript
onError(error) {
  let message = error.message;
  let backendErrorCode = '';
  
  // 获取后端错误信息
  if (error.code === BACKEND_ERROR_CODE) {
    message = error.response?.data?.msg || message;
    backendErrorCode = String(error.response?.data?.code || '');
  }
  
  // 过滤特殊状态码，避免重复显示错误
  const modalLogoutCodes = import.meta.env.VITE_SERVICE_MODAL_LOGOUT_CODES?.split(',') || [];
  const expiredTokenCodes = import.meta.env.VITE_SERVICE_EXPIRED_TOKEN_CODES?.split(',') || [];
  
  if (modalLogoutCodes.includes(backendErrorCode) || 
      expiredTokenCodes.includes(backendErrorCode)) {
    return; // 不显示错误消息
  }
  
  // 显示错误消息
  showErrorMsg(request.state, message);
}
```

### 错误消息去重机制
```typescript
// src/service/request/shared.ts
export function showErrorMsg(state: RequestInstanceState, message: string) {
  if (!state.errMsgStack?.length) {
    state.errMsgStack = [];
  }
  
  const isExist = state.errMsgStack.includes(message);
  
  if (!isExist) {
    state.errMsgStack.push(message);
    
    window.$message?.error({
      message,
      onClose: () => {
        state.errMsgStack = state.errMsgStack.filter(msg => msg !== message);
        setTimeout(() => {
          state.errMsgStack = [];
        }, 5000);
      }
    });
  }
}
```

## 特殊处理

### 1. 防止重复错误消息
- 使用 `errMsgStack` 数组跟踪已显示的错误消息
- 相同消息不会重复显示

### 2. 登出前的清理工作
```typescript
function logoutAndCleanup() {
  handleLogout();
  window.removeEventListener('beforeunload', handleLogout);
  request.state.errMsgStack = request.state.errMsgStack.filter(msg => msg !== response.data.msg);
}
```

### 3. 页面刷新拦截
```typescript
// 防止用户刷新页面
window.addEventListener('beforeunload', handleLogout);
```

## 最佳实践

### 1. 环境变量配置
- 根据后端实际返回的状态码配置环境变量
- 使用逗号分隔多个状态码
- 确保前后端状态码定义一致

### 2. 错误处理
- 业务逻辑中只需处理成功情况
- 错误情况由请求拦截器统一处理
- 避免在组件中重复处理认证错误

### 3. 状态码设计建议
- 成功：0 或 200
- 业务错误：1000-1999
- 认证错误：4000-4999
- 系统错误：5000-5999

## 调试技巧

### 1. 查看响应数据
```typescript
// 在浏览器控制台查看完整响应
console.log('Response:', response.data);
```

### 2. 检查环境变量
```typescript
// 查看当前环境变量配置
console.log('SUCCESS_CODE:', import.meta.env.VITE_SERVICE_SUCCESS_CODE);
console.log('LOGOUT_CODES:', import.meta.env.VITE_SERVICE_LOGOUT_CODES);
```

### 3. 网络面板调试
- 打开浏览器开发者工具
- 查看Network面板中的响应数据
- 确认实际返回的状态码

这套机制确保了请求响应的统一处理，简化了业务代码的错误处理逻辑，提供了良好的用户体验。 