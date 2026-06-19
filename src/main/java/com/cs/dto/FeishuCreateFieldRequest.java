package com.cs.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 飞书创建字段请求DTO
 *
 * @author livepulse
 * @since 2026-05-23
 */
@Data
@Schema(description = "飞书创建字段请求DTO")
public class FeishuCreateFieldRequest {

    @JsonProperty("field")
    @Schema(description = "字段信息")
    private FieldInfo field;

    @Data
    @Schema(description = "字段信息")
    public static class FieldInfo {

        @JsonProperty("field_name")
        @Schema(description = "字段名称", required = true)
        private String fieldName;

        @JsonProperty("type")
        @Schema(description = "字段类型：1-文本，2-数字，3-单选，4-多选，5-日期，7-人员，11-复选框，13-电话号码，15-超链接，18-附件，19-关联，20-公式，21-双向关联，23-查找引用，1001-创建时间，1002-修改时间，1003-创建人，1004-修改人", required = true)
        private Integer type;

        @JsonProperty("ui_type")
        @Schema(description = "UI类型：Text, Number, SingleSelect, MultiSelect, DateTime, MultiPerson, Checkbox, Phone, Url, Attachment, OneWayLink, Formula, TwoWayLink, Lookup, CreatedTime, ModifiedTime, CreatedUser, ModifiedUser", required = true)
        private String uiType;

        @JsonProperty("description")
        @Schema(description = "字段描述")
        private String description;

        @JsonProperty("property")
        @Schema(description = "字段属性，根据字段类型不同而不同")
        private Map<String, Object> property;

        @JsonProperty("options")
        @Schema(description = "字段配置")
        private FieldOptions options;
    }

    @Data
    @Schema(description = "字段配置")
    public static class FieldOptions {

        @JsonProperty("locale")
        @Schema(description = "语言环境")
        private String locale;
    }
}
