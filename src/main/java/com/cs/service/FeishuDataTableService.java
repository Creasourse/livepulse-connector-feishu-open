package com.cs.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cs.exception.CommonException;
import com.cs.param.FeishuDataTablePageParam;
import com.cs.vo.FeishuDataTableVO;

/**
 * 飞书数据表服务接口
 *
 * @author livepulse
 * @since 2026-05-24
 */
public interface FeishuDataTableService {

    /**
     * 分页查询数据表列表
     */
    IPage<FeishuDataTableVO> pageList(FeishuDataTablePageParam param) throws CommonException;

    /**
     * 查询数据表详情
     */
    FeishuDataTableVO getDetailById(Long id) throws CommonException;

    /**
     * 同步数据表信息
     * 从飞书API获取最新的字段数量和记录数量，更新到数据表
     *
     * @param id 数据表ID
     * @return 更新的数据表信息
     */
    FeishuDataTableVO syncTableInfo(Long id) throws CommonException;
}
