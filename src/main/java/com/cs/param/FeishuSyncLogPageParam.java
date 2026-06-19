package com.cs.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 飞书同步日志分页查询参数
 *
 * @author livepulse
 * @since 2026-05-25
 */
@Data
@Schema(description = "飞书同步日志分页查询参数")
public class FeishuSyncLogPageParam {

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "页大小")
    private Integer pageSize = 10;

    @Schema(description = "飞书数据同步任务ID")
    private Long feishuDataSyncId;

    @Schema(description = "同步状态")
    private String syncStatus;

    @Schema(description = "同步类型")
    private String syncType;

    @Schema(description = "同步方向")
    private String syncDirection;

    @Schema(description = "开始时间")
    private String startTime;

    @Schema(description = "结束时间")
    private String endTime;
}
