package com.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cs.dto.FeishuApiResponse;
import com.cs.dto.FeishuTableDto;
import com.cs.dto.FeishuTableListResponse;
import com.cs.entity.FeishuApp;
import com.cs.entity.FeishuBitable;
import com.cs.entity.FeishuDataTable;
import com.cs.exception.CommonException;
import com.cs.mapper.FeishuAppMapper;
import com.cs.mapper.FeishuBitableMapper;
import com.cs.mapper.FeishuDataTableMapper;
import com.cs.param.FeishuBitablePageParam;
import com.cs.param.FeishuBitableParam;
import com.cs.service.FeishuApiService;
import com.cs.service.FeishuBitableService;
import com.cs.vo.FeishuBitableVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 飞书多维表格服务实现
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Slf4j
@Service
public class FeishuBitableServiceImpl implements FeishuBitableService {

    @Autowired
    private FeishuBitableMapper feishuBitableMapper;

    @Autowired
    private FeishuAppMapper feishuAppMapper;

    @Autowired
    private FeishuDataTableMapper feishuDataTableMapper;

    @Autowired
    private FeishuApiService feishuApiService;

    @Autowired
    private com.cs.mapper.FeishuFieldMapper feishuFieldMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveOrUpdate(FeishuBitableParam param) throws CommonException {
        try {
            // 验证飞书应用是否存在
            if (param.getFeishuAppId() != null) {
                FeishuApp app = feishuAppMapper.selectById(param.getFeishuAppId());
                if (app == null) {
                    throw new CommonException("飞书应用不存在");
                }
            }

            FeishuBitable entity = new FeishuBitable();
            BeanUtils.copyProperties(param, entity);

            // 设置默认值
            if (entity.getIsEnabled() == null) {
                entity.setIsEnabled(1);
            }
            if (entity.getSyncMode() == null) {
                entity.setSyncMode("manual");
            }
            if (entity.getSyncStatus() == null) {
                entity.setSyncStatus("pending");
            }
            entity.setBitableId(param.getAppToken());

            // 根据名称查询多维表格
            FeishuBitable nameBitable = feishuBitableMapper.selectOne(Wrappers.<FeishuBitable>lambdaQuery().eq(FeishuBitable::getBitableName, param.getBitableName()));
            boolean result;
            if (param.getId() != null) {
                // 更新
                if (nameBitable != null && !nameBitable.getId().equals(param.getId())) {
                    throw new CommonException("名称已存在");
                }
                entity.setUpdateTime(LocalDateTime.now());
                result = feishuBitableMapper.updateById(entity) > 0;
                log.info("Updated Feishu bitable: {}", param.getId());
            } else {
                if (nameBitable != null) {
                    throw new CommonException("名称已存在");
                }
                // 新增
                entity.setCreateTime(LocalDateTime.now());
                result = feishuBitableMapper.insert(entity) > 0;
                log.info("Created new Feishu bitable: {}", entity.getId());
            }

            return result;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("保存或更新多维表格配置失败", e);
            throw new CommonException("保存或更新多维表格配置失败: " + e.getMessage());
        }
    }

    @Override
    public FeishuBitableVO getDetailById(Long id) throws CommonException {
        try {
            FeishuBitable entity = feishuBitableMapper.selectById(id);
            if (entity == null) {
                throw new CommonException("多维表格配置不存在");
            }
            return convertToVO(entity);
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("查询多维表格详情失败", e);
            throw new CommonException("查询多维表格详情失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteById(Long id) throws CommonException {
        try {
            boolean result = feishuBitableMapper.deleteById(id) > 0;
            if (!result) {
                throw new CommonException("多维表格配置不存在");
            }
            log.info("Deleted Feishu bitable: {}", id);
            return true;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("删除多维表格配置失败", e);
            throw new CommonException("删除多维表格配置失败: " + e.getMessage());
        }
    }

    @Override
    public IPage<FeishuBitableVO> pageList(FeishuBitablePageParam param) throws CommonException {
        try {
            Page<FeishuBitable> page = new Page<>(param.getPageNum(), param.getPageSize());

            LambdaQueryWrapper<FeishuBitable> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FeishuBitable::getIsEnabled, 1);
            // 查询条件
            if (param.getFeishuAppId() != null) {
                queryWrapper.eq(FeishuBitable::getFeishuAppId, param.getFeishuAppId());
            }
            if (StringUtils.hasText(param.getAppToken())) {
                queryWrapper.like(FeishuBitable::getAppToken, param.getAppToken());
            }
            if (StringUtils.hasText(param.getBitableId())) {
                queryWrapper.like(FeishuBitable::getBitableId, param.getBitableId());
            }
            if (StringUtils.hasText(param.getBitableName())) {
                queryWrapper.like(FeishuBitable::getBitableName, param.getBitableName());
            }
            if (StringUtils.hasText(param.getSyncMode())) {
                queryWrapper.eq(FeishuBitable::getSyncMode, param.getSyncMode());
            }
            if (StringUtils.hasText(param.getSyncStatus())) {
                queryWrapper.eq(FeishuBitable::getSyncStatus, param.getSyncStatus());
            }
            if (param.getIsEnabled() != null) {
                queryWrapper.eq(FeishuBitable::getIsEnabled, param.getIsEnabled());
            }

            // 按创建时间倒序
            queryWrapper.orderByDesc(FeishuBitable::getCreateTime);

            IPage<FeishuBitable> pageResult = feishuBitableMapper.selectPage(page, queryWrapper);

            // 转换为VO
            IPage<FeishuBitableVO> voPage = pageResult.convert(this::convertToVO);

            log.info("查询多维表格列表成功，页码: {}, 总记录数: {}", param.getPageNum(), voPage.getTotal());
            return voPage;
        } catch (Exception e) {
            log.error("分页查询多维表格列表失败", e);
            throw new CommonException("分页查询多维表格列表失败: " + e.getMessage());
        }
    }

    @Override
    public List<FeishuBitableVO> listByFeishuAppId(Long feishuAppId) throws CommonException {
        try {
            LambdaQueryWrapper<FeishuBitable> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FeishuBitable::getFeishuAppId, feishuAppId);
            queryWrapper.orderByDesc(FeishuBitable::getCreateTime);
            List<FeishuBitable> list = feishuBitableMapper.selectList(queryWrapper);
            return list.stream().map(this::convertToVO).toList();
        } catch (Exception e) {
            log.error("根据飞书应用ID查询多维表格列表失败", e);
            throw new CommonException("根据飞书应用ID查询多维表格列表失败: " + e.getMessage());
        }
    }

    @Override
    public FeishuBitableVO getByAppToken(Long feishuAppId, String appToken) throws CommonException {
        try {
            LambdaQueryWrapper<FeishuBitable> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FeishuBitable::getFeishuAppId, feishuAppId);
            queryWrapper.eq(FeishuBitable::getAppToken, appToken);
            FeishuBitable entity = feishuBitableMapper.selectOne(queryWrapper);
            if (entity == null) {
                throw new CommonException("多维表格配置不存在");
            }
            return convertToVO(entity);
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("根据app_token查询多维表格失败", e);
            throw new CommonException("根据app_token查询多维表格失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean syncData(Long id) throws CommonException {
        try {
            // 1. 获取多维表格配置
            FeishuBitable bitable = feishuBitableMapper.selectById(id);
            if (bitable == null) {
                throw new CommonException("多维表格配置不存在");
            }

            // 2. 获取飞书应用配置
            FeishuApp app = feishuAppMapper.selectById(bitable.getFeishuAppId());
            if (app == null) {
                throw new CommonException("飞书应用不存在");
            }

            // 3. 更新同步状态为处理中
            FeishuBitable updateEntity = new FeishuBitable();
            updateEntity.setId(id);
            updateEntity.setSyncStatus("processing");
            feishuBitableMapper.updateById(updateEntity);
            log.info("开始同步多维表格数据，bitableId: {}, appToken: {}", id, bitable.getAppToken());

            // 4. 获取访问令牌
            String accessToken =  feishuApiService.getTenantAccessToken(app.getAppId(), app.getAppSecret());;

            // 5. 调用飞书API获取数据表列表
            FeishuApiResponse<FeishuTableListResponse> response =
                feishuApiService.getTableList(accessToken, bitable.getAppToken());

            if (response == null || response.getCode() != 0) {
                String errorMsg = response != null ? response.getMsg() : "获取数据表列表失败";
                throw new CommonException("获取数据表列表失败: " + errorMsg);
            }

            FeishuTableListResponse tableListResponse = response.getData();
            if (tableListResponse == null || tableListResponse.getItems() == null) {
                throw new CommonException("数据表列表为空");
            }

            // 6. 保存或更新数据表信息（批量操作优化）
            List<FeishuTableDto> tables = tableListResponse.getItems();
            int successCount = 0;
            int errorCount = 0;

            // 一次性查询该多维表格下的所有现有数据表
            LambdaQueryWrapper<FeishuDataTable> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FeishuDataTable::getFeishuBitableId, id);
            List<FeishuDataTable> existingTables = feishuDataTableMapper.selectList(queryWrapper);

            // 构建现有数据表的 Map，key 为 tableId
            java.util.Map<String, FeishuDataTable> existingTableMap = existingTables.stream()
                .collect(java.util.stream.Collectors.toMap(FeishuDataTable::getTableId, t -> t, (a, b) -> a));

            // 分离需要更新和需要插入的数据表
            List<FeishuDataTable> tablesToUpdate = new java.util.ArrayList<>();
            List<FeishuDataTable> tablesToInsert = new java.util.ArrayList<>();

            for (FeishuTableDto tableDto : tables) {
                try {
                    FeishuDataTable existingTable = existingTableMap.get(tableDto.getTableId());

                    if (existingTable != null) {
                        // 需要更新的数据表
                        existingTable.setTableName(tableDto.getName());
                        existingTable.setRevision(tableDto.getRevision());
                        existingTable.setFieldCount(tableDto.getFieldCount());
                        existingTable.setDefaultViewId(tableDto.getDefaultViewId());
                        existingTable.setUpdateTime(LocalDateTime.now());
                        tablesToUpdate.add(existingTable);
                    } else {
                        // 需要插入的新数据表
                        FeishuDataTable newTable = new FeishuDataTable();
                        newTable.setFeishuBitableId(id);
                        newTable.setTableId(tableDto.getTableId());
                        newTable.setTableName(tableDto.getName());
                        newTable.setTableType("bitable");
                        newTable.setRevision(tableDto.getRevision());
                        newTable.setFieldCount(tableDto.getFieldCount());
                        newTable.setRecordCount(0L);
                        newTable.setIsEnabled(1);
                        newTable.setDefaultViewId(tableDto.getDefaultViewId());
                        newTable.setCreateTime(LocalDateTime.now());
                        newTable.setUpdateTime(LocalDateTime.now());
                        tablesToInsert.add(newTable);
                    }
                    successCount++;
                } catch (Exception e) {
                    errorCount++;
                    log.error("处理数据表失败: tableId={}, error={}", tableDto.getTableId(), e.getMessage());
                }
            }

            // 批量更新数据表
            if (!tablesToUpdate.isEmpty()) {
                for (FeishuDataTable table : tablesToUpdate) {
                    try {
                        feishuDataTableMapper.updateById(table);
                        log.info("更新数据表: tableId={}, name={}", table.getTableId(), table.getTableName());
                    } catch (Exception e) {
                        log.error("更新数据表失败: tableId={}, error={}", table.getTableId(), e.getMessage());
                    }
                }
            }

            // 批量插入数据表
            if (!tablesToInsert.isEmpty()) {
                for (FeishuDataTable table : tablesToInsert) {
                    try {
                        feishuDataTableMapper.insert(table);
                        log.info("插入数据表: tableId={}, name={}", table.getTableId(), table.getTableName());
                    } catch (Exception e) {
                        log.error("插入数据表失败: tableId={}, error={}", table.getTableId(), e.getMessage());
                    }
                }
            }

            // 7. 同步每个数据表的字段数和记录数
            int syncedInfoCount = 0;
            for (FeishuTableDto tableDto : tables) {
                try {
                    // 查询数据库中的数据表记录（需要ID）
                    LambdaQueryWrapper<FeishuDataTable> tableQueryWrapper = new LambdaQueryWrapper<>();
                    tableQueryWrapper.eq(FeishuDataTable::getFeishuBitableId, id);
                    tableQueryWrapper.eq(FeishuDataTable::getTableId, tableDto.getTableId());
                    FeishuDataTable dataTable = feishuDataTableMapper.selectOne(tableQueryWrapper);

                    if (dataTable != null && dataTable.getId() != null) {
                        // 从本地数据库统计字段数量
                        LambdaQueryWrapper<com.cs.entity.FeishuField> fieldQueryWrapper = new LambdaQueryWrapper<>();
                        fieldQueryWrapper.eq(com.cs.entity.FeishuField::getFeishuDataTableId, dataTable.getId());
                        Long fieldCount = feishuFieldMapper.selectCount(fieldQueryWrapper);

                        // 本地数据库为空调用飞书API获取字段数
                        if (fieldCount == 0) {
                            var fieldListResponse = feishuApiService.getFieldList(accessToken, bitable.getAppToken(), dataTable.getTableId());
                            if (fieldListResponse.getCode() == 0 && fieldListResponse.getData() != null) {
                                fieldCount = (long) fieldListResponse.getData().getTotal();
                                log.info("从飞书API获取到字段数量: {}", fieldCount);
                            }
                        }

                        // 从飞书API获取记录总数
                        Integer recordCount = feishuApiService.getTableRecordCount(
                            accessToken, bitable.getAppToken(), tableDto.getTableId()
                        );

                        // 更新数据表的字段数和记录数
                        FeishuDataTable updateTable = new FeishuDataTable();
                        updateTable.setId(dataTable.getId());
                        updateTable.setFieldCount(fieldCount.intValue());
                        updateTable.setRecordCount(recordCount != null ? recordCount.longValue() : 0L);
                        feishuDataTableMapper.updateById(updateTable);

                        log.info("同步数据表信息成功: tableId={}, fieldCount={}, recordCount={}",
                            tableDto.getTableId(), fieldCount, recordCount);
                        syncedInfoCount++;
                    }
                } catch (Exception e) {
                    log.error("同步数据表信息失败: tableId={}, error={}", tableDto.getTableId(), e.getMessage());
                }
            }

            // 8. 更新同步状态为成功
            FeishuBitable successEntity = new FeishuBitable();
            successEntity.setId(id);
            successEntity.setSyncStatus("success");
            successEntity.setLastSyncTime(LocalDateTime.now());
            feishuBitableMapper.updateById(successEntity);

            log.info("同步多维表格数据成功，ID: {}, 成功: {}, 失败: {}, 同步信息: {}",
                id, successCount, errorCount, syncedInfoCount);
            return true;
        } catch (CommonException e) {
            // 更新同步状态为失败
            try {
                FeishuBitable failEntity = new FeishuBitable();
                failEntity.setId(id);
                failEntity.setSyncStatus("failed");
                feishuBitableMapper.updateById(failEntity);
            } catch (Exception ignored) {
            }
            throw e;
        } catch (Exception e) {
            log.error("同步多维表格数据失败", e);
            // 更新同步状态为失败
            try {
                FeishuBitable failEntity = new FeishuBitable();
                failEntity.setId(id);
                failEntity.setSyncStatus("failed");
                feishuBitableMapper.updateById(failEntity);
            } catch (Exception ignored) {
            }
            throw new CommonException("同步多维表格数据失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean toggleEnabled(Long id) throws CommonException {
        try {
            FeishuBitable entity = feishuBitableMapper.selectById(id);
            if (entity == null) {
                throw new CommonException("多维表格配置不存在");
            }

            Integer newStatus = 0;
            if (newStatus == 0) {
                newStatus = 1;
                entity.setSyncStatus("pending");
            } else {
                newStatus = 0;
                entity.setSyncStatus("disabled");
            }
            entity.setIsEnabled(newStatus);

            boolean result = feishuBitableMapper.updateById(entity) > 0;
            if (result) {
                log.info("{}多维表格: {}", newStatus == 1 ? "启用" : "禁用", id);
            }
            return result;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("切换多维表格启用状态失败", e);
            throw new CommonException("切换多维表格启用状态失败: " + e.getMessage());
        }
    }

    /**
     * 转换为VO对象
     */
    private FeishuBitableVO convertToVO(FeishuBitable entity) {
        FeishuBitableVO vo = new FeishuBitableVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
