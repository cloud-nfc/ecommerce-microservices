CREATE TABLE `orders` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `status` varchar(50) DEFAULT NULL,
   `email` varchar(100) NOT NULL,
   `create_date` datetime(6) NOT NULL,
   `customer_id` bigint NOT NULL,
   `total_amount` decimal(38,2) NOT NULL,
   PRIMARY KEY (`id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `order_items` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `product_id` varchar(255) NOT NULL,
   `product_name` varchar(255) NOT NULL,
   `product_price` decimal(38,2) NOT NULL,
   `quantity` int NOT NULL,
   `sub_total` decimal(38,2) NOT NULL,
   `order_id` bigint NOT NULL,
   PRIMARY KEY (`id`),
   KEY `FKbioxgbv59vetrxe0ejfubep1w` (`order_id`),
   CONSTRAINT `FKbioxgbv59vetrxe0ejfubep1w` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
 
 