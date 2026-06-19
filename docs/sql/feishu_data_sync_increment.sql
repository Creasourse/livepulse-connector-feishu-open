-- =====================================================
-- 飞书数据同步增量字段表
-- 用于存储增量同步任务的日期字段配置
-- Author: Claude
-- Date: 2026-06-17
-- =====================================================

-- 删除飞书数据同步增量字段表（如果存在）
DROP TABLE IF EXISTS feishu_data_sync_increment CASCADE;

-- =====================================================
-- 飞书数据同步增量字段表
-- =====================================================
CREATE TABLE IF NOT EXISTS feishu_data_sync_increment (
    id BIGSERIAL PRIMARY KEY,
    feishu_data_sync_id BIGINT NOT NULL,
    incre_field VARCHAR(100) NOT NULL,
    incre_field_name VARCHAR(100) NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_feishu_data_sync_increment FOREIGN KEY (feishu_data_sync_id)
        REFERENCES feishu_data_sync(id) ON DELETE CASCADE
);

-- 创建索引
CREATE INDEX idx_feishu_data_sync_increment_sync_id ON feishu_data_sync_increment(feishu_data_sync_id);
CREATE INDEX idx_feishu_data_sync_increment_field ON feishu_data_sync_increment(incre_field);

-- 添加表注释
COMMENT ON TABLE feishu_data_sync_increment IS '飞书数据同步增量字段表';
COMMENT ON COLUMN feishu_data_sync_increment.id IS '主键ID';
COMMENT ON COLUMN feishu_data_sync_increment.feishu_data_sync_id IS '飞书数据同步任务ID';
COMMENT ON COLUMN feishu_data_sync_increment.incre_field IS '增量字段ID';
COMMENT ON COLUMN feishu_data_sync_increment.incre_field_name IS '增量字段名称';
COMMENT ON COLUMN feishu_data_sync_increment.create_time IS '创建时间';
COMMENT ON COLUMN feishu_data_sync_increment.update_time IS '更新时间';

-- =====================================================
-- 创建触发器用于自动更新 update_time 字段
-- =====================================================
CREATE TRIGGER trigger_feishu_data_sync_increment_update_time
    BEFORE UPDATE ON feishu_data_sync_increment
    FOR EACH ROW
    EXECUTE FUNCTION update_modified_time();