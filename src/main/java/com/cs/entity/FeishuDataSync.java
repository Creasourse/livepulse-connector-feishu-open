package com.cs.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 飞书数据同步任务表
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@TableName("feishu_data_sync")
@Schema(description = "飞书数据同步任务表")
public class FeishuDataSync implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "飞书数据表ID")
    @TableField("feishu_data_table_id")
    private Long feishuDataTableId;

    @Schema(description = "同步任务名称")
    @TableField("sync_name")
    private String syncName;

    @Schema(description = "同步类型")
    @TableField("sync_type")
    private String syncType;

    @Schema(description = "同步方向")
    @TableField("sync_direction")
    private String syncDirection;

    @Schema(description = "同步模式")
    @TableField("sync_mode")
    private String syncMode;

    @Schema(description = "Cron表达式")
    @TableField("cron_expression")
    private String cronExpression;

    @Schema(description = "同步状态")
    @TableField("sync_status")
    private String syncStatus;

    @Schema(description = "最后同步时间")
    @TableField("last_sync_time")
    private LocalDateTime lastSyncTime;

    @Schema(description = "下次同步时间")
    @TableField("next_sync_time")
    private LocalDateTime nextSyncTime;

    @Schema(description = "是否启用 1:启用")
    @TableField("is_enabled")
    private Integer isEnabled;

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Schema(description = "已同步记录数")
    @TableField("synced_count")
    private Long syncedCount;

    // 同步策略配置
    @Schema(description = "更新检测方式")
    @TableField("update_detection")
    private String updateDetection;

    @Schema(description = "是否增量同步 1:是 0:否")
    @TableField("incremental_sync")
    private Integer incrementalSync;

    @Schema(description = "增量字段")
    @TableField("incremental_field")
    private String incrementalField;

    @Schema(description = "首次同步范围")
    @TableField("first_sync")
    private String firstSync;

    // 冲突解决策略
    @Schema(description = "记录冲突策略")
    @TableField("record_conflict")
    private String recordConflict;

    @Schema(description = "字段冲突策略")
    @TableField("field_conflict")
    private String fieldConflict;

    @Schema(description = "时间窗口")
    @TableField("time_window")
    private String timeWindow;

    // 性能配置
    @Schema(description = "批量大小")
    @TableField("batch_size")
    private Integer batchSize;

    @Schema(description = "批次间隔(ms)")
    @TableField("batch_interval")
    private Integer batchInterval;

    // 高级选项
    @Schema(description = "高级过滤")
    @TableField("advanced_filter")
    private Integer advancedFilter;

    @Schema(description = "智能映射")
    @TableField("smart_mapping")
    private Integer smartMapping;

    @Schema(description = "映射规则")
    @TableField("mapping_rules")
    private String mappingRules;
}
