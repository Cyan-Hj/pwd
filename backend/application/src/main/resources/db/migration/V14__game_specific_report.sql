-- V14: 游戏专用报单模板 — service_record 新增字段 + 护航服务项目字典表

ALTER TABLE service_record
    ADD COLUMN game_name VARCHAR(50) NULL AFTER order_no,
    ADD COLUMN order_type VARCHAR(32) NOT NULL DEFAULT 'COMPANION' AFTER game_name,
    ADD COLUMN service_mode VARCHAR(32) NOT NULL DEFAULT 'SOLO' AFTER order_type,
    ADD COLUMN teammate_id BIGINT NULL AFTER player_id,
    ADD COLUMN escort_item_id BIGINT NULL AFTER service_type;

CREATE TABLE IF NOT EXISTS escort_service_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    item_name VARCHAR(50) NOT NULL,
    default_price DECIMAL(10,2) NOT NULL,
    sort_order INT NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    UNIQUE KEY uk_escort_item_name (item_name)
);

INSERT INTO escort_service_item (item_name, default_price, sort_order, enabled)
SELECT '跑图', 50.00, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM escort_service_item WHERE item_name = '跑图');

INSERT INTO escort_service_item (item_name, default_price, sort_order, enabled)
SELECT '护航', 80.00, 2, 1
WHERE NOT EXISTS (SELECT 1 FROM escort_service_item WHERE item_name = '护航');

INSERT INTO escort_service_item (item_name, default_price, sort_order, enabled)
SELECT '带任务', 60.00, 3, 1
WHERE NOT EXISTS (SELECT 1 FROM escort_service_item WHERE item_name = '带任务');
