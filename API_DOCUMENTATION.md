# EduPro 后端API接口文档

## 项目概述

EduPro是一个教育平台系统，提供题目管理、练习记录、错题管理、爬虫数据采集、试卷生成等功能。本文档详细说明了所有后端API接口。

## 基础信息

- **基础URL**: `http://localhost:8080`
- **认证方式**: JWT Token (Bearer Token)
- **数据格式**: JSON
- **字符编码**: UTF-8

## 认证说明

### JWT Token使用
- 登录成功后会返回JWT Token
- 需要认证的接口在请求头中添加: `Authorization: Bearer {token}`
- Token过期后需要重新登录获取新Token

## API接口列表

### 1. 用户认证模块 (AuthController)

#### 1.1 用户注册
- **接口路径**: `POST /api/auth/register`
- **功能描述**: 创建新用户账户
- **是否需要认证**: 否
- **请求参数**:
```json
{
  "username": "string",    // 用户名，必填
  "email": "string",       // 邮箱，必填
  "password": "string"     // 密码，必填
}
```
- **响应数据**:
```json
{
  "token": "string",       // JWT Token
  "username": "string",    // 用户名
  "email": "string"        // 邮箱
}
```

#### 1.2 用户登录
- **接口路径**: `POST /api/auth/login`
- **功能描述**: 用户身份验证
- **是否需要认证**: 否
- **请求参数**:
```json
{
  "username": "string",    // 用户名，必填
  "password": "string"     // 密码，必填
}
```
- **响应数据**:
```json
{
  "token": "string",       // JWT Token
  "username": "string",    // 用户名
  "email": "string"        // 邮箱
}
```

### 2. 用户管理模块 (UserController)

#### 2.1 获取当前用户信息
- **接口路径**: `GET /api/users/profile`
- **功能描述**: 获取当前登录用户的详细信息
- **是否需要认证**: 是
- **请求参数**: 无
- **响应数据**:
```json
{
  "id": "number",          // 用户ID
  "username": "string",    // 用户名
  "email": "string",       // 邮箱
  "createdAt": "datetime", // 创建时间
  "updatedAt": "datetime"  // 更新时间
}
```

#### 2.2 更新当前用户信息
- **接口路径**: `PUT /api/users/profile`
- **功能描述**: 更新当前登录用户的信息
- **是否需要认证**: 是
- **请求参数**:
```json
{
  "username": "string",    // 新用户名，可选
  "email": "string"        // 新邮箱，可选
}
```
- **响应数据**:
```json
{
  "id": "number",          // 用户ID
  "username": "string",    // 更新后的用户名
  "email": "string",       // 更新后的邮箱
  "createdAt": "datetime", // 创建时间
  "updatedAt": "datetime"  // 更新时间
}
```

#### 2.3 根据ID获取用户信息
- **接口路径**: `GET /api/users/{id}`
- **功能描述**: 根据用户ID获取用户信息
- **是否需要认证**: 是
- **路径参数**:
  - `id`: 用户ID (number)
- **响应数据**:
```json
{
  "id": "number",          // 用户ID
  "username": "string",    // 用户名
  "email": "string",       // 邮箱
  "createdAt": "datetime", // 创建时间
  "updatedAt": "datetime"  // 更新时间
}
```

### 3. 题目管理模块 (QuestionController)

#### 3.1 创建题目
- **接口路径**: `POST /api/questions`
- **功能描述**: 创建新的题目
- **是否需要认证**: 是
- **请求参数**:
```json
{
  "content": "string",     // 题目内容，必填
  "subject": "string",     // 科目，必填
  "grade": "string",       // 年级，必填
  "type": "string",        // 题型，必填
  "answer": "string",      // 答案，必填
  "difficulty": "string"   // 难度，可选
}
```
- **响应数据**:
```json
{
  "id": "number",          // 题目ID
  "content": "string",     // 题目内容
  "subject": "string",     // 科目
  "grade": "string",       // 年级
  "type": "string",        // 题型
  "answer": "string",      // 答案
  "difficulty": "string",  // 难度
  "createdAt": "datetime", // 创建时间
  "updatedAt": "datetime"  // 更新时间
}
```

#### 3.2 获取题目详情
- **接口路径**: `GET /api/questions/{id}`
- **功能描述**: 根据ID获取题目详细信息
- **是否需要认证**: 否
- **路径参数**:
  - `id`: 题目ID (number)
- **响应数据**: 同创建题目的响应数据

#### 3.3 更新题目
- **接口路径**: `PUT /api/questions/{id}`
- **功能描述**: 更新指定题目的信息
- **是否需要认证**: 是
- **路径参数**:
  - `id`: 题目ID (number)
- **请求参数**: 同创建题目的请求参数
- **响应数据**: 同创建题目的响应数据

#### 3.4 删除题目
- **接口路径**: `DELETE /api/questions/{id}`
- **功能描述**: 删除指定的题目
- **是否需要认证**: 是
- **路径参数**:
  - `id`: 题目ID (number)
- **响应数据**: 无内容 (HTTP 200)

#### 3.5 获取所有题目（分页）
- **接口路径**: `GET /api/questions`
- **功能描述**: 分页获取所有题目
- **是否需要认证**: 否
- **查询参数**:
  - `page`: 页码，从0开始 (number, 可选，默认0)
  - `size`: 每页数量 (number, 可选，默认10)
- **响应数据**:
```json
{
  "content": [             // 题目列表
    {
      "id": "number",
      "content": "string",
      "subject": "string",
      "grade": "string",
      "type": "string",
      "answer": "string",
      "difficulty": "string",
      "createdAt": "datetime",
      "updatedAt": "datetime"
    }
  ],
  "pageable": {
    "pageNumber": "number", // 当前页码
    "pageSize": "number",   // 每页大小
    "sort": {...}           // 排序信息
  },
  "totalElements": "number", // 总记录数
  "totalPages": "number",    // 总页数
  "last": "boolean",         // 是否最后一页
  "first": "boolean",        // 是否第一页
  "numberOfElements": "number" // 当前页记录数
}
```

#### 3.6 根据科目获取题目
- **接口路径**: `GET /api/questions/subject/{subject}`
- **功能描述**: 根据科目分页获取题目
- **是否需要认证**: 否
- **路径参数**:
  - `subject`: 科目名称 (string)
- **查询参数**:
  - `page`: 页码 (number, 可选，默认0)
  - `size`: 每页数量 (number, 可选，默认10)
  - `sort`: 排序字段 (string, 可选)
- **响应数据**: 同获取所有题目的响应数据

#### 3.7 搜索题目
- **接口路径**: `GET /api/questions/search`
- **功能描述**: 根据关键词搜索题目
- **是否需要认证**: 否
- **查询参数**:
  - `keyword`: 搜索关键词 (string, 必填)
  - `page`: 页码 (number, 可选，默认0)
  - `size`: 每页数量 (number, 可选，默认10)
  - `sort`: 排序字段 (string, 可选)
- **响应数据**: 同获取所有题目的响应数据

#### 3.8 获取随机题目
- **接口路径**: `GET /api/questions/random`
- **功能描述**: 获取随机题目
- **是否需要认证**: 否
- **查询参数**:
  - `count`: 题目数量 (number, 可选，默认10)
  - `subject`: 科目 (string, 必填)
  - `difficulty`: 难度 (string, 可选)
- **响应数据**:
```json
[
  {
    "id": "number",
    "content": "string",
    "subject": "string",
    "grade": "string",
    "type": "string",
    "answer": "string",
    "difficulty": "string",
    "createdAt": "datetime",
    "updatedAt": "datetime"
  }
]
```

### 4. 练习记录模块 (PracticeController)

#### 4.1 提交练习答案
- **接口路径**: `POST /api/practice/submit`
- **功能描述**: 提交用户对题目的答案
- **是否需要认证**: 是
- **请求参数**:
```json
{
  "questionId": "number",  // 题目ID，必填
  "userAnswer": "string"   // 用户答案，必填
}
```
- **响应数据**:
```json
{
  "id": "number",          // 练习记录ID
  "userId": "number",      // 用户ID
  "questionId": "number",  // 题目ID
  "userAnswer": "string",  // 用户答案
  "isCorrect": "boolean",  // 是否正确
  "createdAt": "datetime"  // 提交时间
}
```

#### 4.2 获取练习历史
- **接口路径**: `GET /api/practice/history`
- **功能描述**: 分页获取用户的练习历史记录
- **是否需要认证**: 是
- **查询参数**:
  - `page`: 页码 (number, 可选，默认0)
  - `size`: 每页数量 (number, 可选，默认10)
- **响应数据**: 分页格式的练习记录列表

#### 4.3 获取错题列表
- **接口路径**: `GET /api/practice/mistakes`
- **功能描述**: 获取用户的错题列表
- **是否需要认证**: 是
- **响应数据**: 练习记录列表（仅包含错误答案）

#### 4.4 获取题目练习记录
- **接口路径**: `GET /api/practice/question/{questionId}`
- **功能描述**: 获取用户对特定题目的所有练习记录
- **是否需要认证**: 是
- **路径参数**:
  - `questionId`: 题目ID (number)
- **响应数据**: 练习记录列表

#### 4.5 按日期范围获取练习记录
- **接口路径**: `GET /api/practice/date-range`
- **功能描述**: 获取指定日期范围内的练习记录
- **是否需要认证**: 是
- **查询参数**:
  - `startDate`: 开始日期 (date, 格式: YYYY-MM-DD)
  - `endDate`: 结束日期 (date, 格式: YYYY-MM-DD)
- **响应数据**: 练习记录列表

#### 4.6 按科目统计练习数量
- **接口路径**: `GET /api/practice/stats/by-subject`
- **功能描述**: 统计用户各科目的练习数量
- **是否需要认证**: 是
- **响应数据**:
```json
{
  "数学": 50,
  "语文": 30,
  "英语": 40
}
```

#### 4.7 按正确性统计练习数量
- **接口路径**: `GET /api/practice/stats/by-correctness`
- **功能描述**: 统计用户正确和错误的练习数量
- **是否需要认证**: 是
- **响应数据**:
```json
{
  "true": 80,   // 正确数量
  "false": 20   // 错误数量
}
```

#### 4.8 获取推荐题目
- **接口路径**: `GET /api/practice/recommended`
- **功能描述**: 根据用户练习情况推荐题目
- **是否需要认证**: 是
- **查询参数**:
  - `count`: 推荐数量 (number, 可选，默认10)
- **响应数据**: 题目列表

### 5. 错题管理模块 (MistakeController)

#### 5.1 获取用户错题
- **接口路径**: `GET /api/mistakes`
- **功能描述**: 分页获取用户的错题
- **是否需要认证**: 是
- **查询参数**:
  - `page`: 页码 (number, 可选，默认0)
  - `size`: 每页数量 (number, 可选，默认10)
- **响应数据**: 分页格式的错题记录列表

#### 5.2 删除错题
- **接口路径**: `DELETE /api/mistakes/{questionId}`
- **功能描述**: 从错题本中移除指定题目
- **是否需要认证**: 是
- **路径参数**:
  - `questionId`: 题目ID (number)
- **响应数据**: 无内容 (HTTP 200)

#### 5.3 检查是否为错题
- **接口路径**: `GET /api/mistakes/check/{questionId}`
- **功能描述**: 检查指定题目是否在用户的错题本中
- **是否需要认证**: 是
- **路径参数**:
  - `questionId`: 题目ID (number)
- **响应数据**:
```json
true  // 或 false
```

#### 5.4 按科目统计错题数量
- **接口路径**: `GET /api/mistakes/stats/by-subject`
- **功能描述**: 统计用户各科目的错题数量
- **是否需要认证**: 是
- **响应数据**:
```json
{
  "数学": 15,
  "语文": 8,
  "英语": 12
}
```

#### 5.5 获取高频错题
- **接口路径**: `GET /api/mistakes/top`
- **功能描述**: 获取用户经常做错的题目
- **是否需要认证**: 是
- **查询参数**:
  - `page`: 页码 (number, 可选，默认0)
  - `size`: 每页数量 (number, 可选，默认10)
- **响应数据**: 分页格式的题目列表

### 6. 统计分析模块 (StatisticsController)

#### 6.1 获取用户统计数据
- **接口路径**: `GET /api/statistics`
- **功能描述**: 获取用户的综合统计数据
- **是否需要认证**: 是
- **响应数据**:
```json
{
  "totalQuestions": "number",      // 总题目数
  "totalPracticeRecords": "number", // 总练习记录数
  "correctAnswers": "number",      // 正确答案数
  "wrongAnswers": "number",        // 错误答案数
  "correctRate": "number",         // 正确率（百分比）
  "practiceBySubject": {           // 各科目练习数量
    "数学": 50,
    "语文": 30,
    "英语": 40
  },
  "mistakesBySubject": {           // 各科目错题数量
    "数学": 15,
    "语文": 8,
    "英语": 12
  }
}
```

#### 6.2 按日期范围获取统计数据
- **接口路径**: `GET /api/statistics/date-range`
- **功能描述**: 获取指定日期范围内的统计数据
- **是否需要认证**: 是
- **查询参数**:
  - `startDate`: 开始日期 (date, 格式: YYYY-MM-DD)
  - `endDate`: 结束日期 (date, 格式: YYYY-MM-DD)
- **响应数据**: 同获取用户统计数据的响应格式

### 7. 爬取题目管理模块 (CrawledQuestionController)

#### 7.1 获取所有爬取题目
- **接口路径**: `GET /api/crawled-questions`
- **功能描述**: 分页获取所有爬取的题目
- **是否需要认证**: 否
- **查询参数**:
  - `page`: 页码 (number, 可选，默认0)
  - `size`: 每页数量 (number, 可选，默认10)
- **响应数据**: 分页格式的爬取题目列表

#### 7.2 获取爬取题目详情
- **接口路径**: `GET /api/crawled-questions/{id}`
- **功能描述**: 获取指定爬取题目的详细信息
- **是否需要认证**: 否
- **路径参数**:
  - `id`: 爬取题目ID (number)
- **响应数据**: 爬取题目的详细信息

#### 7.3 按条件筛选爬取题目
- **接口路径**: `GET /api/crawled-questions/filter`
- **功能描述**: 按科目和年级筛选爬取的题目
- **是否需要认证**: 否
- **查询参数**:
  - `subject`: 科目 (string, 必填)
  - `grade`: 年级 (string, 必填)
  - `page`: 页码 (number, 可选，默认0)
  - `size`: 每页数量 (number, 可选，默认10)
- **响应数据**: 分页格式的爬取题目列表

#### 7.4 批量获取爬取题目
- **接口路径**: `GET /api/crawled-questions/batch`
- **功能描述**: 根据ID列表批量获取爬取题目
- **是否需要认证**: 否
- **查询参数**:
  - `ids`: 题目ID列表 (number[], 必填)
- **响应数据**: 爬取题目列表

### 8. 爬虫管理模块 (CrawlerController)

#### 8.1 显示爬虫控制页面
- **接口路径**: `GET /spider`
- **功能描述**: 显示爬虫控制面板页面
- **是否需要认证**: 否
- **响应类型**: HTML页面

#### 8.2 启动爬虫任务
- **接口路径**: `POST /spider/start`
- **功能描述**: 启动默认爬虫任务
- **是否需要认证**: 否
- **响应数据**:
```json
{
  "success": true,
  "taskId": "number",      // 任务ID
  "message": "爬虫任务已启动"
}
```

#### 8.3 启动自定义爬虫任务
- **接口路径**: `POST /spider/start-task`
- **功能描述**: 根据参数启动自定义爬虫任务
- **是否需要认证**: 否
- **请求参数** (表单提交):
  - `header`: 请求头信息 (string)
  - `urlCode`: URL代码 (string)
  - `typeCode`: 类型代码 (string)
- **响应数据**: 同启动爬虫任务

#### 8.4 获取任务状态
- **接口路径**: `GET /spider/status/{taskId}`
- **功能描述**: 获取指定爬虫任务的状态
- **是否需要认证**: 否
- **路径参数**:
  - `taskId`: 任务ID (number)
- **响应数据**:
```json
{
  "status": "string",      // 任务状态
  "progress": {            // 进度信息
    "current": "number",   // 当前进度
    "total": "number",     // 总数
    "percentage": "number" // 百分比
  }
}
```

#### 8.5 获取爬虫进度
- **接口路径**: `GET /spider/progress`
- **功能描述**: 获取最新的爬虫进度信息
- **是否需要认证**: 否
- **响应数据**: 进度信息对象

#### 8.6 获取可用配置
- **接口路径**: `GET /spider/configs`
- **功能描述**: 获取可用的爬虫配置列表
- **是否需要认证**: 否
- **响应数据**: 配置列表

### 9. 试卷生成模块 (Generate_File)

#### 9.1 获取所有科目
- **接口路径**: `GET /api/paper/getAllSubjects`
- **功能描述**: 获取系统中所有可用的科目
- **是否需要认证**: 否
- **响应数据**:
```json
["数学", "语文", "英语"]
```

#### 9.2 获取科目下的年级
- **接口路径**: `GET /api/paper/getAllGrades`
- **功能描述**: 获取指定科目下的所有年级
- **是否需要认证**: 否
- **查询参数**:
  - `subject`: 科目名称 (string, 必填)
- **响应数据**:
```json
["高一", "高二", "高三"]
```

#### 9.3 获取科目下的题型
- **接口路径**: `GET /api/paper/getAllQuestionTypes`
- **功能描述**: 获取指定科目下的所有题型
- **是否需要认证**: 否
- **查询参数**:
  - `subject`: 科目名称 (string, 必填)
- **响应数据**:
```json
["选择题", "填空题", "解答题"]
```

#### 9.4 生成试卷
- **接口路径**: `GET /api/paper/generate`
- **功能描述**: 根据条件生成试卷文件
- **是否需要认证**: 否
- **查询参数**:
  - `subject`: 科目 (string, 必填)
  - `grade`: 年级 (string, 必填)
  - `questionType`: 题型，多个用逗号分隔 (string, 必填)
  - `difficulty`: 难度 (string, 可选)
  - `quantity`: 题目数量 (number, 必填)
  - `fileType`: 文件类型 (html/word/pdf, 必填)
  - `template`: 模板名称 (string, 必填)
  - `title`: 试卷标题 (string, 可选)
- **响应类型**: 
  - HTML: 直接返回HTML内容
  - Word/PDF: 返回文件流，浏览器会自动下载

### 10. OAuth认证模块 (OAuthController)

#### 10.1 获取微信登录URL
- **接口路径**: `GET /api/oauth/wechat/auth-url`
- **功能描述**: 获取微信登录的授权URL
- **是否需要认证**: 否
- **响应数据**:
```json
{
  "url": "string"  // 微信授权URL
}
```

#### 10.2 微信登录回调
- **接口路径**: `GET /api/oauth/wechat/callback`
- **功能描述**: 处理微信登录回调
- **是否需要认证**: 否
- **查询参数**:
  - `code`: 微信授权码 (string, 必填)
- **响应数据**: 登录结果

#### 10.3 获取QQ登录URL
- **接口路径**: `GET /api/oauth/qq/auth-url`
- **功能描述**: 获取QQ登录的授权URL
- **是否需要认证**: 否
- **响应数据**:
```json
{
  "url": "string"  // QQ授权URL
}
```

#### 10.4 QQ登录回调
- **接口路径**: `GET /api/oauth/qq/callback`
- **功能描述**: 处理QQ登录回调
- **是否需要认证**: 否
- **查询参数**:
  - `code`: QQ授权码 (string, 必填)
- **响应数据**: 登录结果

#### 10.5 微信小程序登录
- **接口路径**: `POST /api/oauth/wechat/mini-program`
- **功能描述**: 处理微信小程序登录
- **是否需要认证**: 否
- **请求参数**:
```json
{
  "code": "string"  // 小程序授权码
}
```
- **响应数据**: 登录结果

#### 10.6 绑定第三方账号
- **接口路径**: `POST /api/oauth/bind/{provider}`
- **功能描述**: 绑定第三方账号到当前用户
- **是否需要认证**: 是
- **路径参数**:
  - `provider`: 第三方平台 (wechat/qq)
- **请求参数**:
```json
{
  "code": "string"  // 授权码
}
```
- **响应数据**: 绑定结果

#### 10.7 解绑第三方账号
- **接口路径**: `DELETE /api/oauth/unbind/{provider}`
- **功能描述**: 解绑第三方账号
- **是否需要认证**: 是
- **路径参数**:
  - `provider`: 第三方平台 (wechat/qq)
- **响应数据**: 解绑结果

### 11. API测试页面 (ApiTestController)

#### 11.1 显示API测试页面
- **接口路径**: `GET /api-test`
- **功能描述**: 显示API测试工具页面
- **是否需要认证**: 否
- **响应类型**: HTML页面

## 错误码说明

### HTTP状态码
- `200`: 请求成功
- `201`: 创建成功
- `400`: 请求参数错误
- `401`: 未授权（需要登录）
- `403`: 禁止访问（权限不足）
- `404`: 资源不存在
- `500`: 服务器内部错误

### 业务错误码
系统使用HTTP状态码表示错误类型，具体错误信息在响应体的`message`字段中说明。

## 数据模型

### User（用户）
```json
{
  "id": "number",          // 用户ID
  "username": "string",    // 用户名
  "email": "string",       // 邮箱
  "password": "string",    // 密码（加密存储）
  "createdAt": "datetime", // 创建时间
  "updatedAt": "datetime"  // 更新时间
}
```

### Question（题目）
```json
{
  "id": "number",          // 题目ID
  "originalId": "number",  // 原始ID
  "content": "string",     // 题目内容
  "optionsContent": "string", // 选项内容
  "subject": "string",     // 科目
  "grade": "string",       // 年级
  "type": "string",        // 题型
  "answer": "string",      // 答案
  "difficulty": "string",  // 难度
  "createdAt": "datetime", // 创建时间
  "updatedAt": "datetime"  // 更新时间
}
```

### PracticeRecord（练习记录）
```json
{
  "id": "number",          // 记录ID
  "userId": "number",      // 用户ID
  "questionId": "number",  // 题目ID
  "userAnswer": "string",  // 用户答案
  "isCorrect": "boolean",  // 是否正确
  "createdAt": "datetime"  // 创建时间
}
```

### Mistake（错题）
```json
{
  "id": "number",          // 错题ID
  "userId": "number",      // 用户ID
  "questionId": "number",  // 题目ID
  "mistakeCount": "number", // 错误次数
  "lastMistakeAt": "datetime", // 最后错误时间
  "createdAt": "datetime"  // 创建时间
}
```

### CrawledQuestion（爬取题目）
```json
{
  "id": "number",          // 爬取题目ID
  "originalId": "string",  // 原始题目ID
  "content": "string",     // 题目内容
  "subject": "string",     // 科目
  "grade": "string",       // 年级
  "type": "string",        // 题型
  "difficulty": "string",  // 难度
  "source": "string",      // 来源
  "crawledAt": "datetime"  // 爬取时间
}
```

## 使用示例

### 1. 用户注册和登录流程
```javascript
// 1. 注册用户
const registerResponse = await fetch('/api/auth/register', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    username: 'testuser',
    email: 'test@example.com',
    password: 'password123'
  })
});
const registerData = await registerResponse.json();
const token = registerData.token;

// 2. 使用Token访问需要认证的接口
const profileResponse = await fetch('/api/users/profile', {
  headers: { 'Authorization': `Bearer ${token}` }
});
const profile = await profileResponse.json();
```

### 2. 题目练习流程
```javascript
// 1. 获取随机题目
const questionsResponse = await fetch('/api/questions/random?count=5&subject=数学');
const questions = await questionsResponse.json();

// 2. 提交答案
const submitResponse = await fetch('/api/practice/submit', {
  method: 'POST',
  headers: { 
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${token}`
  },
  body: JSON.stringify({
    questionId: questions[0].id,
    userAnswer: 'A'
  })
});
const result = await submitResponse.json();
```

### 3. 生成试卷
```javascript
// 生成HTML试卷
const paperUrl = '/api/paper/generate?' + new URLSearchParams({
  subject: '数学',
  grade: '高一',
  questionType: '选择题,填空题',
  quantity: 20,
  fileType: 'html',
  template: 'default',
  title: '数学练习题'
});

// 打开新窗口显示试卷
window.open(paperUrl);
```

## 注意事项

1. **认证Token**: JWT Token有过期时间，过期后需要重新登录
2. **分页查询**: 大部分列表接口都支持分页，页码从0开始
3. **日期格式**: 日期参数使用ISO格式 (YYYY-MM-DD)
4. **文件上传**: 目前系统不支持文件上传功能
5. **跨域问题**: 前端调用时需要确保CORS配置正确
6. **错误处理**: 建议对所有API调用进行错误处理
7. **性能优化**: 大量数据查询时建议使用分页和筛选条件

## 更新日志

- **v1.0.0**: 初始版本，包含基础的用户管理、题目管理、练习记录等功能
- **v1.1.0**: 新增爬虫管理和试卷生成功能
- **v1.2.0**: 新增OAuth第三方登录功能
- **v1.3.0**: 新增API测试工具页面

---

*本文档最后更新时间: 2025-06-22* 