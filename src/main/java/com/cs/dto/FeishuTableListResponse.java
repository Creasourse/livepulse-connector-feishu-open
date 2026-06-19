package com.cs.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 飞书数据表列表响应
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@Schema(description = "飞书数据表列表响应")
@JsonIgnoreProperties(ignoreUnknown = true)
public class FeishuTableListResponse {

    @JsonProperty("has_more")
    @Schema(description = "是否有更多数据")
    private Boolean hasMore;

    @JsonProperty("page_token")
    @Schema(description = "页码标识")
    private String pageToken;

    @JsonProperty("items")
    @Schema(description = "数据表列表")
    private List<FeishuTableDto> items;

    @JsonProperty("total")
    @Schema(description = "数据表总数")
    private Integer total;
}
