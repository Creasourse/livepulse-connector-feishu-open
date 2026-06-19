package com.cs.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 飞书数据同步日志表
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@TableName("feishu_sync_log")
@Schema(description = "飞书数据同步日志表")
public class FeishuSyncLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "飞书数据同步任务ID")
    @TableField("feishu_data_sync_id")
    private Long feishuDataSyncId;

    @Schema(description = "同步类型")
    @TableField("sync_type")
    private String syncType;

    @Schema(description = "同步方向")
    @TableField("sync_direction")
    private String syncDirection;

    @Schema(description = "同步状态")
    @TableField("sync_status")
    private String syncStatus;

    @Schema(description = "开始时间")
    @TableField("start_time")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    @TableField("end_time")
    private LocalDateTime endTime;

    @Schema(description = "处理记录数")
    @TableField("record_count")
    private Integer recordCount;

    @Schema(description = "成功记录数")
    @TableField("success_count")
    private Integer successCount;

    @Schema(description = "失败记录数")
    @TableField("failed_count")
    private Integer failedCount;

    @Schema(description = "错误信息")
    @TableField("error_message")
    private String errorMessage;

    @Schema(description = "同步耗时（毫秒）")
    @TableField("duration_ms")
    private Long durationMs;

    @Schema(description = "扩展信息JSON")
    @TableField("extra_info")
    private String extraInfo;

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
