package com.cs.service;

import com.cs.dto.FeishuRecordDto;
import com.cs.dto.FeishuTableDto;

import java.util.List;
import java.util.Map;

/**
 * 飞书记录同步服务
 * 负责将飞书多维表格的记录同步到PostgreSQL数据库
 *
 * @author livepulse
 * @since 2026-05-23
 */
public interface FeishuRecordSyncService {

    /**
     * 同步飞书多维表格的所有记录到数据库
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @return 同步结果统计信息
     */
    Map<String, Object> syncRecordsToDatabase(String accessToken, String appToken, String tableId);

    /**
     * 同步飞书多维表格的所有记录到数据库（指定字段）
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @param fieldIds    需要同步的字段ID列表
     * @return 同步结果统计信息
     */
    Map<String, Object> syncRecordsToDatabase(String accessToken, String appToken, String tableId,
                                               List<String> fieldIds);

    /**
     * 创建数据表（基于飞书表结构）
     *
     * @param accessToken 访问令牌
     * @param appToken    多维表格app_token
     * @param tableId     数据表ID
     * @return 创建结果
     */
    Map<String, Object> createTableFromFeishu(String accessToken, String appToken, String tableId);

    /**
     * 批量插入记录到数据库
     *
     * @param tableName  目标表名
     * @param records    记录列表
     * @return 插入的记录数
     */
    int batchInsertRecords(String tableName, List<FeishuRecordDto> records);

    /**
     * 批量UPSERT记录到数据库（插入或更新）
     * 用于增量同步，避免重复数据
     *
     * @param tableName  目标表名
     * @param records    记录列表
     * @return 插入或更新的记录数
     */
    int batchUpsertRecords(String tableName, List<FeishuRecordDto> records);

    /**
     * 清空同步表的所有数据
     *
     * @param tableName 表名
     * @return 删除的记录数
     */
    int truncateTable(String tableName);

    /**
     * 检查表是否存在
     *
     * @param tableName 表名
     * @return 是否存在
     */
    boolean tableExists(String tableName);

    /**
     * 删除表（如果存在）
     *
     * @param tableName 表名
     */
    void dropTableIfExists(String tableName);

    /**
     * 更新表结构（ALTER TABLE操作）
     * 根据飞书字段信息更新PostgreSQL表结构
     *
     * @param accessToken 访问令牌
     * @param appToken 多维表格app_token
     * @param tableId 数据表ID
     * @param tableName 目标表名
     * @return 更新结果
     */
    Map<String, Object> updateTableStructure(String accessToken, String appToken, String tableId, String tableName);

    /**
     * 增量同步记录到数据库（基于时间戳过滤）
     *
     * @param accessToken 访问令牌
     * @param appToken 多维表格app_token
     * @param tableId 数据表ID
     * @param incrementFieldIds 增量字段ID列表
     * @param lastSyncTime 上次同步时间
     * @return 同步结果统计信息
     */
    Map<String, Object> syncIncrementalRecords(String accessToken, String appToken, String tableId,
                                                List<String> incrementFieldIds, String lastSyncTime);

    /**
     * 获取表的最后更新时间
     * 从指定表中查询最大的更新时间
     *
     * @param tableName 表名
     * @param fieldName 时间字段名
     * @return 最后更新时间
     */
    String getLastSyncTime(String tableName, String fieldName);
}
