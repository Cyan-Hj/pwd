ALTER TABLE service_record
    ADD COLUMN submit_mode VARCHAR(32) NOT NULL DEFAULT 'FINAL' AFTER screenshot_urls,
    ADD COLUMN parent_record_id BIGINT NULL AFTER reject_reason,
    ADD COLUMN accumulated_amount DECIMAL(10,2) NULL AFTER parent_record_id;
