-- 为管理员设置密码
UPDATE user_account SET password = '$2a$10$0hNLEjYTzXPRiHrxZFB0L.zGdvnZwAT9h6zaXrnL98PpOnL3s91Dy' WHERE phone = '13800000000' AND role = 'ADMIN';

-- 插入老板测试账号
INSERT IGNORE INTO user_account (phone, nickname, role, status, password, created_at, updated_at)
VALUES ('13900000001', '测试老板', 'BOSS', 'ACTIVE', '$2a$10$0hNLEjYTzXPRiHrxZFB0L.zGdvnZwAT9h6zaXrnL98PpOnL3s91Dy', NOW(), NOW());

-- 插入客服测试账号
INSERT IGNORE INTO user_account (phone, nickname, role, status, password, created_at, updated_at)
VALUES ('13900000002', '测试客服', 'CUSTOMER_SERVICE', 'ACTIVE', '$2a$10$0hNLEjYTzXPRiHrxZFB0L.zGdvnZwAT9h6zaXrnL98PpOnL3s91Dy', NOW(), NOW());

-- 插入陪玩测试账号
INSERT IGNORE INTO user_account (phone, nickname, role, status, player_no, online_status, password, created_at, updated_at)
VALUES ('13900000003', '测试陪玩', 'PLAYER', 'ACTIVE', 'p-0001', 'offline', '$2a$10$0hNLEjYTzXPRiHrxZFB0L.zGdvnZwAT9h6zaXrnL98PpOnL3s91Dy', NOW(), NOW());
