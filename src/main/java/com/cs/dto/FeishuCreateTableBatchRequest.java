package com.cs.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 飞书批量创建数据表请求DTO
 *
 * @author livepulse
 * @since 2026-05-23
 */
@Data
@Schema(description = "飞书批量创建数据表请求DTO")
public class FeishuCreateTableBatchRequest {

    @JsonProperty("tables")
    @Schema(description = "数据表列表", required = true)
    private List<FeishuCreateTableRequest.TableInfo> tables;
}
