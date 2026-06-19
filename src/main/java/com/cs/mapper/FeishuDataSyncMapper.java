package com.cs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cs.entity.FeishuDataSync;
import org.apache.ibatis.annotations.Mapper;

/**
 * 飞书数据同步任务Mapper
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Mapper
public interface FeishuDataSyncMapper extends BaseMapper<FeishuDataSync> {
}
