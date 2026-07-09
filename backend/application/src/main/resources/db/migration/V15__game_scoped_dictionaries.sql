-- V15: 字典表按游戏隔离 — service_level / escort_service_item 新增 game_name 字段

-- 1. service_level 添加 game_name
ALTER TABLE service_level
    ADD COLUMN game_name VARCHAR(50) NOT NULL DEFAULT '三角洲行动' AFTER id;

ALTER TABLE service_level
    DROP INDEX uk_service_level_name,
    ADD UNIQUE KEY uk_game_level (game_name, level_name);

-- 2. escort_service_item 添加 game_name
ALTER TABLE escort_service_item
    ADD COLUMN game_name VARCHAR(50) NOT NULL DEFAULT '三角洲行动' AFTER id;

ALTER TABLE escort_service_item
    DROP INDEX uk_escort_item_name,
    ADD UNIQUE KEY uk_game_escort_item (game_name, item_name);
