-- 删除所有演示数据，仅保留 4 个测试账号
DELETE FROM user_account WHERE phone NOT IN ('13800000000', '13900000001', '13900000002', '13900000003');

-- 清理可能的重复记录（保留每个手机号的第一条，V6 种子数据可能产生重复）
DELETE t1 FROM user_account t1
INNER JOIN user_account t2
ON t1.id > t2.id AND t1.phone = t2.phone;

-- 删除旧的 phone + role 联合唯一约束
ALTER TABLE user_account DROP INDEX uk_user_account_phone_role;

-- phone 唯一约束
ALTER TABLE user_account ADD UNIQUE KEY uk_user_account_phone (phone);
