-- Wiki Agent 数据表
-- 用于跟踪知识库摄入和记录用户查询

CREATE TABLE IF NOT EXISTS api_wiki_ingest_log (
    ingest_id       VARCHAR(36)   PRIMARY KEY COMMENT '摄入记录ID',
    source_type     VARCHAR(20)   NOT NULL COMMENT '来源类型：API / FORUM_POST',
    source_id       VARCHAR(36)   NOT NULL COMMENT '来源ID（apiId或postId）',
    wiki_file_name  VARCHAR(255)  DEFAULT NULL COMMENT '生成的wiki文件名',
    ingest_status   TINYINT       NOT NULL DEFAULT 0 COMMENT '摄入状态：0-失败，1-成功',
    error_message   TEXT          DEFAULT NULL COMMENT '错误信息',
    create_time     DATETIME      NOT NULL COMMENT '摄入时间',
    UNIQUE KEY uk_source (source_type, source_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Wiki摄入日志表';

CREATE TABLE IF NOT EXISTS api_agent_query_log (
    query_id        VARCHAR(32)   PRIMARY KEY COMMENT '查询记录ID',
    user_id         VARCHAR(32)   NOT NULL COMMENT '用户ID',
    query_text      TEXT          NOT NULL COMMENT '用户问题',
    answer_text     LONGTEXT      DEFAULT NULL COMMENT 'LLM回答',
    wiki_files_read VARCHAR(1024) DEFAULT NULL COMMENT '引用的wiki文件列表(JSON)',
    response_status TINYINT       NOT NULL DEFAULT 0 COMMENT '响应状态：0-处理中，1-成功，2-失败',
    error_message   TEXT          DEFAULT NULL COMMENT '错误信息',
    latency_ms      INT           DEFAULT NULL COMMENT '响应耗时(毫秒)',
    create_time     DATETIME      NOT NULL COMMENT '查询时间',
    KEY idx_user_id (user_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Agent查询日志表';
