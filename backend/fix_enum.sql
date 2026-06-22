USE zhyx_db;

-- 将 ENUM 列改为 VARCHAR，避免字符集校验问题
ALTER TABLE fish_archive
    MODIFY COLUMN status VARCHAR(20) DEFAULT '养殖中';

ALTER TABLE user
    MODIFY COLUMN role   VARCHAR(20) NOT NULL,
    MODIFY COLUMN status VARCHAR(20) DEFAULT '正常';
