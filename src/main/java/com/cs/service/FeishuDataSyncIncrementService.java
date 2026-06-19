package com.cs.service;

import com.cs.dto.FeishuDataSyncIncrementDto;
import com.cs.exception.CommonException;
import com.cs.vo.FeishuDataSyncIncrementVO;

import java.util.List;

/**
 * 飞书数据同步增量字段服务
 *
 * @author livepulse
 * @since 2026-06-17
 */
public interface FeishuDataSyncIncrementService {

    /**
     * 根据同步任务ID获取增量字段列表
     *
     * @param feishuDataSyncId 同步任务ID
     * @return 增量字段列表
     */
    List<FeishuDataSyncIncrementVO> getListBySyncId(Long feishuDataSyncId) throws CommonException;

    /**
     * 保存增量字段配置
     *
     * @param dto 增量字段DTO
     * @return 是否成功
     */
    boolean saveIncrementFields(FeishuDataSyncIncrementDto dto) throws CommonException;

    /**
     * 删除同步任务的所有增量字段配置
     *
     * @param feishuDataSyncId 同步任务ID
     * @return 是否成功
     */
    boolean deleteBySyncId(Long feishuDataSyncId) throws CommonException;
}