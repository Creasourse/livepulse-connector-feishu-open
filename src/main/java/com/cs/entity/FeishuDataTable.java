package com.cs.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 飞书数据表信息表
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@TableName("feishu_data_table")
@Schema(description = "飞书数据表信息表")
public class FeishuDataTable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "飞书多维表格配置ID")
    @TableField("feishu_bitable_id")
    private Long feishuBitableId;

    @Schema(description = "数据表ID (table_id)")
    @TableField("table_id")
    private String tableId;

    @Schema(description = "数据表名称")
    @TableField("table_name")
    private String tableName;

    @Schema(description = "表格类型")
    @TableField("table_type")
    private String tableType;

    @Schema(description = "字段数量")
    @TableField("field_count")
    private Integer fieldCount;

    @Schema(description = "记录数量")
    @TableField("record_count")
    private Long recordCount;

    @Schema(description = "表格版本号")
    @TableField("revision")
    private Long revision;

    @Schema(description = "是否启用 1:启用")
    @TableField("is_enabled")
    private Integer isEnabled;

    @Schema(description = "默认视图ID")
    @TableField("default_view_id")
    private String defaultViewId;

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
