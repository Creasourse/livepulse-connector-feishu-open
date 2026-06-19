package com.cs.service.impl;

import com.cs.dto.*;
import com.cs.service.FeishuApiService;
import com.cs.service.FeishuTokenCacheService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpPut;
import org.apache.hc.client5.http.classic.methods.HttpDelete;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.Objects;

/**
 * 飞书API服务实现
 * 基于飞书开放平台 API v1
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Slf4j
@Service
public class FeishuApiServiceImpl implements FeishuApiService {

    private static final String FEISHU_API_BASE_URL = "https://open.feishu.cn/open-apis";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // 批量操作限制
    private static final int MAX_BATCH_RECORDS = 1000;
    private static final int MAX_BATCH_TABLES = 10;

    @Autowired
    private FeishuTokenCacheService tokenCacheService;

    @Override
    public String getTenantAccessToken(String appId, String appSecret) {
        // 1. 先从Redis缓存获取
        String cachedToken = tokenCacheService.getTenantToken(appId);
        if (cachedToken != null) {
            log.debug("使用缓存的租户访问令牌, appId: {}", appId);
            return cachedToken;
        }

        // 2. 缓存未命中，从飞书API获取
        log.info("从飞书API获取租户访问令牌, appId: {}", appId);
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            String url = FEISHU_API_BASE_URL + "/auth/v3/tenant_access_token/internal";

            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Content-Type", "application/json");

            String requestBody = String.format("{\"app_id\":\"%s\",\"app_secret\":\"%s\"}", appId, appSecret);
            httpPost.setEntity(new StringEntity(requestBody, ContentType.APPLICATION_JSON));

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                String responseBody = new String(response.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8);
                JsonNode jsonNode = objectMapper.readTree(responseBody);

                if (jsonNode.has("code") && jsonNode.get("code").asInt() == 0) {
                    String token = jsonNode.get("tenant_access_token").asText();
                    int expire = jsonNode.get("expire").asInt();

                    // 3. 存入Redis缓存，提前5分钟过期
                    tokenCacheService.setTenantToken(appId, token, expire);

                    log.info("成功获取并缓存租户访问令牌, appId: {}, 过期时间: {}秒", appId, expire);
                    return token;
                } else {
                    int code = jsonNode.has("code") ? jsonNode.get("code").asInt() : -1;
                    String msg = jsonNode.has("msg") ? jsonNode.get("msg").asText() : "未知错误";
                    log.error("获取租户访问令牌失败, code: {}, msg: {}, response: {}", code, msg, responseBody);
                    throw new RuntimeException("获取租户访问令牌失败: " + msg);
                }
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取租户访问令牌时发生错误", e);
            throw new RuntimeException("获取租户访问令牌时发生错误", e);
        }
    }

    @Override
    public FeishuApiResponse<FeishuTableListResponse> getTableList(String accessToken, String appToken) {
        return getTableList(accessToken, appToken, null, null);
    }

    /**
     * 获取数据表列表（支持分页）
     *
     * @param accessToken 访问令牌
     * @param appToken 应用令牌
     * @param pageSize 页面大小，默认20，最大100
     * @param pageToken 页面令牌
     * @return 数据表列表响应
     */
    @Override
    public FeishuApiResponse<FeishuTableListResponse> getTableList(String accessToken, String appToken, Integer pageSize, String pageToken) {
        try {
            StringBuilder urlBuilder = new StringBuilder(String.format("%s/bitable/v1/apps/%s/tables", FEISHU_API_BASE_URL, appToken));

            // 添加查询参数
            boolean hasParams = false;
            if (pageSize != null) {
                urlBuilder.append("?page_size=").append(Math.min(pageSize, 100)); // 最大100
                hasParams = true;
            }
            if (pageToken != null && !pageToken.isEmpty()) {
                urlBuilder.append(hasParams ? "&" : "?").append("page_token=").append(pageToken);
            }

            String url = urlBuilder.toString();
            log.info("Getting table list for app_token: {}, page_size: {}, page_token: {}", appToken, pageSize, pageToken);
            return executeGet(accessToken, url, FeishuTableListResponse.class);
        } catch (Exception e) {
            log.error("Error getting table list", e);
            throw new RuntimeException("获取数据表列表失败", e);
        }
    }

    @Override
    public FeishuApiResponse<FeishuFieldListResponse> getFieldList(String accessToken, String appToken, String tableId) {
        return getFieldList(accessToken, appToken, tableId, null, null);
    }

    /**
     * 获取字段列表（支持分页）
     *
     * @param accessToken 访问令牌
     * @param appToken 应用令牌
     * @param tableId 数据表ID
     * @param pageSize 页面大小，默认20，最大100
     * @param pageToken 页面令牌
     * @return 字段列表响应
     */
    public FeishuApiResponse<FeishuFieldListResponse> getFieldList(String accessToken, String appToken, String tableId, Integer pageSize, String pageToken) {
        try {
            StringBuilder urlBuilder = new StringBuilder(String.format("%s/bitable/v1/apps/%s/tables/%s/fields", FEISHU_API_BASE_URL, appToken, tableId));

            // 添加查询参数
            boolean hasParams = false;
            if (pageSize != null) {
                urlBuilder.append("?page_size=").append(Math.min(pageSize, 100)); // 最大100
                hasParams = true;
            }
            if (pageToken != null && !pageToken.isEmpty()) {
                urlBuilder.append(hasParams ? "&" : "?").append("page_token=").append(pageToken);
            }

            String url = urlBuilder.toString();
            log.info("Getting field list for app_token: {}, table_id: {}, page_size: {}, page_token: {}", appToken, tableId, pageSize, pageToken);
            return executeGet(accessToken, url, FeishuFieldListResponse.class);
        } catch (Exception e) {
            log.error("Error getting field list", e);
            throw new RuntimeException("获取字段列表失败", e);
        }
    }

    @Override
    public FeishuApiResponse<?> getRecord(String accessToken, String appToken, String tableId, String recordId) {
        try {
            String url = String.format("%s/bitable/v1/apps/%s/tables/%s/records/%s",
                    FEISHU_API_BASE_URL, appToken, tableId, recordId);
            log.info("Getting record: {}", recordId);
            return executeGet(accessToken, url, Object.class);
        } catch (Exception e) {
            log.error("Error getting record", e);
            throw new RuntimeException("获取记录失败", e);
        }
    }

    @Override
    public FeishuApiResponse<FeishuRecordListResponse> searchRecords(
            String accessToken, String appToken, String tableId,
            Integer pageSize, String pageToken, Object sort, Object filter, List<String> fieldIds) {
        try {
            // 构建URL，将分页参数作为查询参数
            StringBuilder urlBuilder = new StringBuilder();
            urlBuilder.append(String.format("%s/bitable/v1/apps/%s/tables/%s/records/search",
                    FEISHU_API_BASE_URL, appToken, tableId));

            // 构建查询参数
            java.util.List<String> queryParams = new java.util.ArrayList<>();

            // page_size 作为URL查询参数
            if (pageSize != null) {
                queryParams.add("page_size=" + pageSize);
            }

            // page_token 作为URL查询参数
            if (pageToken != null && !pageToken.isEmpty()) {
                queryParams.add("page_token=" + pageToken);
            }

            // user_id_type 作为URL查询参数（可选，默认为 open_id）
            queryParams.add("user_id_type=open_id");

            // 将查询参数添加到URL（至少会有 user_id_type，所以不会为空）
            urlBuilder.append("?").append(String.join("&", queryParams));

            String url = urlBuilder.toString();

            // 构建请求体：只包含 sort、filter 和 field_ids
            Map<String, Object> requestBodyMap = new java.util.LinkedHashMap<>();

            if (sort != null) {
                requestBodyMap.put("sort", sort);
            }
            if (filter != null) {
                requestBodyMap.put("filter", filter);
            }
            if (fieldIds != null && !fieldIds.isEmpty()) {
                requestBodyMap.put("field_ids", fieldIds);
            }

            // 如果请求体为空，设置为空JSON对象
            String requestBody;
            if (requestBodyMap.isEmpty()) {
                requestBody = "{}";
            } else {
                requestBody = objectMapper.writeValueAsString(requestBodyMap);
            }

            log.info("=================================================");
            log.info("搜索记录请求详情:");
            log.info("  URL: {}", url);
            log.info("  pageSize参数: {}", pageSize);
            log.info("  请求体: {}", requestBody);
            log.info("=================================================");

            FeishuApiResponse<FeishuRecordListResponse> response =
                executePost(accessToken, url, requestBody, FeishuRecordListResponse.class);

            if (response.getData() != null) {
                int itemCount = response.getData().getItems() != null ?
                    response.getData().getItems().size() : 0;
                log.info("搜索记录响应详情:");
                log.info("  返回记录数: {}", itemCount);
                log.info("  total字段: {}", response.getData().getTotal());
                log.info("  has_more字段: {}", response.getData().getHasMore());

                if (itemCount > 100) {
                    log.warn("⚠️  警告: 返回的记录数({})超过了100，这可能不是期望的结果", itemCount);
                }
                log.info("=================================================");
            }

            return response;
        } catch (Exception e) {
            log.error("Error searching records", e);
            throw new RuntimeException("搜索记录失败", e);
        }
    }

    @Override
    public FeishuApiResponse<?> createRecords(
            String accessToken, String appToken, String tableId, List<FeishuRecordDto> records) {
        // 批量操作限制检查
        if (records.size() > MAX_BATCH_RECORDS) {
            throw new IllegalArgumentException(
                    String.format("批量创建记录数不能超过%d条，当前：%d", MAX_BATCH_RECORDS, records.size()));
        }

        try {
            String url = String.format("%s/bitable/v1/apps/%s/tables/%s/records",
                    FEISHU_API_BASE_URL, appToken, tableId);

            // 构建请求体
            String requestBody = objectMapper.writeValueAsString(records);

            log.info("Creating {} records in table: {}", records.size(), tableId);
            return executePost(accessToken, url, requestBody, Object.class);
        } catch (Exception e) {
            log.error("Error creating records", e);
            throw new RuntimeException("创建记录失败", e);
        }
    }

    @Override
    public FeishuApiResponse<?> updateRecords(
            String accessToken, String appToken, String tableId, List<FeishuRecordDto> records) {
        // 批量操作限制检查
        if (records.size() > MAX_BATCH_RECORDS) {
            throw new IllegalArgumentException(
                    String.format("批量更新记录数不能超过%d条，当前：%d", MAX_BATCH_RECORDS, records.size()));
        }

        try {
            String url = String.format("%s/bitable/v1/apps/%s/tables/%s/records",
                    FEISHU_API_BASE_URL, appToken, tableId);

            // 构建请求体
            String requestBody = objectMapper.writeValueAsString(records);

            log.info("Updating {} records in table: {}", records.size(), tableId);
            return executePut(accessToken, url, requestBody, Object.class);
        } catch (Exception e) {
            log.error("Error updating records", e);
            throw new RuntimeException("更新记录失败", e);
        }
    }

    @Override
    public FeishuApiResponse<?> deleteRecords(
            String accessToken, String appToken, String tableId, List<String> recordIds) {
        // 批量操作限制检查
        if (recordIds.size() > MAX_BATCH_RECORDS) {
            throw new IllegalArgumentException(
                    String.format("批量删除记录数不能超过%d条，当前：%d", MAX_BATCH_RECORDS, recordIds.size()));
        }

        try {
            String url = String.format("%s/bitable/v1/apps/%s/tables/%s/records",
                    FEISHU_API_BASE_URL, appToken, tableId);

            // 构建请求体
            String requestBody = objectMapper.writeValueAsString(recordIds);

            log.info("Deleting {} records from table: {}", recordIds.size(), tableId);
            return executeDelete(accessToken, url, requestBody, Object.class);
        } catch (Exception e) {
            log.error("Error deleting records", e);
            throw new RuntimeException("删除记录失败", e);
        }
    }

    // ========== 私有方法 ==========

    private <T> FeishuApiResponse<T> executeGet(String accessToken, String url, Class<T> dataType) throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(url);
            httpGet.setHeader("Authorization", "Bearer " + accessToken);
            httpGet.setHeader("Content-Type", "application/json");

            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                int statusCode = response.getCode();
                String responseBody = new String(response.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8);
                log.debug("Feishu API GET response, status: {}, body: {}", statusCode, responseBody);

                if (statusCode != 200) {
                    throw new RuntimeException("飞书API请求失败，HTTP状态码: " + statusCode + ", 响应: " + responseBody);
                }
                return parseResponse(responseBody, dataType);
            }
        }
    }

    private <T> FeishuApiResponse<T> executePost(String accessToken, String url, String requestBody, Class<T> dataType) throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Authorization", "Bearer " + accessToken);
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setEntity(new StringEntity(requestBody, ContentType.APPLICATION_JSON));

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getCode();
                String responseBody = new String(response.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8);
                log.debug("Feishu API POST response, status: {}, body: {}", statusCode, responseBody);

                if (statusCode != 200) {
                    throw new RuntimeException("飞书API请求失败，HTTP状态码: " + statusCode + ", 响应: " + responseBody);
                }
                return parseResponse(responseBody, dataType);
            }
        }
    }

    private <T> FeishuApiResponse<T> executePut(String accessToken, String url, String requestBody, Class<T> dataType) throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPut httpPut = new HttpPut(url);
            httpPut.setHeader("Authorization", "Bearer " + accessToken);
            httpPut.setHeader("Content-Type", "application/json");
            httpPut.setEntity(new StringEntity(requestBody, ContentType.APPLICATION_JSON));

            try (CloseableHttpResponse response = httpClient.execute(httpPut)) {
                int statusCode = response.getCode();
                String responseBody = new String(response.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8);
                log.debug("Feishu API PUT response, status: {}, body: {}", statusCode, responseBody);

                if (statusCode != 200) {
                    throw new RuntimeException("飞书API请求失败，HTTP状态码: " + statusCode + ", 响应: " + responseBody);
                }
                return parseResponse(responseBody, dataType);
            }
        }
    }

    private <T> FeishuApiResponse<T> executeDelete(String accessToken, String url, String requestBody, Class<T> dataType) throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpDelete httpDelete = new HttpDelete(url);
            httpDelete.setHeader("Authorization", "Bearer " + accessToken);
            httpDelete.setHeader("Content-Type", "application/json");

            // DELETE请求的body处理
            if (requestBody != null && !requestBody.isEmpty()) {
                httpDelete.setEntity(new StringEntity(requestBody, ContentType.APPLICATION_JSON));
            }

            try (CloseableHttpResponse response = httpClient.execute(httpDelete)) {
                int statusCode = response.getCode();
                String responseBody = new String(response.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8);
                log.debug("Feishu API DELETE response, status: {}, body: {}", statusCode, responseBody);

                if (statusCode != 200) {
                    throw new RuntimeException("飞书API请求失败，HTTP状态码: " + statusCode + ", 响应: " + responseBody);
                }
                return parseResponse(responseBody, dataType);
            }
        }
    }

    private <T> FeishuApiResponse<T> parseResponse(String responseBody, Class<T> dataType) throws Exception {
        JsonNode jsonNode = objectMapper.readTree(responseBody);
        FeishuApiResponse<T> response = new FeishuApiResponse<>();

        // 安全获取code字段
        if (jsonNode.has("code")) {
            response.setCode(jsonNode.get("code").asInt());
        } else {
            log.error("Response missing 'code' field: {}", responseBody);
            response.setCode(-1);
        }

        // 安全获取msg字段
        if (jsonNode.has("msg")) {
            response.setMsg(jsonNode.get("msg").asText());
        } else {
            response.setMsg("未知响应");
        }

        if (jsonNode.has("data") && dataType != Object.class) {
            T data = objectMapper.treeToValue(jsonNode.get("data"), dataType);
            response.setData(data);
        }
        return response;
    }

    // ========== Table 管理API 实现 ==========

    @Override
    public FeishuApiResponse<FeishuTableDto> createTable(
            String accessToken, String appToken, FeishuCreateTableRequest request) {
        try {
            String url = String.format("%s/bitable/v1/apps/%s/tables", FEISHU_API_BASE_URL, appToken);
            String requestBody = objectMapper.writeValueAsString(request);

            log.info("Creating table '{}' in app: {}", request.getTable().getName(), appToken);
            return executePost(accessToken, url, requestBody, FeishuTableDto.class);
        } catch (Exception e) {
            log.error("Error creating table", e);
            throw new RuntimeException("创建数据表失败", e);
        }
    }

    @Override
    public FeishuApiResponse<FeishuTableListResponse> createTableBatch(
            String accessToken, String appToken, FeishuCreateTableBatchRequest request) {
        // 批量操作限制检查
        if (request.getTables().size() > MAX_BATCH_TABLES) {
            throw new IllegalArgumentException(
                    String.format("批量创建数据表数不能超过%d个，当前：%d", MAX_BATCH_TABLES, request.getTables().size()));
        }

        try {
            String url = String.format("%s/bitable/v1/apps/%s/tables/batch_create", FEISHU_API_BASE_URL, appToken);
            String requestBody = objectMapper.writeValueAsString(request);

            log.info("Creating {} tables in app: {}", request.getTables().size(), appToken);
            return executePost(accessToken, url, requestBody, FeishuTableListResponse.class);
        } catch (Exception e) {
            log.error("Error creating tables in batch", e);
            throw new RuntimeException("批量创建数据表失败", e);
        }
    }

    @Override
    public FeishuApiResponse<Void> deleteTable(
            String accessToken, String appToken, String tableId) {
        try {
            String url = String.format("%s/bitable/v1/apps/%s/tables/%s", FEISHU_API_BASE_URL, appToken, tableId);

            log.info("Deleting table: {} from app: {}", tableId, appToken);
            return executeDelete(accessToken, url, null, Void.class);
        } catch (Exception e) {
            log.error("Error deleting table", e);
            throw new RuntimeException("删除数据表失败", e);
        }
    }

    // ========== Field 管理API 实现 ==========

    @Override
    public FeishuApiResponse<FeishuFieldDto> createField(
            String accessToken, String appToken, String tableId, FeishuCreateFieldRequest request) {
        try {
            String url = String.format("%s/bitable/v1/apps/%s/tables/%s/fields",
                    FEISHU_API_BASE_URL, appToken, tableId);
            String requestBody = objectMapper.writeValueAsString(request);

            log.info("Creating field '{}' in table: {}", request.getField().getFieldName(), tableId);
            return executePost(accessToken, url, requestBody, FeishuFieldDto.class);
        } catch (Exception e) {
            log.error("Error creating field", e);
            throw new RuntimeException("创建字段失败", e);
        }
    }

    @Override
    public FeishuApiResponse<FeishuFieldDto> updateField(
            String accessToken, String appToken, String tableId, String fieldId, FeishuUpdateFieldRequest request) {
        try {
            String url = String.format("%s/bitable/v1/apps/%s/tables/%s/fields/%s",
                    FEISHU_API_BASE_URL, appToken, tableId, fieldId);
            String requestBody = objectMapper.writeValueAsString(request);

            log.info("Updating field: {} in table: {}", fieldId, tableId);
            return executePut(accessToken, url, requestBody, FeishuFieldDto.class);
        } catch (Exception e) {
            log.error("Error updating field", e);
            throw new RuntimeException("更新字段失败", e);
        }
    }

    @Override
    public FeishuApiResponse<Void> deleteField(
            String accessToken, String appToken, String tableId, String fieldId) {
        try {
            String url = String.format("%s/bitable/v1/apps/%s/tables/%s/fields/%s",
                    FEISHU_API_BASE_URL, appToken, tableId, fieldId);

            log.info("Deleting field: {} from table: {}", fieldId, tableId);
            return executeDelete(accessToken, url, null, Void.class);
        } catch (Exception e) {
            log.error("Error deleting field", e);
            throw new RuntimeException("删除字段失败", e);
        }
    }

    @Override
    public String getAppToken(String appId, String appSecret) {
        // 1. 先从Redis缓存获取
        String cachedToken = tokenCacheService.getAppToken(appId);
        if (cachedToken != null) {
            log.debug("使用缓存的应用访问令牌, appId: {}", appId);
            return cachedToken;
        }

        // 2. 缓存未命中，从飞书API获取
        log.info("从飞书API获取应用访问令牌, appId: {}", appId);
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            String url = FEISHU_API_BASE_URL + "/auth/v3/app_access_token/internal";

            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Content-Type", "application/json");

            String requestBody = String.format("{\"app_id\":\"%s\",\"app_secret\":\"%s\"}", appId, appSecret);
            httpPost.setEntity(new StringEntity(requestBody, ContentType.APPLICATION_JSON));

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                String responseBody = new String(response.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8);
                JsonNode jsonNode = objectMapper.readTree(responseBody);

                if (jsonNode.has("code") && jsonNode.get("code").asInt() == 0) {
                    String token = jsonNode.get("app_access_token").asText();
                    int expire = jsonNode.get("expire").asInt();

                    // 3. 存入Redis缓存，提前5分钟过期
                    tokenCacheService.setAppToken(appId, token, expire);

                    log.info("成功获取并缓存应用访问令牌, appId: {}, 过期时间: {}秒", appId, expire);
                    return token;
                } else {
                    int code = jsonNode.has("code") ? jsonNode.get("code").asInt() : -1;
                    String msg = jsonNode.has("msg") ? jsonNode.get("msg").asText() : "未知错误";
                    log.error("获取应用访问令牌失败, code: {}, msg: {}, response: {}", code, msg, responseBody);
                    throw new RuntimeException("获取应用访问令牌失败: " + msg);
                }
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取应用访问令牌时发生错误", e);
            throw new RuntimeException("获取应用访问令牌时发生错误", e);
        }
    }
}
