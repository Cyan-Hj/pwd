-- 只保留 4 个测试账号（管理员/老板/客服/陪玩），其余账号一并清理
DELETE FROM user_account
WHERE phone NOT IN ('13800000000', '13900000001', '13900000002', '13900000003');

-- 再次归零 4 个测试账号的所有累计与业务字段
UPDATE user_account
SET
    total_income        = 0,
    available_balance   = 0,
    total_orders        = 0,
    total_service_hours = 0,
    rating              = 0,
    rating_count        = 0,
    deposit             = 0,
    total_consumption   = 0,
    vip_level           = NULL,
    customer_category   = NULL,
    remark              = NULL
WHERE phone IN ('13800000000', '13900000001', '13900000002', '13900000003');
