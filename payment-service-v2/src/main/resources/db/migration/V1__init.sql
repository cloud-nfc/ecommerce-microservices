CREATE TABLE payments
(
`id` bigint NOT NULL AUTO_INCREMENT,
`order_id` bigint NOT NULL,
`idempotency_key` VARCHAR(64) UNIQUE NOT NULL,
`external_txn_id` VARCHAR(64),
`failure_reason` VARCHAR(164),
`status` varchar(50) NOT NULL,
`amount` decimal(38,2) NOT NULL,
`created_at` TIMESTAMP NOT NULL,
`updated_at` TIMESTAMP NOT NULL,
PRIMARY KEY(`id`)
);