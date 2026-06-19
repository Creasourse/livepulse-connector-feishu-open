package com.cs.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 飞书字段VO
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@Schema(description = "飞书字段VO")
public class FeishuFieldVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "飞书数据表ID")
    private Long feishuDataTableId;

    @Schema(description = "字段ID")
    private String fieldId;

    @Schema(description = "字段名称")
    private String fieldName;

    @Schema(description = "字段类型")
    private String fieldType;

    @Schema(description = "字段属性JSON")
    private String property;

    @Schema(description = "是否必填")
    private Boolean isRequired;

    @Schema(description = "是否唯一")
    private Boolean isUnique;

    @Schema(description = "字段描述")
    private String description;

    @Schema(description = "排序号")
    private Integer sortOrder;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
