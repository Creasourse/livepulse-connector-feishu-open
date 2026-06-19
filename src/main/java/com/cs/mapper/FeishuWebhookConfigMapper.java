package com.cs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cs.entity.FeishuWebhookConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 飞书Webhook配置Mapper
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Mapper
public interface FeishuWebhookConfigMapper extends BaseMapper<FeishuWebhookConfig> {
}
