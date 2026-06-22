USE zhyx_db;
SET NAMES utf8mb4;
DELETE FROM user;
INSERT INTO user (user_id, account, password, role, status) VALUES
('1', 'admin', '123456', '管理员', '正常'),
('2', 'user1', '123456', '养殖员', '正常');
