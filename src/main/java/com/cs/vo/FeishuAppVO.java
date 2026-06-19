package com.cs.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 飞书应用VO
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@Schema(description = "飞书应用VO")
public class FeishuAppVO {

    @Schema(description = "应用ID")
    private Long id;

    @Schema(description = "应用名称")
    private String appName;

    @Schema(description = "应用ID (App ID)")
    private String appId;

    @Schema(description = "应用密钥 (App Secret) - 部分隐藏")
    private String appSecret;

    @Schema(description = "企业名称")
    private String companyName;

    @Schema(description = "多维表格 App 的唯一标识")
    private String appToken;

    @Schema(description = "应用logo")
    private String logoUrl;

    @Schema(description = "是否启用")
    private Boolean isEnabled;

    @Schema(description = "加密密钥")
    private String encryptKey;

    @Schema(description = "验证令牌")
    private String verifyToken;

    @Schema(description = "缓存的访问令牌")
    private String accessToken;

    @Schema(description = "令牌过期时间")
    private LocalDateTime tokenExpireTime;

    @Schema(description = "应用描述")
    private String description;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
