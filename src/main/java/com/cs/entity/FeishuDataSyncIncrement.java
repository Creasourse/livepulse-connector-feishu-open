package com.cs.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 飞书数据同步增量字段表
 *
 * @author livepulse
 * @since 2026-06-17
 */
@Data
@TableName("feishu_data_sync_increment")
@Schema(description = "飞书数据同步增量字段表")
public class FeishuDataSyncIncrement implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "飞书数据同步任务ID")
    @TableField("feishu_data_sync_id")
    private Long feishuDataSyncId;

    @Schema(description = "增量字段ID")
    @TableField("incre_field")
    private String increField;

    @Schema(description = "增量字段名称")
    @TableField("incre_field_name")
    private String increFieldName;

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}