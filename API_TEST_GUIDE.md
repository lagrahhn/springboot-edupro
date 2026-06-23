# EduPro API 测试工具使用指南

## 概述

这是一个为EduPro教育平台后端API设计的可视化测试工具，提供了完整的API接口测试功能，包括用户认证、题目管理、练习记录、爬虫管理、试卷生成等模块。

## 访问地址

启动Spring Boot应用后，访问：
```
http://localhost:8080/api-test
```

## 功能模块

### 1. 🔐 用户认证
- **注册**: 创建新用户账户
- **登录**: 用户身份验证，获取JWT Token
- **Token管理**: 自动保存和使用JWT Token进行后续API调用

### 2. 👤 用户管理 API
- `GET /api/users/profile` - 获取当前用户信息
- `PUT /api/users/profile` - 更新当前用户信息
- `GET /api/users/{id}` - 根据ID获取用户信息

### 3. 📝 题目管理 API
- `POST /api/questions` - 创建新题目
- `GET /api/questions` - 获取所有题目（分页）
- `GET /api/questions/subject/{subject}` - 根据科目获取题目
- `GET /api/questions/random` - 获取随机题目

### 4. 🎯 练习记录 API
- `POST /api/practice/submit` - 提交练习答案
- `GET /api/practice/history` - 获取练习历史记录
- `GET /api/practice/mistakes` - 获取错题列表

### 5. 🕷️ 爬虫管理 API
- `POST /spider/start` - 启动爬虫任务
- `GET /spider/progress` - 获取爬虫进度

### 6. 📄 试卷生成 API
- `GET /api/paper/generate` - 生成试卷（支持HTML、Word、PDF格式）

### 7. 📊 统计分析 API
- `GET /api/statistics` - 获取用户统计数据
- `GET /api/statistics/date-range` - 按日期范围获取统计

### 8. ❌ 错题管理 API
- `GET /api/mistakes` - 获取用户错题（分页）
- `DELETE /api/mistakes/{questionId}` - 删除错题
- `GET /api/mistakes/check/{questionId}` - 检查是否为错题

### 9. 🔍 爬取题目 API
- `GET /api/crawled-questions` - 获取所有爬取题目
- `GET /api/crawled-questions/filter` - 按科目和年级筛选题目

## 使用步骤

### 第一步：用户认证
1. 首先进行用户注册或登录
2. 成功后会显示JWT Token
3. Token会自动用于后续需要认证的API调用

### 第二步：测试API
1. 点击对应模块的标题展开API列表
2. 填写必要的参数
3. 点击"发送请求"按钮
4. 查看响应结果

## 特殊功能说明

### 试卷生成
- 支持生成HTML、Word、PDF三种格式的试卷
- HTML格式会在新窗口中直接显示
- Word和PDF格式会自动下载到本地

### 分页查询
- 大多数列表API都支持分页查询
- 页码从0开始
- 默认每页显示10条记录

### 认证要求
- 带有🔒标识的API需要先登录获取Token
- 用户相关、练习相关、错题相关API都需要认证
- 题目查询、爬虫状态等API可以匿名访问

## 响应格式

所有API响应都会显示：
- HTTP状态码
- 响应状态文本
- 响应数据（JSON格式）

## 注意事项

1. **服务器地址**: 默认为 `http://localhost:8080`，如需修改请编辑页面中的 `baseUrl` 变量
2. **跨域问题**: 如果遇到跨域问题，请确保后端配置了正确的CORS设置
3. **Token过期**: JWT Token有过期时间，过期后需要重新登录
4. **数据验证**: 请确保输入的数据格式正确，特别是日期格式（YYYY-MM-DD）

## 故障排除

### 常见问题
1. **登录失败**: 检查用户名和密码是否正确
2. **API调用失败**: 检查是否已登录并获取Token
3. **网络错误**: 检查后端服务是否正常运行
4. **参数错误**: 检查必填参数是否都已填写

### 调试建议
1. 打开浏览器开发者工具查看网络请求
2. 检查控制台是否有JavaScript错误
3. 确认后端服务日志中的错误信息

## 技术实现

- **前端**: HTML5 + CSS3 + JavaScript (ES6+)
- **后端**: Spring Boot + Spring Security + JWT
- **UI框架**: 原生CSS，响应式设计
- **请求处理**: Fetch API

## 扩展功能

如需添加新的API测试：
1. 在HTML中添加对应的UI元素
2. 在JavaScript中添加对应的请求函数
3. 按照现有模式组织代码结构

---

*本工具仅用于开发和测试目的，请勿在生产环境中使用。* 