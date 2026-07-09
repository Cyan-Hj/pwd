-- 清空所有业务数据，只保留 4 个测试账号（管理员/老板/客服/陪玩）
-- 保留的账号：13800000000 / 13900000001 / 13900000002 / 13900000003

-- 清空业务数据表（顺序不影响，MySQL 允许对多个表 TRUNCATE）
DELETE FROM financial_record;
DELETE FROM withdrawal_request;
DELETE FROM service_record;
DELETE FROM review;
DELETE FROM player_voice;
DELETE FROM player_photo;
DELETE FROM operation_log;

-- 重置账号金额与统计字段，让测试从零起
UPDATE user_account
SET
    total_income        = 0,
    available_balance   = 0,
    total_orders        = 0,
    total_service_hours = 0,
    rating              = 0,
    rating_count        = 0,
    deposit             = 0,
    total_consumption   = 0
WHERE phone IN ('13800000000', '13900000001', '13900000002', '13900000003');
