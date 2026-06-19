package com.cs.controller;

import com.cs.dto.*;
import com.cs.service.FeishuApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 飞书多维表格API控制器
 * 提供飞书多维表格的数据表、字段、记录管理接口
 * 供前端直接调用
 *
 * @author livepulse
 * @since 2026-05-23
 */
@Slf4j
@RestController
@RequestMapping("/feishu-muti/api/bitable")
@Tag(name = "飞书多维表格API管理", description = "飞书多维表格的CRUD操作接口")
public class FeishuBitableApiController {

    @Autowired
    private FeishuApiService feishuApiService;

    // ============ 认证接口 ============

    /**
     * 获取租户访问令牌
     */
    @PostMapping("/auth/tenantToken")
    @Operation(summary = "获取租户访问令牌")
    public Map<String, Object> getTenantAccessToken(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String appId = params.get("appId");
            String appSecret = params.get("appSecret");

            String token = feishuApiService.getTenantAccessToken(appId, appSecret);

            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", token);
        } catch (Exception e) {
            log.error("获取租户访问令牌失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    /**
     * 获取应用访问令牌
     */
    @PostMapping("/auth/appToken")
    @Operation(summary = "获取应用访问令牌")
    public Map<String, Object> getAppAccessToken(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String appId = params.get("appId");
            String appSecret = params.get("appSecret");

            String token = feishuApiService.getAppToken(appId, appSecret);

            result.put("code", 0);
            result.put("msg", "success");
            result.put("data", token);
        } catch (Exception e) {
            log.error("获取应用访问令牌失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    // ============ 数据表接口 ============

    /**
     * 获取数据表列表
     */
    @PostMapping("/table/list")
    @Operation(summary = "获取数据表列表")
    public Map<String, Object> getTableList(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String accessToken = (String) params.get("accessToken");
            String appToken = (String) params.get("appToken");
            Integer pageSize = params.get("pageSize") != null ? (Integer) params.get("pageSize") : null;
            String pageToken = (String) params.get("pageToken");

            FeishuApiResponse<FeishuTableListResponse> response =
                    feishuApiService.getTableList(accessToken, appToken, pageSize, pageToken);

            result.put("code", response.getCode());
            result.put("msg", response.getMsg());
            result.put("data", response.getData());
        } catch (Exception e) {
            log.error("获取数据表列表失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    /**
     * 创建数据表
     */
    @PostMapping("/table/create")
    @Operation(summary = "创建数据表")
    public Map<String, Object> createTable(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String accessToken = (String) params.get("accessToken");
            String appToken = (String) params.get("appToken");
            @SuppressWarnings("unchecked")
            Map<String, Object> requestMap = (Map<String, Object>) params.get("request");

            FeishuCreateTableRequest request = convertToCreateTableRequest(requestMap);

            FeishuApiResponse<FeishuTableDto> response =
                    feishuApiService.createTable(accessToken, appToken, request);

            result.put("code", response.getCode());
            result.put("msg", response.getMsg());
            result.put("data", response.getData());
        } catch (Exception e) {
            log.error("创建数据表失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    /**
     * 批量创建数据表
     */
    @PostMapping("/table/batchCreate")
    @Operation(summary = "批量创建数据表")
    public Map<String, Object> createTableBatch(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String accessToken = (String) params.get("accessToken");
            String appToken = (String) params.get("appToken");
            @SuppressWarnings("unchecked")
            java.util.List<Map<String, Object>> tablesList =
                    (java.util.List<Map<String, Object>>) params.get("tables");

            FeishuCreateTableBatchRequest request = new FeishuCreateTableBatchRequest();
            java.util.List<FeishuCreateTableRequest.TableInfo> tables = new java.util.ArrayList<>();

            for (Map<String, Object> tableMap : tablesList) {
                FeishuCreateTableRequest.TableInfo tableInfo = new FeishuCreateTableRequest.TableInfo();
                tableInfo.setName((String) tableMap.get("name"));
                tableInfo.setDefaultViewName((String) tableMap.get("default_view_name"));
                tables.add(tableInfo);
            }

            request.setTables(tables);

            FeishuApiResponse<FeishuTableListResponse> response =
                    feishuApiService.createTableBatch(accessToken, appToken, request);

            result.put("code", response.getCode());
            result.put("msg", response.getMsg());
            result.put("data", response.getData());
        } catch (Exception e) {
            log.error("批量创建数据表失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    /**
     * 删除数据表
     */
    @PostMapping("/table/delete")
    @Operation(summary = "删除数据表")
    public Map<String, Object> deleteTable(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String accessToken = params.get("accessToken");
            String appToken = params.get("appToken");
            String tableId = params.get("tableId");

            FeishuApiResponse<Void> response =
                    feishuApiService.deleteTable(accessToken, appToken, tableId);

            result.put("code", response.getCode());
            result.put("msg", response.getMsg());
        } catch (Exception e) {
            log.error("删除数据表失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    // ============ 字段接口 ============

    /**
     * 获取字段列表
     */
    @PostMapping("/field/list")
    @Operation(summary = "获取字段列表")
    public Map<String, Object> getFieldList(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String accessToken = (String) params.get("accessToken");
            String appToken = (String) params.get("appToken");
            String tableId = (String) params.get("tableId");
            Integer pageSize = params.get("pageSize") != null ? (Integer) params.get("pageSize") : null;
            String pageToken = (String) params.get("pageToken");

            FeishuApiResponse<FeishuFieldListResponse> response =
                    feishuApiService.getFieldList(accessToken, appToken, tableId, pageSize, pageToken);

            result.put("code", response.getCode());
            result.put("msg", response.getMsg());
            result.put("data", response.getData());
        } catch (Exception e) {
            log.error("获取字段列表失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    /**
     * 创建字段
     */
    @PostMapping("/field/create")
    @Operation(summary = "创建字段")
    public Map<String, Object> createField(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String accessToken = (String) params.get("accessToken");
            String appToken = (String) params.get("appToken");
            String tableId = (String) params.get("tableId");
            @SuppressWarnings("unchecked")
            Map<String, Object> requestMap = (Map<String, Object>) params.get("request");

            FeishuCreateFieldRequest request = convertToCreateFieldRequest(requestMap);

            FeishuApiResponse<FeishuFieldDto> response =
                    feishuApiService.createField(accessToken, appToken, tableId, request);

            result.put("code", response.getCode());
            result.put("msg", response.getMsg());
            result.put("data", response.getData());
        } catch (Exception e) {
            log.error("创建字段失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    /**
     * 更新字段
     */
    @PostMapping("/field/update")
    @Operation(summary = "更新字段")
    public Map<String, Object> updateField(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String accessToken = (String) params.get("accessToken");
            String appToken = (String) params.get("appToken");
            String tableId = (String) params.get("tableId");
            String fieldId = (String) params.get("fieldId");
            @SuppressWarnings("unchecked")
            Map<String, Object> requestMap = (Map<String, Object>) params.get("request");

            FeishuUpdateFieldRequest request = convertToUpdateFieldRequest(requestMap);

            FeishuApiResponse<FeishuFieldDto> response =
                    feishuApiService.updateField(accessToken, appToken, tableId, fieldId, request);

            result.put("code", response.getCode());
            result.put("msg", response.getMsg());
            result.put("data", response.getData());
        } catch (Exception e) {
            log.error("更新字段失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    /**
     * 删除字段
     */
    @PostMapping("/field/delete")
    @Operation(summary = "删除字段")
    public Map<String, Object> deleteField(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String accessToken = params.get("accessToken");
            String appToken = params.get("appToken");
            String tableId = params.get("tableId");
            String fieldId = params.get("fieldId");

            FeishuApiResponse<Void> response =
                    feishuApiService.deleteField(accessToken, appToken, tableId, fieldId);

            result.put("code", response.getCode());
            result.put("msg", response.getMsg());
        } catch (Exception e) {
            log.error("删除字段失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    // ============ 记录接口 ============

    /**
     * 搜索记录
     */
    @PostMapping("/record/search")
    @Operation(summary = "搜索记录")
    public Map<String, Object> searchRecords(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String accessToken = (String) params.get("accessToken");
            String appToken = (String) params.get("appToken");
            String tableId = (String) params.get("tableId");
            Integer pageSize = params.get("pageSize") != null ? (Integer) params.get("pageSize") : null;
            String pageToken = (String) params.get("pageToken");
            Object sort = params.get("sort");
            Object filter = params.get("filter");
            @SuppressWarnings("unchecked")
            java.util.List<String> fieldIds = (java.util.List<String>) params.get("fieldIds");

            FeishuApiResponse<FeishuRecordListResponse> response =
                    feishuApiService.searchRecords(
                            accessToken, appToken, tableId, pageSize, pageToken, sort, filter, fieldIds);

            result.put("code", response.getCode());
            result.put("msg", response.getMsg());
            result.put("data", response.getData());
        } catch (Exception e) {
            log.error("搜索记录失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    /**
     * 获取单条记录
     */
    @PostMapping("/record/get")
    @Operation(summary = "获取单条记录")
    public Map<String, Object> getRecord(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String accessToken = params.get("accessToken");
            String appToken = params.get("appToken");
            String tableId = params.get("tableId");
            String recordId = params.get("recordId");

            FeishuApiResponse<?> response =
                    feishuApiService.getRecord(accessToken, appToken, tableId, recordId);

            result.put("code", response.getCode());
            result.put("msg", response.getMsg());
            result.put("data", response.getData());
        } catch (Exception e) {
            log.error("获取记录失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    /**
     * 创建记录
     */
    @PostMapping("/record/create")
    @Operation(summary = "创建记录")
    public Map<String, Object> createRecords(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String accessToken = (String) params.get("accessToken");
            String appToken = (String) params.get("appToken");
            String tableId = (String) params.get("tableId");
            @SuppressWarnings("unchecked")
            java.util.List<Map<String, Object>> recordsList =
                    (java.util.List<Map<String, Object>>) params.get("records");

            java.util.List<FeishuRecordDto> records = new java.util.ArrayList<>();
            for (Map<String, Object> recordMap : recordsList) {
                FeishuRecordDto record = new FeishuRecordDto();
                @SuppressWarnings("unchecked")
                Map<String, Object> fields = (Map<String, Object>) recordMap.get("fields");
                record.setFields(fields);
                records.add(record);
            }

            FeishuApiResponse<?> response =
                    feishuApiService.createRecords(accessToken, appToken, tableId, records);

            result.put("code", response.getCode());
            result.put("msg", response.getMsg());
            result.put("data", response.getData());
        } catch (Exception e) {
            log.error("创建记录失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    /**
     * 更新记录
     */
    @PostMapping("/record/update")
    @Operation(summary = "更新记录")
    public Map<String, Object> updateRecords(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String accessToken = (String) params.get("accessToken");
            String appToken = (String) params.get("appToken");
            String tableId = (String) params.get("tableId");
            @SuppressWarnings("unchecked")
            java.util.List<Map<String, Object>> recordsList =
                    (java.util.List<Map<String, Object>>) params.get("records");

            java.util.List<FeishuRecordDto> records = new java.util.ArrayList<>();
            for (Map<String, Object> recordMap : recordsList) {
                FeishuRecordDto record = new FeishuRecordDto();
                record.setRecordId((String) recordMap.get("record_id"));
                @SuppressWarnings("unchecked")
                Map<String, Object> fields = (Map<String, Object>) recordMap.get("fields");
                record.setFields(fields);
                records.add(record);
            }

            FeishuApiResponse<?> response =
                    feishuApiService.updateRecords(accessToken, appToken, tableId, records);

            result.put("code", response.getCode());
            result.put("msg", response.getMsg());
            result.put("data", response.getData());
        } catch (Exception e) {
            log.error("更新记录失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    /**
     * 删除记录
     */
    @PostMapping("/record/delete")
    @Operation(summary = "删除记录")
    public Map<String, Object> deleteRecords(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String accessToken = (String) params.get("accessToken");
            String appToken = (String) params.get("appToken");
            String tableId = (String) params.get("tableId");
            @SuppressWarnings("unchecked")
            java.util.List<String> recordIds = (java.util.List<String>) params.get("recordIds");

            FeishuApiResponse<?> response =
                    feishuApiService.deleteRecords(accessToken, appToken, tableId, recordIds);

            result.put("code", response.getCode());
            result.put("msg", response.getMsg());
            result.put("data", response.getData());
        } catch (Exception e) {
            log.error("删除记录失败", e);
            result.put("code", -1);
            result.put("msg", e.getMessage());
        }
        return result;
    }

    // ============ 辅助方法 ============

    private FeishuCreateTableRequest convertToCreateTableRequest(Map<String, Object> requestMap) {
        FeishuCreateTableRequest request = new FeishuCreateTableRequest();
        @SuppressWarnings("unchecked")
        Map<String, Object> tableMap = (Map<String, Object>) requestMap.get("table");

        FeishuCreateTableRequest.TableInfo tableInfo = new FeishuCreateTableRequest.TableInfo();
        tableInfo.setName((String) tableMap.get("name"));
        tableInfo.setDefaultViewName((String) tableMap.get("default_view_name"));

        // 转换字段列表
        @SuppressWarnings("unchecked")
        java.util.List<Map<String, Object>> fieldsList =
                (java.util.List<Map<String, Object>>) tableMap.get("fields");
        if (fieldsList != null) {
            java.util.List<FeishuCreateFieldRequest.FieldInfo> fields = new java.util.ArrayList<>();
            for (Map<String, Object> fieldMap : fieldsList) {
                FeishuCreateFieldRequest.FieldInfo fieldInfo = new FeishuCreateFieldRequest.FieldInfo();
                fieldInfo.setFieldName((String) fieldMap.get("field_name"));
                fieldInfo.setType((Integer) fieldMap.get("type"));
                fieldInfo.setUiType((String) fieldMap.get("ui_type"));
                fieldInfo.setDescription((String) fieldMap.get("description"));
                fields.add(fieldInfo);
            }
            tableInfo.setFields(fields);
        }

        request.setTable(tableInfo);
        return request;
    }

    private FeishuCreateFieldRequest convertToCreateFieldRequest(Map<String, Object> requestMap) {
        FeishuCreateFieldRequest request = new FeishuCreateFieldRequest();
        @SuppressWarnings("unchecked")
        Map<String, Object> fieldMap = (Map<String, Object>) requestMap.get("field");

        FeishuCreateFieldRequest.FieldInfo fieldInfo = new FeishuCreateFieldRequest.FieldInfo();
        fieldInfo.setFieldName((String) fieldMap.get("field_name"));
        fieldInfo.setType((Integer) fieldMap.get("type"));
        fieldInfo.setUiType((String) fieldMap.get("ui_type"));
        fieldInfo.setDescription((String) fieldMap.get("description"));

        request.setField(fieldInfo);
        return request;
    }

    private FeishuUpdateFieldRequest convertToUpdateFieldRequest(Map<String, Object> requestMap) {
        FeishuUpdateFieldRequest request = new FeishuUpdateFieldRequest();
        request.setFieldName((String) requestMap.get("field_name"));
        request.setType((Integer) requestMap.get("type"));
        request.setUiType((String) requestMap.get("ui_type"));
        request.setDescription((String) requestMap.get("description"));
        return request;
    }
}
