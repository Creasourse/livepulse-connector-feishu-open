package com.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cs.entity.FeishuBitable;
import com.cs.entity.FeishuDataSync;
import com.cs.entity.FeishuDataTable;
import com.cs.entity.FeishuSyncLog;
import com.cs.exception.CommonException;
import com.cs.mapper.FeishuBitableMapper;
import com.cs.mapper.FeishuDataSyncMapper;
import com.cs.mapper.FeishuDataTableMapper;
import com.cs.mapper.FeishuSyncLogMapper;
import com.cs.param.FeishuSyncLogPageParam;
import com.cs.service.FeishuSyncLogService;
import com.cs.vo.FeishuSyncLogVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 飞书同步日志服务实现
 *
 * @author livepulse
 * @since 2026-05-25
 */
@Slf4j
@Service
public class FeishuSyncLogServiceImpl implements FeishuSyncLogService {

    @Autowired
    private FeishuSyncLogMapper feishuSyncLogMapper;

    @Autowired
    private FeishuDataSyncMapper feishuDataSyncMapper;

    @Autowired
    private FeishuDataTableMapper feishuDataTableMapper;

    @Autowired
    private FeishuBitableMapper feishuBitableMapper;

    @Override
    public IPage<FeishuSyncLogVO> pageList(FeishuSyncLogPageParam param) throws CommonException {
        try {
            Page<FeishuSyncLog> page = new Page<>(param.getPageNum(), param.getPageSize());

            LambdaQueryWrapper<FeishuSyncLog> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.ge(FeishuSyncLog::getId, 0);

            // 查询条件
            if (param.getFeishuDataSyncId() != null) {
                queryWrapper.eq(FeishuSyncLog::getFeishuDataSyncId, param.getFeishuDataSyncId());
            }
            if (param.getSyncStatus() != null && !param.getSyncStatus().isEmpty()) {
                queryWrapper.eq(FeishuSyncLog::getSyncStatus, param.getSyncStatus());
            }
            if (param.getSyncType() != null && !param.getSyncType().isEmpty()) {
                queryWrapper.eq(FeishuSyncLog::getSyncType, param.getSyncType());
            }
            if (param.getSyncDirection() != null && !param.getSyncDirection().isEmpty()) {
                queryWrapper.eq(FeishuSyncLog::getSyncDirection, param.getSyncDirection());
            }
            if (param.getStartTime() != null && !param.getStartTime().isEmpty()) {
                queryWrapper.ge(FeishuSyncLog::getStartTime, param.getStartTime());
            }
            if (param.getEndTime() != null && !param.getEndTime().isEmpty()) {
                queryWrapper.le(FeishuSyncLog::getStartTime, param.getEndTime());
            }

            // 按开始时间倒序
            queryWrapper.orderByDesc(FeishuSyncLog::getStartTime);

            IPage<FeishuSyncLog> pageResult = feishuSyncLogMapper.selectPage(page, queryWrapper);

            // 转换为VO并填充关联信息
            IPage<FeishuSyncLogVO> voPage = pageResult.convert(this::convertToVO);

            log.info("查询同步日志列表成功，页码: {}, 总记录数: {}", param.getPageNum(), voPage.getTotal());
            return voPage;
        } catch (Exception e) {
            log.error("分页查询同步日志列表失败", e);
            throw new CommonException("分页查询同步日志列表失败: " + e.getMessage());
        }
    }

    @Override
    public FeishuSyncLogVO getDetailById(Long id) throws CommonException {
        try {
            FeishuSyncLog entity = feishuSyncLogMapper.selectById(id);
            if (entity == null) {
                throw new CommonException("同步日志不存在");
            }
            return convertToVO(entity);
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("查询同步日志详情失败", e);
            throw new CommonException("查询同步日志详情失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getStatistics(FeishuSyncLogPageParam param) throws CommonException {
        try {
            LambdaQueryWrapper<FeishuSyncLog> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.ge(FeishuSyncLog::getId, 0);

            // 应用查询条件（但不分页）
            if (param.getFeishuDataSyncId() != null) {
                queryWrapper.eq(FeishuSyncLog::getFeishuDataSyncId, param.getFeishuDataSyncId());
            }
            if (param.getStartTime() != null && !param.getStartTime().isEmpty()) {
                queryWrapper.ge(FeishuSyncLog::getStartTime, param.getStartTime());
            }
            if (param.getEndTime() != null && !param.getEndTime().isEmpty()) {
                queryWrapper.le(FeishuSyncLog::getStartTime, param.getEndTime());
            }

            List<FeishuSyncLog> allLogs = feishuSyncLogMapper.selectList(queryWrapper);

            Map<String, Object> stats = new HashMap<>();
            stats.put("successCount", allLogs.stream().filter(log -> "success".equals(log.getSyncStatus())).count());
            stats.put("failedCount", allLogs.stream().filter(log -> "failed".equals(log.getSyncStatus())).count());
            stats.put("processingCount", allLogs.stream().filter(log -> "processing".equals(log.getSyncStatus())).count());
            stats.put("totalCount", allLogs.size());

            log.info("查询同步统计数据成功: {}", stats);
            return stats;
        } catch (Exception e) {
            log.error("查询同步统计数据失败", e);
            throw new CommonException("查询同步统计数据失败: " + e.getMessage());
        }
    }

    /**
     * 转换为VO对象并填充关联信息
     */
    private FeishuSyncLogVO convertToVO(FeishuSyncLog entity) {
        FeishuSyncLogVO vo = new FeishuSyncLogVO();

        // 复制基本属性
        vo.setId(entity.getId());
        vo.setFeishuDataSyncId(entity.getFeishuDataSyncId());
        vo.setSyncType(entity.getSyncType());
        vo.setSyncDirection(entity.getSyncDirection());
        vo.setSyncStatus(entity.getSyncStatus());
        vo.setStartTime(entity.getStartTime());
        vo.setEndTime(entity.getEndTime());
        vo.setRecordCount(entity.getRecordCount());
        vo.setSuccessCount(entity.getSuccessCount());
        vo.setFailedCount(entity.getFailedCount());
        vo.setErrorMessage(entity.getErrorMessage());
        vo.setDurationMs(entity.getDurationMs());
        vo.setDuration(entity.getDurationMs() != null ? entity.getDurationMs() / 1000 : null);
        vo.setCreateTime(entity.getCreateTime());

        // 查询同步任务信息
        FeishuDataSync dataSync = feishuDataSyncMapper.selectById(entity.getFeishuDataSyncId());
        if (dataSync != null) {
            vo.setSyncName(dataSync.getSyncName());

            // 查询数据表信息
            FeishuDataTable dataTable = feishuDataTableMapper.selectById(dataSync.getFeishuDataTableId());
            if (dataTable != null) {
                vo.setTableName(dataTable.getTableName());

                // 查询多维表格信息
                FeishuBitable bitable = feishuBitableMapper.selectById(dataTable.getFeishuBitableId());
                if (bitable != null) {
                    vo.setBitableName(bitable.getBitableName());
                }
            }
        }

        return vo;
    }
}
