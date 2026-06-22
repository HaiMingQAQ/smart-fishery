USE zhyx_db;

-- 成本记录表
CREATE TABLE IF NOT EXISTS cost_record (
    `cost_id` VARCHAR(64) PRIMARY KEY COMMENT '记录唯一 ID',
    `box_id` VARCHAR(64) COMMENT '关联网箱 ID',
    `category` VARCHAR(20) NOT NULL COMMENT '费用类型：饲料/鱼苗/水电/人工/设备/其他',
    `amount` DECIMAL(12,2) NOT NULL COMMENT '金额（元）',
    `remark` VARCHAR(200) COMMENT '备注',
    `record_date` DATE NOT NULL COMMENT '记录日期',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 收入记录表
CREATE TABLE IF NOT EXISTS revenue_record (
    `revenue_id` VARCHAR(64) PRIMARY KEY COMMENT '记录唯一 ID',
    `box_id` VARCHAR(64) COMMENT '关联网箱 ID',
    `fish_count` INT COMMENT '出栏数量（尾）',
    `weight_kg` DECIMAL(10,2) COMMENT '总重量（kg）',
    `unit_price` DECIMAL(10,2) COMMENT '单价（元/kg）',
    `total_amount` DECIMAL(12,2) NOT NULL COMMENT '总金额（元）',
    `record_date` DATE NOT NULL COMMENT '出栏日期',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入一些测试数据
INSERT INTO cost_record (cost_id, box_id, category, amount, remark, record_date) VALUES
('c001', 'box1', '饲料', 2500.00, '6月上旬饲料采购', '2026-06-01'),
('c002', 'box1', '水电', 800.00, '6月电费', '2026-06-01'),
('c003', 'box1', '人工', 3000.00, '6月养殖员工资', '2026-06-01'),
('c004', 'box2', '饲料', 2200.00, '6月上旬饲料', '2026-06-02'),
('c005', 'box2', '水电', 650.00, '6月电费', '2026-06-01'),
('c006', 'box001', '饲料', 3100.00, '网箱001饲料', '2026-06-01'),
('c007', 'box001', '设备', 1500.00, '增氧机维修', '2026-06-03'),
('c008', 'box001', '鱼苗', 8000.00, 'A02批次鱼苗采购', '2026-03-20'),
('c009', 'box002', '饲料', 2800.00, '网箱002饲料', '2026-06-02'),
('c010', 'box003', '饲料', 1800.00, '网箱003饲料', '2026-06-01'),
('c011', 'box003', '水电', 500.00, '6月电费', '2026-06-01'),
('c012', 'box4', '饲料', 1600.00, '4号鱼缸饲料', '2026-06-03'),
('c013', 'box5', '饲料', 1900.00, '5号鱼缸饲料', '2026-06-03'),
('c014', 'box5', '水电', 700.00, '6月电费', '2026-06-01'),
('c015', NULL, '人工', 15000.00, '6月全场人工总成本', '2026-06-01'),
('c016', NULL, '其他', 3000.00, '网箱日常维护耗材', '2026-06-02'),
('c017', 'box001', '饲料', 3000.00, '网箱001饲料', '2026-05-15'),
('c018', 'box002', '饲料', 2600.00, '网箱002饲料', '2026-05-15'),
('c019', 'box1', '饲料', 2400.00, '5月饲料', '2026-05-10'),
('c020', 'box1', '水电', 750.00, '5月电费', '2026-05-31');

INSERT INTO revenue_record (revenue_id, box_id, fish_count, weight_kg, unit_price, total_amount, record_date) VALUES
('r001', 'box2', 50, 200.00, 35.00, 7000.00, '2026-05-28'),
('r002', 'box3', 30, 135.00, 34.00, 4590.00, '2026-05-28'),
('r003', 'box002', 40, 180.00, 36.00, 6480.00, '2026-06-01'),
('r004', 'box003', 25, 100.00, 33.00, 3300.00, '2026-06-03'),
('r005', 'box1', 60, 260.00, 35.50, 9230.00, '2026-06-05');
