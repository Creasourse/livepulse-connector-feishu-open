package com.cs.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 飞书多维表格VO
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@Schema(description = "飞书多维表格VO")
public class FeishuBitableVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "飞书应用ID")
    private Long feishuAppId;

    @Schema(description = "多维表格app_token")
    private String appToken;

    @Schema(description = "多维表格ID (bitable_id)")
    private String bitableId;

    @Schema(description = "多维表格名称")
    private String bitableName;

    @Schema(description = "多维表格URL")
    private String bitableUrl;

    @Schema(description = "表格版本号")
    private Long revision;

    @Schema(description = "多维表格图标")
    private String logo;

    @Schema(description = "同步模式")
    private String syncMode;

    @Schema(description = "同步状态")
    private String syncStatus;

    @Schema(description = "最后同步时间")
    private LocalDateTime lastSyncTime;

    @Schema(description = "是否启用")
    private Boolean isEnabled;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
