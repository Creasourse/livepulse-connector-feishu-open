package com.cs.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 飞书同步日志VO
 *
 * @author livepulse
 * @since 2026-05-25
 */
@Data
@Schema(description = "飞书同步日志VO")
public class FeishuSyncLogVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "飞书数据同步任务ID")
    private Long feishuDataSyncId;

    @Schema(description = "同步任务名称")
    private String syncName;

    @Schema(description = "多维表格名称")
    private String bitableName;

    @Schema(description = "数据表名称")
    private String tableName;

    @Schema(description = "同步类型")
    private String syncType;

    @Schema(description = "同步方向")
    private String syncDirection;

    @Schema(description = "同步状态")
    private String syncStatus;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "处理记录数")
    private Integer recordCount;

    @Schema(description = "成功记录数")
    private Integer successCount;

    @Schema(description = "失败记录数")
    private Integer failedCount;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "同步耗时（毫秒）")
    private Long durationMs;

    @Schema(description = "同步耗时（秒）")
    private Long duration;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
