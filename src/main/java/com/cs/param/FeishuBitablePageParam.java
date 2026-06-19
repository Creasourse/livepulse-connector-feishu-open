package com.cs.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 飞书多维表格查询参数
 *
 * @author livepulse
 * @since 2026-05-24
 */
@Data

@Schema(description = "飞书多维表格查询参数")
public class FeishuBitablePageParam {

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "页大小")
    private Integer pageSize = 10;

    @Schema(description = "飞书应用ID")
    private Long feishuAppId;

    @Schema(description = "多维表格app_token")
    private String appToken;

    @Schema(description = "多维表格ID (bitable_id)")
    private String bitableId;

    @Schema(description = "多维表格名称")
    private String bitableName;

    @Schema(description = "同步模式")
    private String syncMode;

    @Schema(description = "同步状态")
    private String syncStatus;

    @Schema(description = "是否启用 1:启用")
    private Integer isEnabled;
}
