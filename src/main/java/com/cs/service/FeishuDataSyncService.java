package com.cs.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cs.exception.CommonException;
import com.cs.param.FeishuDataSyncPageParam;
import com.cs.param.FeishuDataSyncParam;
import com.cs.vo.FeishuDataSyncVO;

import java.util.Map;

/**
 * 飞书数据同步任务服务接口
 *
 * @author livepulse
 * @since 2026-05-24
 */
public interface FeishuDataSyncService {

    /**
     * 分页查询数据同步任务列表
     *
     * @param param 查询参数
     * @return 分页结果
     */
    IPage<FeishuDataSyncVO> pageList(FeishuDataSyncPageParam param) throws CommonException;

    /**
     * 根据ID查询数据同步任务详情
     *
     * @param id 任务ID
     * @return 任务详情
     */
    FeishuDataSyncVO getDetailById(Long id) throws CommonException;

    /**
     * 保存或更新数据同步任务
     *
     * @param param 任务参数
     * @return 是否成功
     */
    Boolean saveOrUpdate(FeishuDataSyncParam param) throws CommonException;

    /**
     * 删除数据同步任务
     *
     * @param id 任务ID
     * @return 是否成功
     */
    Boolean deleteById(Long id) throws CommonException;

    /**
     * 立即执行同步
     *
     * @param id 任务ID
     * @return 同步结果统计信息
     */
    Map<String, Object> executeSync(Long id) throws CommonException;

    /**
     * 切换任务启用状态
     *
     * @param id 任务ID
     * @return 新的启用状态
     */
    Boolean toggleEnabled(Long id) throws CommonException;

    /**
     * 根据数据表ID执行同步
     *
     * @param feishuDataTableId 数据表ID
     * @return 同步结果统计信息
     */
    Map<String, Object> executeSyncByTable(Long feishuDataTableId) throws CommonException;
}
