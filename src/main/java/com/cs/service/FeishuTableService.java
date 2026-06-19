package com.cs.service;

import com.cs.exception.CommonException;
import com.cs.vo.FeishuDataTableVO;
import com.cs.vo.FeishuFieldVO;

import java.util.List;

/**
 * 飞书数据表服务接口
 *
 * @author livepulse
 * @since 2026-05-22
 */
public interface FeishuTableService {

    /**
     * 从飞书API同步数据表列表
     *
     * @param feishuBitableId 飞书多维表格配置ID
     * @return 同步的数据表数量
     */
    Integer syncTableList(Long feishuBitableId) throws CommonException;

    /**
     * 从飞书API同步字段列表
     *
     * @param feishuDataTableId 飞书数据表ID
     * @return 同步的字段数量
     */
    Integer syncFieldList(Long feishuDataTableId) throws CommonException;

    /**
     * 根据多维表格ID查询数据表列表
     *
     * @param feishuBitableId 飞书多维表格配置ID
     * @return 数据表列表
     */
    List<FeishuDataTableVO> listByBitableId(Long feishuBitableId) throws CommonException;

    /**
     * 获取数据表的字段列表
     *
     * @param feishuDataTableId 飞书数据表ID
     * @return 字段列表
     */
    List<FeishuFieldVO> listFields(Long feishuDataTableId) throws CommonException;

    /**
     * 根据ID查询数据表详情
     *
     * @param id 数据表ID
     * @return 数据表详情
     */
    FeishuDataTableVO getDetailById(Long id) throws CommonException;

    /**
     * 删除数据表
     *
     * @param id 数据表ID
     * @return 是否成功
     */
    Boolean deleteTable(Long id) throws CommonException;
}
