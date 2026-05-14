ALTER TABLE `api_metadata`
ADD COLUMN `price` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '价格' AFTER `free_flag`;
