package com.cs.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 飞书数据同步增量字段DTO
 *
 * @author livepulse
 * @since 2026-06-17
 */
@Data
@Schema(description = "飞书数据同步增量字段DTO")
public class FeishuDataSyncIncrementDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "飞书数据同步任务ID")
    private Long feishuDataSyncId;

    @Schema(description = "增量字段列表")
    private List<IncrementField> incrementFields;

    @Data
    @Schema(description = "增量字段")
    public static class IncrementField implements Serializable {

        private static final long serialVersionUID = 1L;

        @Schema(description = "字段ID")
        private String fieldId;

        @Schema(description = "字段名称")
        private String fieldName;
    }
}