ALTER TABLE user_account
    CHANGE COLUMN game_server service_region VARCHAR(50);

UPDATE user_account
SET service_region = ''
WHERE service_region IS NULL;

CREATE TABLE IF NOT EXISTS player_voice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    player_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    url VARCHAR(255) NOT NULL,
    duration INT NOT NULL,
    sort_order INT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_player_voice_player_id (player_id)
);

CREATE TABLE IF NOT EXISTS player_photo (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    player_id BIGINT NOT NULL,
    url VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    sort_order INT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_player_photo_player_id (player_id)
);

CREATE TABLE IF NOT EXISTS review (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    service_record_id BIGINT NOT NULL,
    boss_id BIGINT NOT NULL,
    player_id BIGINT NOT NULL,
    rating INT NOT NULL,
    content VARCHAR(500),
    tags VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_review_player_id (player_id)
);

CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(64) NOT NULL,
    config_value VARCHAR(500) NOT NULL,
    config_name VARCHAR(100) NOT NULL,
    UNIQUE KEY uk_system_config_key (config_key)
);

CREATE TABLE IF NOT EXISTS service_level (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    level_name VARCHAR(50) NOT NULL,
    default_price DECIMAL(10,2) NOT NULL,
    icon VARCHAR(255),
    sort_order INT NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    UNIQUE KEY uk_service_level_name (level_name)
);

CREATE TABLE IF NOT EXISTS service_type_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    type_name VARCHAR(50) NOT NULL,
    sort_order INT NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    UNIQUE KEY uk_service_type_name (type_name)
);

CREATE TABLE IF NOT EXISTS review_tag_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tag_name VARCHAR(50) NOT NULL,
    sort_order INT NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    UNIQUE KEY uk_review_tag_name (tag_name)
);

INSERT INTO system_config (config_key, config_value, config_name)
SELECT 'platform.name', '陪玩系统', '平台名称'
WHERE NOT EXISTS (SELECT 1 FROM system_config WHERE config_key = 'platform.name');

INSERT INTO system_config (config_key, config_value, config_name)
SELECT 'platform.support_wechat', 'play-service', '客服微信'
WHERE NOT EXISTS (SELECT 1 FROM system_config WHERE config_key = 'platform.support_wechat');

INSERT INTO system_config (config_key, config_value, config_name)
SELECT 'platform.support_phone', '400-000-0000', '客服电话'
WHERE NOT EXISTS (SELECT 1 FROM system_config WHERE config_key = 'platform.support_phone');

INSERT INTO system_config (config_key, config_value, config_name)
SELECT 'platform.fee_rate', '0.20', '平台费率'
WHERE NOT EXISTS (SELECT 1 FROM system_config WHERE config_key = 'platform.fee_rate');

INSERT INTO service_level (level_name, default_price, icon, sort_order, enabled)
SELECT '新秀', 30.00, '', 1, 1
WHERE NOT EXISTS (SELECT 1 FROM service_level WHERE level_name = '新秀');

INSERT INTO service_level (level_name, default_price, icon, sort_order, enabled)
SELECT '优选', 50.00, '', 2, 1
WHERE NOT EXISTS (SELECT 1 FROM service_level WHERE level_name = '优选');

INSERT INTO service_level (level_name, default_price, icon, sort_order, enabled)
SELECT '王牌', 80.00, '', 3, 1
WHERE NOT EXISTS (SELECT 1 FROM service_level WHERE level_name = '王牌');

INSERT INTO service_type_config (type_name, sort_order, enabled)
SELECT '娱乐陪玩', 1, 1
WHERE NOT EXISTS (SELECT 1 FROM service_type_config WHERE type_name = '娱乐陪玩');

INSERT INTO service_type_config (type_name, sort_order, enabled)
SELECT '技术带练', 2, 1
WHERE NOT EXISTS (SELECT 1 FROM service_type_config WHERE type_name = '技术带练');

INSERT INTO service_type_config (type_name, sort_order, enabled)
SELECT '聊天陪伴', 3, 1
WHERE NOT EXISTS (SELECT 1 FROM service_type_config WHERE type_name = '聊天陪伴');

INSERT INTO review_tag_config (tag_name, sort_order, enabled)
SELECT '声音好听', 1, 1
WHERE NOT EXISTS (SELECT 1 FROM review_tag_config WHERE tag_name = '声音好听');

INSERT INTO review_tag_config (tag_name, sort_order, enabled)
SELECT '技术稳定', 2, 1
WHERE NOT EXISTS (SELECT 1 FROM review_tag_config WHERE tag_name = '技术稳定');

INSERT INTO review_tag_config (tag_name, sort_order, enabled)
SELECT '氛围很好', 3, 1
WHERE NOT EXISTS (SELECT 1 FROM review_tag_config WHERE tag_name = '氛围很好');
