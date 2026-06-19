package com.cs.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 飞书应用参数
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@Schema(description = "飞书应用参数")
public class FeishuAppParam {

    @Schema(description = "应用ID")
    private Long id;

    @Schema(description = "应用名称")
    private String appName;

    @Schema(description = "应用ID (App ID)")
    private String appId;

    @Schema(description = "应用密钥 (App Secret)")
    private String appSecret;

    @Schema(description = "企业名称")
    private String companyName;

    @Schema(description = "多维表格 App 的唯一标识")
    private String appToken;

    @Schema(description = "应用logo")
    private String logoUrl;

    @Schema(description = "是否启用 1:启用")
    private Integer isEnabled;

    @Schema(description = "加密密钥")
    private String encryptKey;

    @Schema(description = "验证令牌")
    private String verifyToken;

    @Schema(description = "应用描述")
    private String description;
}
