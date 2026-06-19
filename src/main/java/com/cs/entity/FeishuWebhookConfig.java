package com.cs.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 飞书Webhook配置表
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@TableName("feishu_webhook_config")
@Schema(description = "飞书Webhook配置表")
public class FeishuWebhookConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "飞书应用ID")
    @TableField("feishu_app_id")
    private Long feishuAppId;

    @Schema(description = "Webhook URL")
    @TableField("webhook_url")
    private String webhookUrl;

    @Schema(description = "加密密钥")
    @TableField("encrypt_key")
    private String encryptKey;

    @Schema(description = "验证令牌")
    @TableField("verify_token")
    private String verifyToken;

    @Schema(description = "订阅事件类型JSON")
    @TableField("event_types")
    private String eventTypes;

    @Schema(description = "是否启用")
    @TableField("is_enabled")
    private Boolean isEnabled;

    @Schema(description = "重试次数")
    @TableField("retry_count")
    private Integer retryCount;

    @Schema(description = "重试间隔（秒）")
    @TableField("retry_interval")
    private Integer retryInterval;

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
