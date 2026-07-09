CREATE TABLE user_account (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    phone VARCHAR(20) NOT NULL,
    nickname VARCHAR(50),
    avatar VARCHAR(255),
    role VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    token_version INT NOT NULL DEFAULT 0,
    player_no VARCHAR(32),
    level_name VARCHAR(50),
    price_per_hour DECIMAL(10,2),
    gender VARCHAR(16),
    bio VARCHAR(255),
    game_server VARCHAR(50),
    online_status VARCHAR(32),
    service_tags VARCHAR(255),
    available_hours VARCHAR(255),
    total_income DECIMAL(10,2) NOT NULL DEFAULT 0,
    available_balance DECIMAL(10,2) NOT NULL DEFAULT 0,
    total_orders INT NOT NULL DEFAULT 0,
    total_service_hours DECIMAL(10,2) NOT NULL DEFAULT 0,
    rating DECIMAL(3,2) NOT NULL DEFAULT 0,
    rating_count INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_account_phone_role (phone, role)
);

CREATE TABLE service_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(32) NOT NULL,
    submitted_by BIGINT NOT NULL,
    boss_info VARCHAR(255) NOT NULL,
    boss_id BIGINT,
    player_id BIGINT NOT NULL,
    service_type VARCHAR(50) NOT NULL,
    service_content VARCHAR(255) NOT NULL,
    order_level VARCHAR(50),
    price_per_hour DECIMAL(10,2) NOT NULL,
    service_hours DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    service_start_time DATETIME NOT NULL,
    service_end_time DATETIME NOT NULL,
    precaution VARCHAR(255),
    dispatcher_id BIGINT,
    customer_type VARCHAR(32) NOT NULL,
    screenshot_urls TEXT,
    status VARCHAR(32) NOT NULL,
    reject_reason VARCHAR(255),
    audited_by BIGINT,
    audited_at DATETIME,
    actual_income_amount DECIMAL(10,2),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_service_record_order_no (order_no),
    KEY idx_service_record_player_status (player_id, status),
    KEY idx_service_record_boss_id (boss_id)
);

CREATE TABLE financial_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    service_record_id BIGINT NOT NULL,
    player_id BIGINT NOT NULL,
    type VARCHAR(32) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    description VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_financial_record_player_id (player_id),
    KEY idx_financial_record_service_record_id (service_record_id)
);

INSERT INTO user_account (
    phone,
    nickname,
    role,
    status,
    token_version,
    created_at,
    updated_at
) VALUES (
    '13800000000',
    '默认管理员',
    'ADMIN',
    'ACTIVE',
    0,
    NOW(),
    NOW()
);
