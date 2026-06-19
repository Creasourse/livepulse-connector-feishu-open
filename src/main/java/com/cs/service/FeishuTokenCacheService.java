package com.cs.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 飞书Token缓存服务
 * 负责管理飞书访问令牌的Redis缓存
 *
 * @author livepulse
 * @since 2026-05-23
 */
@Service
public class FeishuTokenCacheService {

    private static final String TENANT_TOKEN_KEY_PREFIX = "feishu:tenant_token:";
    private static final String APP_TOKEN_KEY_PREFIX = "feishu:app_token:";

    // token提前过期时间（秒），避免临界时使用过期token
    private static final long TOKEN_EXPIRE_BUFFER_SECONDS = 300; // 5分钟

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 获取租户访问令牌缓存key
     */
    private String getTenantTokenKey(String appId) {
        return TENANT_TOKEN_KEY_PREFIX + appId;
    }

    /**
     * 获取应用访问令牌缓存key
     */
    private String getAppTokenKey(String appId) {
        return APP_TOKEN_KEY_PREFIX + appId;
    }

    /**
     * 从缓存获取租户访问令牌
     *
     * @param appId 应用ID
     * @return token，如果不存在或已过期返回null
     */
    public String getTenantToken(String appId) {
        String key = getTenantTokenKey(appId);
        Object token = redisTemplate.opsForValue().get(key);
        return token != null ? token.toString() : null;
    }

    /**
     * 缓存租户访问令牌
     *
     * @param appId     应用ID
     * @param token     访问令牌
     * @param expireSec 过期时间（秒）
     */
    public void setTenantToken(String appId, String token, long expireSec) {
        String key = getTenantTokenKey(appId);
        // 提前5分钟过期，避免临界时使用过期token
        long actualExpire = expireSec - TOKEN_EXPIRE_BUFFER_SECONDS;
        if (actualExpire <= 0) {
            actualExpire = expireSec / 2; // 如果过期时间太短，直接减半
        }
        redisTemplate.opsForValue().set(key, token, actualExpire, TimeUnit.SECONDS);
    }

    /**
     * 从缓存获取应用访问令牌
     *
     * @param appId 应用ID
     * @return token，如果不存在或已过期返回null
     */
    public String getAppToken(String appId) {
        String key = getAppTokenKey(appId);
        Object token = redisTemplate.opsForValue().get(key);
        return token != null ? token.toString() : null;
    }

    /**
     * 缓存应用访问令牌
     *
     * @param appId     应用ID
     * @param token     应用令牌
     * @param expireSec 过期时间（秒）
     */
    public void setAppToken(String appId, String token, long expireSec) {
        String key = getAppTokenKey(appId);
        // 提前5分钟过期
        long actualExpire = expireSec - TOKEN_EXPIRE_BUFFER_SECONDS;
        if (actualExpire <= 0) {
            actualExpire = expireSec / 2;
        }
        redisTemplate.opsForValue().set(key, token, actualExpire, TimeUnit.SECONDS);
    }

    /**
     * 删除租户访问令牌缓存
     *
     * @param appId 应用ID
     */
    public void deleteTenantToken(String appId) {
        String key = getTenantTokenKey(appId);
        redisTemplate.delete(key);
    }

    /**
     * 删除应用访问令牌缓存
     *
     * @param appId 应用ID
     */
    public void deleteAppToken(String appId) {
        String key = getAppTokenKey(appId);
        redisTemplate.delete(key);
    }

    /**
     * 清除所有飞书token缓存
     */
    public void clearAllTokens() {
        redisTemplate.delete(redisTemplate.keys(TENANT_TOKEN_KEY_PREFIX + "*"));
        redisTemplate.delete(redisTemplate.keys(APP_TOKEN_KEY_PREFIX + "*"));
    }
}
