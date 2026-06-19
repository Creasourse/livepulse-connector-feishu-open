package com.cs.service;

import com.cs.dto.*;

import java.util.List;

/**
 * 飞书API服务接口
 * 基于飞书开放平台 API v1
 *
 * @author livepulse
 * @since 2026-05-22
 */
public interface FeishuApiService {

    /**
     * 获取租户访问令牌（tenant_access_token）
     * 用于服务端应用访问飞书API
     *
     * @param appId     应用ID
     * @param appSecret 应用密钥
     * @return 租户访问令牌
     */
    String getTenantAccessToken(String appId, String appSecret);

    /**
     * 获取多维表格的数据表列表
     * API: GET https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @return 数据表列表响应
     */
    FeishuApiResponse<FeishuTableListResponse> getTableList(String accessToken, String appToken);

    /**
     * 获取多维表格的数据表列表（支持分页）
     * API: GET https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param pageSize    页面大小，默认20，最大100
     * @param pageToken   页面令牌
     * @return 数据表列表响应
     */
    FeishuApiResponse<FeishuTableListResponse> getTableList(String accessToken, String appToken, Integer pageSize, String pageToken);

    /**
     * 获取数据表的字段列表
     * API: GET https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/{table_id}/fields
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @return 字段列表响应
     */
    FeishuApiResponse<FeishuFieldListResponse> getFieldList(String accessToken, String appToken, String tableId);

    /**
     * 获取数据表的字段列表（支持分页）
     * API: GET https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/{table_id}/fields
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @param pageSize    页面大小，默认20，最大100
     * @param pageToken   页面令牌
     * @return 字段列表响应
     */
    FeishuApiResponse<FeishuFieldListResponse> getFieldList(String accessToken, String appToken, String tableId, Integer pageSize, String pageToken);

    /**
     * 获取数据表的单条记录
     * API: GET https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/{table_id}/records/{record_id}
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @param recordId    记录ID
     * @return 记录信息
     */
    FeishuApiResponse<?> getRecord(String accessToken, String appToken, String tableId, String recordId);

    /**
     * 查询数据表记录列表
     * API: POST https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/{table_id}/records/search
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @param pageSize    页大小
     * @param pageToken   分页令牌
     * @param sort        排序条件
     * @param filter      筛选条件
     * @param fieldIds    需要返回的字段ID列表
     * @return 记录列表
     */
    FeishuApiResponse<FeishuRecordListResponse> searchRecords(
            String accessToken, String appToken, String tableId,
            Integer pageSize, String pageToken, Object sort, Object filter, List<String> fieldIds);

    /**
     * 创建数据表记录
     * API: POST https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/{table_id}/records
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @param records     记录列表
     * @return 创建结果
     */
    FeishuApiResponse<?> createRecords(
            String accessToken, String appToken, String tableId, List<FeishuRecordDto> records);

    /**
     * 更新数据表记录
     * API: PUT https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/{table_id}/records
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @param records     记录列表
     * @return 更新结果
     */
    FeishuApiResponse<?> updateRecords(
            String accessToken, String appToken, String tableId, List<FeishuRecordDto> records);

    /**
     * 删除数据表记录
     * API: DELETE https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/{table_id}/records
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @param recordIds   记录ID列表
     * @return 删除结果
     */
    FeishuApiResponse<?> deleteRecords(
            String accessToken, String appToken, String tableId, List<String> recordIds);

    // ========== Table 管理API ==========

    /**
     * 创建数据表
     * API: POST https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param request     创建数据表请求
     * @return 创建的数据表信息
     */
    FeishuApiResponse<FeishuTableDto> createTable(
            String accessToken, String appToken, FeishuCreateTableRequest request);

    /**
     * 批量创建数据表
     * API: POST https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/batch_create
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param request     批量创建数据表请求
     * @return 创建的数据表列表
     */
    FeishuApiResponse<FeishuTableListResponse> createTableBatch(
            String accessToken, String appToken, FeishuCreateTableBatchRequest request);

    /**
     * 删除数据表
     * API: DELETE https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/{table_id}
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @return 删除结果
     */
    FeishuApiResponse<Void> deleteTable(
            String accessToken, String appToken, String tableId);

    // ========== Field 管理API ==========

    /**
     * 创建字段
     * API: POST https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/{table_id}/fields
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @param request     创建字段请求
     * @return 创建的字段信息
     */
    FeishuApiResponse<FeishuFieldDto> createField(
            String accessToken, String appToken, String tableId, FeishuCreateFieldRequest request);

    /**
     * 更新字段
     * API: PUT https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/{table_id}/fields/{field_id}
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @param fieldId     字段ID
     * @param request     更新字段请求
     * @return 更新后的字段信息
     */
    FeishuApiResponse<FeishuFieldDto> updateField(
            String accessToken, String appToken, String tableId, String fieldId, FeishuUpdateFieldRequest request);

    /**
     * 删除字段
     * API: DELETE https://open.feishu.cn/open-apis/bitable/v1/apps/{app_token}/tables/{table_id}/fields/{field_id}
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @param fieldId     字段ID
     * @return 删除结果
     */
    FeishuApiResponse<Void> deleteField(
            String accessToken, String appToken, String tableId, String fieldId);

    /**
     * 获取数据表的记录总数
     * 通过查询接口获取记录数量
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @return 记录总数
     */
    default Integer getTableRecordCount(String accessToken, String appToken, String tableId) {
        // 第一次查询获取总数
        FeishuApiResponse<FeishuRecordListResponse> response = searchRecords(
            accessToken, appToken, tableId, 1, null, null, null, null
        );
        if (response.getCode() == 0 && response.getData() != null) {
            return response.getData().getTotal();
        }
        return 0;
    }

    String getAppToken(String appId, String appSecret);
}
