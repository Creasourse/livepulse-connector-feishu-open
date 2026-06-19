package com.cs.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 飞书字段分页查询参数
 *
 * @author livepulse
 * @since 2026-05-24
 */
@Data
@Schema(description = "飞书字段分页查询参数")
public class FeishuFieldPageParam {

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "页大小")
    private Integer pageSize = 10;

    @Schema(description = "飞书数据表ID")
    private Long feishuDataTableId;

    @Schema(description = "字段名称")
    private String fieldName;

    @Schema(description = "字段类型")
    private String fieldType;
}
