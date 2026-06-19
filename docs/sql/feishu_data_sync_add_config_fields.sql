-- =====================================================
-- 飞书数据同步任务表 - 添加配置字段
-- 用于存储同步策略、冲突解决、性能配置等
-- Author: Claude
-- Date: 2026-06-17
-- =====================================================

-- 添加同步策略配置字段
ALTER TABLE feishu_data_sync
ADD COLUMN IF NOT EXISTS update_detection VARCHAR(50) DEFAULT 'hybrid';

ALTER TABLE feishu_data_sync
ADD COLUMN IF NOT EXISTS incremental_sync SMALLINT DEFAULT 0;

ALTER TABLE feishu_data_sync
ADD COLUMN IF NOT EXISTS incremental_field VARCHAR(100);

ALTER TABLE feishu_data_sync
ADD COLUMN IF NOT EXISTS first_sync VARCHAR(50) DEFAULT '7days';

-- 添加冲突解决策略字段
ALTER TABLE feishu_data_sync
ADD COLUMN IF NOT EXISTS record_conflict VARCHAR(50) DEFAULT 'feishu';

ALTER TABLE feishu_data_sync
ADD COLUMN IF NOT EXISTS field_conflict VARCHAR(50) DEFAULT 'merge';

ALTER TABLE feishu_data_sync
ADD COLUMN IF NOT EXISTS time_window VARCHAR(50) DEFAULT '5min';

-- 添加性能配置字段
ALTER TABLE feishu_data_sync
ADD COLUMN IF NOT EXISTS batch_size INTEGER DEFAULT 100;

ALTER TABLE feishu_data_sync
ADD COLUMN IF NOT EXISTS batch_interval INTEGER DEFAULT 1000;

-- 添加高级选项字段
ALTER TABLE feishu_data_sync
ADD COLUMN IF NOT EXISTS advanced_filter SMALLINT DEFAULT 0;

ALTER TABLE feishu_data_sync
ADD COLUMN IF NOT EXISTS smart_mapping SMALLINT DEFAULT 1;

ALTER TABLE feishu_data_sync
ADD COLUMN IF NOT EXISTS mapping_rules VARCHAR(50) DEFAULT 'default';

-- 添加字段注释
COMMENT ON COLUMN feishu_data_sync.update_detection IS '更新检测方式：hybrid-混合, webhook-事件订阅, polling-轮询';
COMMENT ON COLUMN feishu_data_sync.incremental_sync IS '是否增量同步 1:是 0:否';
COMMENT ON COLUMN feishu_data_sync.incremental_field IS '增量字段（单个，兼容性保留）';
COMMENT ON COLUMN feishu_data_sync.first_sync IS '首次同步范围：7days-最近7天, 30days-最近30天, all-全部数据';
COMMENT ON COLUMN feishu_data_sync.record_conflict IS '记录冲突策略：feishu-以飞书为准, plugin-以插件为准, latest-以最新更新时间为准';
COMMENT ON COLUMN feishu_data_sync.field_conflict IS '字段冲突策略：merge-合并处理, feishu-以飞书为准, plugin-以插件为准';
COMMENT ON COLUMN feishu_data_sync.time_window IS '时间窗口：5min-5分钟内, 10min-10分钟内, 30min-30分钟内';
COMMENT ON COLUMN feishu_data_sync.batch_size IS '批量大小（条/次）';
COMMENT ON COLUMN feishu_data_sync.batch_interval IS '批次间隔（毫秒）';
COMMENT ON COLUMN feishu_data_sync.advanced_filter IS '是否启用高级过滤 1:是 0:否';
COMMENT ON COLUMN feishu_data_sync.smart_mapping IS '是否启用智能映射 1:是 0:否';
COMMENT ON COLUMN feishu_data_sync.mapping_rules IS '映射规则：default-默认规则集, custom-自定义规则集';

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_feishu_data_sync_incremental_sync ON feishu_data_sync(incremental_sync);
CREATE INDEX IF NOT EXISTS idx_feishu_data_sync_sync_mode ON feishu_data_sync(sync_mode);