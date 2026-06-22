-- 插入测试数据
INSERT INTO zhyx_db.user (user_id, account, password, role, status) VALUES 
('1', 'admin', '123456', '管理员', '正常'),
('2', 'user1', '123456', '养殖员', '正常');

INSERT INTO zhyx_db.fish_box (box_id, box_name, area, online, create_time) VALUES 
('box1', '1号鱼缸', 'A区', 1, NOW()),
('box2', '2号鱼缸', 'A区', 1, NOW()),
('box3', '3号鱼缸', 'B区', 0, NOW());

INSERT INTO zhyx_db.water_quality (data_id, box_id, oxygen, temp, ph, collect_time) VALUES 
('d1', 'box1', 6.5, 25.4, 7.2, NOW()),
('d2', 'box2', 4.2, 26.1, 6.8, NOW());
