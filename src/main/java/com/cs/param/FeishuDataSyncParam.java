package com.cs.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 飞书数据同步任务参数
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Data
@Schema(description = "飞书数据同步任务参数")
public class FeishuDataSyncParam {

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

    @Schema(description = "是否启用 1:启用")
    private Integer isEnabled;

    // ==================== 同步策略配置 ====================

    @Schema(description = "更新检测方式")
    private String updateDetection;

    @Schema(description = "是否增量同步")
    private Boolean incrementalSync;

    @Schema(description = "增量字段")
    private String incrementalField;

    @Schema(description = "增量字段列表")
    private List<IncrementFieldParam> incrementFields;

    @Schema(description = "首次同步范围")
    private String firstSync;

    // ==================== 冲突解决策略 ====================

    @Schema(description = "记录冲突策略")
    private String recordConflict;

    @Schema(description = "字段冲突策略")
    private String fieldConflict;

    @Schema(description = "时间窗口")
    private String timeWindow;

    // ==================== 性能配置 ====================

    @Schema(description = "批量大小")
    private Integer batchSize;

    @Schema(description = "批次间隔(ms)")
    private Integer batchInterval;

    // ==================== 高级选项 ====================

    @Schema(description = "高级过滤")
    private Boolean advancedFilter;

    @Schema(description = "智能映射")
    private Boolean smartMapping;

    @Schema(description = "映射规则")
    private String mappingRules;

    // ==================== 字段信息 ====================

    @Schema(description = "字段列表")
    private List<FieldParam> fields;

    // ==================== 内部类定义 ====================

    @Data
    @Schema(description = "字段参数")
    public static class FieldParam {
        @Schema(description = "字段ID")
        private String fieldId;

        @Schema(description = "字段名称")
        private String fieldName;

        @Schema(description = "字段类型")
        private String fieldType;

        @Schema(description = "UI类型")
        private String uiType;

        @Schema(description = "字段属性JSON")
        private String property;

        @Schema(description = "是否必填")
        private Integer isRequired;

        @Schema(description = "是否唯一")
        private Integer isUnique;

        @Schema(description = "是否隐藏 1:隐藏")
        private Integer isHidden;

        @Schema(description = "字段描述")
        private String description;

        @Schema(description = "排序号")
        private Integer sortOrder;
    }

    @Data
    @Schema(description = "增量字段参数")
    public static class IncrementFieldParam {
        @Schema(description = "增量字段ID (incre_field)")
        private String increField;

        @Schema(description = "增量字段名称 (incre_field_name)")
        private String increFieldName;
    }
}