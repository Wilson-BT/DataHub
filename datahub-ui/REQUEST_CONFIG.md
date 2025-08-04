# DataHub-UI 请求配置详解

## 📋 目录
- [基础架构](#基础架构)
- [环境变量配置](#环境变量配置)
- [代理配置](#代理配置)
- [请求流程](#请求流程)
- [配置示例](#配置示例)
- [常见问题](#常见问题)

## 🏗️ 基础架构

### 请求处理架构图
```
用户操作 → API调用 → 请求拦截器 → 代理(开发) / 直连(生产) → 后端服务
    ↓           ↓           ↓                    ↓                   ↓
  登录表单  → fetchLogin → request实例 → http://localhost:9527/proxy-default → http://localhost:8080
```

### 核心文件结构
```
datahub-ui/
├── src/service/
│   ├── request/
│   │   ├── index.ts          # 主请求实例配置
│   │   ├── shared.ts         # 认证和工具函数
│   │   └── type.ts           # 类型定义
│   ├── api/
│   │   └── auth.ts           # 认证相关API
│   └── mocks/                # Mock数据(开发用)
├── src/utils/
│   └── service.ts            # 服务配置工具
├── build/config/
│   └── proxy.ts              # Vite代理配置
└── vite.config.ts            # Vite主配置
```

## ⚙️ 环境变量配置

### 必需的环境变量
创建 `.env.local` 文件（此文件会被git忽略）：

```bash
# ========== 应用基础配置 ==========
VITE_APP_TITLE=DataHub数据平台
VITE_BASE_URL=/

# ========== 后端服务配置 ==========
# 这是最重要的配置 - 后端API服务地址
VITE_SERVICE_BASE_URL=http://localhost:8080

# 成功响应码（后端返回的code字段值）
VITE_SERVICE_SUCCESS_CODE=0000

# 登出状态码（逗号分隔）
VITE_SERVICE_LOGOUT_CODES=401,403

# 开发环境代理配置
VITE_HTTP_PROXY=Y
VITE_PROXY_LOG=Y

# ========== 其他服务配置 ==========
# JSON格式，用于配置其他微服务地址
VITE_OTHER_SERVICE_BASE_URL={"demo": "http://localhost:8081"}

# ========== 图标和路由配置 ==========
VITE_ICON_PREFIX=icon
VITE_ICON_LOCAL_PREFIX=local-icon
VITE_AUTH_ROUTE_MODE=static
VITE_ROUTE_HOME=home
VITE_MENU_ICON=carbon:menu
```

### 不同环境配置文件
```bash
.env.local          # 本地开发(优先级最高，git忽略)
.env.development    # 开发环境默认配置
.env.test          # 测试环境配置  
.env.production    # 生产环境配置
```

## 🔄 代理配置

### 代理工作原理
```
前端请求: http://localhost:9527/proxy-default/login
    ↓ (Vite代理)
后端实际: http://localhost:8080/login
```

### 代理配置逻辑
```typescript
// src/utils/service.ts
export function getServiceBaseURL(env: Env.ImportMeta, isProxy: boolean) {
  const { baseURL } = createServiceConfig(env);
  
  return {
    // 如果启用代理，使用代理路径；否则使用实际地址
    baseURL: isProxy ? '/proxy-default' : baseURL,
  };
}
```

### 代理规则配置
```typescript
// build/config/proxy.ts
proxy['/proxy-default'] = {
  target: 'http://localhost:8080',  // 后端实际地址
  changeOrigin: true,
  rewrite: path => path.replace(/^\/proxy-default/, '') // 移除代理前缀
}
```

## 🔄 请求流程

### 1. 请求实例创建
```typescript
// src/service/request/index.ts
const isHttpProxy = import.meta.env.DEV && import.meta.env.VITE_HTTP_PROXY === 'Y';
const { baseURL } = getServiceBaseURL(import.meta.env, isHttpProxy);

export const request = createFlatRequest({
  baseURL: baseURL, // 开发: '/proxy-default', 生产: 'http://localhost:8080'
  headers: { 'Content-Type': 'application/json' }
});
```

### 2. 请求拦截器
```typescript
async onRequest(config) {
  // 添加认证Token
  const Authorization = getAuthorization();
  Object.assign(config.headers, { Authorization });
  return config;
}
```

### 3. 响应拦截器
```typescript
isBackendSuccess(response) {
  // 检查后端业务状态码
  return String(response.data.code) === import.meta.env.VITE_SERVICE_SUCCESS_CODE;
}
```

### 4. 错误处理
```typescript
async onBackendFail(response, instance) {
  const responseCode = String(response.data.code);
  
  // 登出状态码处理
  const logoutCodes = import.meta.env.VITE_SERVICE_LOGOUT_CODES?.split(',') || [];
  if (logoutCodes.includes(responseCode)) {
    authStore.resetStore(); // 清除登录状态
  }
}
```

## 📝 配置示例

### 开发环境配置
```bash
# .env.local (开发环境)
VITE_SERVICE_BASE_URL=http://localhost:8080
VITE_HTTP_PROXY=Y
VITE_PROXY_LOG=Y
```

**结果**: 请求 `/proxy-default/login` → 代理到 `http://localhost:8080/login`

### 测试环境配置
```bash
# .env.test
VITE_SERVICE_BASE_URL=http://test-api.datahub.com
VITE_HTTP_PROXY=N
```

**结果**: 直接请求 `http://test-api.datahub.com/login`

### 生产环境配置
```bash
# .env.production  
VITE_SERVICE_BASE_URL=https://api.datahub.com
VITE_HTTP_PROXY=N
```

**结果**: 直接请求 `https://api.datahub.com/login`

## 🚀 快速配置步骤

### 1. 创建环境配置文件
```bash
# 在 datahub-ui 根目录创建
touch .env.local
```

### 2. 添加基础配置
```bash
# 复制以下内容到 .env.local
VITE_SERVICE_BASE_URL=http://localhost:8080
VITE_SERVICE_SUCCESS_CODE=0000
VITE_HTTP_PROXY=Y
VITE_PROXY_LOG=Y
```

### 3. 根据后端实际情况调整
```bash
# 如果后端运行在不同端口
VITE_SERVICE_BASE_URL=http://localhost:3000

# 如果后端成功码不是 0000
VITE_SERVICE_SUCCESS_CODE=200

# 如果不需要代理（直连后端）
VITE_HTTP_PROXY=N
```

### 4. 重启开发服务器
```bash
npm run dev
# 或
pnpm dev
```

## ❗ 常见问题

### Q1: 为什么请求的是9527端口？
**A**: 9527是前端开发服务器端口，在开发环境下：
- 前端运行在 `http://localhost:9527`
- 通过Vite代理转发到后端的实际端口

### Q2: 如何修改后端地址？
**A**: 修改 `.env.local` 文件中的 `VITE_SERVICE_BASE_URL`：
```bash
# 本地后端
VITE_SERVICE_BASE_URL=http://localhost:8080

# 远程后端  
VITE_SERVICE_BASE_URL=http://192.168.1.100:8080
```

### Q3: 代理不生效怎么办？
**A**: 检查以下配置：
1. `VITE_HTTP_PROXY=Y` (启用代理)
2. `import.meta.env.DEV` 为 true (开发环境)
3. 重启开发服务器

### Q4: 如何禁用代理直连后端？
**A**: 设置 `VITE_HTTP_PROXY=N`，请求将直接发送到 `VITE_SERVICE_BASE_URL`

### Q5: 生产环境如何配置？
**A**: 生产环境不使用代理，直接配置实际的API地址：
```bash
# .env.production
VITE_SERVICE_BASE_URL=https://api.yourserver.com
VITE_HTTP_PROXY=N
```

### Q6: 如何调试网络请求？
**A**: 
1. 设置 `VITE_PROXY_LOG=Y` 查看代理日志
2. 打开浏览器开发者工具的Network面板
3. 检查请求的实际URL和响应

## 🔧 故障排除

### 404错误
```bash
# 检查后端服务是否启动
curl http://localhost:8080/login

# 检查代理配置
VITE_HTTP_PROXY=Y
VITE_SERVICE_BASE_URL=http://localhost:8080
```

### CORS错误
```bash
# 启用代理解决跨域
VITE_HTTP_PROXY=Y

# 或者让后端添加CORS头
```

### 认证失败
```bash
# 检查登录接口响应格式
# 确保返回 { code: "0000", data: { token: "..." } }
```

---

通过以上配置，你就可以灵活地管理不同环境下的后端API地址了！ 