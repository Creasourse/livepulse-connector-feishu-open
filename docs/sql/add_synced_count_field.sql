-- 为 feishu_data_sync 表添加已同步数量字段
-- 执行日期: 2026-05-25
-- 数据库: PostgreSQL

-- 添加字段
ALTER TABLE feishu_data_sync
ADD COLUMN IF NOT EXISTS synced_count BIGINT DEFAULT 0;

-- 添加字段注释
COMMENT ON COLUMN feishu_data_sync.synced_count IS '已同步记录数';


-- 验证字段是否添加成功
SELECT
    column_name,
    data_type,
    column_default,
    is_nullable
FROM information_schema.columns
WHERE table_name = 'feishu_data_sync'
  AND column_name = 'synced_count';