CREATE TABLE product_inventory
(
`id` bigint(20) NOT NULL AUTO_INCREMENT,
`sku_code` varchar(255) DEFAULT NULL,
`available` int(11) DEFAULT NULL,
`reserved` int(11) DEFAULT NULL,
PRIMARY KEY(`id`)
);

CREATE TABLE product_reservation
(
`id` bigint NOT NULL AUTO_INCREMENT,
`order_id` bigint NOT NULL,
`expires_at` datetime(6) NOT NULL,
`product_inventory_id` bigint NOT NULL,
`reserved_quantity` int DEFAULT NULL,
`status` varchar(50) DEFAULT NULL,
PRIMARY KEY(`id`),
FOREIGN KEY (`product_inventory_id`) REFERENCES `product_inventory`(`id`)
 ) ENGINE=InnoDB;  
 
ALTER TABLE product_reservation
ADD COLUMN non_expired_order VARCHAR(255)
GENERATED ALWAYS AS (
  CASE
    WHEN status IN ('RESERVED', 'CONSUMED')
    THEN CONCAT(order_id, ':', product_inventory_id)
    ELSE NULL
  END
) STORED;

CREATE UNIQUE INDEX uq_non_expired_order
ON product_reservation (non_expired_order);

CREATE TABLE shedlock (
    name VARCHAR(64) NOT NULL,
    lock_until TIMESTAMP(3) NOT NULL,
    locked_at TIMESTAMP(3) NOT NULL,
    locked_by VARCHAR(255) NOT NULL,
    PRIMARY KEY (name)
);