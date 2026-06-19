package com.cs.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 飞书多维表格配置表
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@TableName("feishu_bitable")
@Schema(description = "飞书多维表格配置表")
public class FeishuBitable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "飞书应用ID")
    @TableField("feishu_app_id")
    private Long feishuAppId;

    @Schema(description = "多维表格app_token")
    @TableField("app_token")
    private String appToken;

    @Schema(description = "多维表格ID (bitable_id)")
    @TableField("bitable_id")
    private String bitableId;

    @Schema(description = "多维表格名称")
    @TableField("bitable_name")
    private String bitableName;

    @Schema(description = "多维表格URL")
    @TableField("bitable_url")
    private String bitableUrl;

    @Schema(description = "表格版本号")
    @TableField("revision")
    private Long revision;

    @Schema(description = "多维表格图标")
    @TableField("logo")
    private String logo;

    @Schema(description = "是否启用 1:启用")
    @TableField("is_enabled")
    private Integer isEnabled;

    @Schema(description = "同步模式")
    @TableField("sync_mode")
    private String syncMode;

    @Schema(description = "同步状态")
    @TableField("sync_status")
    private String syncStatus;

    @Schema(description = "最后同步时间")
    @TableField("last_sync_time")
    private LocalDateTime lastSyncTime;

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
