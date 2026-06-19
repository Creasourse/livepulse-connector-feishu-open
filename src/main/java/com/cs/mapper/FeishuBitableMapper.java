package com.cs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cs.entity.FeishuBitable;
import org.apache.ibatis.annotations.Mapper;

/**
 * 飞书多维表格Mapper
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Mapper
public interface FeishuBitableMapper extends BaseMapper<FeishuBitable> {
    // 使用 MyBatis-Plus Lambda 方式调用，无需自定义方法
}
