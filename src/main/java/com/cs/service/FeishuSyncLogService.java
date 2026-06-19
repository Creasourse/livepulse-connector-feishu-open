package com.cs.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cs.exception.CommonException;
import com.cs.param.FeishuSyncLogPageParam;
import com.cs.vo.FeishuSyncLogVO;

import java.util.Map;

/**
 * 飞书同步日志服务接口
 *
 * @author livepulse
 * @since 2026-05-25
 */
public interface FeishuSyncLogService {

    /**
     * 分页查询同步日志列表
     */
    IPage<FeishuSyncLogVO> pageList(FeishuSyncLogPageParam param) throws CommonException;

    /**
     * 查询同步日志详情
     */
    FeishuSyncLogVO getDetailById(Long id) throws CommonException;

    /**
     * 获取同步统计数据
     */
    Map<String, Object> getStatistics(FeishuSyncLogPageParam param) throws CommonException;
}
