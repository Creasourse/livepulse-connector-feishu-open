package com.cs.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 飞书字段批量保存参数
 *
 * @author livepulse
 * @since 2026-05-25
 */
@Data
@Schema(description = "飞书字段批量保存参数")
public class FeishuFieldBatchSaveParam {

    @Schema(description = "飞书数据表ID")
    private Long feishuDataTableId;

    @Schema(description = "字段列表")
    private List<FieldItem> fields;

    @Data
    @Schema(description = "字段项")
    public static class FieldItem {

        @Schema(description = "字段ID (field_id)")
        private String fieldId;

        @Schema(description = "字段名称")
        private String fieldName;

        @Schema(description = "字段类型")
        private String fieldType;

        @Schema(description = "UI类型")
        private String uiType;

        @Schema(description = "字段属性JSON")
        private String property;

        @Schema(description = "是否必填")
        private Integer isRequired;

        @Schema(description = "是否唯一")
        private Integer isUnique;

        @Schema(description = "是否隐藏 1:隐藏")
        private Integer isHidden;

        @Schema(description = "字段描述")
        private String description;

        @Schema(description = "排序号")
        private Integer sortOrder;
    }
}