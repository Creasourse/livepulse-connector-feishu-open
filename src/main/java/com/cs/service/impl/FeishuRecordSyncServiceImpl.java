package com.cs.service.impl;

import com.cs.dto.FeishuFieldDto;
import com.cs.dto.FeishuRecordDto;
import com.cs.dto.FeishuTableDto;
import com.cs.service.FeishuApiService;
import com.cs.service.FeishuRecordSyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 飞书记录同步服务实现
 *
 * @author livepulse
 * @since 2026-05-23
 */
@Slf4j
@Service
public class FeishuRecordSyncServiceImpl implements FeishuRecordSyncService {

    private static final int BATCH_SIZE = 1000;
    @Autowired
    private FeishuApiService feishuApiService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final int OPTIMIZED_BATCH_SIZE = 100;  // 优化后的批次大小，降低内存占用

    // 缓存表ID到列名映射的Map (fieldId -> columnName)
    private static final Map<String, Map<String, String>> TABLE_COLUMN_MAPPING_CACHE = new ConcurrentHashMap<>();

    // 缓存表ID到字段名映射的Map (fieldName -> fieldId)，用于记录插入时查找字段ID
    private static final Map<String, Map<String, String>> TABLE_FIELD_NAME_TO_ID_CACHE = new ConcurrentHashMap<>();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> syncRecordsToDatabase(String accessToken, String appToken, String tableId) {
        return syncRecordsToDatabase(accessToken, appToken, tableId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> syncRecordsToDatabase(String accessToken, String appToken, String tableId,
                                                      List<String> fieldIds) {
        long startTime = System.currentTimeMillis();
        Map<String, Object> result = new HashMap<>();

        try {
            log.info("开始同步飞书记录到数据库，appToken: {}, tableId: {}", appToken, tableId);

            // 1. 获取表信息
            FeishuTableDto tableInfo = getTableInfo(accessToken, appToken, tableId);
            String targetTableName = generateTableName(tableInfo);

            // 2. 创建表（如果不存在）
            if (!tableExists(targetTableName)) {
                log.info("目标表不存在，创建表: {}", targetTableName);
                createTableFromFeishu(accessToken, appToken, tableId);
            } else {
                log.info("目标表已存在: {}", targetTableName);
            }

            // 3. 分页获取所有记录并同步（使用优化批次大小）
            int pageSize = OPTIMIZED_BATCH_SIZE;
            String pageToken = null;
            int totalRecords = 0;
            int successRecords = 0;
            int failedRecords = 0;

            do {
                // 调用飞书API获取记录
                var response = feishuApiService.searchRecords(
                        accessToken,
                        appToken,
                        tableId,
                        pageSize,
                        pageToken,
                        null,
                        null,
                        fieldIds
                );

                if (response.getData() == null || response.getData().getItems() == null) {
                    log.warn("没有获取到记录数据");
                    break;
                }

                List<FeishuRecordDto> records = response.getData().getItems();
                if (records.isEmpty()) {
                    break;
                }

                totalRecords += records.size();

                // 批量插入记录
                try {
                    int inserted = batchInsertRecords(targetTableName, records);
                    successRecords += inserted;
                    log.info("成功插入 {} 条记录到表 {}", inserted, targetTableName);

                    // 及时清理记录引用，帮助GC
                    records.clear();
                } catch (Exception e) {
                    log.error("批量插入记录失败", e);
                    failedRecords += records.size();
                }

                // 检查是否有更多数据
                if (response.getData().getHasMore() != null && response.getData().getHasMore()) {
                    pageToken = response.getData().getPageToken();
                } else {
                    break;
                }

                // 每处理一定数量后建议GC（可选，视情况而定）
                if (totalRecords % (OPTIMIZED_BATCH_SIZE * 10) == 0) {
                    System.gc();
                }

            } while (pageToken != null);

            long endTime = System.currentTimeMillis();
            long duration = (endTime - startTime) / 1000;

            result.put("tableName", targetTableName);
            result.put("totalRecords", totalRecords);
            result.put("successRecords", successRecords);
            result.put("failedRecords", failedRecords);
            result.put("duration", duration);
            result.put("status", "success");

            log.info("同步完成，表: {}, 总记录数: {}, 成功: {}, 失败: {}, 耗时: {}秒",
                    targetTableName, totalRecords, successRecords, failedRecords, duration);

        } catch (Exception e) {
            log.error("同步飞书记录失败", e);
            result.put("status", "failed");
            result.put("error", e.getMessage());
            throw new RuntimeException("同步飞书记录失败: " + e.getMessage(), e);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createTableFromFeishu(String accessToken, String appToken, String tableId) {
        Map<String, Object> result = new HashMap<>();

        try {
            log.info("从飞书表结构创建数据库表，tableId: {}", tableId);

            // 1. 获取表信息
            FeishuTableDto tableInfo = getTableInfo(accessToken, appToken, tableId);
            String tableName = generateTableName(tableInfo);

            // 2. 检查表是否已存在，如果存在则删除
            boolean tableExists = tableExists(tableName);
            if (tableExists) {
                log.info("表已存在，删除旧表: {}", tableName);
                try {
                    // 清理字段映射缓存
                    TABLE_COLUMN_MAPPING_CACHE.remove(tableName);
                    TABLE_FIELD_NAME_TO_ID_CACHE.remove(tableName);

                    // 删除旧表
                    jdbcTemplate.execute("DROP TABLE IF EXISTS " + tableName + " CASCADE");
                    log.info("成功删除旧表: {}", tableName);
                } catch (Exception e) {
                    log.error("删除旧表失败: {}", e.getMessage(), e);
                    throw new RuntimeException("无法删除旧表，请手动删除: " + tableName, e);
                }
            }

            // 3. 获取字段列表（无论表是否存在，都需要构建字段映射缓存）
            var fieldResponse = feishuApiService.getFieldList(accessToken, appToken, tableId);
            if (fieldResponse.getData() == null || fieldResponse.getData().getItems() == null) {
                throw new RuntimeException("无法获取字段列表");
            }

            List<FeishuFieldDto> fields = fieldResponse.getData().getItems();

            // 4. 生成唯一列名（避免重复）
            Map<String, String> columnNameMap = generateUniqueColumnNames(fields);

            // 5. 构建字段名到字段ID的映射（用于记录插入时将字段名转换为字段ID）
            Map<String, String> fieldNameToIdMap = new HashMap<>();
            for (FeishuFieldDto field : fields) {
                fieldNameToIdMap.put(field.getFieldName(), field.getFieldId());
            }

            // 6. 缓存列名映射和字段名映射
            TABLE_COLUMN_MAPPING_CACHE.put(tableName, columnNameMap);
            TABLE_FIELD_NAME_TO_ID_CACHE.put(tableName, fieldNameToIdMap);

            log.info("生成列名映射，字段数: {}", columnNameMap.size());
            log.debug("字段名到ID映射: {}", fieldNameToIdMap);

            // 6. 如果表已存在，直接返回
            if (tableExists) {
                result.put("tableName", tableName);
                result.put("fieldCount", fields.size());
                result.put("status", "exists");
                return result;
            }

            // 7. 构建CREATE TABLE SQL
            StringBuilder sql = new StringBuilder();
            sql.append("CREATE TABLE ").append(tableName).append(" (\n");
            sql.append("    id BIGSERIAL PRIMARY KEY,\n");
            sql.append("    record_id VARCHAR(100) UNIQUE NOT NULL,\n");
            sql.append("    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,\n");
            sql.append("    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP\n");

            // 添加字段列
            for (FeishuFieldDto field : fields) {
                String columnName = columnNameMap.get(field.getFieldId());
                String columnType = mapFeishuTypeToPostgres(field.getType());
                // 使用quoteColumnName方法确保字段名正确转义
                String quotedColumnName = quoteColumnName(columnName);
                sql.append("    , ").append(quotedColumnName).append(" ").append(columnType);
                sql.append(" -- ").append(field.getFieldName()).append(": ").append(field.getType()).append("\n");
            }

            sql.append(")");

            // 8. 执行创建表语句
            String createTableSql = sql.toString();
            log.info("执行SQL: \n{}", createTableSql);

            try {
                jdbcTemplate.execute(createTableSql);

                // 验证表是否真的创建成功
                boolean created = tableExists(tableName);
                log.info("表创建验证: tableName={}, exists={}", tableName, created);

                if (!created) {
                    log.error("⚠️ 警告: SQL执行成功但表不存在！可能是事务问题或数据库连接问题");
                }
            } catch (Exception e) {
                log.error("创建表时发生异常", e);
                throw e;
            }

            // 创建索引
            String indexSql = "CREATE INDEX idx_" + tableName + "_record_id ON " + tableName + "(record_id)";
            jdbcTemplate.execute(indexSql);

            log.info("成功创建表: {}", tableName);

            result.put("tableName", tableName);
            result.put("fieldCount", fields.size());
            result.put("status", "success");

        } catch (Exception e) {
            log.error("创建表失败", e);
            result.put("status", "failed");
            result.put("error", e.getMessage());
            throw new RuntimeException("创建表失败: " + e.getMessage(), e);
        }

        return result;
    }

    @Override
    public int batchInsertRecords(String tableName, List<FeishuRecordDto> records) {
        if (records == null || records.isEmpty()) {
            return 0;
        }

        // 分批处理，每批最多100条，降低内存压力
        final int BATCH_SIZE = 100;
        int totalInserted = 0;

        // 获取第一条记录来确定字段
        Map<String, Object> firstFields = records.get(0).getFields();
        if (firstFields == null || firstFields.isEmpty()) {
            log.warn("记录中没有字段数据");
            return 0;
        }

        // 获取列名映射（fieldId -> columnName）
        Map<String, String> fieldIdToColumnName = TABLE_COLUMN_MAPPING_CACHE.get(tableName);

        // 获取字段名到字段ID的映射（fieldName -> fieldId）
        Map<String, String> fieldNameToId = TABLE_FIELD_NAME_TO_ID_CACHE.get(tableName);

        if (fieldIdToColumnName == null || fieldIdToColumnName.isEmpty()) {
            log.warn("未找到表 {} 的列名映射缓存，无法插入记录", tableName);
            return 0;
        }

        if (fieldNameToId == null || fieldNameToId.isEmpty()) {
            log.warn("未找到表 {} 的字段名映射缓存，无法插入记录", tableName);
            return 0;
        }

        // 记录中的fields的key是字段名，需要转换为字段ID，然后再转换为列名
        // 过滤出有效的字段ID（在映射中存在的）
        List<String> validFieldIds = new ArrayList<>();
        for (String fieldName : firstFields.keySet()) {
            String fieldId = fieldNameToId.get(fieldName);
            if (fieldId != null && fieldIdToColumnName.containsKey(fieldId)) {
                validFieldIds.add(fieldId);
            } else {
                log.debug("字段名 {} 无法找到对应的字段ID或列名，跳过", fieldName);
            }
        }

        if (validFieldIds.isEmpty()) {
            log.warn("没有有效的字段可以插入");
            return 0;
        }

        // 构建字段ID到字段名的反向映射（用于从记录中取值）
        Map<String, String> fieldIdToName = new HashMap<>();
        for (Map.Entry<String, String> entry : fieldNameToId.entrySet()) {
            fieldIdToName.put(entry.getValue(), entry.getKey());
        }

        log.debug("表 {} 有效字段数: {}", tableName, validFieldIds.size());

        // 分批处理记录
        for (int i = 0; i < records.size(); i += BATCH_SIZE) {
            int end = Math.min(i + BATCH_SIZE, records.size());
            List<FeishuRecordDto> batch = records.subList(i, end);

            try {
                int batchInserted = batchInsertRecordsInternal(tableName, batch, validFieldIds, fieldIdToColumnName, fieldIdToName);
                totalInserted += batchInserted;
            } catch (Exception e) {
                log.error("批次插入失败 [{}, {}): {}", i, end, e.getMessage());
                throw e;
            }
        }

        return totalInserted;
    }

    /**
     * 内部批次插入方法
     */
    private int batchInsertRecordsInternal(String tableName, List<FeishuRecordDto> batch,
                                          List<String> validFieldIds,
                                          Map<String, String> fieldIdToColumnName,
                                          Map<String, String> fieldIdToName) {
        // 构建INSERT SQL
        StringBuilder columns = new StringBuilder("record_id");
        StringBuilder placeholders = new StringBuilder("?");

        for (String fieldId : validFieldIds) {
            String columnName = fieldIdToColumnName.get(fieldId);
            // 使用quoteColumnName方法确保字段名正确转义
            String quotedColumnName = quoteColumnName(columnName);
            columns.append(", ").append(quotedColumnName);
            placeholders.append(", ?");
        }

        String sql = String.format("INSERT INTO %s (%s) VALUES (%s) ON CONFLICT (record_id) DO UPDATE SET ",
                tableName, columns, placeholders);

        // 添加更新子句
        List<String> updateClauses = new ArrayList<>();
        for (String fieldId : validFieldIds) {
            String columnName = fieldIdToColumnName.get(fieldId);
            // 使用quoteColumnName方法确保字段名正确转义
            String quotedColumnName = quoteColumnName(columnName);
            updateClauses.add(quotedColumnName + " = EXCLUDED." + quotedColumnName);
        }
        sql += String.join(", ", updateClauses) + ", updated_time = CURRENT_TIMESTAMP";

        // 批量执行
        int[][] results = jdbcTemplate.batchUpdate(sql, batch, batch.size(), (ps, record) -> {
            int paramIndex = 1;
            ps.setString(paramIndex++, record.getRecordId());

            // 获取当前记录的字段值（key是字段名）
            Map<String, Object> currentFields = record.getFields();

            for (String fieldId : validFieldIds) {
                // 通过fieldId找到fieldName，再从fields中取值
                String fieldName = fieldIdToName.get(fieldId);
                Object value = (currentFields != null && fieldName != null) ? currentFields.get(fieldName) : null;
                setParameter(ps, paramIndex++, value);
            }
        });

        // 返回成功插入的数量
        return Arrays.stream(results)
                .flatMapToInt(Arrays::stream)
                .sum();
    }

    @Override
    public int truncateTable(String tableName) {
        String sql = "TRUNCATE TABLE " + tableName;
        return jdbcTemplate.update(sql);
    }

    @Override
    public boolean tableExists(String tableName) {
        String sql = "SELECT EXISTS (SELECT FROM information_schema.tables WHERE table_name = ?)";
        Boolean exists = jdbcTemplate.queryForObject(sql, Boolean.class, tableName.toLowerCase());
        return exists != null && exists;
    }

    @Override
    public void dropTableIfExists(String tableName) {
        log.info("准备删除表: {}", tableName);
        try {
            // 清理缓存
            TABLE_COLUMN_MAPPING_CACHE.remove(tableName);
            TABLE_FIELD_NAME_TO_ID_CACHE.remove(tableName);

            // 删除表
            jdbcTemplate.execute("DROP TABLE IF EXISTS " + tableName + " CASCADE");
            log.info("成功删除表: {}", tableName);
        } catch (Exception e) {
            log.error("删除表失败: {}", tableName, e);
            throw new RuntimeException("删除表失败: " + tableName, e);
        }
    }

    /**
     * 获取表信息
     */
    private FeishuTableDto getTableInfo(String accessToken, String appToken, String tableId) {
        var response = feishuApiService.getTableList(accessToken, appToken);

        if (response.getData() == null || response.getData().getItems() == null) {
            throw new RuntimeException("无法获取表列表");
        }

        return response.getData().getItems().stream()
                .filter(table -> table.getTableId().equals(tableId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到表: " + tableId));
    }

    /**
     * 生成数据库表名
     */
    private String generateTableName(FeishuTableDto table) {
        // 使用表ID作为表名，避免冲突，统一使用小写
        return "feishu_" + table.getTableId().replace("-", "_").toLowerCase();
    }

    /**
     * 映射飞书字段类型到PostgreSQL类型
     */
    private String mapFeishuTypeToPostgres(int feishuType) {
        // 飞书字段类型定义：https://open.feishu.cn/document/server-docs/docs/bitable-v1/app-field/field
        switch (feishuType) {
            case 1: // 文本
            case 15: // 电话号码
            case 17: // URL
            case 18: // 邮箱
            case 19: // 选项
            case 21: // 进度
                return "TEXT";  // 统一使用TEXT，避免长度限制

            case 2: // 数字
                return "NUMERIC(20,4)";

            case 3: // 单选
            case 4: // 多选
                return "TEXT";  // 选项可能很长

            case 5: // 日期
                return "DATE";

            case 6: // 创建时间
            case 7: // 修改时间
            case 1101: // 创建时间（系统字段）
            case 1102: // 修改时间（系统字段）
            case 1103: // 自动编号
            case 1104: // 创建人
            case 1105: // 修改人
                return "TIMESTAMP";

            case 11: // 人员
            case 13: // 附件
            case 14: // 关联
            case 16: // 公式
            case 20: // 审核
            case 22: // 位置
            case 23: // 群组
            case 24: // 查找引用
                return "TEXT";

            case 1001: // 电话号码（新版）
            case 1002: // 多人
            case 1003: // 进度
            case 1004: // 评分
            case 1005: // 日期
            case 1006: // 级联选择
            case 1007: // 地图
                return "TEXT";

            default:
                log.warn("未知的飞书字段类型: {}，使用TEXT类型", feishuType);
                return "TEXT";
        }
    }

    /**
     * 设置PreparedStatement参数
     */
    private void setParameter(java.sql.PreparedStatement ps, int index, Object value) {
        try {
            if (value == null) {
                ps.setNull(index, java.sql.Types.VARCHAR);
            } else if (value instanceof String) {
                String strValue = (String) value;

                // 检查是否是纯数字字符串（可能是时间戳）
                if (strValue.matches("^\\d+$")) {
                    long numValue = Long.parseLong(strValue);

                    // 时间戳范围判断：
                    // - 10位数字：秒级时间戳 (1000000000 ~ 9999999999，约2001-11-09到2286-11-20)
                    // - 13位数字：毫秒级时间戳 (1000000000000 ~ 9999999999999)
                    // 严格限制范围，避免误判普通数字
                    if ((numValue >= 1000000000L && numValue <= 9999999999L) ||
                        (numValue >= 1000000000000L && numValue <= 9999999999999L)) {

                        // 判断是秒还是毫秒
                        if (numValue < 10000000000L) {
                            // 10位，秒级时间戳，转换为毫秒
                            ps.setTimestamp(index, new java.sql.Timestamp(numValue * 1000));
                        } else {
                            // 13位，毫秒级时间戳
                            ps.setTimestamp(index, new java.sql.Timestamp(numValue));
                        }
                        return;
                    }
                }

                ps.setString(index, strValue);
            } else if (value instanceof Integer || value instanceof Long) {
                long longValue = ((Number) value).longValue();

                // 时间戳范围判断（同上）
                if ((longValue >= 1000000000L && longValue <= 9999999999L) ||
                    (longValue >= 1000000000000L && longValue <= 9999999999999L)) {

                    if (longValue < 10000000000L) {
                        ps.setTimestamp(index, new java.sql.Timestamp(longValue * 1000));
                    } else {
                        ps.setTimestamp(index, new java.sql.Timestamp(longValue));
                    }
                } else {
                    // 普通整数
                    ps.setLong(index, longValue);
                }
            } else if (value instanceof Number) {
                // 其他数字类型（Float, Double, BigDecimal等）
                ps.setBigDecimal(index, new java.math.BigDecimal(value.toString()));
            } else if (value instanceof Boolean) {
                ps.setBoolean(index, (Boolean) value);
            } else if (value instanceof List) {
                // 将列表转换为JSON字符串
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                ps.setString(index, mapper.writeValueAsString(value));
            } else if (value instanceof Map) {
                // 将Map转换为JSON字符串
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                ps.setString(index, mapper.writeValueAsString(value));
            } else {
                ps.setString(index, value.toString());
            }
        } catch (Exception e) {
            log.error("设置PreparedStatement参数失败，index: {}, value: {}, value type: {}", index, value, value != null ? value.getClass().getName() : "null", e);
            throw new RuntimeException("设置参数失败", e);
        }
    }

    /**
     * 生成唯一列名映射
     * 为每个字段生成唯一的数据库列名，避免重复
     *
     * @param fields 飞书字段列表
     * @return fieldId -> columnName 的映射
     */
    private Map<String, String> generateUniqueColumnNames(List<FeishuFieldDto> fields) {
        Map<String, String> columnNameMap = new LinkedHashMap<>();
        Map<String, Integer> columnNameCount = new HashMap<>();

        log.info("开始生成列名映射，字段数: {}", fields.size());

        for (FeishuFieldDto field : fields) {
            // 生成基础列名
//            String baseColumnName = generateColumnNameBase(field.getFieldName());
            String baseColumnName = field.getFieldName();

            log.debug("字段映射: fieldId={}, fieldName={}, columnName={}",
                    field.getFieldId(), field.getFieldName(), baseColumnName);

            // 检查是否已存在该列名
            Integer count = columnNameCount.get(baseColumnName);
            if (count == null) {
                // 第一次出现，直接使用
                columnNameMap.put(field.getFieldId(), baseColumnName);
                columnNameCount.put(baseColumnName, 1);
            } else {
                // 已存在，添加序号后缀
                String uniqueColumnName = baseColumnName + "_" + count;
                columnNameMap.put(field.getFieldId(), uniqueColumnName);
                columnNameCount.put(baseColumnName, count + 1);
                log.debug("列名重复，添加序号: {} -> {}", baseColumnName, uniqueColumnName);
            }
        }

        log.info("列名映射生成完成，唯一列名数: {}", columnNameMap.size());

        return columnNameMap;
    }

    /**
     * 生成基础列名（不带序号后缀）
     *
     * @param fieldName 飞书字段名
     * @return 数据库列名
     */
    private String generateColumnNameBase(String fieldName) {
        if (fieldName == null || fieldName.isEmpty()) {
            return "col_unknown";
        }

        // 首先尝试使用拼音或原始字符（只保留ASCII字母、数字和下划线）
        String processed = fieldName.toLowerCase()
                .replaceAll("[^a-z0-9_]", "_")  // 将所有非字母数字下划线替换为下划线
                .replaceAll("_{2,}", "_")        // 将多个连续下划线合并为一个
                .replaceAll("^_|_$", "");        // 移除开头和结尾的下划线

        // 如果处理后为空或只是下划线（全是特殊字符/中文），使用hash作为列名
        if (processed.isEmpty() || processed.equals("_")) {
            int hash = Math.abs(fieldName.hashCode());
            // 使用hash作为列名，确保唯一且只包含数字
            return "col_" + hash;
        }

        // 确保列名以字母开头（PostgreSQL要求）
        if (processed.charAt(0) >= '0' && processed.charAt(0) <= '9') {
            processed = "col_" + processed;
        }

        return "col_" + processed;
    }

    @Override
    public Map<String, Object> updateTableStructure(String accessToken, String appToken, String tableId, String tableName) {
        Map<String, Object> result = new HashMap<>();
        int addedFields = 0;
        int modifiedFields = 0;

        try {
            log.info("开始更新表结构，tableName: {}, tableId: {}", tableName, tableId);

            // 1. 获取飞书字段信息
            var fieldsResponse = feishuApiService.getFieldList(accessToken, appToken, tableId);
            if (fieldsResponse == null || fieldsResponse.getData() == null || fieldsResponse.getData().getItems() == null) {
                throw new RuntimeException("无法获取飞书字段信息");
            }

            List<FeishuFieldDto> feishuFields = fieldsResponse.getData().getItems();
            log.info("获取到飞书字段数量: {}", feishuFields.size());

            // 2. 获取PostgreSQL表的现有字段
            String sql = "SELECT column_name FROM information_schema.columns WHERE table_name = ?";
            List<String> existingColumns = jdbcTemplate.queryForList(sql, String.class, tableName.toLowerCase());
            Set<String> existingColumnSet = new HashSet<>(existingColumns);

            // 3. 生成列名映射
            Map<String, String> columnNameMap = generateUniqueColumnNames(feishuFields);

            // 4. 对比字段差异并执行ALTER TABLE
            for (FeishuFieldDto field : feishuFields) {
                String columnName = columnNameMap.get(field.getFieldId());

                // 检查字段是否已存在（大小写不敏感）
                boolean fieldExists = existingColumnSet.stream()
                        .anyMatch(existingCol -> existingCol.equalsIgnoreCase(columnName));

                if (fieldExists) {
                    log.debug("字段已存在，跳过: {}", columnName);
                    continue;
                }

                // 添加新字段
                String columnType = mapFeishuTypeToPostgres(field.getType());
                // 对字段名进行转义处理（使用双引号包围包含特殊字符的字段名）
                String quotedColumnName = quoteColumnName(columnName);
                String alterSql = "ALTER TABLE " + tableName + " ADD COLUMN " + quotedColumnName + " " + columnType;

                log.info("添加新字段: {} ({})", quotedColumnName, columnType);
                try {
                    jdbcTemplate.execute(alterSql);
                    addedFields++;
                } catch (Exception e) {
                    log.warn("添加字段失败: {} - {}", quotedColumnName, e.getMessage());
                    // 继续处理其他字段，不中断整个流程
                    if (e.getMessage().contains("already exists")) {
                        log.debug("字段已存在，跳过: {}", quotedColumnName);
                    } else {
                        log.error("添加字段时发生错误: {}", quotedColumnName, e);
                    }
                }
            }

            // 5. 更新缓存
            TABLE_COLUMN_MAPPING_CACHE.put(tableName, columnNameMap);

            result.put("tableName", tableName);
            result.put("totalFeishuFields", feishuFields.size());
            result.put("addedFields", addedFields);
            result.put("modifiedFields", modifiedFields);
            result.put("status", "success");

            log.info("表结构更新完成，tableName: {}, 添加字段数: {}", tableName, addedFields);

            return result;
        } catch (Exception e) {
            log.error("更新表结构失败，tableName: {}", tableName, e);
            result.put("status", "failed");
            result.put("error", e.getMessage());
            return result;
        }
    }

    @Override
    public Map<String, Object> syncIncrementalRecords(String accessToken, String appToken, String tableId,
                                                        List<String> incrementFieldIds, String lastSyncTime) {
        long startTime = System.currentTimeMillis();
        Map<String, Object> result = new HashMap<>();

        try {
            log.info("开始增量同步记录，tableId: {}, incrementFields: {}, lastSyncTime: {}",
                    tableId, incrementFieldIds, lastSyncTime);

            // 1. 获取表信息
            FeishuTableDto tableInfo = getTableInfo(accessToken, appToken, tableId);
            String targetTableName = generateTableName(tableInfo);

            // 2. 确保表存在
            if (!tableExists(targetTableName)) {
                log.info("目标表不存在，创建表: {}", targetTableName);
                createTableFromFeishu(accessToken, appToken, tableId);
            }

            // 3. 构建增量查询条件
            // 根据增量字段构建时间过滤条件（按照Feishu API格式）
            Map<String, Object> filterCondition = null;
            if (incrementFieldIds != null && !incrementFieldIds.isEmpty() && lastSyncTime != null && !lastSyncTime.isEmpty()) {
                // 构建符合Feishu API规范的过滤条件
                // 格式: {"conjunction": "and/or", "conditions": [{"field_name": "字段id", "operator": "isGreater", "value": ["时间戳"]}]}
                filterCondition = new java.util.LinkedHashMap<>();
                java.util.List<Map<String, Object>> conditions = new java.util.ArrayList<>();

                for (String fieldId : incrementFieldIds) {
                    Map<String, Object> condition = new java.util.LinkedHashMap<>();
                    condition.put("field_name", fieldId);
                    condition.put("operator", "isGreater");
                    condition.put("value", java.util.Arrays.asList(lastSyncTime));
                    conditions.add(condition);
                }

                // 必须提供conjunction字段（单条件使用and，多条件使用or）
                if (conditions.size() == 1) {
                    // 单个条件也必须提供conjunction
                    filterCondition.put("conjunction", "and");
                    filterCondition.put("conditions", conditions);
                } else if (conditions.size() > 1) {
                    // 多个条件使用OR逻辑连接（只要任一字段更新就需要同步）
                    filterCondition.put("conjunction", "or");
                    filterCondition.put("conditions", conditions);
                }
            }

            log.info("增量同步过滤条件: {}", filterCondition != null ? filterCondition : "无");

            // 4. 分页获取增量记录并同步
            int pageSize = OPTIMIZED_BATCH_SIZE;
            String pageToken = null;
            int totalRecords = 0;
            int successRecords = 0;
            int failedRecords = 0;

            do {
                // 调用飞书API获取记录（带过滤条件）
                var response = feishuApiService.searchRecords(
                        accessToken,
                        appToken,
                        tableId,
                        pageSize,
                        pageToken,
                        null,           // sort参数
                        filterCondition, // filter参数
                        null            // fieldIds参数
                );

                if (response.getData() == null || response.getData().getItems() == null) {
                    log.warn("没有获取到增量记录数据");
                    break;
                }

                List<FeishuRecordDto> records = response.getData().getItems();
                if (records.isEmpty()) {
                    break;
                }

                totalRecords += records.size();

                // 批量UPSERT记录（插入或更新，避免重复）
                successRecords += batchUpsertRecords(targetTableName, records);

                pageToken = response.getData().getPageToken();
            } while (pageToken != null && !pageToken.isEmpty());

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            result.put("tableName", targetTableName);
            result.put("totalRecords", totalRecords);
            result.put("successRecords", successRecords);
            result.put("failedRecords", failedRecords);
            result.put("duration", duration);
            result.put("status", "success");

            log.info("增量同步完成: tableName={}, 总记录数={}, 成功={}, 失败={}, 耗时={}ms",
                    targetTableName, totalRecords, successRecords, failedRecords, duration);

            return result;

        } catch (Exception e) {
            log.error("增量同步记录失败，tableId: {}", tableId, e);
            result.put("status", "failed");
            result.put("error", e.getMessage());
            return result;
        }
    }

    @Override
    public String getLastSyncTime(String tableName, String fieldName) {
        try {
            // 对字段名进行转义处理
            String quotedFieldName = quoteColumnName(fieldName);
            String sql = "SELECT MAX(" + quotedFieldName + ") FROM " + tableName;
            return jdbcTemplate.queryForObject(sql, String.class);
        } catch (Exception e) {
            log.warn("获取最后同步时间失败，tableName: {}, fieldName: {}", tableName, fieldName, e);
            return null;
        }
    }

    @Override
    public int batchUpsertRecords(String tableName, List<FeishuRecordDto> records) {
        if (records == null || records.isEmpty()) {
            return 0;
        }

        log.info("开始批量UPSERT记录，tableName: {}, 记录数: {}", tableName, records.size());

        // 获取字段映射缓存
        Map<String, String> fieldIdToColumnName = TABLE_COLUMN_MAPPING_CACHE.get(tableName);
        Map<String, String> fieldNameToId = TABLE_FIELD_NAME_TO_ID_CACHE.get(tableName);

        if (fieldIdToColumnName == null || fieldNameToId == null) {
            log.warn("未找到表 {} 的字段映射缓存，无法插入记录", tableName);
            return 0;
        }

        int totalUpserted = 0;

        // 分批处理记录
        for (int i = 0; i < records.size(); i += BATCH_SIZE) {
            int end = Math.min(i + BATCH_SIZE, records.size());
            List<FeishuRecordDto> batch = records.subList(i, end);

            try {
                int batchUpserted = batchUpsertRecordsInternal(tableName, batch, fieldIdToColumnName, fieldNameToId);
                totalUpserted += batchUpserted;
            } catch (Exception e) {
                log.error("批次UPSERT失败 [{}, {}): {}", i, end, e.getMessage());
                throw e;
            }
        }

        return totalUpserted;
    }

    /**
     * 内部批次UPSERT方法
     */
    private int batchUpsertRecordsInternal(String tableName, List<FeishuRecordDto> batch,
                                             Map<String, String> fieldIdToColumnName,
                                             Map<String, String> fieldNameToId) {
        if (batch.isEmpty()) {
            return 0;
        }

        // 获取第一条记录的所有字段名
        Map<String, Object> firstFields = batch.get(0).getFields();
        if (firstFields == null) {
            log.warn("记录没有字段信息");
            return 0;
        }

        // 过滤出有效的字段ID（在映射中存在的）
        List<String> validFieldIds = new ArrayList<>();
        for (String fieldName : firstFields.keySet()) {
            String fieldId = fieldNameToId.get(fieldName);
            if (fieldId != null && fieldIdToColumnName.containsKey(fieldId)) {
                validFieldIds.add(fieldId);
            }
        }

        if (validFieldIds.isEmpty()) {
            log.warn("没有有效的字段可以插入");
            return 0;
        }

        // 构建字段ID到字段名的反向映射
        Map<String, String> fieldIdToName = new HashMap<>();
        for (Map.Entry<String, String> entry : fieldNameToId.entrySet()) {
            fieldIdToName.put(entry.getValue(), entry.getKey());
        }

        // 构建列名列表
        List<String> columnNames = new ArrayList<>();
        for (String fieldId : validFieldIds) {
            columnNames.add(quoteColumnName(fieldIdToColumnName.get(fieldId)));
        }

        // 添加record_id字段（飞书记录ID，作为主键）
        columnNames.add("record_id");

        // 构建UPSERT SQL
        String columns = String.join(", ", columnNames);
        String placeholders = columnNames.stream()
                .map(col -> "?")
                .reduce((a, b) -> a + ", " + b)
                .orElse("");

        // 构建UPDATE SET部分，需要使用转义后的字段名
        String updateSetPart = columnNames.stream()
                .filter(col -> !col.equals("record_id"))
                .map(col -> col + " = EXCLUDED." + col)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");

        String sql = String.format(
                "INSERT INTO %s (%s) VALUES (%s) " +
                        "ON CONFLICT (record_id) DO UPDATE SET " +
                        "%s",
                tableName,
                columns,
                placeholders,
                updateSetPart
        );

        log.debug("UPSERT SQL: {}", sql);

        // 执行批量UPSERT
        int[] results = jdbcTemplate.batchUpdate(sql, new org.springframework.jdbc.core.BatchPreparedStatementSetter() {
            @Override
            public void setValues(java.sql.PreparedStatement ps, int i) throws java.sql.SQLException {
                FeishuRecordDto record = batch.get(i);
                Map<String, Object> fields = record.getFields();

                int paramIndex = 1;
                // 设置字段值
                for (String fieldId : validFieldIds) {
                    String fieldName = fieldIdToName.get(fieldId);
                    Object value = fields.get(fieldName);
                    setParameter(ps, paramIndex, value);
                    paramIndex++;
                }
                // 设置record_id
                ps.setString(paramIndex, record.getRecordId());
            }

            @Override
            public int getBatchSize() {
                return batch.size();
            }
        });

        int successCount = 0;
        for (int result : results) {
            if (result > 0) {
                successCount++;
            }
        }

        log.debug("批次UPSERT完成，计划: {}, 成功: {}", batch.size(), successCount);
        return successCount;
    }

    /**
     * 对字段名进行转义处理
     * PostgreSQL字段名如果包含特殊字符、保留字等，需要用双引号包围
     *
     * @param columnName 字段名
     * @return 转义后的字段名
     */
    private String quoteColumnName(String columnName) {
        if (columnName == null || columnName.isEmpty()) {
            return "\"col_unknown\"";
        }

        // 检查是否需要转义
        boolean needsQuoting = !columnName.matches("^[a-zA-Z_][a-zA-Z0-9_]*$");

        if (needsQuoting) {
            // 转义双引号（字段名中包含的双引号需要加倍）
            String escaped = columnName.replace("\"", "\"\"");
            return "\"" + escaped + "\"";
        }

        return columnName;
    }
}
