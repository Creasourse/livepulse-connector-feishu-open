package com.cs.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 飞书数据表分页查询参数
 *
 * @author livepulse
 * @since 2026-05-24
 */
@Data
@Schema(description = "飞书数据表分页查询参数")
public class FeishuDataTablePageParam {

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "页大小")
    private Integer pageSize = 10;

    @Schema(description = "飞书多维表格配置ID")
    private Long feishuBitableId;

    @Schema(description = "数据表名称")
    private String tableName;

    @Schema(description = "是否启用 1:启用")
    private Integer isEnabled;
}
