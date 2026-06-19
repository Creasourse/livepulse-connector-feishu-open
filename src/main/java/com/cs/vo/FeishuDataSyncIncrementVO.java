package com.cs.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 飞书数据同步增量字段VO
 *
 * @author livepulse
 * @since 2026-06-17
 */
@Data
@Schema(description = "飞书数据同步增量字段VO")
public class FeishuDataSyncIncrementVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "飞书数据同步任务ID")
    private Long feishuDataSyncId;

    @Schema(description = "增量字段ID")
    private String increField;

    @Schema(description = "增量字段名称")
    private String increFieldName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}