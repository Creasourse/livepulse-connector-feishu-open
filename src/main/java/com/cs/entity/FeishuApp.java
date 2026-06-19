package com.cs.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 飞书应用配置表
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@TableName("feishu_app")
@Schema(description = "飞书应用配置表")
public class FeishuApp implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "应用名称")
    @TableField("app_name")
    private String appName;

    @Schema(description = "应用ID (App ID)")
    @TableField("app_id")
    private String appId;

    @Schema(description = "应用密钥 (App Secret)")
    @TableField("app_secret")
    private String appSecret;

    @Schema(description = "企业名称")
    @TableField("company_name")
    private String companyName;

    @Schema(description = "多维表格 App 的唯一标识")
    @TableField("app_token")
    private String appToken;

    @Schema(description = "应用logo")
    @TableField("logo_url")
    private String logoUrl;

    @Schema(description = "是否启用")
    @TableField("is_enabled")
    private Integer isEnabled;

    @Schema(description = "加密密钥")
    @TableField("encrypt_key")
    private String encryptKey;

    @Schema(description = "验证令牌")
    @TableField("verify_token")
    private String verifyToken;

    @Schema(description = "缓存的访问令牌")
    @TableField("access_token")
    private String accessToken;

    @Schema(description = "令牌过期时间")
    @TableField("token_expire_time")
    private LocalDateTime tokenExpireTime;

    @Schema(description = "应用描述")
    @TableField("description")
    private String description;

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
