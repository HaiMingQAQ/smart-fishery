CREATE DATABASE IF NOT EXISTS zhyx_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE zhyx_db;

CREATE TABLE IF NOT EXISTS `user` (
    `user_id` VARCHAR(64) PRIMARY KEY,
    `account` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(100) NOT NULL,
    `role` ENUM('管理员', '场长', '养殖员') NOT NULL,
    `box_id` VARCHAR(64),
    `status` ENUM('正常', '禁用') DEFAULT '正常'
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
    `collect_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`box_id`) REFERENCES `fish_box`(`box_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `fish_archive` (
    `fish_id` VARCHAR(64) PRIMARY KEY,
    `batch_id` VARCHAR(64) NOT NULL,
    `box_id` VARCHAR(64),
    `in_time` DATETIME,
    `size` VARCHAR(50),
    `out_time` DATETIME,
    `status` ENUM('养殖中', '已出栏') DEFAULT '养殖中',
    FOREIGN KEY (`box_id`) REFERENCES `fish_box`(`box_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `feed_record` (
    `feed_id` VARCHAR(64) PRIMARY KEY,
    `box_id` VARCHAR(64) NOT NULL,
    `feed_num` DECIMAL(10,2),
    `suggest_num` DECIMAL(10,2),
    `feed_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`box_id`) REFERENCES `fish_box`(`box_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `user` (`user_id`, `account`, `password`, `role`, `status`)
VALUES ('1', 'admin', '123456', '管理员', '正常');

INSERT INTO `fish_box` (`box_id`, `box_name`, `area`, `online`) VALUES
('box001', '网箱001', '三沙湾A区', TRUE),
('box002', '网箱002', '三沙湾A区', TRUE),
('box003', '网箱003', '三沙湾B区', FALSE);
