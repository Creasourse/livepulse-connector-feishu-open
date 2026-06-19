package com.cs.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 飞书字段DTO
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@Schema(description = "飞书字段DTO")
@JsonIgnoreProperties(ignoreUnknown = true)
public class FeishuFieldDto {

    @JsonProperty("field_id")
    @Schema(description = "字段ID")
    private String fieldId;

    @JsonProperty("field_name")
    @Schema(description = "字段名称")
    private String fieldName;

    @JsonProperty("type")
    @Schema(description = "字段类型")
    private Integer type;

    @JsonProperty("ui_type")
    @Schema(description = "UI类型")
    private String uiType;

    @JsonProperty("property")
    @Schema(description = "字段属性")
    private Map<String, Object> property;

    @JsonProperty("description")
    @Schema(description = "字段描述")
    private String description;

    @JsonProperty("is_required")
    @Schema(description = "是否必填 1:必填")
    private Integer isRequired;

    @JsonProperty("is_hidden")
    @Schema(description = "是否隐藏 1:隐藏")
    private Integer isHidden;
}
