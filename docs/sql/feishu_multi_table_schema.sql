-- =====================================================
-- 飞书多维表格连接器数据库表结构 (PostgreSQL)
-- 支持多表管理和数据同步
-- Author: Claude
-- Date: 2026-05-22
-- Updated: 2026-05-24 (Converted to PostgreSQL)
-- =====================================================

-- =====================================================
-- 删除表语句（按依赖关系逆序删除）
-- =====================================================

-- 删除飞书数据同步日志表
DROP TABLE IF EXISTS feishu_sync_log CASCADE;

-- 删除飞书数据同步任务表
DROP TABLE IF EXISTS feishu_data_sync CASCADE;

-- 删除飞书字段信息表
DROP TABLE IF EXISTS feishu_field CASCADE;

-- 删除飞书字段映射表
DROP TABLE IF EXISTS feishu_field_mapping CASCADE;

-- 删除飞书数据表信息表
DROP TABLE IF EXISTS feishu_data_table CASCADE;

-- 删除飞书Webhook配置表
DROP TABLE IF EXISTS feishu_webhook_config CASCADE;

-- 删除飞书多维表格配置表
DROP TABLE IF EXISTS feishu_bitable CASCADE;

-- 删除飞书应用配置表（最后删除，因为其他表依赖它）
DROP TABLE IF EXISTS feishu_app CASCADE;

-- =====================================================
-- 1. 飞书应用配置表
-- =====================================================
CREATE TABLE IF NOT EXISTS feishu_app (
    id BIGSERIAL PRIMARY KEY,
    app_name VARCHAR(100) NOT NULL,
    app_id VARCHAR(100) NOT NULL,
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
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_app_id UNIQUE (app_id)
);

-- 创建索引
CREATE INDEX idx_feishu_app_app_name ON feishu_app(app_name);
CREATE INDEX idx_feishu_app_is_enabled ON feishu_app(is_enabled);

-- 添加表注释
COMMENT ON TABLE feishu_app IS '飞书应用配置表';
COMMENT ON COLUMN feishu_app.id IS '主键ID';
COMMENT ON COLUMN feishu_app.app_name IS '应用名称';
COMMENT ON COLUMN feishu_app.app_id IS '应用ID (App ID)';
COMMENT ON COLUMN feishu_app.app_secret IS '应用密钥 (App Secret)';
COMMENT ON COLUMN feishu_app.company_name IS '企业名称';
COMMENT ON COLUMN feishu_app.app_token IS '多维表格 App 的唯一标识';
COMMENT ON COLUMN feishu_app.logo_url IS '应用logo';
COMMENT ON COLUMN feishu_app.is_enabled IS '是否启用';
COMMENT ON COLUMN feishu_app.encrypt_key IS '加密密钥';
COMMENT ON COLUMN feishu_app.verify_token IS '验证令牌';
COMMENT ON COLUMN feishu_app.access_token IS '缓存的访问令牌';
COMMENT ON COLUMN feishu_app.token_expire_time IS '令牌过期时间';
COMMENT ON COLUMN feishu_app.description IS '应用描述';
COMMENT ON COLUMN feishu_app.create_time IS '创建时间';
COMMENT ON COLUMN feishu_app.update_time IS '更新时间';

-- =====================================================
-- 2. 飞书多维表格配置表
-- =====================================================
CREATE TABLE IF NOT EXISTS feishu_bitable (
    id BIGSERIAL PRIMARY KEY,
    feishu_app_id BIGINT NOT NULL,
    app_token VARCHAR(100) NOT NULL,
    bitable_id VARCHAR(100) NOT NULL,
    bitable_name VARCHAR(100),
    bitable_url VARCHAR(500),
    revision BIGINT,
    logo VARCHAR(500),
    is_enabled SMALLINT DEFAULT 1,
    sync_mode VARCHAR(20) DEFAULT 'manual',
    sync_status VARCHAR(20) DEFAULT 'pending',
    last_sync_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_feishu_bitable_app_token UNIQUE (feishu_app_id, app_token),
    CONSTRAINT fk_feishu_app FOREIGN KEY (feishu_app_id) REFERENCES feishu_app(id) ON DELETE CASCADE
);

-- 创建索引
CREATE INDEX idx_feishu_bitable_app_token ON feishu_bitable(app_token);
CREATE INDEX idx_feishu_bitable_is_enabled ON feishu_bitable(is_enabled);
CREATE INDEX idx_feishu_bitable_sync_mode ON feishu_bitable(sync_mode);

-- 添加表注释
COMMENT ON TABLE feishu_bitable IS '飞书多维表格配置表';
COMMENT ON COLUMN feishu_bitable.id IS '主键ID';
COMMENT ON COLUMN feishu_bitable.feishu_app_id IS '飞书应用ID';
COMMENT ON COLUMN feishu_bitable.app_token IS '多维表格app_token';
COMMENT ON COLUMN feishu_bitable.bitable_id IS '多维表格ID (bitable_id)';
COMMENT ON COLUMN feishu_bitable.bitable_name IS '多维表格名称';
COMMENT ON COLUMN feishu_bitable.bitable_url IS '多维表格URL';
COMMENT ON COLUMN feishu_bitable.revision IS '表格版本号';
COMMENT ON COLUMN feishu_bitable.logo IS '多维表格图标';
COMMENT ON COLUMN feishu_bitable.is_enabled IS '是否启用';
COMMENT ON COLUMN feishu_bitable.sync_mode IS '同步模式：manual-手动, webhook-实时推送, polling-轮询, hybrid-混合';
COMMENT ON COLUMN feishu_bitable.sync_status IS '同步状态';
COMMENT ON COLUMN feishu_bitable.last_sync_time IS '最后同步时间';
COMMENT ON COLUMN feishu_bitable.create_time IS '创建时间';
COMMENT ON COLUMN feishu_bitable.update_time IS '更新时间';

-- =====================================================
-- 3. 飞书数据表信息表
-- =====================================================
CREATE TABLE IF NOT EXISTS feishu_data_table (
    id BIGSERIAL PRIMARY KEY,
    feishu_bitable_id BIGINT NOT NULL,
    table_id VARCHAR(100) NOT NULL,
    table_name VARCHAR(100),
    table_type VARCHAR(50) DEFAULT 'bitable',
    field_count INTEGER DEFAULT 0,
    record_count BIGINT DEFAULT 0,
    revision BIGINT,
    is_enabled SMALLINT DEFAULT 1,
    default_view_id VARCHAR(100),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_feishu_data_table_bitable_table UNIQUE (feishu_bitable_id, table_id),
    CONSTRAINT fk_feishu_bitable FOREIGN KEY (feishu_bitable_id) REFERENCES feishu_bitable(id) ON DELETE CASCADE
);

-- 创建索引
CREATE INDEX idx_feishu_data_table_table_id ON feishu_data_table(table_id);
CREATE INDEX idx_feishu_data_table_is_enabled ON feishu_data_table(is_enabled);

-- 添加表注释
COMMENT ON TABLE feishu_data_table IS '飞书数据表信息表';
COMMENT ON COLUMN feishu_data_table.id IS '主键ID';
COMMENT ON COLUMN feishu_data_table.feishu_bitable_id IS '飞书多维表格配置ID';
COMMENT ON COLUMN feishu_data_table.table_id IS '数据表ID (table_id)';
COMMENT ON COLUMN feishu_data_table.table_name IS '数据表名称';
COMMENT ON COLUMN feishu_data_table.table_type IS '表格类型：bitable-数据表, form-表单, view-视图';
COMMENT ON COLUMN feishu_data_table.field_count IS '字段数量';
COMMENT ON COLUMN feishu_data_table.record_count IS '记录数量';
COMMENT ON COLUMN feishu_data_table.revision IS '表格版本号';
COMMENT ON COLUMN feishu_data_table.is_enabled IS '是否启用';
COMMENT ON COLUMN feishu_data_table.default_view_id IS '默认视图ID';
COMMENT ON COLUMN feishu_data_table.create_time IS '创建时间';
COMMENT ON COLUMN feishu_data_table.update_time IS '更新时间';

-- =====================================================
-- 4. 飞书字段信息表
-- =====================================================
CREATE TABLE IF NOT EXISTS feishu_field (
    id BIGSERIAL PRIMARY KEY,
    feishu_data_table_id BIGINT NOT NULL,
    field_id VARCHAR(100) NOT NULL,
    field_name VARCHAR(100) NOT NULL,
    field_type VARCHAR(50) NOT NULL,
    property JSONB,
    is_required SMALLINT DEFAULT 0,
    is_unique SMALLINT DEFAULT 0,
    description VARCHAR(500),
    sort_order INTEGER DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_feishu_field_table_field UNIQUE (feishu_data_table_id, field_id),
    CONSTRAINT fk_feishu_data_table FOREIGN KEY (feishu_data_table_id) REFERENCES feishu_data_table(id) ON DELETE CASCADE
);

-- 创建索引
CREATE INDEX idx_feishu_field_field_id ON feishu_field(field_id);
CREATE INDEX idx_feishu_field_field_name ON feishu_field(field_name);
CREATE INDEX idx_feishu_field_field_type ON feishu_field(field_type);

-- 添加表注释
COMMENT ON TABLE feishu_field IS '飞书字段信息表';
COMMENT ON COLUMN feishu_field.id IS '主键ID';
COMMENT ON COLUMN feishu_field.feishu_data_table_id IS '飞书数据表ID';
COMMENT ON COLUMN feishu_field.field_id IS '字段ID (field_id)';
COMMENT ON COLUMN feishu_field.field_name IS '字段名称';
COMMENT ON COLUMN feishu_field.field_type IS '字段类型：text, number, datetime, select, multiSelect, user, formula, lookup, attachment, url, email, phone, checkbox, rating, progress, currency, percent, date, createdTime, modifiedTime, createdBy, modifiedBy';
COMMENT ON COLUMN feishu_field.property IS '字段属性JSON（包含选项、格式等）';
COMMENT ON COLUMN feishu_field.is_required IS '是否必填';
COMMENT ON COLUMN feishu_field.is_unique IS '是否唯一';
COMMENT ON COLUMN feishu_field.description IS '字段描述';
COMMENT ON COLUMN feishu_field.sort_order IS '排序号';
COMMENT ON COLUMN feishu_field.create_time IS '创建时间';
COMMENT ON COLUMN feishu_field.update_time IS '更新时间';

-- =====================================================
-- 5. 飞书数据同步任务表
-- =====================================================
CREATE TABLE IF NOT EXISTS feishu_data_sync (
    id BIGSERIAL PRIMARY KEY,
    feishu_data_table_id BIGINT NOT NULL,
    sync_name VARCHAR(100) NOT NULL,
    sync_type VARCHAR(20) NOT NULL,
    sync_direction VARCHAR(20) NOT NULL,
    sync_mode VARCHAR(20) DEFAULT 'manual',
    cron_expression VARCHAR(100),
    sync_status VARCHAR(20) DEFAULT 'pending',
    last_sync_time TIMESTAMP,
    next_sync_time TIMESTAMP,
    is_enabled SMALLINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_feishu_data_table_sync FOREIGN KEY (feishu_data_table_id) REFERENCES feishu_data_table(id) ON DELETE CASCADE
);

-- 创建索引
CREATE INDEX idx_feishu_data_sync_data_table_id ON feishu_data_sync(feishu_data_table_id);
CREATE INDEX idx_feishu_data_sync_sync_status ON feishu_data_sync(sync_status);
CREATE INDEX idx_feishu_data_sync_next_sync_time ON feishu_data_sync(next_sync_time);

-- 添加表注释
COMMENT ON TABLE feishu_data_sync IS '飞书数据同步任务表';
COMMENT ON COLUMN feishu_data_sync.id IS '主键ID';
COMMENT ON COLUMN feishu_data_sync.feishu_data_table_id IS '飞书数据表ID';
COMMENT ON COLUMN feishu_data_sync.sync_name IS '同步任务名称';
COMMENT ON COLUMN feishu_data_sync.sync_type IS '同步类型：full-全量, incremental-增量';
COMMENT ON COLUMN feishu_data_sync.sync_direction IS '同步方向：feishu_to_target-飞书到目标, target_to_feishu-目标到飞书, bidirectional-双向';
COMMENT ON COLUMN feishu_data_sync.sync_mode IS '同步模式：manual-手动, scheduled-定时, realtime-实时';
COMMENT ON COLUMN feishu_data_sync.cron_expression IS 'Cron表达式（定时同步）';
COMMENT ON COLUMN feishu_data_sync.sync_status IS '同步状态：pending-待执行, running-运行中, success-成功, failed-失败, paused-暂停';
COMMENT ON COLUMN feishu_data_sync.last_sync_time IS '最后同步时间';
COMMENT ON COLUMN feishu_data_sync.next_sync_time IS '下次同步时间';
COMMENT ON COLUMN feishu_data_sync.is_enabled IS '是否启用';
COMMENT ON COLUMN feishu_data_sync.create_time IS '创建时间';
COMMENT ON COLUMN feishu_data_sync.update_time IS '更新时间';

-- =====================================================
-- 6. 飞书数据同步日志表
-- =====================================================
CREATE TABLE IF NOT EXISTS feishu_sync_log (
    id BIGSERIAL PRIMARY KEY,
    feishu_data_sync_id BIGINT NOT NULL,
    sync_type VARCHAR(20) NOT NULL,
    sync_direction VARCHAR(20) NOT NULL,
    sync_status VARCHAR(20) NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    record_count INTEGER DEFAULT 0,
    success_count INTEGER DEFAULT 0,
    failed_count INTEGER DEFAULT 0,
    error_message TEXT,
    duration_ms BIGINT,
    extra_info JSONB,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_feishu_data_sync_log FOREIGN KEY (feishu_data_sync_id) REFERENCES feishu_data_sync(id) ON DELETE CASCADE
);

-- 创建索引
CREATE INDEX idx_feishu_sync_log_sync_id ON feishu_sync_log(feishu_data_sync_id);
CREATE INDEX idx_feishu_sync_log_sync_type ON feishu_sync_log(sync_type);
CREATE INDEX idx_feishu_sync_log_sync_status ON feishu_sync_log(sync_status);
CREATE INDEX idx_feishu_sync_log_start_time ON feishu_sync_log(start_time);

-- 添加表注释
COMMENT ON TABLE feishu_sync_log IS '飞书数据同步日志表';
COMMENT ON COLUMN feishu_sync_log.id IS '主键ID';
COMMENT ON COLUMN feishu_sync_log.feishu_data_sync_id IS '飞书数据同步任务ID';
COMMENT ON COLUMN feishu_sync_log.sync_type IS '同步类型：full-全量, incremental-增量, webhook-事件触发';
COMMENT ON COLUMN feishu_sync_log.sync_direction IS '同步方向';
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

-- =====================================================
-- 7. 飞书Webhook配置表
-- =====================================================
CREATE TABLE IF NOT EXISTS feishu_webhook_config (
    id BIGSERIAL PRIMARY KEY,
    feishu_app_id BIGINT NOT NULL,
    webhook_url VARCHAR(500) NOT NULL,
    encrypt_key VARCHAR(255),
    verify_token VARCHAR(255),
    event_types JSONB,
    is_enabled SMALLINT DEFAULT 1,
    retry_count INTEGER DEFAULT 3,
    retry_interval INTEGER DEFAULT 5,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_feishu_webhook_app_webhook UNIQUE (feishu_app_id, webhook_url),
    CONSTRAINT fk_feishu_app_webhook FOREIGN KEY (feishu_app_id) REFERENCES feishu_app(id) ON DELETE CASCADE
);

-- 创建索引
CREATE INDEX idx_feishu_webhook_config_is_enabled ON feishu_webhook_config(is_enabled);

-- 添加表注释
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

-- =====================================================
-- 创建触发器函数用于自动更新 update_time 字段
-- =====================================================
CREATE OR REPLACE FUNCTION update_modified_time()
RETURNS TRIGGER AS $$
BEGIN
    NEW.update_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 为所有表创建更新时间触发器
CREATE TRIGGER trigger_feishu_app_update_time
    BEFORE UPDATE ON feishu_app
    FOR EACH ROW
    EXECUTE FUNCTION update_modified_time();

CREATE TRIGGER trigger_feishu_bitable_update_time
    BEFORE UPDATE ON feishu_bitable
    FOR EACH ROW
    EXECUTE FUNCTION update_modified_time();

CREATE TRIGGER trigger_feishu_data_table_update_time
    BEFORE UPDATE ON feishu_data_table
    FOR EACH ROW
    EXECUTE FUNCTION update_modified_time();

CREATE TRIGGER trigger_feishu_field_update_time
    BEFORE UPDATE ON feishu_field
    FOR EACH ROW
    EXECUTE FUNCTION update_modified_time();

CREATE TRIGGER trigger_feishu_data_sync_update_time
    BEFORE UPDATE ON feishu_data_sync
    FOR EACH ROW
    EXECUTE FUNCTION update_modified_time();

CREATE TRIGGER trigger_feishu_webhook_config_update_time
    BEFORE UPDATE ON feishu_webhook_config
    FOR EACH ROW
    EXECUTE FUNCTION update_modified_time();
