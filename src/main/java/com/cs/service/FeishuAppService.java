package com.cs.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cs.exception.CommonException;
import com.cs.param.FeishuAppPageParam;
import com.cs.param.FeishuAppParam;
import com.cs.vo.FeishuAppVO;

/**
 * 飞书应用服务接口
 *
 * @author livepulse
 * @since 2026-05-22
 */
public interface FeishuAppService {

    /**
     * 分页查询飞书应用列表
     *
     * @param param 查询参数
     * @return 分页结果
     */
    IPage<FeishuAppVO> pageList(FeishuAppPageParam param) throws CommonException;

    /**
     * 保存或更新飞书应用
     *
     * @param param 应用参数
     * @return 是否成功
     */
    Boolean saveOrUpdate(FeishuAppParam param) throws CommonException;

    /**
     * 根据ID查询飞书应用详情
     *
     * @param id 应用ID
     * @return 应用详情
     */
    FeishuAppVO getDetailById(Long id) throws CommonException;

    /**
     * 删除飞书应用
     *
     * @param id 应用ID
     * @return 是否成功
     */
    Boolean deleteById(Long id) throws CommonException;

    /**
     * 测试飞书应用配置
     *
     * @param param 应用参数
     * @return 是否成功
     */
    Boolean testConnection(FeishuAppParam param) throws CommonException;

    /**
     * 刷新访问令牌
     *
     * @param id 应用ID
     * @return 新的访问令牌
     */
    String refreshAccessToken(Long id) throws CommonException;

    /**
     * 获取访问令牌（如果过期则自动刷新）
     *
     * @param id 应用ID
     * @return 访问令牌
     */
    String getAccessToken(Long id) throws CommonException;

    /**
     * 切换启用状态
     *
     * @param id 应用ID
     * @return 新的启用状态
     */
    Boolean toggleEnabled(Long id) throws CommonException;
}
