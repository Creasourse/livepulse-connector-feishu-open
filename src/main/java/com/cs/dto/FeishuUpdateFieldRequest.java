package com.cs.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 飞书更新字段请求DTO
 *
 * @author livepulse
 * @since 2026-05-23
 */
@Data
@Schema(description = "飞书更新字段请求DTO")
public class FeishuUpdateFieldRequest {

    @JsonProperty("field_name")
    @Schema(description = "字段名称")
    private String fieldName;

    @JsonProperty("type")
    @Schema(description = "字段类型")
    private Integer type;

    @JsonProperty("ui_type")
    @Schema(description = "UI类型")
    private String uiType;

    @JsonProperty("description")
    @Schema(description = "字段描述")
    private String description;

    @JsonProperty("property")
    @Schema(description = "字段属性，根据字段类型不同而不同")
    private Map<String, Object> property;

    @JsonProperty("options")
    @Schema(description = "字段配置")
    private FeishuCreateFieldRequest.FieldOptions options;
}
