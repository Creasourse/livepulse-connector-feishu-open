package com.cs.controller;

import com.cs.service.FeishuRecordSyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 飞书记录同步控制器
 *
 * @author livepulse
 * @since 2026-05-23
 */
@Slf4j
@RestController
@RequestMapping("/feishu-muti/api/sync")
@Tag(name = "飞书记录同步", description = "飞书多维表格记录同步到数据库")
public class FeishuRecordSyncController {

    @Autowired
    private FeishuRecordSyncService recordSyncService;

    @PostMapping("/records/{tableId}")
    @Operation(summary = "同步飞书记录到数据库", description = "将飞书多维表格的所有记录同步到PostgreSQL数据库")
    public Map<String, Object> syncRecords(
            @Parameter(description = "访问令牌", required = true)
            @RequestParam String accessToken,

            @Parameter(description = "多维表格app_token", required = true)
            @RequestParam String appToken,

            @Parameter(description = "数据表ID", required = true)
            @PathVariable String tableId,

            @Parameter(description = "需要同步的字段ID列表（可选）")
            @RequestParam(required = false) List<String> fieldIds) {

        log.info("接收到同步请求，appToken: {}, tableId: {}", appToken, tableId);

        if (fieldIds != null && !fieldIds.isEmpty()) {
            return recordSyncService.syncRecordsToDatabase(accessToken, appToken, tableId, fieldIds);
        } else {
            return recordSyncService.syncRecordsToDatabase(accessToken, appToken, tableId);
        }
    }

    @PostMapping("/table/{tableId}")
    @Operation(summary = "从飞书表结构创建数据库表", description = "根据飞书多维表格的结构创建对应的PostgreSQL表")
    public Map<String, Object> createTable(
            @Parameter(description = "访问令牌", required = true)
            @RequestParam String accessToken,

            @Parameter(description = "多维表格app_token", required = true)
            @RequestParam String appToken,

            @Parameter(description = "数据表ID", required = true)
            @PathVariable String tableId) {

        log.info("接收到创建表请求，tableId: {}", tableId);
        return recordSyncService.createTableFromFeishu(accessToken, appToken, tableId);
    }

    @DeleteMapping("/table/{tableName}")
    @Operation(summary = "清空表数据", description = "清空指定表的所有数据")
    public Map<String, Object> truncateTable(
            @Parameter(description = "表名", required = true)
            @PathVariable String tableName) {

        log.info("接收到清空表请求，tableName: {}", tableName);
        int deletedCount = recordSyncService.truncateTable(tableName);

        return Map.of(
                "tableName", tableName,
                "deletedCount", deletedCount,
                "status", "success"
        );
    }

    @GetMapping("/table/exists")
    @Operation(summary = "检查表是否存在", description = "检查指定的数据库表是否存在")
    public Map<String, Object> checkTableExists(
            @Parameter(description = "表名", required = true)
            @RequestParam String tableName) {

        boolean exists = recordSyncService.tableExists(tableName);

        return Map.of(
                "tableName", tableName,
                "exists", exists,
                "status", "success"
        );
    }
}
