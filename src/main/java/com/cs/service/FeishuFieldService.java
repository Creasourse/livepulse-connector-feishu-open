package com.cs.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cs.dto.FeishuFieldDto;
import com.cs.exception.CommonException;
import com.cs.param.FeishuFieldBatchSaveParam;
import com.cs.param.FeishuFieldPageParam;
import com.cs.vo.FeishuFieldVO;

import java.util.List;

/**
 * 飞书字段服务接口
 *
 * @author livepulse
 * @since 2026-05-24
 */
public interface FeishuFieldService {

    /**
     * 分页查询字段列表
     */
    IPage<FeishuFieldVO> pageList(FeishuFieldPageParam param) throws CommonException;

    /**
     * 查询字段详情
     */
    FeishuFieldVO getDetailById(Long id) throws CommonException;

    /**
     * 根据飞书table_id从飞书API实时查询字段列表
     *
     * @param tableId 飞书数据表ID (table_id)
     * @return 字段列表
     */
    List<FeishuFieldDto> fetchFieldsFromFeishu(String tableId) throws CommonException;

    /**
     * 批量保存字段信息（先删除旧数据，再插入新数据）
     *
     * @param param 批量保存参数
     * @return 保存的字段数量
     */
    Integer batchSave(FeishuFieldBatchSaveParam param) throws CommonException;
}
