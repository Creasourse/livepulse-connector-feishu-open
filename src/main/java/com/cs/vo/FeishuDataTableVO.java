package com.cs.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 飞书数据表VO
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@Schema(description = "飞书数据表VO")
public class FeishuDataTableVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "飞书多维表格配置ID")
    private Long feishuBitableId;

    @Schema(description = "数据表ID")
    private String tableId;

    @Schema(description = "数据表名称")
    private String tableName;

    @Schema(description = "表格类型")
    private String tableType;

    @Schema(description = "字段数量")
    private Integer fieldCount;

    @Schema(description = "记录数量")
    private Long recordCount;

    @Schema(description = "版本号")
    private Long revision;

    @Schema(description = "是否启用 1:启用")
    private Integer isEnabled;

    @Schema(description = "默认视图ID")
    private String defaultViewId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "字段列表")
    private List<FeishuFieldVO> fields;
}
