CREATE TABLE processed_order_emails (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY NOT NULL,
    `order_id` BIGINT NOT NULL,
    `email` VARCHAR(255),
    `processed_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `unique_order_id` (`order_id`)
);