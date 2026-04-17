-- E-commerce Database Schema
CREATE DATABASE IF NOT EXISTS ecommerce CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecommerce;

-- User Table
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT 'Username',
  `password` VARCHAR(100) NOT NULL COMMENT 'Password (BCrypt)',
  `phone` VARCHAR(20) COMMENT 'Phone number',
  `email` VARCHAR(100) COMMENT 'Email',
  `nickname` VARCHAR(50) COMMENT 'Nickname',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='User Table';

-- Product Table
CREATE TABLE `product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(200) NOT NULL COMMENT 'Product name',
  `category_id` BIGINT COMMENT 'Category ID',
  `main_image` VARCHAR(500) COMMENT 'Main image URL',
  `description` TEXT COMMENT 'Product description',
  `status` TINYINT DEFAULT 1 COMMENT 'Status: 1=on, 0=off',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_category` (`category_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Product Table';

-- Product SKU Table
CREATE TABLE `product_sku` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `product_id` BIGINT NOT NULL COMMENT 'Product ID',
  `sku_code` VARCHAR(50) NOT NULL UNIQUE COMMENT 'SKU code',
  `sku_name` VARCHAR(200) NOT NULL COMMENT 'SKU name (specifications)',
  `price` DECIMAL(10,2) NOT NULL COMMENT 'Price',
  `stock` INT NOT NULL DEFAULT 0 COMMENT 'Stock quantity',
  `status` TINYINT DEFAULT 1 COMMENT 'Status: 1=on, 0=off',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_product` (`product_id`),
  INDEX `idx_sku_code` (`sku_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Product SKU Table';

-- Cart Table
CREATE TABLE `cart` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT NOT NULL COMMENT 'User ID',
  `sku_id` BIGINT NOT NULL COMMENT 'SKU ID',
  `quantity` INT NOT NULL DEFAULT 1 COMMENT 'Quantity',
  `selected` TINYINT DEFAULT 1 COMMENT 'Selected: 1=yes, 0=no',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  UNIQUE KEY `uk_user_sku` (`user_id`, `sku_id`),
  INDEX `idx_user` (`user_id`),
  INDEX `idx_sku` (`sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Cart Table';

-- Order Info Table
CREATE TABLE `order_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `order_no` VARCHAR(50) NOT NULL UNIQUE COMMENT 'Order number',
  `user_id` BIGINT NOT NULL COMMENT 'User ID',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT 'Total amount',
  `pay_amount` DECIMAL(10,2) COMMENT 'Paid amount',
  `freight_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT 'Freight',
  `status` TINYINT DEFAULT 0 COMMENT 'Status: 0=pending, 1=paid, 2=cancelled',
  `pay_time` DATETIME COMMENT 'Payment time',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_order_no` (`order_no`),
  INDEX `idx_user` (`user_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Order Info Table';

-- Order Item Table
CREATE TABLE `order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `order_id` BIGINT NOT NULL COMMENT 'Order ID',
  `sku_id` BIGINT NOT NULL COMMENT 'SKU ID',
  `sku_name` VARCHAR(200) NOT NULL COMMENT 'SKU name (snapshot)',
  `sku_price` DECIMAL(10,2) NOT NULL COMMENT 'SKU price (snapshot)',
  `quantity` INT NOT NULL COMMENT 'Quantity',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT 'Total amount',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_order` (`order_id`),
  INDEX `idx_sku` (`sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Order Item Table';

-- Payment Info Table
CREATE TABLE `payment_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `order_no` VARCHAR(50) NOT NULL COMMENT 'Order number',
  `payment_no` VARCHAR(50) NOT NULL UNIQUE COMMENT 'Payment number',
  `payment_type` VARCHAR(20) COMMENT 'Payment type',
  `amount` DECIMAL(10,2) NOT NULL COMMENT 'Amount',
  `pay_status` TINYINT DEFAULT 0 COMMENT 'Status: 0=unpaid, 1=paid',
  `pay_time` DATETIME COMMENT 'Payment time',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX `idx_order_no` (`order_no`),
  INDEX `idx_payment_no` (`payment_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Payment Info Table';

-- Order Log Table
CREATE TABLE `order_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `order_id` BIGINT NOT NULL COMMENT 'Order ID',
  `order_no` VARCHAR(50) NOT NULL COMMENT 'Order number',
  `operate_type` VARCHAR(20) NOT NULL COMMENT 'Operation type',
  `from_status` TINYINT COMMENT 'From status',
  `to_status` TINYINT NOT NULL COMMENT 'To status',
  `operate_remark` VARCHAR(500) COMMENT 'Remark',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Order Log Table';

-- Test Data: Users
INSERT INTO `user` (`username`, `password`, `phone`, `email`, `nickname`) VALUES
('test001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '13800138000', 'test001@example.com', 'Test User 1'),
('test002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '13800138001', 'test002@example.com', 'Test User 2');

-- Test Data: Products
INSERT INTO `product` (`name`, `category_id`, `main_image`, `description`, `status`) VALUES
('iPhone 15 Pro', 1, 'https://example.com/iphone15.jpg', 'Apple iPhone 15 Pro 256GB', 1),
('MacBook Pro 14', 2, 'https://example.com/macbook.jpg', 'Apple MacBook Pro 14 inch M3', 1),
('AirPods Pro', 3, 'https://example.com/airpods.jpg', 'Apple AirPods Pro 2nd generation', 1);

-- Test Data: Product SKUs
INSERT INTO `product_sku` (`product_id`, `sku_code`, `sku_name`, `price`, `stock`, `status`) VALUES
(1, 'SKU-IP15P-BLK-256', 'iPhone 15 Pro Black 256GB', 8999.00, 100, 1),
(1, 'SKU-IP15P-WHT-256', 'iPhone 15 Pro White 256GB', 8999.00, 100, 1),
(1, 'SKU-IP15P-BLK-512', 'iPhone 15 Pro Black 512GB', 9999.00, 50, 1),
(2, 'SKU-MBP14-M3-16', 'MacBook Pro 14 M3 16GB 512GB', 15999.00, 30, 1),
(2, 'SKU-MBP14-M3-32', 'MacBook Pro 14 M3 32GB 1TB', 19999.00, 20, 1),
(3, 'SKU-AP2-WHT', 'AirPods Pro 2 White', 1899.00, 200, 1),
(3, 'SKU-AP2-BLK', 'AirPods Pro 2 Black', 1899.00, 200, 1);
