# DataHub-UI 接口对接指南

本文档描述了DataHub-UI与后端接口的对接实现，确保与DataHub-Web保持一致的接口格式。

## 已完成的接口对接

### 1. 认证接口 (Auth API)

#### 登录接口
- **路径**: `/login`
- **方法**: POST
- **参数格式**:
```typescript
{
  username: string;    // 用户名
  password: string;    // 密码（支持RSA加密）
  verificationCode?: string; // 验证码（可选）
}
```

#### 获取用户信息
- **路径**: `/user/info`
- **方法**: GET
- **返回格式**:
```typescript
{
  id: number;
  userId: string;
  userName: string;
  username: string;
  nickname?: string;
  email?: string;
  phone?: string;
  avatar?: string;
  roles: string[];
  buttons: string[];
  permissions?: string[];
  createTime?: string;
  updateTime?: string;
}
```

#### 其他接口
- 用户登出: `GET /logout`
- 用户注册: `POST /register`
- 重置密码: `POST /password`
- 获取用户列表: `GET /user/simpleList`
- 获取公钥: `GET /publicKey`
- 刷新Token: `POST /refreshToken`

### 2. 请求配置

#### 基础配置
- **BaseURL**: `/datahub`
- **Content-Type**: `application/json`
- **超时时间**: 60秒
- **Token字段**: `Authorization`

#### 响应格式
```typescript
{
  code: number;    // 状态码 200表示成功
  msg: string;     // 消息
  data: any;       // 数据
}
```

## 待完成步骤

### 1. 安装RSA加密依赖

```bash
cd datahub-ui
npm install jsencrypt
# 或
pnpm add jsencrypt
```

### 2. 启用RSA加密

安装依赖后，需要取消以下文件中的注释：

#### `src/utils/encrypt.ts`
```typescript
// 取消第1行的注释
import JSEncrypt from 'jsencrypt';
```

#### `src/store/modules/auth/index.ts`
```typescript
// 取消这行的注释
import { encryptPassword } from '@/utils/encrypt';

// 取消login方法中RSA加密代码的注释
if (loginRSA) {
  try {
    processedPassword = await encryptPassword(password);
  } catch (error) {
    console.error('密码加密失败:', error);
    window.$message?.error('登录失败：密码加密错误');
    endLoading();
    return;
  }
}
```

### 3. 配置后端地址

根据实际部署情况，修改请求baseURL：

#### 开发环境
在 `src/service/request/index.ts` 中：
```typescript
baseURL: '/datahub' // 本地代理到后端
```

#### 生产环境
```typescript
baseURL: 'http://your-backend-server/datahub'
```

### 4. 环境变量配置

创建 `.env.development` 文件：
```env
# 服务成功状态码
VITE_SERVICE_SUCCESS_CODE=200

# 登出状态码（自动跳转登录页）
VITE_SERVICE_LOGOUT_CODES=401

# 弹窗登出状态码（显示确认框）
VITE_SERVICE_MODAL_LOGOUT_CODES=403

# Token过期状态码（自动刷新）
VITE_SERVICE_EXPIRED_TOKEN_CODES=402

# 是否启用HTTP代理
VITE_HTTP_PROXY=Y
```

## 接口对接特性

### 1. 与DataHub-Web一致的特性

✅ **参数格式一致**: 登录接口使用 `username/password` 格式  
✅ **响应格式一致**: 标准的 `code/msg/data` 响应结构  
✅ **RSA加密支持**: 密码传输前使用RSA加密  
✅ **Token管理**: 自动处理Token存储和刷新  
✅ **错误处理**: 统一的错误处理和用户提示  

### 2. 新增特性

🆕 **TypeScript类型安全**: 完整的接口类型定义  
🆕 **自动加密**: 根据配置自动启用/禁用RSA加密  
🆕 **错误恢复**: Token过期自动刷新机制  
🆕 **状态管理**: 基于Pinia的现代状态管理  

## 使用示例

### 登录
```typescript
// 在组件中使用
const authStore = useAuthStore();

const handleLogin = async () => {
  try {
    await authStore.login(username, password);
    // 登录成功，自动跳转
  } catch (error) {
    // 登录失败处理
  }
};
```

### 获取用户信息
```typescript
const authStore = useAuthStore();
const userInfo = authStore.userInfo;

// 用户信息会在登录后自动获取
console.log(userInfo.userName); // 用户名
console.log(userInfo.roles);    // 用户角色
```

## 后续扩展

1. **业务接口**: 基于认证接口的模式，继续对接数据查询、数据源管理等业务接口
2. **权限控制**: 基于用户角色和权限实现页面级和按钮级权限控制
3. **接口Mock**: 开发阶段的Mock数据支持
4. **错误监控**: 接口错误的监控和上报机制

## 注意事项

1. **安全性**: 生产环境必须启用HTTPS，确保RSA加密传输安全
2. **兼容性**: 保持与DataHub-Web的接口格式完全一致
3. **性能**: 合理使用Token缓存，避免频繁的用户信息请求
4. **错误处理**: 提供友好的错误提示，避免暴露敏感信息 