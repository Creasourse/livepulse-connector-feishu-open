-- 为 feishu_field 表添加 ui_type 和 is_hidden 字段
-- 执行日期: 2026-05-26
-- 数据库: PostgreSQL

-- 添加 ui_type 字段（UI类型）
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'feishu_field'
        AND column_name = 'ui_type'
    ) THEN
        ALTER TABLE feishu_field ADD COLUMN ui_type VARCHAR(50);
    END IF;
END$$;

COMMENT ON COLUMN feishu_field.ui_type IS 'UI类型';

-- 添加 is_hidden 字段（是否隐藏）
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'feishu_field'
        AND column_name = 'is_hidden'
    ) THEN
        ALTER TABLE feishu_field ADD COLUMN is_hidden INTEGER DEFAULT 0;
    END IF;
END$$;

COMMENT ON COLUMN feishu_field.is_hidden IS '是否隐藏 1:隐藏 0:显示';

-- 说明：
-- ui_type: 用于存储字段的UI类型，例如 "Text", "Number", "Select", "DateTime" 等
-- is_hidden: 标识字段是否在界面中隐藏，1表示隐藏，0表示显示（默认）
