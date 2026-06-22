-- ====== 本地数据库初始化脚本 ======

-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS zhyx_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 2. 创建用户并授权
CREATE USER IF NOT EXISTS 'zhyx'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON zhyx_db.* TO 'zhyx'@'localhost';
FLUSH PRIVILEGES;

USE zhyx_db;

-- 3. 建表
CREATE TABLE IF NOT EXISTS `user` (
    `user_id` VARCHAR(64) PRIMARY KEY,
    `account` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(100) NOT NULL,
    `role` VARCHAR(20) NOT NULL,
    `box_id` VARCHAR(64),
    `status` VARCHAR(20) DEFAULT '正常'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `fish_box` (
    `box_id` VARCHAR(64) PRIMARY KEY,
    `box_name` VARCHAR(100) NOT NULL,
    `area` VARCHAR(100),
    `online` BOOLEAN DEFAULT FALSE,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `water_quality` (
    `data_id` VARCHAR(64) PRIMARY KEY,
    `box_id` VARCHAR(64) NOT NULL,
    `oxygen` DECIMAL(5,2),
    `temp` DECIMAL(5,2),
    `ph` DECIMAL(5,2),
    `collect_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `fish_archive` (
    `fish_id` VARCHAR(64) PRIMARY KEY,
    `batch_id` VARCHAR(64) NOT NULL,
    `box_id` VARCHAR(64),
    `in_time` DATETIME,
    `size` VARCHAR(50),
    `out_time` DATETIME,
    `status` VARCHAR(20) DEFAULT '养殖中'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `feed_record` (
    `feed_id` VARCHAR(64) PRIMARY KEY,
    `box_id` VARCHAR(64) NOT NULL,
    `feed_num` DECIMAL(10,2),
    `suggest_num` DECIMAL(10,2),
    `feed_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 插入用户数据
INSERT IGNORE INTO `user` (`user_id`, `account`, `password`, `role`, `status`) VALUES
('1', 'admin', '123456', '管理员', '正常'),
('2', 'user1', '123456', '养殖员', '正常');

-- 5. 插入网箱数据
INSERT IGNORE INTO `fish_box` (`box_id`, `box_name`, `area`, `online`, `create_time`) VALUES
('box1', '1号鱼缸', 'A区', 1, NOW()),
('box2', '2号鱼缸', 'A区', 1, NOW()),
('box3', '3号鱼缸', 'B区', 0, NOW()),
('box001', '网箱001', '三沙湾A区', 1, NOW()),
('box002', '网箱002', '三沙湾A区', 1, NOW()),
('box003', '网箱003', '三沙湾B区', 0, NOW()),
('box4', '4号鱼缸', 'B区', 1, NOW()),
('box5', '5号鱼缸', 'C区', 1, NOW());

-- 6. 插入水质数据
INSERT IGNORE INTO `water_quality` (`data_id`, `box_id`, `oxygen`, `temp`, `ph`, `collect_time`) VALUES
('d1', 'box1', 6.5, 25.4, 7.2, NOW()),
('d2', 'box2', 4.2, 26.1, 6.8, NOW()),
('d3', 'box001', 5.8, 24.5, 7.0, NOW()),
('d4', 'box002', 3.1, 25.0, 6.9, NOW()),
('d5', 'box003', 5.2, 23.8, 7.1, NOW()),
('d6', 'box4', 4.8, 24.0, 6.5, NOW()),
('d7', 'box5', 2.5, 26.3, 7.3, NOW()),
('d8', 'box3', 6.1, 25.2, 7.0, NOW());

-- 7. 插入鱼档案数据
INSERT IGNORE INTO `fish_archive` (`fish_id`, `batch_id`, `box_id`, `in_time`, `size`, `status`) VALUES
('A01-001', 'A01', 'box1', '2026-01-15 10:00:00', '10cm', '养殖中'),
('A01-002', 'A01', 'box1', '2026-01-15 10:00:00', '10cm', '养殖中'),
('A01-003', 'A01', 'box1', '2026-01-15 10:00:00', '12cm', '养殖中'),
('A01-004', 'A01', 'box1', '2026-01-15 10:00:00', '11cm', '养殖中'),
('A01-005', 'A01', 'box2', '2026-01-15 10:00:00', '10cm', '养殖中'),
('A01-006', 'A01', 'box2', '2026-01-15 10:00:00', '9cm', '养殖中'),
('A01-007', 'A01', 'box2', '2026-01-15 10:00:00', '11cm', '已出栏'),
('A01-008', 'A01', 'box3', '2026-01-15 10:00:00', '10cm', '养殖中'),
('A01-009', 'A01', 'box3', '2026-01-15 10:00:00', '12cm', '已出栏'),
('A01-010', 'A01', 'box3', '2026-01-15 10:00:00', '11cm', '养殖中'),
('A02-001', 'A02', 'box001', '2026-03-20 09:00:00', '8cm', '养殖中'),
('A02-002', 'A02', 'box001', '2026-03-20 09:00:00', '9cm', '养殖中'),
('A02-003', 'A02', 'box001', '2026-03-20 09:00:00', '8cm', '养殖中'),
('A02-004', 'A02', 'box002', '2026-03-20 09:00:00', '10cm', '养殖中'),
('A02-005', 'A02', 'box002', '2026-03-20 09:00:00', '9cm', '已出栏'),
('B01-001', 'B01', 'box4', '2026-05-01 08:00:00', '6cm', '养殖中'),
('B01-002', 'B01', 'box4', '2026-05-01 08:00:00', '7cm', '养殖中'),
('B01-003', 'B01', 'box5', '2026-05-01 08:00:00', '6cm', '养殖中'),
('B01-004', 'B01', 'box5', '2026-05-01 08:00:00', '7cm', '养殖中'),
('B01-005', 'B01', 'box5', '2026-05-01 08:00:00', '5cm', '养殖中');

-- 8. 插入投喂记录
INSERT IGNORE INTO `feed_record` (`feed_id`, `box_id`, `feed_num`, `suggest_num`, `feed_time`) VALUES
('f1', 'box1', 50.00, 50.00, '2026-05-20 08:00:00'),
('f2', 'box2', 2.50, 0.00, '2026-05-20 08:30:00'),
('f3', 'box3', 45.00, 48.00, '2026-05-21 07:45:00'),
('f4', 'box001', 50.00, 52.00, '2026-05-21 08:00:00'),
('f5', 'box002', 48.00, 50.00, '2026-05-22 07:30:00'),
('f6', 'box003', 40.00, 42.00, '2026-05-22 08:15:00'),
('f7', 'box4', 55.00, 55.00, '2026-05-23 08:00:00'),
('f8', 'box5', 60.00, 58.00, '2026-05-23 08:30:00'),
('f9', 'box1', 52.00, 50.00, '2026-05-24 07:50:00'),
('f10', 'box2', 48.00, 49.00, '2026-05-24 08:10:00'),
('f11', 'box3', 42.00, 44.00, '2026-05-25 08:00:00'),
('f12', 'box001', 51.00, 50.00, '2026-05-25 08:20:00'),
('f13', 'box002', 49.00, 50.00, '2026-05-26 07:45:00'),
('f14', 'box5', 58.00, 60.00, '2026-05-26 08:00:00'),
('f15', 'box4', 53.00, 55.00, '2026-05-27 08:15:00'),
('f16', 'box1', 50.00, 50.00, '2026-05-28 08:00:00'),
('f17', 'box001', 50.00, 51.00, '2026-05-29 08:00:00'),
('f18', 'box5', 0.50, 62.00, '2026-05-30 07:30:00');

-- 完成
SELECT '本地数据库初始化完成！' AS result;
