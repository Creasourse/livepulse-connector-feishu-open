package com.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cs.dto.FeishuApiResponse;
import com.cs.dto.FeishuFieldDto;
import com.cs.dto.FeishuFieldListResponse;
import com.cs.dto.FeishuTableDto;
import com.cs.dto.FeishuTableListResponse;
import com.cs.entity.FeishuApp;
import com.cs.entity.FeishuBitable;
import com.cs.entity.FeishuDataTable;
import com.cs.entity.FeishuField;
import com.cs.exception.CommonException;
import com.cs.mapper.FeishuAppMapper;
import com.cs.mapper.FeishuBitableMapper;
import com.cs.mapper.FeishuDataTableMapper;
import com.cs.mapper.FeishuFieldMapper;
import com.cs.service.FeishuApiService;
import com.cs.service.FeishuTableService;
import com.cs.vo.FeishuDataTableVO;
import com.cs.vo.FeishuFieldVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 飞书数据表服务实现
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Slf4j
@Service
public class FeishuTableServiceImpl implements FeishuTableService {

    @Autowired
    private FeishuDataTableMapper feishuDataTableMapper;

    @Autowired
    private FeishuFieldMapper feishuFieldMapper;

    @Autowired
    private FeishuApiService feishuApiService;

    @Autowired
    private FeishuAppMapper feishuAppMapper;

    @Autowired
    private FeishuBitableMapper feishuBitableMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer syncTableList(Long feishuBitableId) throws CommonException {
        try {
            // 1. 获取多维表格配置
            FeishuBitable bitableConfig = feishuBitableMapper.selectById(feishuBitableId);
            if (bitableConfig == null) {
                throw new CommonException("多维表格配置不存在");
            }

            // 2. 获取飞书应用配置
            FeishuApp appConfig = feishuAppMapper.selectById(bitableConfig.getFeishuAppId());
            if (appConfig == null) {
                throw new CommonException("飞书应用配置不存在");
            }

            // 3. 获取租户访问令牌
            String accessToken = feishuApiService.getTenantAccessToken(appConfig.getAppId(), appConfig.getAppSecret());

            // 4. 调用飞书API获取数据表列表（支持分页）
            int syncCount = 0;
            String pageToken = null;
            Integer pageSize = 100; // 使用最大页面大小以提高效率

            do {
                FeishuApiResponse<FeishuTableListResponse> response = feishuApiService.getTableList(
                        accessToken, bitableConfig.getAppToken(), pageSize, pageToken);

                if (response.getCode() != 0) {
                    throw new CommonException("获取数据表列表失败: " + response.getMsg());
                }

                FeishuTableListResponse tableListResponse = response.getData();
                if (tableListResponse == null || tableListResponse.getItems() == null) {
                    break;
                }

                // 5. 同步数据表信息
                for (FeishuTableDto tableDto : tableListResponse.getItems()) {
                    // 检查是否已存在
                    LambdaQueryWrapper<FeishuDataTable> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.eq(FeishuDataTable::getFeishuBitableId, feishuBitableId)
                            .eq(FeishuDataTable::getTableId, tableDto.getTableId());

                    FeishuDataTable existingTable = feishuDataTableMapper.selectOne(queryWrapper);

                    if (existingTable == null) {
                        // 新增
                        FeishuDataTable dataTable = new FeishuDataTable();
                        dataTable.setFeishuBitableId(feishuBitableId);
                        dataTable.setTableId(tableDto.getTableId());
                        dataTable.setTableName(tableDto.getName());
                        dataTable.setTableType("bitable");
                        dataTable.setFieldCount(tableDto.getFieldCount());
                        dataTable.setRevision(tableDto.getRevision());
                        dataTable.setDefaultViewId(tableDto.getDefaultViewId());
                        dataTable.setIsEnabled(1);

                        feishuDataTableMapper.insert(dataTable);
                        syncCount++;
                        log.info("Created new data table: {}", tableDto.getTableId());
                    } else {
                        // 更新
                        existingTable.setTableName(tableDto.getName());
                        existingTable.setFieldCount(tableDto.getFieldCount());
                        existingTable.setRevision(tableDto.getRevision());
                        existingTable.setDefaultViewId(tableDto.getDefaultViewId());

                        feishuDataTableMapper.updateById(existingTable);
                        syncCount++;
                        log.info("Updated data table: {}", tableDto.getTableId());
                    }
                }

                // 检查是否还有更多数据
                pageToken = tableListResponse.getPageToken();
                Boolean hasMore = tableListResponse.getHasMore();
                if (hasMore == null || !hasMore) {
                    break;
                }

            } while (pageToken != null);

            // 更新多维表格的同步时间
            bitableConfig.setSyncStatus("success");
            bitableConfig.setLastSyncTime(java.time.LocalDateTime.now());
            feishuBitableMapper.updateById(bitableConfig);

            log.info("Synced {} data tables for bitable: {}", syncCount, feishuBitableId);
            return syncCount;
        } catch (CommonException e) {
            // 更新同步状态为失败
            try {
                FeishuBitable bitableConfig = feishuBitableMapper.selectById(feishuBitableId);
                if (bitableConfig != null) {
                    bitableConfig.setSyncStatus("failed");
                    feishuBitableMapper.updateById(bitableConfig);
                }
            } catch (Exception ignored) {
            }
            throw e;
        } catch (Exception e) {
            log.error("同步数据表列表失败", e);
            throw new CommonException("同步数据表列表失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer syncFieldList(Long feishuDataTableId) throws CommonException {
        try {
            // 1. 获取数据表配置
            FeishuDataTable dataTable = feishuDataTableMapper.selectById(feishuDataTableId);
            if (dataTable == null) {
                throw new CommonException("数据表不存在");
            }

            // 2. 获取多维表格配置
            FeishuBitable bitableConfig = feishuBitableMapper.selectById(dataTable.getFeishuBitableId());
            if (bitableConfig == null) {
                throw new CommonException("多维表格配置不存在");
            }

            // 3. 获取飞书应用配置
            FeishuApp appConfig = feishuAppMapper.selectById(bitableConfig.getFeishuAppId());
            if (appConfig == null) {
                throw new CommonException("飞书应用配置不存在");
            }

            // 4. 获取租户访问令牌
            String accessToken = feishuApiService.getTenantAccessToken(appConfig.getAppId(), appConfig.getAppSecret());

            // 5. 调用飞书API获取字段列表（支持分页）
            int syncCount = 0;
            int totalFieldCount = 0;
            String pageToken = null;
            Integer pageSize = 100; // 使用最大页面大小以提高效率
            int sortOrder = 1;

            do {
                FeishuApiResponse<FeishuFieldListResponse> response = feishuApiService.getFieldList(
                        accessToken, bitableConfig.getAppToken(), dataTable.getTableId(), pageSize, pageToken);

                if (response.getCode() != 0) {
                    throw new CommonException("获取字段列表失败: " + response.getMsg());
                }

                FeishuFieldListResponse fieldListResponse = response.getData();
                if (fieldListResponse == null || fieldListResponse.getItems() == null) {
                    break;
                }

                // 6. 同步字段信息
                for (FeishuFieldDto fieldDto : fieldListResponse.getItems()) {
                    // 检查是否已存在
                    LambdaQueryWrapper<FeishuField> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.eq(FeishuField::getFeishuDataTableId, feishuDataTableId)
                            .eq(FeishuField::getFieldId, fieldDto.getFieldId());

                    FeishuField existingField = feishuFieldMapper.selectOne(queryWrapper);

                    String propertyJson = null;
                    if (fieldDto.getProperty() != null) {
                        try {
                            propertyJson = objectMapper.writeValueAsString(fieldDto.getProperty());
                        } catch (Exception e) {
                            log.warn("Failed to serialize field property for field: {}", fieldDto.getFieldId(), e);
                        }
                    }

                    if (existingField == null) {
                        // 新增
                        FeishuField field = new FeishuField();
                        field.setFeishuDataTableId(feishuDataTableId);
                        field.setFieldId(fieldDto.getFieldId());
                        field.setFieldName(fieldDto.getFieldName());
                        field.setFieldType(getFieldType(fieldDto.getUiType()));
                        field.setProperty(propertyJson);
                        if (fieldDto.getIsRequired() != null ) {
                            field.setIsUnique(fieldDto.getIsRequired());
                        } else {
                            field.setIsUnique(0);
                        }
                        if (fieldDto.getIsRequired() != null ) {
                            field.setIsRequired(fieldDto.getIsRequired());
                        } else {
                            field.setIsRequired(0);
                        }
                        field.setDescription(fieldDto.getDescription());
                        field.setSortOrder(sortOrder++);

                        feishuFieldMapper.insert(field);
                        syncCount++;
                        log.info("Created new field: {}", fieldDto.getFieldId());
                    } else {
                        // 更新
                        existingField.setFieldName(fieldDto.getFieldName());
                        existingField.setFieldType(getFieldType(fieldDto.getUiType()));
                        existingField.setProperty(propertyJson);
                        if (fieldDto.getIsRequired() != null ) {
                            existingField.setIsRequired(fieldDto.getIsRequired());
                        }
                        existingField.setDescription(fieldDto.getDescription());
                        existingField.setSortOrder(sortOrder++);

                        feishuFieldMapper.updateById(existingField);
                        syncCount++;
                        log.info("Updated field: {}", fieldDto.getFieldId());
                    }

                    totalFieldCount++;
                }

                // 检查是否还有更多数据
                pageToken = fieldListResponse.getPageToken();
                Boolean hasMore = fieldListResponse.getHasMore();
                if (hasMore == null || !hasMore) {
                    break;
                }

            } while (pageToken != null);

            // 更新数据表的字段数量
            dataTable.setFieldCount(totalFieldCount);
            feishuDataTableMapper.updateById(dataTable);

            log.info("Synced {} fields for data table: {}", syncCount, feishuDataTableId);
            return syncCount;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("同步字段列表失败", e);
            throw new CommonException("同步字段列表失败: " + e.getMessage());
        }
    }

    @Override
    public List<FeishuDataTableVO> listByBitableId(Long feishuBitableId) throws CommonException {
        try {
            LambdaQueryWrapper<FeishuDataTable> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FeishuDataTable::getFeishuBitableId, feishuBitableId)
                    .orderByAsc(FeishuDataTable::getId);

            List<FeishuDataTable> dataTables = feishuDataTableMapper.selectList(queryWrapper);

            return dataTables.stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("查询数据表列表失败", e);
            throw new CommonException("查询数据表列表失败: " + e.getMessage());
        }
    }

    @Override
    public List<FeishuFieldVO> listFields(Long feishuDataTableId) throws CommonException {
        try {
            LambdaQueryWrapper<FeishuField> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FeishuField::getFeishuDataTableId, feishuDataTableId)
                    .orderByAsc(FeishuField::getSortOrder);

            List<FeishuField> fields = feishuFieldMapper.selectList(queryWrapper);

            return fields.stream()
                    .map(this::convertFieldToVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("查询字段列表失败", e);
            throw new CommonException("查询字段列表失败: " + e.getMessage());
        }
    }

    @Override
    public FeishuDataTableVO getDetailById(Long id) throws CommonException {
        try {
            FeishuDataTable dataTable = feishuDataTableMapper.selectById(id);
            if (dataTable == null) {
                throw new CommonException("数据表不存在");
            }

            FeishuDataTableVO vo = convertToVO(dataTable);

            // 加载字段列表
            vo.setFields(listFields(id));

            return vo;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("查询数据表详情失败", e);
            throw new CommonException("查询数据表详情失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteTable(Long id) throws CommonException {
        try {
            boolean result = feishuDataTableMapper.deleteById(id) > 0;
            if (!result) {
                throw new CommonException("数据表不存在");
            }

            // 删除关联的字段（级联删除会自动处理）
            log.info("Deleted data table: {}", id);
            return true;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("删除数据表失败", e);
            throw new CommonException("删除数据表失败: " + e.getMessage());
        }
    }

    // ========== 私有方法 ==========

    private FeishuDataTableVO convertToVO(FeishuDataTable entity) {
        FeishuDataTableVO vo = new FeishuDataTableVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private FeishuFieldVO convertFieldToVO(FeishuField entity) {
        FeishuFieldVO vo = new FeishuFieldVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    /**
     * 根据飞书UI类型转换为系统字段类型
     * 飞书官方API文档: https://open.feishu.cn/document/server-docs/docs/bitable-v1/app-table-field/list
     */
    private String getFieldType(String uiType) {
        if (uiType == null) {
            return "Text";
        }

        switch (uiType) {
            // 文本类型
            case "Text":
            case "Url":
            case "Email":
            case "Phone":
            case "Barcode":
                return "Text";

            // 数字类型
            case "Number":
            case "Currency":
            case "Percent":
            case "Rating":
            case "Progress":
            case "AutoNumber":
                return "Number";

            // 日期时间类型
            case "DateTime":
            case "CreatedTime":
            case "ModifiedTime":
                return "DateTime";

            // 选择类型
            case "SingleSelect":
                return "SingleSelect";

            case "MultiSelect":
                return "MultiSelect";

            // 布尔类型
            case "Checkbox":
                return "Boolean";

            // 用户类型
            case "User":
            case "CreatedUser":
            case "ModifiedUser":
            case "GroupChat":
                return "User";

            // 附件类型
            case "Attachment":
                return "Attachment";

            // 关联类型
            case "SingleLink":
            case "DuplexLink":
                return "Link";

            case "Lookup":
                return "Lookup";

            // 公式类型
            case "Formula":
                return "Formula";

            // 位置类型
            case "Location":
                return "Location";

            // 默认返回文本类型
            default:
                return "Text";
        }
    }
}
