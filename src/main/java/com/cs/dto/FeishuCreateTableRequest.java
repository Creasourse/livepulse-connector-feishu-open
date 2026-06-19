package com.cs.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 飞书创建数据表请求DTO
 *
 * @author livepulse
 * @since 2026-05-23
 */
@Data
@Schema(description = "飞书创建数据表请求DTO")
public class FeishuCreateTableRequest {

    @JsonProperty("table")
    @Schema(description = "数据表信息")
    private TableInfo table;

    @Data
    @Schema(description = "数据表信息")
    public static class TableInfo {

        @JsonProperty("name")
        @Schema(description = "数据表名称", required = true)
        private String name;

        @JsonProperty("default_view_name")
        @Schema(description = "默认视图名称")
        private String defaultViewName;

        @JsonProperty("fields")
        @Schema(description = "字段列表")
        private List<FeishuCreateFieldRequest.FieldInfo> fields;
    }
}
