-- 创建数据库
CREATE DATABASE IF NOT EXISTS zhyx_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE zhyx_db;

-- 9.1 用户信息表
CREATE TABLE IF NOT EXISTS `user` (
    `user_id` VARCHAR(64) PRIMARY KEY COMMENT '用户唯一 ID',
    `account` VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',
    `password` VARCHAR(100) NOT NULL COMMENT '加密存储密码',
    `role` ENUM('管理员', '场长', '养殖员') NOT NULL COMMENT '角色',
    `box_id` VARCHAR(64) COMMENT '负责网箱 ID（养殖员专用）',
    `status` ENUM('正常', '禁用') DEFAULT '正常' COMMENT '账号状态'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9.2 网箱信息表
CREATE TABLE IF NOT EXISTS `fish_box` (
    `box_id` VARCHAR(64) PRIMARY KEY COMMENT '网箱唯一 ID',
    `box_name` VARCHAR(100) NOT NULL COMMENT '网箱名称',
    `area` VARCHAR(100) COMMENT '所属养殖区域',
    `online` BOOLEAN DEFAULT FALSE COMMENT '设备在线状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '网箱创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9.3 水质数据表
CREATE TABLE IF NOT EXISTS `water_quality` (
    `data_id` VARCHAR(64) PRIMARY KEY COMMENT '记录唯一 ID',
    `box_id` VARCHAR(64) NOT NULL COMMENT '所属网箱 ID',
    `oxygen` DECIMAL(5,2) COMMENT '溶氧值 (mg/L)',
    `temp` DECIMAL(5,2) COMMENT '水温 (℃)',
    `ph` DECIMAL(5,2) COMMENT 'pH 值',
    `collect_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '数据采集时间',
    FOREIGN KEY (`box_id`) REFERENCES `fish_box`(`box_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9.4 单鱼档案表
CREATE TABLE IF NOT EXISTS `fish_archive` (
    `fish_id` VARCHAR(64) PRIMARY KEY COMMENT '鱼唯一 ID',
    `batch_id` VARCHAR(64) NOT NULL COMMENT '所属批次 ID',
    `box_id` VARCHAR(64) COMMENT '养殖网箱 ID',
    `in_time` DATETIME COMMENT '鱼苗入箱时间',
    `size` VARCHAR(50) COMMENT '鱼规格',
    `out_time` DATETIME COMMENT '出栏时间',
    `status` ENUM('养殖中', '已出栏') DEFAULT '养殖中' COMMENT '状态',
    FOREIGN KEY (`box_id`) REFERENCES `fish_box`(`box_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9.5 投喂记录表
CREATE TABLE IF NOT EXISTS `feed_record` (
    `feed_id` VARCHAR(64) PRIMARY KEY COMMENT '记录唯一 ID',
    `box_id` VARCHAR(64) NOT NULL COMMENT '网箱 ID',
    `feed_num` DECIMAL(10,2) COMMENT '实际投喂量 (kg)',
    `suggest_num` DECIMAL(10,2) COMMENT '系统推荐投喂量',
    `feed_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '投喂时间',
    FOREIGN KEY (`box_id`) REFERENCES `fish_box`(`box_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入默认管理员 (密码: 123456, 实际应加密)
INSERT INTO `user` (`user_id`, `account`, `password`, `role`, `status`) 
VALUES ('1', 'admin', '123456', '管理员', '正常');

-- 插入一些测试数据
INSERT INTO `fish_box` (`box_id`, `box_name`, `area`, `online`) VALUES 
('box001', '网箱001', '三沙湾A区', TRUE),
('box002', '网箱002', '三沙湾A区', TRUE),
('box003', '网箱003', '三沙湾B区', FALSE);
