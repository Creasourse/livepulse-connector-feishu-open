package com.cs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cs.entity.FeishuDataSyncIncrement;
import org.apache.ibatis.annotations.Mapper;

/**
 * 飞书数据同步增量字段Mapper
 *
 * @author livepulse
 * @since 2026-06-17
 */
@Mapper
public interface FeishuDataSyncIncrementMapper extends BaseMapper<FeishuDataSyncIncrement> {
}