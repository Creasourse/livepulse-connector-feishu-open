package com.cs.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 飞书记录DTO
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@Schema(description = "飞书记录DTO")
@JsonIgnoreProperties(ignoreUnknown = true)
public class FeishuRecordDto {

    @JsonProperty("record_id")
    @Schema(description = "记录ID")
    private String recordId;

    @JsonProperty("fields")
    @Schema(description = "字段数据")
    private Map<String, Object> fields;

    @JsonProperty("created_time")
    @Schema(description = "创建时间")
    private Long createdTime;

    @JsonProperty("last_modified_time")
    @Schema(description = "最后修改时间")
    private Long lastModifiedTime;
}
