package com.cs.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 飞书字段信息表
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@TableName("feishu_field")
@Schema(description = "飞书字段信息表")
public class FeishuField implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "飞书数据表ID")
    @TableField("feishu_data_table_id")
    private Long feishuDataTableId;

    @Schema(description = "字段ID (field_id)")
    @TableField("field_id")
    private String fieldId;

    @Schema(description = "字段名称")
    @TableField("field_name")
    private String fieldName;

    @Schema(description = "字段类型")
    @TableField("field_type")
    private String fieldType;

    @Schema(description = "UI类型")
    @TableField("ui_type")
    private String uiType;

    @Schema(description = "字段属性JSON")
    @TableField("property")
    private String property;

    @Schema(description = "是否必填 1:必填")
    @TableField("is_required")
    private Integer isRequired;

    @Schema(description = "是否唯一 1:唯一")
    @TableField("is_unique")
    private Integer isUnique;

    @Schema(description = "是否隐藏 1:隐藏")
    @TableField("is_hidden")
    private Integer isHidden;

    @Schema(description = "字段描述")
    @TableField("description")
    private String description;

    @Schema(description = "排序号")
    @TableField("sort_order")
    private Integer sortOrder;

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
