-- 为crawled_question表添加新字段
ALTER TABLE crawled_question
ADD COLUMN source VARCHAR(255) DEFAULT NULL COMMENT '题目来源',
ADD COLUMN difficulty_level VARCHAR(50) DEFAULT NULL COMMENT '难度等级（如0.94等）',
ADD COLUMN knowledge_points TEXT DEFAULT NULL COMMENT '知识点（JSON或逗号分隔）';

-- 为questions表添加新字段
ALTER TABLE questions
ADD COLUMN source VARCHAR(255) DEFAULT NULL COMMENT '题目来源',
ADD COLUMN difficulty_level VARCHAR(50) DEFAULT NULL COMMENT '难度等级（如0.94等）',
ADD COLUMN knowledge_points TEXT DEFAULT NULL COMMENT '知识点（JSON或逗号分隔）';
