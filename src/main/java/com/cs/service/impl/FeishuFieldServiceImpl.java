package com.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cs.dto.FeishuApiResponse;
import com.cs.dto.FeishuFieldDto;
import com.cs.dto.FeishuFieldListResponse;
import com.cs.entity.FeishuApp;
import com.cs.entity.FeishuBitable;
import com.cs.entity.FeishuDataTable;
import com.cs.entity.FeishuField;
import com.cs.exception.CommonException;
import com.cs.mapper.FeishuAppMapper;
import com.cs.mapper.FeishuBitableMapper;
import com.cs.mapper.FeishuDataTableMapper;
import com.cs.mapper.FeishuFieldMapper;
import com.cs.param.FeishuFieldBatchSaveParam;
import com.cs.param.FeishuFieldPageParam;
import com.cs.service.FeishuApiService;
import com.cs.service.FeishuFieldService;
import com.cs.vo.FeishuFieldVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 飞书字段服务实现
 *
 * @author livepulse
 * @since 2026-05-24
 */
@Slf4j
@Service
public class FeishuFieldServiceImpl implements FeishuFieldService {

    @Autowired
    private FeishuFieldMapper feishuFieldMapper;

    @Autowired
    private FeishuDataTableMapper feishuDataTableMapper;

    @Autowired
    private FeishuBitableMapper feishuBitableMapper;

    @Autowired
    private FeishuAppMapper feishuAppMapper;

    @Autowired
    private FeishuApiService feishuApiService;

    @Override
    public IPage<FeishuFieldVO> pageList(FeishuFieldPageParam param) throws CommonException {
        try {
            Page<FeishuField> page = new Page<>(param.getPageNum(), param.getPageSize());

            LambdaQueryWrapper<FeishuField> queryWrapper = new LambdaQueryWrapper<>();

            // 查询条件
            if (param.getFeishuDataTableId() != null) {
                queryWrapper.eq(FeishuField::getFeishuDataTableId, param.getFeishuDataTableId());
            }
            if (param.getFieldName() != null && !param.getFieldName().isEmpty()) {
                queryWrapper.like(FeishuField::getFieldName, param.getFieldName());
            }
            if (param.getFieldType() != null && !param.getFieldType().isEmpty()) {
                queryWrapper.eq(FeishuField::getFieldType, param.getFieldType());
            }

            // 按排序号升序
            queryWrapper.orderByAsc(FeishuField::getSortOrder);

            IPage<FeishuField> pageResult = feishuFieldMapper.selectPage(page, queryWrapper);

            // 转换为VO
            IPage<FeishuFieldVO> voPage = pageResult.convert(this::convertToVO);

            log.info("查询字段列表成功，页码: {}, 总记录数: {}", param.getPageNum(), voPage.getTotal());
            return voPage;
        } catch (Exception e) {
            log.error("分页查询字段列表失败", e);
            throw new CommonException("分页查询字段列表失败: " + e.getMessage());
        }
    }

    @Override
    public FeishuFieldVO getDetailById(Long id) throws CommonException {
        try {
            FeishuField entity = feishuFieldMapper.selectById(id);
            if (entity == null) {
                throw new CommonException("字段不存在");
            }
            return convertToVO(entity);
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("查询字段详情失败", e);
            throw new CommonException("查询字段详情失败: " + e.getMessage());
        }
    }

    @Override
    public List<FeishuFieldDto> fetchFieldsFromFeishu(String tableId) throws CommonException {
        try {
            // 1. 通过 table_id 查询数据表记录
            LambdaQueryWrapper<FeishuDataTable> tableQueryWrapper = new LambdaQueryWrapper<>();
            tableQueryWrapper.eq(FeishuDataTable::getTableId, tableId);
            FeishuDataTable dataTable = feishuDataTableMapper.selectOne(tableQueryWrapper);

            if (dataTable == null) {
                throw new CommonException("数据表不存在，table_id: " + tableId);
            }

            // 2. 查询多维表格配置
            FeishuBitable bitable = feishuBitableMapper.selectById(dataTable.getFeishuBitableId());
            if (bitable == null) {
                throw new CommonException("多维表格配置不存在");
            }

            // 3. 查询飞书应用配置
            FeishuApp app = feishuAppMapper.selectById(bitable.getFeishuAppId());
            if (app == null) {
                throw new CommonException("飞书应用配置不存在");
            }

            // 4. 获取租户访问令牌
            String accessToken = feishuApiService.getTenantAccessToken(app.getAppId(), app.getAppSecret());

            // 5. 调用飞书API获取字段列表
            List<FeishuFieldDto> allFields = new ArrayList<>();
            String pageToken = null;
            Integer pageSize = 100;

            do {
                FeishuApiResponse<FeishuFieldListResponse> response = feishuApiService.getFieldList(
                        accessToken, bitable.getAppToken(), tableId, pageSize, pageToken);

                if (response.getCode() != 0) {
                    throw new CommonException("获取字段列表失败: " + response.getMsg());
                }

                FeishuFieldListResponse fieldListResponse = response.getData();
                if (fieldListResponse == null || fieldListResponse.getItems() == null) {
                    break;
                }

                allFields.addAll(fieldListResponse.getItems());

                // 检查是否有更多数据
                if (fieldListResponse.getHasMore() != null && fieldListResponse.getHasMore()) {
                    pageToken = fieldListResponse.getPageToken();
                } else {
                    break;
                }
            } while (pageToken != null);

            log.info("从飞书API获取字段列表成功，table_id: {}, 字段数量: {}", tableId, allFields.size());
            return allFields;

        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("从飞书API获取字段列表失败，table_id: {}", tableId, e);
            throw new CommonException("从飞书API获取字段列表失败: " + e.getMessage());
        }
    }

    /**
     * 转换为VO对象
     */
    private FeishuFieldVO convertToVO(FeishuField entity) {
        FeishuFieldVO vo = new FeishuFieldVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Override
    public Integer batchSave(FeishuFieldBatchSaveParam param) throws CommonException {
        try {
            if (param.getFeishuDataTableId() == null) {
                throw new CommonException("数据表ID不能为空");
            }
            if (param.getFields() == null || param.getFields().isEmpty()) {
                throw new CommonException("字段列表不能为空");
            }

            // 1. 删除该数据表的所有旧字段数据
            LambdaQueryWrapper<FeishuField> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(FeishuField::getFeishuDataTableId, param.getFeishuDataTableId());
            feishuFieldMapper.delete(deleteWrapper);

            log.info("已删除数据表 {} 的旧字段数据", param.getFeishuDataTableId());

            // 2. 批量插入新字段数据
            int insertCount = 0;
            for (FeishuFieldBatchSaveParam.FieldItem fieldItem : param.getFields()) {
                FeishuField entity = new FeishuField();
                entity.setFeishuDataTableId(param.getFeishuDataTableId());
                entity.setFieldId(fieldItem.getFieldId());
                entity.setFieldName(fieldItem.getFieldName());
                entity.setFieldType(fieldItem.getFieldType());
                entity.setUiType(fieldItem.getUiType());
                entity.setProperty(fieldItem.getProperty());
                if (fieldItem.getIsRequired() != null) {
                    entity.setIsRequired(fieldItem.getIsRequired());
                } else {
                    entity.setIsRequired(0);
                }
                if (fieldItem.getIsUnique() != null) {
                    entity.setIsUnique(fieldItem.getIsUnique());
                } else {
                    entity.setIsUnique(0);
                }
                if (fieldItem.getIsHidden() != null) {
                    entity.setIsHidden(fieldItem.getIsHidden());
                } else {
                    entity.setIsHidden(0);
                }
                entity.setDescription(fieldItem.getDescription());
                entity.setSortOrder(fieldItem.getSortOrder() != null ? fieldItem.getSortOrder() : 0);

                int result = feishuFieldMapper.insert(entity);
                if (result > 0) {
                    insertCount++;
                }
            }

            log.info("批量保存字段成功，数据表ID: {}, 保存字段数: {}", param.getFeishuDataTableId(), insertCount);
            return insertCount;

        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("批量保存字段失败", e);
            throw new CommonException("批量保存字段失败: " + e.getMessage());
        }
    }
}
