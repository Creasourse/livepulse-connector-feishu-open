-- 飞书多维表格连接器数据库表结构 (PostgreSQL 15)
-- Author: livepulse
-- Date: 2026-05-19
-- Version: 1.0.0

-- ============================================
-- 删除已存在的表（注意：按照依赖关系逆序删除）
-- ============================================
DROP TABLE IF EXISTS feishu_data_sync CASCADE;
DROP TABLE IF EXISTS feishu_webhook_config CASCADE;
DROP TABLE IF EXISTS feishu_sync_log CASCADE;
DROP TABLE IF EXISTS feishu_field_mapping CASCADE;
DROP TABLE IF EXISTS feishu_bitable CASCADE;
DROP TABLE IF EXISTS feishu_app CASCADE;

-- ============================================
-- 1. 飞书应用配置表
-- ============================================
-- 飞书应用配置表 (PostgreSQL)
CREATE TABLE IF NOT EXISTS feishu_app (
    id BIGSERIAL PRIMARY KEY,
    app_name VARCHAR(100) NOT NULL,
    app_id VARCHAR(100) NOT NULL UNIQUE,
    app_secret VARCHAR(255) NOT NULL,
    company_name VARCHAR(100),
    app_token VARCHAR(100),
    logo_url VARCHAR(500),
    is_enabled SMALLINT DEFAULT 1,
    encrypt_key VARCHAR(255),
    verify_token VARCHAR(255),
    access_token VARCHAR(500),
    token_expire_time TIMESTAMP,
    description VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_feishu_app_app_name ON feishu_app(app_name);
CREATE INDEX IF NOT EXISTS idx_feishu_app_is_enabled ON feishu_app(is_enabled);

-- 添加注释
COMMENT ON TABLE feishu_app IS '飞书应用配置表';
COMMENT ON COLUMN feishu_app.id IS '主键ID';
COMMENT ON COLUMN feishu_app.app_name IS '应用名称';
COMMENT ON COLUMN feishu_app.app_id IS '应用ID (App ID)';
COMMENT ON COLUMN feishu_app.app_secret IS '应用密钥 (App Secret)';
COMMENT ON COLUMN feishu_app.company_name IS '企业名称';
COMMENT ON COLUMN feishu_app.app_token IS '多维表格 App 的唯一标识';
COMMENT ON COLUMN feishu_app.logo_url IS '应用logo';
COMMENT ON COLUMN feishu_app.is_enabled IS '是否启用 (1:启用 0:禁用)';
COMMENT ON COLUMN feishu_app.encrypt_key IS '加密密钥';
COMMENT ON COLUMN feishu_app.verify_token IS '验证令牌';
COMMENT ON COLUMN feishu_app.access_token IS '缓存的访问令牌';
COMMENT ON COLUMN feishu_app.token_expire_time IS '令牌过期时间';
COMMENT ON COLUMN feishu_app.description IS '应用描述';
COMMENT ON COLUMN feishu_app.create_time IS '创建时间';
COMMENT ON COLUMN feishu_app.update_time IS '更新时间';

-- ============================================
-- 2. 飞书多维表格配置表
-- ============================================
CREATE TABLE IF NOT EXISTS feishu_bitable (
    id BIGSERIAL PRIMARY KEY,
    feishu_app_id BIGINT NOT NULL,
    bitable_id VARCHAR(100) NOT NULL,
    bitable_name VARCHAR(100),
    table_id VARCHAR(100) NOT NULL,
    table_name VARCHAR(100),
    table_url VARCHAR(500),
    is_enabled BOOLEAN DEFAULT TRUE,
    sync_mode VARCHAR(20) DEFAULT 'hybrid',
    sync_status VARCHAR(20) DEFAULT 'pending',
    last_sync_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_feishu_app_table UNIQUE (feishu_app_id, table_id),
    CONSTRAINT fk_feishu_app FOREIGN KEY (feishu_app_id) REFERENCES feishu_app(id) ON DELETE CASCADE
);

COMMENT ON TABLE feishu_bitable IS '飞书多维表格配置表';
COMMENT ON COLUMN feishu_bitable.id IS '主键ID';
COMMENT ON COLUMN feishu_bitable.feishu_app_id IS '飞书应用ID';
COMMENT ON COLUMN feishu_bitable.bitable_id IS '多维表格ID';
COMMENT ON COLUMN feishu_bitable.bitable_name IS '多维表格名称';
COMMENT ON COLUMN feishu_bitable.table_id IS '数据表ID';
COMMENT ON COLUMN feishu_bitable.table_name IS '数据表名称';
COMMENT ON COLUMN feishu_bitable.table_url IS '数据表URL';
COMMENT ON COLUMN feishu_bitable.is_enabled IS '是否启用';
COMMENT ON COLUMN feishu_bitable.sync_mode IS '同步模式：webhook-实时推送, polling-轮询, hybrid-混合模式';
COMMENT ON COLUMN feishu_bitable.sync_status IS '同步状态';
COMMENT ON COLUMN feishu_bitable.last_sync_time IS '最后同步时间';
COMMENT ON COLUMN feishu_bitable.create_time IS '创建时间';
COMMENT ON COLUMN feishu_bitable.update_time IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_feishu_bitable_id ON feishu_bitable(bitable_id);
CREATE INDEX IF NOT EXISTS idx_feishu_bitable_enabled ON feishu_bitable(is_enabled);
CREATE INDEX IF NOT EXISTS idx_feishu_bitable_sync_mode ON feishu_bitable(sync_mode);

-- ============================================
-- 3. 飞书字段映射配置表
-- ============================================
CREATE TABLE IF NOT EXISTS feishu_field_mapping (
    id BIGSERIAL PRIMARY KEY,
    feishu_bitable_id BIGINT NOT NULL,
    source_field_id VARCHAR(100) NOT NULL,
    source_field_name VARCHAR(100) NOT NULL,
    source_field_type VARCHAR(50) NOT NULL,
    target_field_id VARCHAR(100),
    target_field_name VARCHAR(100),
    target_field_type VARCHAR(50),
    is_required BOOLEAN DEFAULT FALSE,
    default_value VARCHAR(500),
    transform_rule TEXT,
    is_enabled BOOLEAN DEFAULT TRUE,
    sort_order INTEGER DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_feishu_bitable_field UNIQUE (feishu_bitable_id, source_field_id),
    CONSTRAINT fk_feishu_bitable_mapping FOREIGN KEY (feishu_bitable_id) REFERENCES feishu_bitable(id) ON DELETE CASCADE
);

COMMENT ON TABLE feishu_field_mapping IS '飞书字段映射配置表';
COMMENT ON COLUMN feishu_field_mapping.id IS '主键ID';
COMMENT ON COLUMN feishu_field_mapping.feishu_bitable_id IS '飞书多维表格配置ID';
COMMENT ON COLUMN feishu_field_mapping.source_field_id IS '源字段ID';
COMMENT ON COLUMN feishu_field_mapping.source_field_name IS '源字段名称';
COMMENT ON COLUMN feishu_field_mapping.source_field_type IS '源字段类型';
COMMENT ON COLUMN feishu_field_mapping.target_field_id IS '目标字段ID';
COMMENT ON COLUMN feishu_field_mapping.target_field_name IS '目标字段名称';
COMMENT ON COLUMN feishu_field_mapping.target_field_type IS '目标字段类型';
COMMENT ON COLUMN feishu_field_mapping.is_required IS '是否必填';
COMMENT ON COLUMN feishu_field_mapping.default_value IS '默认值';
COMMENT ON COLUMN feishu_field_mapping.transform_rule IS '转换规则JSON';
COMMENT ON COLUMN feishu_field_mapping.is_enabled IS '是否启用';
COMMENT ON COLUMN feishu_field_mapping.sort_order IS '排序号';
COMMENT ON COLUMN feishu_field_mapping.create_time IS '创建时间';
COMMENT ON COLUMN feishu_field_mapping.update_time IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_feishu_field_source ON feishu_field_mapping(source_field_id);
CREATE INDEX IF NOT EXISTS idx_feishu_field_target ON feishu_field_mapping(target_field_id);
CREATE INDEX IF NOT EXISTS idx_feishu_field_enabled ON feishu_field_mapping(is_enabled);
CREATE INDEX IF NOT EXISTS idx_feishu_field_sort ON feishu_field_mapping(sort_order);

-- ============================================
-- 4. 飞书数据同步日志表
-- ============================================
CREATE TABLE IF NOT EXISTS feishu_sync_log (
    id BIGSERIAL PRIMARY KEY,
    feishu_bitable_id BIGINT NOT NULL,
    sync_type VARCHAR(20) NOT NULL,
    sync_status VARCHAR(20) NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    record_count INTEGER DEFAULT 0,
    success_count INTEGER DEFAULT 0,
    failed_count INTEGER DEFAULT 0,
    error_message TEXT,
    duration_ms BIGINT,
    extra_info TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_feishu_bitable_sync FOREIGN KEY (feishu_bitable_id) REFERENCES feishu_bitable(id) ON DELETE CASCADE
);

COMMENT ON TABLE feishu_sync_log IS '飞书数据同步日志表';
COMMENT ON COLUMN feishu_sync_log.id IS '主键ID';
COMMENT ON COLUMN feishu_sync_log.feishu_bitable_id IS '飞书多维表格配置ID';
COMMENT ON COLUMN feishu_sync_log.sync_type IS '同步类型：full-全量, incremental-增量, webhook-事件触发';
COMMENT ON COLUMN feishu_sync_log.sync_status IS '同步状态：success-成功, failed-失败, processing-处理中';
COMMENT ON COLUMN feishu_sync_log.start_time IS '开始时间';
COMMENT ON COLUMN feishu_sync_log.end_time IS '结束时间';
COMMENT ON COLUMN feishu_sync_log.record_count IS '处理记录数';
COMMENT ON COLUMN feishu_sync_log.success_count IS '成功记录数';
COMMENT ON COLUMN feishu_sync_log.failed_count IS '失败记录数';
COMMENT ON COLUMN feishu_sync_log.error_message IS '错误信息';
COMMENT ON COLUMN feishu_sync_log.duration_ms IS '同步耗时（毫秒）';
COMMENT ON COLUMN feishu_sync_log.extra_info IS '扩展信息JSON';
COMMENT ON COLUMN feishu_sync_log.create_time IS '创建时间';

CREATE INDEX IF NOT EXISTS idx_feishu_sync_bitable ON feishu_sync_log(feishu_bitable_id);
CREATE INDEX IF NOT EXISTS idx_feishu_sync_type ON feishu_sync_log(sync_type);
CREATE INDEX IF NOT EXISTS idx_feishu_sync_status ON feishu_sync_log(sync_status);
CREATE INDEX IF NOT EXISTS idx_feishu_sync_start_time ON feishu_sync_log(start_time);

-- ============================================
-- 5. 飞书Webhook配置表
-- ============================================
CREATE TABLE IF NOT EXISTS feishu_webhook_config (
    id BIGSERIAL PRIMARY KEY,
    feishu_app_id BIGINT NOT NULL,
    webhook_url VARCHAR(500) NOT NULL,
    encrypt_key VARCHAR(255),
    verify_token VARCHAR(255),
    event_types TEXT,
    is_enabled BOOLEAN DEFAULT TRUE,
    retry_count INTEGER DEFAULT 3,
    retry_interval INTEGER DEFAULT 5,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_feishu_app_webhook UNIQUE (feishu_app_id, webhook_url),
    CONSTRAINT fk_feishu_app_webhook FOREIGN KEY (feishu_app_id) REFERENCES feishu_app(id) ON DELETE CASCADE
);

COMMENT ON TABLE feishu_webhook_config IS '飞书Webhook配置表';
COMMENT ON COLUMN feishu_webhook_config.id IS '主键ID';
COMMENT ON COLUMN feishu_webhook_config.feishu_app_id IS '飞书应用ID';
COMMENT ON COLUMN feishu_webhook_config.webhook_url IS 'Webhook URL';
COMMENT ON COLUMN feishu_webhook_config.encrypt_key IS '加密密钥';
COMMENT ON COLUMN feishu_webhook_config.verify_token IS '验证令牌';
COMMENT ON COLUMN feishu_webhook_config.event_types IS '订阅事件类型JSON';
COMMENT ON COLUMN feishu_webhook_config.is_enabled IS '是否启用';
COMMENT ON COLUMN feishu_webhook_config.retry_count IS '重试次数';
COMMENT ON COLUMN feishu_webhook_config.retry_interval IS '重试间隔（秒）';
COMMENT ON COLUMN feishu_webhook_config.create_time IS '创建时间';
COMMENT ON COLUMN feishu_webhook_config.update_time IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_feishu_webhook_enabled ON feishu_webhook_config(is_enabled);

-- ============================================
-- 自动更新 update_time 触发器函数
-- ============================================
CREATE OR REPLACE FUNCTION update_updated_time_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.update_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- ============================================
-- 为所有表创建自动更新触发器
-- ============================================
DROP TRIGGER IF EXISTS update_feishu_app_time ON feishu_app;
CREATE TRIGGER update_feishu_app_time BEFORE UPDATE ON feishu_app
    FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();

DROP TRIGGER IF EXISTS update_feishu_bitable_time ON feishu_bitable;
CREATE TRIGGER update_feishu_bitable_time BEFORE UPDATE ON feishu_bitable
    FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();

DROP TRIGGER IF EXISTS update_feishu_field_mapping_time ON feishu_field_mapping;
CREATE TRIGGER update_feishu_field_mapping_time BEFORE UPDATE ON feishu_field_mapping
    FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();

DROP TRIGGER IF EXISTS update_feishu_webhook_config_time ON feishu_webhook_config;
CREATE TRIGGER update_feishu_webhook_config_time BEFORE UPDATE ON feishu_webhook_config
    FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();

-- ============================================
-- 6. 飞书数据同步任务表
-- ============================================
CREATE TABLE IF NOT EXISTS feishu_data_sync (
    id BIGSERIAL PRIMARY KEY,
    feishu_app_id BIGINT NOT NULL,
    feishu_bitable_id BIGINT NOT NULL,
    sync_name VARCHAR(100) NOT NULL,
    sync_type VARCHAR(20) NOT NULL,
    sync_status VARCHAR(20) DEFAULT 'pending',
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    total_count INTEGER DEFAULT 0,
    success_count INTEGER DEFAULT 0,
    failed_count INTEGER DEFAULT 0,
    duration BIGINT,
    error_message TEXT,
    is_enabled BOOLEAN DEFAULT TRUE,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_feishu_data_sync_app FOREIGN KEY (feishu_app_id) REFERENCES feishu_app(id) ON DELETE CASCADE,
    CONSTRAINT fk_feishu_data_sync_bitable FOREIGN KEY (feishu_bitable_id) REFERENCES feishu_bitable(id) ON DELETE CASCADE
);

COMMENT ON TABLE feishu_data_sync IS '飞书数据同步任务表';
COMMENT ON COLUMN feishu_data_sync.id IS '主键ID';
COMMENT ON COLUMN feishu_data_sync.feishu_app_id IS '飞书应用ID';
COMMENT ON COLUMN feishu_data_sync.feishu_bitable_id IS '飞书多维表格配置ID';
COMMENT ON COLUMN feishu_data_sync.sync_name IS '同步任务名称';
COMMENT ON COLUMN feishu_data_sync.sync_type IS '同步类型：manual-手动, scheduled-定时, webhook-实时';
COMMENT ON COLUMN feishu_data_sync.sync_status IS '同步状态：pending-待同步, processing-同步中, success-成功, failed-失败';
COMMENT ON COLUMN feishu_data_sync.start_time IS '同步开始时间';
COMMENT ON COLUMN feishu_data_sync.end_time IS '同步结束时间';
COMMENT ON COLUMN feishu_data_sync.total_count IS '总记录数';
COMMENT ON COLUMN feishu_data_sync.success_count IS '成功记录数';
COMMENT ON COLUMN feishu_data_sync.failed_count IS '失败记录数';
COMMENT ON COLUMN feishu_data_sync.duration IS '耗时（秒）';
COMMENT ON COLUMN feishu_data_sync.error_message IS '错误消息';
COMMENT ON COLUMN feishu_data_sync.is_enabled IS '是否启用';
COMMENT ON COLUMN feishu_data_sync.create_time IS '创建时间';
COMMENT ON COLUMN feishu_data_sync.update_time IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_feishu_data_sync_app ON feishu_data_sync(feishu_app_id);
CREATE INDEX IF NOT EXISTS idx_feishu_data_sync_bitable ON feishu_data_sync(feishu_bitable_id);
CREATE INDEX IF NOT EXISTS idx_feishu_data_sync_type ON feishu_data_sync(sync_type);
CREATE INDEX IF NOT EXISTS idx_feishu_data_sync_status ON feishu_data_sync(sync_status);
CREATE INDEX IF NOT EXISTS idx_feishu_data_sync_enabled ON feishu_data_sync(is_enabled);

-- 为 feishu_data_sync 表创建自动更新触发器
DROP TRIGGER IF EXISTS update_feishu_data_sync_time ON feishu_data_sync;
CREATE TRIGGER update_feishu_data_sync_time BEFORE UPDATE ON feishu_data_sync
    FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();
