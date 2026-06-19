package com.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cs.entity.*;
import com.cs.exception.CommonException;
import com.cs.mapper.*;
import com.cs.param.FeishuDataSyncPageParam;
import com.cs.param.FeishuDataSyncParam;
import com.cs.service.FeishuApiService;
import com.cs.service.FeishuDataSyncIncrementService;
import com.cs.service.FeishuDataSyncService;
import com.cs.service.FeishuRecordSyncService;
import com.cs.vo.FeishuDataSyncIncrementVO;
import com.cs.vo.FeishuDataSyncVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 飞书数据同步任务服务实现（优化版）
 * 参考测试类 testSyncRecordsToDatabase 方法实现
 *
 * @author livepulse
 * @since 2026-05-24
 */
@Slf4j
@Service
public class FeishuDataSyncServiceImpl implements FeishuDataSyncService {

    @Autowired
    private FeishuDataSyncMapper feishuDataSyncMapper;

    @Autowired
    private FeishuDataTableMapper feishuDataTableMapper;

    @Autowired
    private FeishuBitableMapper feishuBitableMapper;

    @Autowired
    private FeishuAppMapper feishuAppMapper;

    @Autowired
    private FeishuRecordSyncService feishuRecordSyncService;

    @Autowired
    private FeishuApiService feishuApiService;

    @Autowired
    private FeishuFieldMapper feishuFieldMapper;

    @Autowired
    private MetaTableMapper metaTableMapper;

    @Autowired
    private MetaTableColumnMapper metaTableColumnMapper;

    @Autowired
    private FeishuSyncLogMapper feishuSyncLogMapper;

    @Autowired
    private FeishuDataSyncIncrementService feishuDataSyncIncrementService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public IPage<FeishuDataSyncVO> pageList(FeishuDataSyncPageParam param) throws CommonException {
        try {
            Page<FeishuDataSync> page = new Page<>(param.getPageNum(), param.getPageSize());

            LambdaQueryWrapper<FeishuDataSync> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FeishuDataSync::getIsEnabled, 1);

            // 查询条件
            if (param.getFeishuDataTableId() != null) {
                queryWrapper.eq(FeishuDataSync::getFeishuDataTableId, param.getFeishuDataTableId());
            }
            if (param.getSyncStatus() != null) {
                queryWrapper.eq(FeishuDataSync::getSyncStatus, param.getSyncStatus());
            }

            // 按创建时间倒序
            queryWrapper.orderByDesc(FeishuDataSync::getCreateTime);

            IPage<FeishuDataSync> pageResult = feishuDataSyncMapper.selectPage(page, queryWrapper);

            // 转换为VO
            IPage<FeishuDataSyncVO> voPage = pageResult.convert(this::convertToVO);

            log.info("查询数据同步任务列表成功，页码: {}, 总记录数: {}", param.getPageNum(), voPage.getTotal());
            return voPage;
        } catch (Exception e) {
            log.error("分页查询数据同步任务列表失败", e);
            throw new CommonException("分页查询数据同步任务列表失败: " + e.getMessage());
        }
    }

    @Override
    public FeishuDataSyncVO getDetailById(Long id) throws CommonException {
        try {
            FeishuDataSync entity = feishuDataSyncMapper.selectById(id);
            if (entity == null) {
                throw new CommonException("数据同步任务不存在");
            }
            return convertToVO(entity);
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("查询数据同步任务详情失败", e);
            throw new CommonException("查询数据同步任务详情失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveOrUpdate(FeishuDataSyncParam param) throws CommonException {
        try {
            // 验证数据表是否存在
            if (param.getFeishuDataTableId() != null) {
                FeishuDataTable dataTable = feishuDataTableMapper.selectById(param.getFeishuDataTableId());
                if (dataTable == null) {
                    throw new CommonException("飞书数据表不存在");
                }
            }

            FeishuDataSync entity = new FeishuDataSync();
            BeanUtils.copyProperties(param, entity);

            // 设置默认值
            if (entity.getIsEnabled() == null) {
                entity.setIsEnabled(1);
            }
            if (entity.getSyncStatus() == null) {
                entity.setSyncStatus("pending");
            }

            FeishuDataSync nameFeishuDataSync = feishuDataSyncMapper.selectOne(new LambdaQueryWrapper<FeishuDataSync>().eq(FeishuDataSync::getSyncName, param.getSyncName()));

            boolean result;
            if (param.getId() != null) {
                // 更新模式
                if (nameFeishuDataSync != null && !nameFeishuDataSync.getId().equals(param.getId())) {
                    throw new CommonException("数据同步任务名称已存在");
                }
                entity.setUpdateTime(LocalDateTime.now());
                result = feishuDataSyncMapper.updateById(entity) > 0;
                log.info("Updated Feishu data sync: {}", param.getId());
            } else {
                // 新增模式
                if (nameFeishuDataSync != null) {
                    throw new CommonException("数据同步任务名称已存在");
                }
                entity.setCreateTime(LocalDateTime.now());
                result = feishuDataSyncMapper.insert(entity) > 0;
                log.info("Created new Feishu data sync: {}", entity.getId());
            }

            // 保存字段信息到 feishu_field 表
            if (param.getFields() != null && !param.getFields().isEmpty()) {
                saveFields(param.getFeishuDataTableId(), param.getFields());
                log.info("Saved {} fields for data table: {}", param.getFields().size(), param.getFeishuDataTableId());

                // 保存元数据到 meta_table 和 meta_table_column 表
                saveMetadata(param.getFeishuDataTableId(), param.getFields());
                log.info("Saved metadata for data table: {}", param.getFeishuDataTableId());
            }

            return result;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("保存或更新数据同步任务失败", e);
            throw new CommonException("保存或更新数据同步任务失败: " + e.getMessage());
        }
    }

    /**
     * 保存字段信息（先删除旧数据，再插入新数据）
     */
    private void saveFields(Long feishuDataTableId, java.util.List<FeishuDataSyncParam.FieldParam> fields) {
        // 1. 删除该数据表的所有旧字段数据
        LambdaQueryWrapper<FeishuField> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(FeishuField::getFeishuDataTableId, feishuDataTableId);
        feishuFieldMapper.delete(deleteWrapper);

        // 2. 批量插入新字段数据
        for (FeishuDataSyncParam.FieldParam fieldItem : fields) {
            FeishuField fieldEntity = new FeishuField();
            fieldEntity.setFeishuDataTableId(feishuDataTableId);
            fieldEntity.setFieldId(fieldItem.getFieldId());
            fieldEntity.setFieldName(fieldItem.getFieldName());
            fieldEntity.setFieldType(fieldItem.getFieldType());
            fieldEntity.setUiType(fieldItem.getUiType());
            fieldEntity.setProperty(fieldItem.getProperty());
            if (fieldItem.getIsRequired() != null) {
                fieldEntity.setIsRequired(fieldItem.getIsRequired());
            } else {
                fieldEntity.setIsRequired(0);
            }
            if (fieldItem.getIsUnique() != null) {
                fieldEntity.setIsUnique(fieldItem.getIsUnique());
            } else {
                fieldEntity.setIsUnique(0);
            }
            if (fieldItem.getIsHidden() != null) {
                fieldEntity.setIsHidden(fieldItem.getIsHidden());
            } else {
                fieldEntity.setIsHidden(0);
            }
            fieldEntity.setDescription(fieldItem.getDescription());
            fieldEntity.setSortOrder(fieldItem.getSortOrder() != null ? fieldItem.getSortOrder() : 0);

            feishuFieldMapper.insert(fieldEntity);
        }
    }

    /**
     * 保存元数据到 meta_table 和 meta_table_column 表
     */
    private void saveMetadata(Long feishuDataTableId, java.util.List<FeishuDataSyncParam.FieldParam> fields) {
        try {
            // 1. 查询数据表信息
            FeishuDataTable dataTable = feishuDataTableMapper.selectById(feishuDataTableId);
            if (dataTable == null) {
                log.warn("Data table not found: {}", feishuDataTableId);
                return;
            }

            // 2. 查询多维表格信息
            FeishuBitable bitable = feishuBitableMapper.selectById(dataTable.getFeishuBitableId());
            if (bitable == null) {
                log.warn("Bitable not found: {}", dataTable.getFeishuBitableId());
                return;
            }

            // 3. 构建元数据表名（格式：feishu_{table_id}，将横杠替换为下划线并转小写）
            String metaTableName = "feishu_" + dataTable.getTableId().replace("-", "_").toLowerCase();

            // 4. 检查 meta_table 是否已存在
            LambdaQueryWrapper<MetaTable> tableQueryWrapper = new LambdaQueryWrapper<>();
            tableQueryWrapper.eq(MetaTable::getTableName, metaTableName);
            MetaTable existingTable = metaTableMapper.selectOne(tableQueryWrapper);

            Long tableId;
            if (existingTable != null) {
                tableId = existingTable.getTableId();
                log.info("Meta table already exists: {}, tableId: {}", metaTableName, tableId);

                // 删除旧的 meta_table_column 记录
                LambdaQueryWrapper<MetaTableColumn> columnDeleteWrapper = new LambdaQueryWrapper<>();
                columnDeleteWrapper.eq(MetaTableColumn::getTableId, tableId);
                metaTableColumnMapper.delete(columnDeleteWrapper);
                log.info("Deleted old meta table columns for: {}", metaTableName);
            } else {
                // 创建新的 meta_table 记录
                MetaTable metaTable = new MetaTable();
                metaTable.setTableName(metaTableName);
                metaTable.setTableAlias(dataTable.getTableName());
                metaTable.setComment(String.format("飞书数据表: %s (多维表格: %s)", dataTable.getTableName(), bitable.getBitableName()));
                metaTable.setType(2); // 2 表示飞书
                metaTable.setCreateTime(LocalDateTime.now());
                metaTable.setUpdateTime(LocalDateTime.now());

                metaTableMapper.insert(metaTable);
                tableId = metaTable.getTableId();
                log.info("Created meta table: {}, tableId: {}", metaTableName, tableId);
            }

            // 5. 创建 meta_table_column 记录
            for (FeishuDataSyncParam.FieldParam fieldParam : fields) {
                MetaTableColumn column = new MetaTableColumn();
                column.setTableId(tableId);
                column.setTableColumnName(fieldParam.getFieldName());
                column.setTableColumnAlias(fieldParam.getFieldName());
                column.setComment(String.format("飞书字段: %s (ID: %s)", fieldParam.getFieldName(), fieldParam.getFieldId()));
                column.setIsPk(fieldParam.getIsUnique() != null && fieldParam.getIsUnique() == 1 ? 1 : 0);
                column.setDataType(getDataType(fieldParam.getFieldType()));
                column.setShortDataType(getShortDataType(fieldParam.getFieldType()));
                column.setDataTypeName(fieldParam.getFieldType());

                metaTableColumnMapper.insert(column);
                log.info("Created meta table column: {}.{}", metaTableName, fieldParam.getFieldName());
            }

            log.info("Successfully saved metadata for table: {}", metaTableName);
        } catch (Exception e) {
            log.error("保存元数据失败", e);
            // 不抛出异常，避免影响主流程
        }
    }

    /**
     * 根据字段类型获取数据类型代码
     */
    private Integer getDataType(String fieldType) {
        if (fieldType == null) {
            return 1; // 默认字符型
        }
        // 飞书字段类型映射：1: text, 2: number, 3: singleSelect, 4: multiSelect,
        // 5: dateTime, 11: phone, 15: url, 17: user, 18: group, 19: attachment, 23: lookup
        switch (fieldType) {
            case "1": // text
            case "15": // url
                return 1; // 字符型
            case "2": // number
                return 3; // 长整数
            case "5": // dateTime
                return 7; // 时间戳
            case "11": // phone
                return 1; // 字符型
            case "17": // user
            case "18": // group
            case "19": // attachment
            case "23": // lookup
                return 8; // JSON
            case "3": // singleSelect
            case "4": // multiSelect
                return 1; // 字符型
            default:
                return 1; // 默认字符型
        }
    }

    /**
     * 根据字段类型获取短数据类型代码
     */
    private Integer getShortDataType(String fieldType) {
        if (fieldType == null) {
            return 1; // 默认字符型
        }
        switch (fieldType) {
            case "1": // text
            case "15": // url
                return 1; // 字符型
            case "2": // number
                return 2; // 长整数
            case "5": // dateTime
                return 5; // 时间戳
            case "11": // phone
                return 1; // 字符型
            case "17": // user
            case "18": // group
            case "19": // attachment
            case "23": // lookup
                return 6; // JSON
            case "3": // singleSelect
            case "4": // multiSelect
                return 1; // 字符型
            default:
                return 1; // 默认字符型
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteById(Long id) throws CommonException {
        try {
            boolean result = feishuDataSyncMapper.deleteById(id) > 0;
            if (!result) {
                throw new CommonException("数据同步任务不存在");
            }
            log.info("Deleted Feishu data sync: {}", id);
            return true;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("删除数据同步任务失败", e);
            throw new CommonException("删除数据同步任务失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> executeSync(Long id) throws CommonException {
        long startTime = System.currentTimeMillis();
        LocalDateTime syncStartTime = LocalDateTime.now();
        FeishuSyncLog syncLog = null;

        try {
            FeishuDataSync entity = feishuDataSyncMapper.selectById(id);
            if (entity == null) {
                throw new CommonException("数据同步任务不存在");
            }

            if (entity.getIsEnabled() == null || entity.getIsEnabled() == 0) {
                throw new CommonException("任务未启用，无法执行同步");
            }

            // 查询数据表信息
            FeishuDataTable dataTable = feishuDataTableMapper.selectById(entity.getFeishuDataTableId());
            if (dataTable == null) {
                throw new CommonException("飞书数据表不存在");
            }

            log.info("开始执行数据同步任务: taskId={}, dataTableId={}", id, entity.getFeishuDataTableId());

            // 创建同步日志记录（初始状态）
            syncLog = new FeishuSyncLog();
            syncLog.setFeishuDataSyncId(id);
            syncLog.setSyncType(entity.getSyncType());
            syncLog.setSyncDirection(entity.getSyncDirection());
            syncLog.setSyncStatus("processing");
            syncLog.setStartTime(syncStartTime);
            syncLog.setRecordCount(0);
            syncLog.setSuccessCount(0);
            syncLog.setFailedCount(0);
            syncLog.setCreateTime(LocalDateTime.now());
            feishuSyncLogMapper.insert(syncLog);
            log.info("创建同步日志记录: logId={}", syncLog.getId());

            // 更新同步状态为运行中
            FeishuDataSync updateEntity = new FeishuDataSync();
            updateEntity.setId(id);
            updateEntity.setSyncStatus("running");
            updateEntity.setUpdateTime(LocalDateTime.now());
            feishuDataSyncMapper.updateById(updateEntity);

            // 保存原有的累计同步数据，用于后续更新
            Long originalSyncedCount = entity.getSyncedCount();
            if (originalSyncedCount == null) {
                originalSyncedCount = 0L;
            }
            log.info("原有累计同步数据: {}, 任务ID: {}", originalSyncedCount, id);

            // 判断是否为增量同步 根据数据表feishu_data_sync_increment是否有数据判断
            boolean isIncrementalSync = false;
            List<FeishuDataSyncIncrementVO> feishuDataSyncIncrementVOList = feishuDataSyncIncrementService.getListBySyncId(id);
            if (feishuDataSyncIncrementVOList != null && feishuDataSyncIncrementVOList.size() > 0) {
                isIncrementalSync = true;
            }
            log.info("同步类型: {}, 任务ID: {}", isIncrementalSync ? "增量同步" : "全量同步", id);

            // 执行同步
            Map<String, Object> syncResult;
            if (isIncrementalSync) {
                // 增量同步：获取增量字段配置并执行增量同步
                log.info("执行增量同步，任务ID: {}", id);
                syncResult = executeIncrementalSync(dataTable, id);
            } else {
                // 全量同步：删除表重建
                log.info("执行全量同步，任务ID: {}", id);
                syncResult = executeSyncInternal(dataTable);
            }

            // 更新同步状态
            if ("success".equals(syncResult.get("status"))) {
                // 创建新的updateEntity用于最终更新，避免对象重用导致的问题
                FeishuDataSync finalUpdateEntity = new FeishuDataSync();
                finalUpdateEntity.setId(id);
                finalUpdateEntity.setSyncStatus("success");
                finalUpdateEntity.setLastSyncTime(LocalDateTime.now());
                finalUpdateEntity.setUpdateTime(LocalDateTime.now());

                // 更新已同步数量：区分增量同步和全量同步
                Object successRecords = syncResult.get("successRecords");
                if (successRecords != null) {
                    long currentSuccessRecords = successRecords instanceof Number
                        ? ((Number) successRecords).longValue()
                        : 0L;

                    long newSyncedCount;
                    if (isIncrementalSync) {
                        // 增量同步：原有累计 + 本次增量
                        newSyncedCount = originalSyncedCount + currentSuccessRecords;
                        log.info("增量同步累计更新: 原有{} + 本次{} = 新累计{}",
                            originalSyncedCount, currentSuccessRecords, newSyncedCount);
                    } else {
                        // 全量同步：直接使用本次同步数量
                        newSyncedCount = currentSuccessRecords;
                        log.info("全量同步累计更新: 本次{} = 新累计{}",
                            currentSuccessRecords, newSyncedCount);
                    }

                    finalUpdateEntity.setSyncedCount(newSyncedCount);
                    log.info("准备更新累计同步数据: taskId={}, newSyncedCount={}", id, newSyncedCount);
                }

                // 执行最终更新
                int updatedRows = feishuDataSyncMapper.updateById(finalUpdateEntity);
                log.info("累计同步数据更新结果: taskId={}, updatedRows={}, syncedCount={}",
                    id, updatedRows, finalUpdateEntity.getSyncedCount());
            } else {
                // 失败时只更新状态，不更新累计数据
                FeishuDataSync failUpdateEntity = new FeishuDataSync();
                failUpdateEntity.setId(id);
                failUpdateEntity.setSyncStatus("failed");
                failUpdateEntity.setUpdateTime(LocalDateTime.now());
                feishuDataSyncMapper.updateById(failUpdateEntity);

                // 失败时也记录日志，便于排查
                log.warn("同步失败，任务ID: {}, 保持原有累计数据: {}", id, originalSyncedCount);
            }

            // 更新同步日志
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            syncLog.setEndTime(LocalDateTime.now());
            syncLog.setSyncStatus((String) syncResult.get("status"));
            syncLog.setDurationMs(duration);

            // 设置记录数
            Object totalRecords = syncResult.get("totalRecords");
            Object successRecords = syncResult.get("successRecords");
            Object failedRecords = syncResult.get("failedRecords");

            syncLog.setRecordCount(totalRecords != null ? ((Number) totalRecords).intValue() : 0);
            syncLog.setSuccessCount(successRecords != null ? ((Number) successRecords).intValue() : 0);
            syncLog.setFailedCount(failedRecords != null ? ((Number) failedRecords).intValue() : 0);

            // 如果有错误信息，记录错误消息
            if (!"success".equals(syncResult.get("status"))) {
                Object error = syncResult.get("error");
                if (error != null) {
                    syncLog.setErrorMessage(String.valueOf(error));
                }
            }

            // 使用try-catch处理可能的MyBatis-Plus拦截器错误
            try {
                feishuSyncLogMapper.updateById(syncLog);
            } catch (Exception e) {
                log.warn("MyBatis-Plus更新同步日志失败，使用JdbcTemplate直接更新: {}", e.getMessage());
                // 使用JdbcTemplate直接执行SQL更新
                updateSyncLogDirectly(syncLog);
            }
            log.info("更新同步日志: logId={}, status={}, duration={}ms", syncLog.getId(), syncLog.getSyncStatus(), duration);

            // 添加任务信息
            syncResult.put("taskId", id);
            syncResult.put("taskName", entity.getSyncName());
            syncResult.put("logId", syncLog.getId());

            log.info("数据同步任务执行成功: taskId={}, result={}", id, syncResult);
            return syncResult;
        } catch (CommonException e) {
            // 更新同步状态为失败
            updateSyncStatus(id, "failed");

            // 更新同步日志为失败状态
            if (syncLog != null) {
                long endTime = System.currentTimeMillis();
                syncLog.setEndTime(LocalDateTime.now());
                syncLog.setSyncStatus("failed");
                syncLog.setDurationMs(endTime - startTime);
                syncLog.setErrorMessage(e.getMessage());
                // 使用try-catch处理可能的MyBatis-Plus拦截器错误
                try {
                    feishuSyncLogMapper.updateById(syncLog);
                } catch (Exception updateException) {
                    log.warn("MyBatis-Plus更新同步日志失败，使用JdbcTemplate直接更新: {}", updateException.getMessage());
                    updateSyncLogDirectly(syncLog);
                }
            }

            throw e;
        } catch (Exception e) {
            log.error("执行数据同步任务失败", e);
            updateSyncStatus(id, "failed");

            // 更新同步日志为失败状态
            if (syncLog != null) {
                long endTime = System.currentTimeMillis();
                syncLog.setEndTime(LocalDateTime.now());
                syncLog.setSyncStatus("failed");
                syncLog.setDurationMs(endTime - startTime);
                syncLog.setErrorMessage(e.getMessage());
                // 使用try-catch处理可能的MyBatis-Plus拦截器错误
                try {
                    feishuSyncLogMapper.updateById(syncLog);
                } catch (Exception updateException) {
                    log.warn("MyBatis-Plus更新同步日志失败，使用JdbcTemplate直接更新: {}", updateException.getMessage());
                    updateSyncLogDirectly(syncLog);
                }
            }

            throw new CommonException("执行数据同步任务失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> executeSyncByTable(Long feishuDataTableId) throws CommonException {
        try {
            // 查询数据表信息
            FeishuDataTable dataTable = feishuDataTableMapper.selectById(feishuDataTableId);
            if (dataTable == null) {
                throw new CommonException("飞书数据表不存在");
            }

            log.info("开始执行数据同步: feishuDataTableId={}, tableId={}", feishuDataTableId, dataTable.getTableId());

            // 执行同步（参考测试类实现）
            Map<String, Object> syncResult = executeSyncInternal(dataTable);

            // 添加数据表信息
            syncResult.put("feishuDataTableId", feishuDataTableId);
            syncResult.put("tableName", dataTable.getTableName());
            syncResult.put("tableId", dataTable.getTableId());

            log.info("数据同步执行成功: feishuDataTableId={}, result={}", feishuDataTableId, syncResult);
            return syncResult;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("执行数据同步失败", e);
            throw new CommonException("执行数据同步失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean toggleEnabled(Long id) throws CommonException {
        try {
            FeishuDataSync entity = feishuDataSyncMapper.selectById(id);
            if (entity == null) {
                throw new CommonException("数据同步任务不存在");
            }

            Integer currentStatus = entity.getIsEnabled();
            Integer newStatus = (currentStatus == null || currentStatus == 0) ? 1 : 0;

            entity.setIsEnabled(newStatus);
            entity.setUpdateTime(LocalDateTime.now());

            // 更新同步状态
            if (newStatus == 1) {
                entity.setSyncStatus("pending");
            } else {
                entity.setSyncStatus("disabled");
            }

            boolean result = feishuDataSyncMapper.updateById(entity) > 0;

            log.info("{}数据同步任务: {}", newStatus == 1 ? "启用" : "禁用", id);
            return true;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("切换数据同步任务启用状态失败", e);
            throw new CommonException("切换数据同步任务启用状态失败: " + e.getMessage());
        }
    }

    /**
     * 内部同步实现（参考测试类 testSyncRecordsToDatabase）
     */
    private Map<String, Object> executeSyncInternal(FeishuDataTable dataTable) throws CommonException {
        long startTime = System.currentTimeMillis();
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 获取应用和访问令牌
            FeishuBitable bitable = feishuBitableMapper.selectById(dataTable.getFeishuBitableId());
            if (bitable == null) {
                throw new CommonException("多维表格配置不存在");
            }

            FeishuApp app = feishuAppMapper.selectById(bitable.getFeishuAppId());
            if (app == null) {
                throw new CommonException("飞书应用配置不存在");
            }

            String accessToken = feishuApiService.getTenantAccessToken(app.getAppId(), app.getAppSecret());

            log.info("准备同步数据表: tableId={}, tableName={}", dataTable.getTableId(), dataTable.getTableName());

            // 2. 创建表（参考测试类：先删除旧表，再创建新表）
            String pgTableName = "feishu_" + dataTable.getTableId().replace("-", "_").toLowerCase();
            log.info("目标PostgreSQL表名: {}", pgTableName);

            // 删除旧表（如果存在）
            try {
                feishuRecordSyncService.dropTableIfExists(pgTableName);
                log.info("已删除旧表: {}", pgTableName);
            } catch (Exception e) {
                log.info("删除旧表时出现异常（可能不存在）: {}", e.getMessage());
            }

            // 创建新表
            Map<String, Object> createResult = feishuRecordSyncService.createTableFromFeishu(
                    accessToken,
                    bitable.getAppToken(),
                    dataTable.getTableId()
            );

            log.info("创建表结果: tableName={}, fieldCount={}, status={}",
                    createResult.get("tableName"),
                    createResult.get("fieldCount"),
                    createResult.get("status"));

            // 3. 同步记录到数据库
            Map<String, Object> syncResult = feishuRecordSyncService.syncRecordsToDatabase(
                    accessToken,
                    bitable.getAppToken(),
                    dataTable.getTableId()
            );

            long endTime = System.currentTimeMillis();
            long duration = (endTime - startTime) / 1000;

            // 汇总结果
            result.put("pgTableName", pgTableName);
            result.put("tableName", syncResult.get("tableName"));
            result.put("totalRecords", syncResult.get("totalRecords"));
            result.put("successRecords", syncResult.get("successRecords"));
            result.put("failedRecords", syncResult.get("failedRecords"));
            result.put("duration", duration);
            result.put("status", syncResult.get("status"));

            log.info("同步完成: pgTableName={}, 总记录数={}, 成功={}, 失败={}, 耗时={}秒",
                    pgTableName,
                    syncResult.get("totalRecords"),
                    syncResult.get("successRecords"),
                    syncResult.get("failedRecords"),
                    duration);

            return result;

        } catch (Exception e) {
            log.error("执行数据同步失败", e);
            result.put("status", "failed");
            result.put("error", e.getMessage());
            throw new CommonException("执行数据同步失败: " + e.getMessage(), e);
        }
    }

    /**
     * 更新同步状态
     */
    private void updateSyncStatus(Long id, String status) {
        try {
            FeishuDataSync entity = new FeishuDataSync();
            entity.setId(id);
            entity.setSyncStatus(status);
            entity.setUpdateTime(LocalDateTime.now());
            feishuDataSyncMapper.updateById(entity);
        } catch (Exception ignored) {
            log.warn("更新同步状态失败: taskId={}, status={}", id, status);
        }
    }

    /**
     * 直接使用JdbcTemplate更新同步日志（避免MyBatis-Plus拦截器问题）
     */
    private void updateSyncLogDirectly(FeishuSyncLog syncLog) {
        try {
            StringBuilder sql = new StringBuilder("UPDATE feishu_sync_log SET ");

            if (syncLog.getEndTime() != null) {
                sql.append("end_time = '").append(syncLog.getEndTime()).append("', ");
            }
            if (syncLog.getSyncStatus() != null) {
                sql.append("sync_status = '").append(syncLog.getSyncStatus()).append("', ");
            }
            if (syncLog.getDurationMs() != null) {
                sql.append("duration_ms = ").append(syncLog.getDurationMs()).append(", ");
            }
            if (syncLog.getRecordCount() != null) {
                sql.append("record_count = ").append(syncLog.getRecordCount()).append(", ");
            }
            if (syncLog.getSuccessCount() != null) {
                sql.append("success_count = ").append(syncLog.getSuccessCount()).append(", ");
            }
            if (syncLog.getFailedCount() != null) {
                sql.append("failed_count = ").append(syncLog.getFailedCount()).append(", ");
            }
            if (syncLog.getErrorMessage() != null) {
                sql.append("error_message = '").append(syncLog.getErrorMessage().replace("'", "''")).append("', ");
            }

            // 移除最后的逗号和空格
            String sqlStr = sql.toString();
            if (sqlStr.endsWith(", ")) {
                sqlStr = sqlStr.substring(0, sqlStr.length() - 2);
            }

            sqlStr += " WHERE id = " + syncLog.getId();

            int rows = jdbcTemplate.update(sqlStr);
            log.debug("直接更新同步日志: logId={}, 影响行数={}", syncLog.getId(), rows);
        } catch (Exception e) {
            log.error("直接更新同步日志失败: logId={}", syncLog.getId(), e);
        }
    }

    /**
     * 执行增量同步
     */
    private Map<String, Object> executeIncrementalSync(FeishuDataTable dataTable, Long syncTaskId) throws CommonException {
        long startTime = System.currentTimeMillis();
        Map<String, Object> result = new HashMap<>();

        try {
            log.info("开始执行增量同步，dataTable: {}, syncTaskId: {}", dataTable.getTableId(), syncTaskId);

            // 1. 获取应用和访问令牌
            FeishuBitable bitable = feishuBitableMapper.selectById(dataTable.getFeishuBitableId());
            if (bitable == null) {
                throw new CommonException("多维表格配置不存在");
            }

            FeishuApp app = feishuAppMapper.selectById(bitable.getFeishuAppId());
            if (app == null) {
                throw new CommonException("飞书应用配置不存在");
            }

            String accessToken = feishuApiService.getTenantAccessToken(app.getAppId(), app.getAppSecret());

            // 2. 获取增量字段配置
            java.util.List<FeishuDataSyncIncrementVO> incrementFields =
                    feishuDataSyncIncrementService.getListBySyncId(syncTaskId);

            if (incrementFields == null || incrementFields.isEmpty()) {
                log.warn("增量同步未配置增量字段，执行全量同步");
                return executeSyncInternal(dataTable);
            }

            // 提取字段ID列表
            java.util.List<String> incrementFieldIds = new java.util.ArrayList<>();
            for (FeishuDataSyncIncrementVO incrementField : incrementFields) {
                incrementFieldIds.add(incrementField.getIncreField());
            }

            log.info("增量字段配置: {}", incrementFieldIds);

            // 3. 检查目标表是否存在
            String pgTableName = "feishu_" + dataTable.getTableId().replace("-", "_").toLowerCase();

            if (!feishuRecordSyncService.tableExists(pgTableName)) {
                log.info("目标表不存在，首次创建表: {}", pgTableName);
                // 首次同步，需要创建表
                Map<String, Object> createResult = feishuRecordSyncService.createTableFromFeishu(
                        accessToken,
                        bitable.getAppToken(),
                        dataTable.getTableId()
                );
                log.info("创建表结果: {}", createResult);
            } else {
                // 表已存在，更新表结构（ALTER TABLE）
                log.info("目标表已存在，更新表结构: {}", pgTableName);
                Map<String, Object> updateResult = feishuRecordSyncService.updateTableStructure(
                        accessToken,
                        bitable.getAppToken(),
                        dataTable.getTableId(),
                        pgTableName
                );
                log.info("表结构更新结果: {}", updateResult);
            }

            // 4. 获取最后同步时间
            String lastSyncTime = null;
            if (incrementFields.size() > 0) {
                // 使用第一个增量字段获取最后同步时间
                String fieldName = incrementFields.get(0).getIncreFieldName();
                lastSyncTime = feishuRecordSyncService.getLastSyncTime(pgTableName, fieldName);
                log.info("最后同步时间: {}, 字段: {}", lastSyncTime, fieldName);
            }

            // 5. 执行增量同步
            Map<String, Object> syncResult = feishuRecordSyncService.syncIncrementalRecords(
                    accessToken,
                    bitable.getAppToken(),
                    dataTable.getTableId(),
                    incrementFieldIds,
                    lastSyncTime
            );

            long endTime = System.currentTimeMillis();
            long duration = (endTime - startTime) / 1000;

            // 汇总结果
            result.put("pgTableName", pgTableName);
            result.put("syncType", "incremental");
            result.put("incrementFields", incrementFieldIds);
            result.put("lastSyncTime", lastSyncTime);
            result.put("tableName", syncResult.get("tableName"));
            result.put("totalRecords", syncResult.get("totalRecords"));
            result.put("successRecords", syncResult.get("successRecords"));
            result.put("failedRecords", syncResult.get("failedRecords"));
            result.put("duration", duration);
            result.put("status", syncResult.get("status"));

            log.info("增量同步完成: pgTableName={}, 总记录数={}, 成功={}, 失败={}, 耗时={}秒",
                    pgTableName,
                    syncResult.get("totalRecords"),
                    syncResult.get("successRecords"),
                    syncResult.get("failedRecords"),
                    duration);

            return result;

        } catch (Exception e) {
            log.error("执行增量同步失败", e);
            result.put("status", "failed");
            result.put("error", e.getMessage());
            throw new CommonException("执行增量同步失败: " + e.getMessage(), e);
        }
    }

    /**
     * 转换为VO对象
     */
    private FeishuDataSyncVO convertToVO(FeishuDataSync entity) {
        FeishuDataSyncVO vo = new FeishuDataSyncVO();
        BeanUtils.copyProperties(entity, vo);

        // 查询数据表名称
        if (entity.getFeishuDataTableId() != null) {
            FeishuDataTable dataTable = feishuDataTableMapper.selectById(entity.getFeishuDataTableId());
            if (dataTable != null) {
                vo.setTableName(dataTable.getTableName());
            }
        }

        // 确保 syncedCount 有默认值
        if (vo.getSyncedCount() == null) {
            vo.setSyncedCount(0L);
        }

        // 设置增量同步标志
        if (entity.getIncrementalSync() != null) {
            vo.setIncrementalSync(entity.getIncrementalSync() == 1);
        }

        // 查询增量字段配置
        if (entity.getId() != null) {
            try {
                java.util.List<FeishuDataSyncIncrementVO> incrementFields =
                    feishuDataSyncIncrementService.getListBySyncId(entity.getId());
                if (incrementFields != null && !incrementFields.isEmpty()) {
                    java.util.List<String> fieldIds = new java.util.ArrayList<>();
                    for (FeishuDataSyncIncrementVO incrementField : incrementFields) {
                        fieldIds.add(incrementField.getIncreField());
                    }
                    vo.setIncrementFields(fieldIds);
                    // 如果没有设置incrementalSync，但有增量字段，则自动设置为true
                    if (vo.getIncrementalSync() == null) {
                        vo.setIncrementalSync(true);
                    }
                    // 保持兼容性，如果entity中没有incrementalField，从增量字段列表中取第一个
                    if (entity.getIncrementalField() == null && !fieldIds.isEmpty()) {
                        vo.setIncrementalField(fieldIds.get(0));
                    }
                }
            } catch (Exception e) {
                log.warn("查询增量字段配置失败: {}", e.getMessage());
            }
        }

        return vo;
    }
}
