-- 用户表
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 题目表
CREATE TABLE questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content TEXT NOT NULL,
    answer TEXT NOT NULL,
    subject VARCHAR(50) NOT NULL,
    difficulty ENUM('EASY', 'MEDIUM', 'HARD') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 练习记录表
CREATE TABLE practice_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    user_answer TEXT NOT NULL,
    is_correct BOOLEAN NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (question_id) REFERENCES questions(id)
);

-- 错题表
CREATE TABLE mistakes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (question_id) REFERENCES questions(id)
);

-- 爬取记录表
CREATE TABLE `crawl_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `url` varchar(255) DEFAULT NULL COMMENT '爬取URL',
  `subject` varchar(50) NOT NULL COMMENT '科目',
  `grade` varchar(50) NOT NULL COMMENT '年级',
  `question_type` varchar(50) NOT NULL COMMENT '题型',
  `total_pages` int DEFAULT 0 COMMENT '总页数',
  `current_page` int DEFAULT 0 COMMENT '当前已爬取页数',
  `status` varchar(20) NOT NULL COMMENT '状态(PROCESSING/COMPLETED/FAILED)',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='爬取记录表';

-- 爬取题目表
CREATE TABLE `crawled_question` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `crawl_record_id` bigint NOT NULL COMMENT '爬取记录ID',
  `original_id` varchar(50) DEFAULT NULL COMMENT '原始题目ID',
  `question_content` text NOT NULL COMMENT '题目内容',
  `options_content` text COMMENT '选项内容',
  `subject` varchar(50) NOT NULL COMMENT '科目',
  `grade` varchar(50) NOT NULL COMMENT '年级',
  `question_type` varchar(50) NOT NULL COMMENT '题型',
  `page_num` int NOT NULL COMMENT '所在页数',
  `question_num` int NOT NULL COMMENT '题目序号',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_crawl_record_id` (`crawl_record_id`),
  KEY `idx_subject_grade_type` (`subject`, `grade`, `question_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='爬取题目表';

-- 用户第三方授权表
CREATE TABLE user_oauth (
  id VARCHAR(36) PRIMARY KEY,
  user_id BIGINT NOT NULL,                -- 修改为BIGINT以匹配users表的id类型
  provider_type VARCHAR(20) NOT NULL,     -- 第三方平台类型(wechat, qq)
  provider_user_id VARCHAR(50) NOT NULL,  -- 第三方平台用户ID
  provider_username VARCHAR(100),          -- 第三方平台用户名
  access_token VARCHAR(255),               -- 访问令牌
  refresh_token VARCHAR(255),              -- 刷新令牌
  expires_at TIMESTAMP,                    -- 令牌过期时间
  avatar VARCHAR(255),                     -- 头像URL
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  
  UNIQUE KEY `uk_provider_user` (`provider_type`, `provider_user_id`),
  CONSTRAINT `fk_user_oauth_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
);