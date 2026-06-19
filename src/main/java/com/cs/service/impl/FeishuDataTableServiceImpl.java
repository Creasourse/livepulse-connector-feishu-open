package com.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cs.entity.FeishuApp;
import com.cs.entity.FeishuBitable;
import com.cs.entity.FeishuDataTable;
import com.cs.entity.FeishuField;
import com.cs.exception.CommonException;
import com.cs.mapper.FeishuAppMapper;
import com.cs.mapper.FeishuBitableMapper;
import com.cs.mapper.FeishuDataTableMapper;
import com.cs.mapper.FeishuFieldMapper;
import com.cs.param.FeishuDataTablePageParam;
import com.cs.service.FeishuApiService;
import com.cs.service.FeishuDataTableService;
import com.cs.vo.FeishuDataTableVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 飞书数据表服务实现
 *
 * @author livepulse
 * @since 2026-05-24
 */
@Slf4j
@Service
public class FeishuDataTableServiceImpl implements FeishuDataTableService {

    @Autowired
    private FeishuDataTableMapper feishuDataTableMapper;

    @Autowired
    private FeishuBitableMapper feishuBitableMapper;

    @Autowired
    private FeishuAppMapper feishuAppMapper;

    @Autowired
    private FeishuFieldMapper feishuFieldMapper;

    @Autowired
    private FeishuApiService feishuApiService;

    @Override
    public IPage<FeishuDataTableVO> pageList(FeishuDataTablePageParam param) throws CommonException {
        try {
            Page<FeishuDataTable> page = new Page<>(param.getPageNum(), param.getPageSize());

            LambdaQueryWrapper<FeishuDataTable> queryWrapper = new LambdaQueryWrapper<>();

            // 查询条件
            if (param.getFeishuBitableId() != null) {
                queryWrapper.eq(FeishuDataTable::getFeishuBitableId, param.getFeishuBitableId());
            }
            if (param.getTableName() != null && !param.getTableName().isEmpty()) {
                queryWrapper.like(FeishuDataTable::getTableName, param.getTableName());
            }
            if (param.getIsEnabled() != null) {
                queryWrapper.eq(FeishuDataTable::getIsEnabled, param.getIsEnabled());
            }

            // 按创建时间倒序
            queryWrapper.orderByDesc(FeishuDataTable::getCreateTime);

            IPage<FeishuDataTable> pageResult = feishuDataTableMapper.selectPage(page, queryWrapper);

            // 转换为VO
            IPage<FeishuDataTableVO> voPage = pageResult.convert(this::convertToVO);

            log.info("查询数据表列表成功，页码: {}, 总记录数: {}", param.getPageNum(), voPage.getTotal());
            return voPage;
        } catch (Exception e) {
            log.error("分页查询数据表列表失败", e);
            throw new CommonException("分页查询数据表列表失败: " + e.getMessage());
        }
    }

    @Override
    public FeishuDataTableVO getDetailById(Long id) throws CommonException {
        try {
            FeishuDataTable entity = feishuDataTableMapper.selectById(id);
            if (entity == null) {
                throw new CommonException("数据表不存在");
            }
            return convertToVO(entity);
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("查询数据表详情失败", e);
            throw new CommonException("查询数据表详情失败: " + e.getMessage());
        }
    }

    /**
     * 转换为VO对象
     */
    private FeishuDataTableVO convertToVO(FeishuDataTable entity) {
        FeishuDataTableVO vo = new FeishuDataTableVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FeishuDataTableVO syncTableInfo(Long id) throws CommonException {
        try {
            // 1. 查询数据表信息
            FeishuDataTable dataTable = feishuDataTableMapper.selectById(id);
            if (dataTable == null) {
                throw new CommonException("数据表不存在");
            }

            log.info("开始同步数据表信息: tableId={}", dataTable.getTableId());

            // 2. 查询多维表格和应用信息
            FeishuBitable bitable = feishuBitableMapper.selectById(dataTable.getFeishuBitableId());
            if (bitable == null) {
                throw new CommonException("多维表格不存在");
            }

            FeishuApp app = feishuAppMapper.selectById(bitable.getFeishuAppId());
            if (app == null) {
                throw new CommonException("飞书应用不存在");
            }

            // 3. 获取访问令牌
            String accessToken = feishuApiService.getTenantAccessToken(app.getAppId(), app.getAppSecret());

            // 4. 从本地数据库统计字段数量
            LambdaQueryWrapper<FeishuField> fieldQueryWrapper = new LambdaQueryWrapper<>();
            fieldQueryWrapper.eq(FeishuField::getFeishuDataTableId, id);
//            Long fieldCount = feishuFieldMapper.selectCount(fieldQueryWrapper);
            Long fieldCount = 0L;

            // 5. 如果本地没有字段信息，从飞书API获取
            var fieldListResponse = feishuApiService.getFieldList(accessToken, bitable.getAppToken(), dataTable.getTableId());
            if (fieldListResponse.getCode() == 0 && fieldListResponse.getData() != null) {
                fieldCount = (long) fieldListResponse.getData().getTotal();
                log.info("从飞书API获取到字段数量: {}", fieldCount);
            }

            // 6. 从飞书API获取记录总数
            Integer recordCount = feishuApiService.getTableRecordCount(accessToken, bitable.getAppToken(), dataTable.getTableId());
            log.info("从飞书API获取到记录数量: {}", recordCount);

            // 7. 更新数据表信息
            FeishuDataTable updateEntity = new FeishuDataTable();
            updateEntity.setId(id);
            updateEntity.setFieldCount(fieldCount.intValue());
            updateEntity.setRecordCount(recordCount != null ? recordCount.longValue() : 0L);

            feishuDataTableMapper.updateById(updateEntity);

            log.info("同步数据表信息成功: tableId={}, fieldCount={}, recordCount={}",
                dataTable.getTableId(), fieldCount, recordCount);

            // 8. 返回更新后的VO
            return getDetailById(id);
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("同步数据表信息失败", e);
            throw new CommonException("同步数据表信息失败: " + e.getMessage());
        }
    }
}
