-- 飞书应用配置表 (PostgreSQL)
-- 对应 MySQL 表结构：feishu_app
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

-- 创建自动更新 update_time 的触发器函数
CREATE OR REPLACE FUNCTION update_feishu_app_modtime()
RETURNS TRIGGER AS $$
BEGIN
    NEW.update_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 创建触发器
DROP TRIGGER IF EXISTS trigger_update_feishu_app_modtime ON feishu_app;
CREATE TRIGGER trigger_update_feishu_app_modtime
    BEFORE UPDATE ON feishu_app
    FOR EACH ROW
    EXECUTE FUNCTION update_feishu_app_modtime();
