package com.cs.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 飞书数据同步任务VO
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@Schema(description = "飞书数据同步任务VO")
public class FeishuDataSyncVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "飞书数据表ID")
    private Long feishuDataTableId;

    @Schema(description = "同步任务名称")
    private String syncName;

    @Schema(description = "同步类型")
    private String syncType;

    @Schema(description = "同步方向")
    private String syncDirection;

    @Schema(description = "同步模式")
    private String syncMode;

    @Schema(description = "Cron表达式")
    private String cronExpression;

    @Schema(description = "同步状态")
    private String syncStatus;

    @Schema(description = "最后同步时间")
    private LocalDateTime lastSyncTime;

    @Schema(description = "下次同步时间")
    private LocalDateTime nextSyncTime;

    @Schema(description = "是否启用 1:启用")
    private Integer isEnabled;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    // 扩展字段（关联查询）
    @Schema(description = "数据表名称")
    private String tableName;

    @Schema(description = "已同步记录数")
    private Long syncedCount;

    // 增量同步字段配置
    @Schema(description = "是否增量同步")
    private Boolean incrementalSync;

    @Schema(description = "增量字段")
    private String incrementalField;

    @Schema(description = "增量字段ID列表")
    private List<String> incrementFields;

    @Schema(description = "首次同步范围")
    private String firstSync;

    @Schema(description = "更新检测方式")
    private String updateDetection;

    @Schema(description = "记录冲突策略")
    private String recordConflict;

    @Schema(description = "字段冲突策略")
    private String fieldConflict;

    @Schema(description = "时间窗口")
    private String timeWindow;

    @Schema(description = "批量大小")
    private Integer batchSize;

    @Schema(description = "批次间隔(ms)")
    private Integer batchInterval;

    @Schema(description = "高级过滤")
    private Boolean advancedFilter;

    @Schema(description = "智能映射")
    private Boolean smartMapping;

    @Schema(description = "映射规则")
    private String mappingRules;
}
