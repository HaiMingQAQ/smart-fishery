USE zhyx_db;

-- 将 user1 的角色从'养殖户'统一改为'养殖员'，与前端登录选项一致
UPDATE user SET role = '养殖员' WHERE account = 'user1';

-- 顺便给 user1 分配一个负责的网箱（演示养殖员权限过滤用）
UPDATE user SET box_id = 'box001' WHERE account = 'user1';
