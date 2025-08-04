# 环境变量配置指南

## 问题描述

登录接口请求成功但显示红色告警且没有请求用户信息接口的问题，主要原因是缺少环境变量配置。

## 解决方案

### 1. 创建环境变量文件

在 `datahub-ui` 根目录下创建 `.env.development` 文件：

```bash
# 应用基础配置
VITE_APP_TITLE=DataHub
VITE_APP_DESC=DataHub数据管道管理平台
VITE_BASE_URL=/

# 后端服务配置
VITE_SERVICE_BASE_URL=http://localhost:9091

# 成功状态码（关键配置 - 必须与后端返回的成功码一致）
VITE_SERVICE_SUCCESS_CODE=0

# 登出相关状态码
VITE_SERVICE_LOGOUT_CODES=401,403
VITE_SERVICE_MODAL_LOGOUT_CODES=4001,4002
VITE_SERVICE_EXPIRED_TOKEN_CODES=4003,4004

# 代理配置
VITE_HTTP_PROXY=Y
VITE_PROXY_LOG=Y

# 路由配置
VITE_AUTH_ROUTE_MODE=static
VITE_ROUTE_HOME=home
VITE_STATIC_SUPER_ROLE=super

# 其他配置
VITE_ICON_PREFIX=icon
VITE_ICON_LOCAL_PREFIX=local-icon
VITE_MENU_ICON=carbon:cloud-satellite-link
VITE_OTHER_SERVICE_BASE_URL={"demo":"http://localhost:9529"}
VITE_SOURCE_MAP=N
```

### 2. 关键配置说明

#### `VITE_SERVICE_SUCCESS_CODE`
这是最关键的配置，必须与后端返回的成功状态码完全一致：

- 如果后端返回 `{"code": "0", "msg": "success", "data": {...}}`，则配置 `VITE_SERVICE_SUCCESS_CODE=0`
- 如果后端返回 `{"code": "200", "msg": "success", "data": {...}}`，则配置 `VITE_SERVICE_SUCCESS_CODE=200`
- 如果后端返回 `{"code": "0000", "msg": "success", "data": {...}}`，则配置 `VITE_SERVICE_SUCCESS_CODE=0000`

#### `VITE_SERVICE_BASE_URL`
后端API的基础地址，根据实际后端服务地址配置。

#### `VITE_HTTP_PROXY`
开发环境是否启用代理：
- `Y`: 启用代理，请求会通过 `/datahub` 路径代理到后端
- `N`: 不启用代理，直接请求后端地址

### 3. 检查后端返回格式

使用浏览器开发者工具查看登录接口的实际返回：

1. 打开浏览器开发者工具 (F12)
2. 切换到 Network 面板
3. 执行登录操作
4. 查看登录接口的响应数据

示例响应格式：
```json
{
  "code": "0",           // ← 这个值需要配置到 VITE_SERVICE_SUCCESS_CODE
  "msg": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

### 4. 常见问题排查

#### 问题1：仍然显示红色错误
**原因**：`VITE_SERVICE_SUCCESS_CODE` 与后端返回的 `code` 不匹配

**解决**：
1. 检查后端实际返回的 `code` 值
2. 确保环境变量配置正确
3. 重启开发服务器

#### 问题2：代理不生效
**原因**：代理配置问题

**解决**：
1. 确认 `VITE_HTTP_PROXY=Y`
2. 确认 `VITE_SERVICE_BASE_URL` 指向正确的后端地址
3. 检查后端服务是否正常运行

#### 问题3：获取用户信息失败
**原因**：Token保存成功但用户信息接口失败

**解决**：
1. 检查用户信息接口 `/user/info` 是否正常
2. 确认Token格式正确
3. 检查后端认证逻辑

### 5. 调试步骤

#### 步骤1：验证环境变量
在浏览器控制台执行：
```javascript
console.log('SUCCESS_CODE:', import.meta.env.VITE_SERVICE_SUCCESS_CODE);
console.log('BASE_URL:', import.meta.env.VITE_SERVICE_BASE_URL);
```

#### 步骤2：查看请求响应
在 Network 面板查看：
1. 登录请求的响应状态码和数据
2. 用户信息请求是否发送
3. 请求URL是否正确

#### 步骤3：查看控制台错误
检查 Console 面板是否有错误信息。

### 6. 生产环境配置

生产环境需要创建 `.env.production` 文件：

```bash
# 生产环境配置
VITE_SERVICE_BASE_URL=https://your-api-domain.com
VITE_HTTP_PROXY=N
VITE_SERVICE_SUCCESS_CODE=0
# ... 其他配置
```

## 总结

登录失败的核心问题是前端无法正确识别后端返回的成功状态码，导致：
1. 登录请求被误判为失败
2. 触发错误处理流程
3. 没有保存Token和获取用户信息
4. 显示红色错误提示

正确配置 `VITE_SERVICE_SUCCESS_CODE` 环境变量即可解决此问题。 