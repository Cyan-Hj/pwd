ALTER TABLE service_record ADD COLUMN screenshot_files TEXT NULL AFTER screenshot_urls;

CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    operator_id BIGINT NOT NULL,
    operator_role VARCHAR(32) NOT NULL,
    action VARCHAR(100) NOT NULL,
    detail_text VARCHAR(500) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_operation_log_created_at (created_at)
);
