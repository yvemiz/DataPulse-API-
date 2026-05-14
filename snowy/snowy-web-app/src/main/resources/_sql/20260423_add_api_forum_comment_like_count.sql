ALTER TABLE `api_forum_comment`
ADD COLUMN `like_count` int NOT NULL DEFAULT 0 COMMENT '点赞数' AFTER `content`;
