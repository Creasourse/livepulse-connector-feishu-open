package com.cs.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 飞书应用分页查询参数
 *
 * @author livepulse
 * @since 2026-05-24
 */
@Data

@Schema(description = "飞书应用分页查询参数")
public class FeishuAppPageParam {

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "页大小")
    private Integer pageSize = 10;

    @Schema(description = "应用名称")
    private String appName;

    @Schema(description = "应用ID (App ID)")
    private String appId;

    @Schema(description = "企业名称")
    private String companyName;

    @Schema(description = "是否启用 1:启用 0:未启动")
    private Integer isEnabled;
}
