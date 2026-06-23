# 第三方OAuth授权集成指南

## 概述

本文档介绍了系统中集成的第三方授权（OAuth）功能，包括微信和QQ登录。通过这些功能，用户可以使用自己的微信或QQ账号快速登录系统，无需单独注册。

## 支持的授权方式

目前系统支持以下第三方授权方式：

1. **微信网页授权**：用户可以通过微信扫码登录系统
2. **QQ网页授权**：用户可以通过QQ账号登录系统
3. **微信小程序登录**：支持微信小程序内的一键登录

## 配置说明

在使用第三方授权功能前，需要在 `application.yml` 文件中配置相关参数：

```yaml
# OAuth配置
oauth:
  wechat:
    app-id: 你的微信应用ID
    app-secret: 你的微信应用密钥
    redirect-uri: http://你的域名/api/oauth/wechat/callback
  qq:
    app-id: 你的QQ应用ID
    app-secret: 你的QQ应用密钥
    redirect-uri: http://你的域名/api/oauth/qq/callback
```

注意：
- 请将应用ID、密钥和回调地址替换为您在微信开放平台和QQ互联平台申请的实际值
- 回调地址必须与您在开放平台注册的回调地址完全一致
- 生产环境中应使用HTTPS协议保证安全

## 申请第三方平台账号

### 微信开放平台

1. 访问[微信开放平台](https://open.weixin.qq.com/)
2. 注册开发者账号并完成认证
3. 创建网站应用，填写基本信息
4. 在应用设置中填写授权回调域名为您的系统域名
5. 获取应用的AppID和AppSecret

### QQ互联平台

1. 访问[QQ互联开放平台](https://connect.qq.com/)
2. 注册开发者账号并完成认证
3. 创建网站应用，填写基本信息
4. 在应用设置中填写回调地址为您的系统回调地址
5. 获取应用的APP ID和APP Key

## API接口说明

### 微信登录

#### 获取微信登录URL

- 请求方式：GET
- 请求路径：`/api/oauth/wechat/auth-url`
- 返回示例：
  ```json
  {
    "url": "https://open.weixin.qq.com/connect/qrconnect?appid=wx123456&redirect_uri=http%3A%2F%2Fexample.com%2Fapi%2Foauth%2Fwechat%2Fcallback&response_type=code&scope=snsapi_login&state=a1b2c3"
  }
  ```

#### 微信登录回调处理

- 请求方式：GET
- 请求路径：`/api/oauth/wechat/callback`
- 请求参数：`code`（微信授权码）
- 返回示例：
  ```json
  {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": 1,
      "username": "wx_12345678",
      "email": "openid@wechat.placeholder",
      "phone": "",
      "createdAt": "2023-05-01T12:34:56",
      "updatedAt": "2023-05-01T12:34:56"
    }
  }
  ```

### QQ登录

#### 获取QQ登录URL

- 请求方式：GET
- 请求路径：`/api/oauth/qq/auth-url`
- 返回示例：
  ```json
  {
    "url": "https://graph.qq.com/oauth2.0/authorize?client_id=101234567&redirect_uri=http%3A%2F%2Fexample.com%2Fapi%2Foauth%2Fqq%2Fcallback&response_type=code&state=a1b2c3"
  }
  ```

#### QQ登录回调处理

- 请求方式：GET
- 请求路径：`/api/oauth/qq/callback`
- 请求参数：`code`（QQ授权码）
- 返回示例：
  ```json
  {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": 2,
      "username": "qq_12345678",
      "email": "openid@qq.placeholder",
      "phone": "",
      "createdAt": "2023-05-01T12:34:56",
      "updatedAt": "2023-05-01T12:34:56"
    }
  }
  ```

### 微信小程序登录

- 请求方式：POST
- 请求路径：`/api/oauth/wechat/mini-program`
- 请求体：
  ```json
  {
    "code": "小程序登录时获取的code"
  }
  ```
- 返回示例：
  ```json
  {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": 3,
      "username": "wxmini_12345678",
      "email": "openid@wxmini.placeholder",
      "phone": "",
      "createdAt": "2023-05-01T12:34:56",
      "updatedAt": "2023-05-01T12:34:56"
    }
  }
  ```

### 绑定第三方账号

- 请求方式：POST
- 请求路径：`/api/oauth/bind/{provider}`
- 路径参数：`provider`（提供商，可选值：`wechat`、`qq`）
- 请求头：`Authorization: Bearer {token}`
- 请求体：
  ```json
  {
    "code": "授权码"
  }
  ```
- 返回状态码：200 表示绑定成功

### 解绑第三方账号

- 请求方式：DELETE
- 请求路径：`/api/oauth/unbind/{provider}`
- 路径参数：`provider`（提供商，可选值：`wechat`、`qq`）
- 请求头：`Authorization: Bearer {token}`
- 返回状态码：200 表示解绑成功

## 前端集成示例

### 微信登录按钮

```html
<button onclick="loginWithWechat()">微信登录</button>

<script>
async function loginWithWechat() {
  // 1. 获取微信登录URL
  const response = await fetch('/api/oauth/wechat/auth-url');
  const data = await response.json();
  
  // 2. 跳转到微信授权页面
  window.location.href = data.url;
}
</script>
```

### QQ登录按钮

```html
<button onclick="loginWithQQ()">QQ登录</button>

<script>
async function loginWithQQ() {
  // 1. 获取QQ登录URL
  const response = await fetch('/api/oauth/qq/auth-url');
  const data = await response.json();
  
  // 2. 跳转到QQ授权页面
  window.location.href = data.url;
}
</script>
```

### 回调处理

```html
<script>
// 在回调页面处理授权结果
window.onload = async function() {
  // 从URL中获取授权码
  const urlParams = new URLSearchParams(window.location.search);
  const code = urlParams.get('code');
  
  if (code) {
    // 发送授权码到服务器
    const response = await fetch(`/api/oauth/wechat/callback?code=${code}`);
    const data = await response.json();
    
    // 保存token和用户信息
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify(data.user));
    
    // 跳转到应用首页
    window.location.href = '/';
  }
}
</script>
```

## 数据库表结构

系统使用 `user_oauth` 表存储用户的第三方授权信息：

```sql
CREATE TABLE user_oauth (
  id VARCHAR(36) PRIMARY KEY,
  user_id BIGINT NOT NULL,                -- 关联的用户ID
  provider_type VARCHAR(20) NOT NULL,     -- 提供商类型(wechat, qq, wechat_mini)
  provider_user_id VARCHAR(50) NOT NULL,  -- 提供商用户ID(如微信openid)
  provider_username VARCHAR(100),         -- 提供商用户名
  access_token VARCHAR(255),              -- 访问令牌
  refresh_token VARCHAR(255),             -- 刷新令牌
  expires_at TIMESTAMP,                   -- 令牌过期时间
  avatar VARCHAR(255),                    -- 头像URL
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  
  UNIQUE KEY `uk_provider_user` (`provider_type`, `provider_user_id`),
  CONSTRAINT `fk_user_oauth_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
);
```

## 安全注意事项

1. 应用密钥（AppSecret）是敏感信息，请勿在前端代码中暴露
2. 所有OAuth相关的请求应使用HTTPS协议加密传输
3. 定期检查和更新第三方平台的SDK和API版本
4. 实现必要的日志记录，以便跟踪和排查授权问题
5. 为防止CSRF攻击，验证回调请求中的state参数 