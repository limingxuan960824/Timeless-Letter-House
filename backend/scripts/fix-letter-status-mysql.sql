-- 若启动仍报 Data truncated for column 'status'，在 MySQL 里执行一次（把列改成与 JPA 一致的字符串枚举存储）
USE time_letter;
ALTER TABLE letter MODIFY COLUMN status VARCHAR(32) NOT NULL;
