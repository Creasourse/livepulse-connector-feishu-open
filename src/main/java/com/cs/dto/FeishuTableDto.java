package com.cs.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 飞书数据表DTO
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@Schema(description = "飞书数据表DTO")
@JsonIgnoreProperties(ignoreUnknown = true)
public class FeishuTableDto {

    @JsonProperty("table_id")
    @Schema(description = "数据表ID")
    private String tableId;

    @JsonProperty("name")
    @Schema(description = "数据表名称")
    private String name;

    @JsonProperty("revision")
    @Schema(description = "版本号")
    private Long revision;

    @JsonProperty("field_count")
    @Schema(description = "字段数量")
    private Integer fieldCount;

    @JsonProperty("default_view_id")
    @Schema(description = "默认视图ID")
    private String defaultViewId;
}
