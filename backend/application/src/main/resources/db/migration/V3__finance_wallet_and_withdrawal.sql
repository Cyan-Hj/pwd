ALTER TABLE financial_record
    ADD COLUMN boss_id BIGINT NULL AFTER player_id,
    ADD COLUMN balance_after DECIMAL(10,2) NULL AFTER description;

CREATE TABLE IF NOT EXISTS withdrawal_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    player_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(32) NOT NULL,
    remark VARCHAR(255),
    reviewed_by BIGINT NULL,
    reviewed_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_withdrawal_player_id (player_id),
    KEY idx_withdrawal_status (status)
);

INSERT INTO user_account (phone, nickname, role, status, token_version, total_income, available_balance, total_orders, total_service_hours, rating, rating_count, created_at, updated_at)
SELECT '13900000001', '示例老板', 'BOSS', 'ACTIVE', 0, 0, 500.00, 0, 0, 0, 0, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM user_account WHERE phone = '13900000001' AND role = 'BOSS'
);
