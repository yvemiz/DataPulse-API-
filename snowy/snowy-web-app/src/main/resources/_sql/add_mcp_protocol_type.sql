-- api_metadata 表添加 protocol_type 字段
ALTER TABLE `api_metadata`
  ADD COLUMN `protocol_type` TINYINT(4) DEFAULT 0 COMMENT '协议类型：0-REST API，1-MCP Server'
  AFTER `status`;

-- 在 api_category 中插入 "MCP 服务" 分类
INSERT INTO `api_category` (`category_id`, `category_name`, `icon`, `sort`, `create_time`)
VALUES (uuid(), 'MCP 服务', NULL, 35, NOW());
