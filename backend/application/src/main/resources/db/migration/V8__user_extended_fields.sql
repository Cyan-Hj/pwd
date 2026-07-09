-- 扩展 user_account 表：陪玩师押金 + 老板 VIP/客户分类/累计消费/备注
ALTER TABLE user_account
    ADD COLUMN deposit DECIMAL(15, 2) NOT NULL DEFAULT 0,
    ADD COLUMN vip_level VARCHAR(50),
    ADD COLUMN customer_category VARCHAR(50),
    ADD COLUMN total_consumption DECIMAL(15, 2) NOT NULL DEFAULT 0,
    ADD COLUMN remark VARCHAR(500);

-- 给已有陪玩师一个示例押金 500，便于观察
UPDATE user_account SET deposit = 500.00 WHERE role = 'PLAYER';

-- 给已有老板一个默认 VIP 等级与分类，便于列表可视
UPDATE user_account SET vip_level = 'VIP1', customer_category = '普通客户'
    WHERE role = 'BOSS' AND vip_level IS NULL;
