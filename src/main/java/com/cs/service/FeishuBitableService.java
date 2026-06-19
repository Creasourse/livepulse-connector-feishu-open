package com.cs.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cs.exception.CommonException;
import com.cs.param.FeishuBitablePageParam;
import com.cs.param.FeishuBitableParam;
import com.cs.vo.FeishuBitableVO;

import java.util.List;

/**
 * 飞书多维表格服务接口
 *
 * @author livepulse
 * @since 2026-05-22
 */
public interface FeishuBitableService {

    /**
     * 保存或更新多维表格配置
     *
     * @param param 多维表格参数
     * @return 是否成功
     */
    Boolean saveOrUpdate(FeishuBitableParam param) throws CommonException;

    /**
     * 根据ID查询多维表格详情
     *
     * @param id 多维表格ID
     * @return 多维表格详情
     */
    FeishuBitableVO getDetailById(Long id) throws CommonException;

    /**
     * 删除多维表格配置
     *
     * @param id 多维表格ID
     * @return 是否成功
     */
    Boolean deleteById(Long id) throws CommonException;

    /**
     * 分页查询多维表格列表
     *
     * @param param 查询参数
     * @return 分页结果
     */
    IPage<FeishuBitableVO> pageList(FeishuBitablePageParam param) throws CommonException;

    /**
     * 根据飞书应用ID查询多维表格列表
     *
     * @param feishuAppId 飞书应用ID
     * @return 多维表格列表
     */
    List<FeishuBitableVO> listByFeishuAppId(Long feishuAppId) throws CommonException;

    /**
     * 根据app_token查询多维表格
     *
     * @param feishuAppId 飞书应用ID
     * @param appToken 多维表格app_token
     * @return 多维表格详情
     */
    FeishuBitableVO getByAppToken(Long feishuAppId, String appToken) throws CommonException;

    /**
     * 同步多维表格数据
     *
     * @param id 多维表格ID
     * @return 是否成功
     */
    Boolean syncData(Long id) throws CommonException;

    /**
     * 切换多维表格启用状态
     *
     * @param id 多维表格ID
     * @return 是否成功
     */
    Boolean toggleEnabled(Long id) throws CommonException;
}
