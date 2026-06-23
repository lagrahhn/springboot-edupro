-- 禁用外键约束
SET FOREIGN_KEY_CHECKS = 0;

-- 删除表
DROP TABLE IF EXISTS question_options, crawled_question, crawl_record, mistakes, practice_records, questions, users;

-- 启用外键约束
SET FOREIGN_KEY_CHECKS = 1;