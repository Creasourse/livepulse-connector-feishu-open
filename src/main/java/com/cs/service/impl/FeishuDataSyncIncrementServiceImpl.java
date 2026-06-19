package com.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cs.dto.FeishuDataSyncIncrementDto;
import com.cs.entity.FeishuDataSyncIncrement;
import com.cs.exception.CommonException;
import com.cs.mapper.FeishuDataSyncIncrementMapper;
import com.cs.service.FeishuDataSyncIncrementService;
import com.cs.vo.FeishuDataSyncIncrementVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 飞书数据同步增量字段服务实现
 *
 * @author livepulse
 * @since 2026-06-17
 */
@Slf4j
@Service
public class FeishuDataSyncIncrementServiceImpl implements FeishuDataSyncIncrementService {

    @Autowired
    private FeishuDataSyncIncrementMapper feishuDataSyncIncrementMapper;

    @Override
    public List<FeishuDataSyncIncrementVO> getListBySyncId(Long feishuDataSyncId) throws CommonException {
        try {
            LambdaQueryWrapper<FeishuDataSyncIncrement> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FeishuDataSyncIncrement::getFeishuDataSyncId, feishuDataSyncId);
            queryWrapper.orderByAsc(FeishuDataSyncIncrement::getId);

            List<FeishuDataSyncIncrement> entityList = feishuDataSyncIncrementMapper.selectList(queryWrapper);
            List<FeishuDataSyncIncrementVO> voList = new ArrayList<>();

            for (FeishuDataSyncIncrement entity : entityList) {
                FeishuDataSyncIncrementVO vo = new FeishuDataSyncIncrementVO();
                BeanUtils.copyProperties(entity, vo);
                voList.add(vo);
            }

            return voList;
        } catch (Exception e) {
            log.error("获取增量字段列表失败，feishuDataSyncId: {}", feishuDataSyncId, e);
            throw new CommonException("获取增量字段列表失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveIncrementFields(FeishuDataSyncIncrementDto dto) throws CommonException {
        try {
            // 先删除原有的增量字段配置
            deleteBySyncId(dto.getFeishuDataSyncId());

            // 保存新的增量字段配置
            if (dto.getIncrementFields() != null && !dto.getIncrementFields().isEmpty()) {
                for (FeishuDataSyncIncrementDto.IncrementField field : dto.getIncrementFields()) {
                    FeishuDataSyncIncrement entity = new FeishuDataSyncIncrement();
                    entity.setFeishuDataSyncId(dto.getFeishuDataSyncId());
                    entity.setIncreField(field.getFieldId());
                    entity.setIncreFieldName(field.getFieldName());
                    feishuDataSyncIncrementMapper.insert(entity);
                }
            }

            log.info("保存增量字段配置成功，feishuDataSyncId: {}，字段数量: {}",
                dto.getFeishuDataSyncId(),
                dto.getIncrementFields() != null ? dto.getIncrementFields().size() : 0);

            return true;
        } catch (Exception e) {
            log.error("保存增量字段配置失败，feishuDataSyncId: {}", dto.getFeishuDataSyncId(), e);
            throw new CommonException("保存增量字段配置失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteBySyncId(Long feishuDataSyncId) throws CommonException {
        try {
            LambdaQueryWrapper<FeishuDataSyncIncrement> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FeishuDataSyncIncrement::getFeishuDataSyncId, feishuDataSyncId);

            int count = feishuDataSyncIncrementMapper.delete(queryWrapper);
            log.info("删除增量字段配置成功，feishuDataSyncId: {}，删除数量: {}", feishuDataSyncId, count);

            return true;
        } catch (Exception e) {
            log.error("删除增量字段配置失败，feishuDataSyncId: {}", feishuDataSyncId, e);
            throw new CommonException("删除增量字段配置失败: " + e.getMessage());
        }
    }
}