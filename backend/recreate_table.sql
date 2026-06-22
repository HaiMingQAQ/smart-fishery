USE zhyx_db;

DROP TABLE IF EXISTS user;
CREATE TABLE user (
    user_id VARCHAR(64) PRIMARY KEY,
    account VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    box_id VARCHAR(64),
    status VARCHAR(20) DEFAULT '正常'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO user (user_id, account, password, role, status) VALUES
('1', 'admin', '123456', '管理员', '正常'),
('2', 'user1', '123456', '养殖员', '正常');
