package com.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cs.entity.FeishuApp;
import com.cs.exception.CommonException;
import com.cs.mapper.FeishuAppMapper;
import com.cs.param.FeishuAppPageParam;
import com.cs.param.FeishuAppParam;
import com.cs.service.FeishuApiService;
import com.cs.service.FeishuAppService;
import com.cs.vo.FeishuAppVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 飞书应用服务实现
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Slf4j
@Service
public class FeishuAppServiceImpl implements FeishuAppService {

    @Autowired
    private FeishuAppMapper feishuAppMapper;

    @Autowired
    private FeishuApiService feishuApiService;

    @Override
    public IPage<FeishuAppVO> pageList(FeishuAppPageParam param) throws CommonException {
        try {
            Page<FeishuApp> page = new Page<>(param.getPageNum(), param.getPageSize());

            LambdaQueryWrapper<FeishuApp> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FeishuApp::getIsEnabled, 1);

            // 查询条件
            if (StringUtils.hasText(param.getAppName())) {
                queryWrapper.like(FeishuApp::getAppName, param.getAppName());
            }
            if (StringUtils.hasText(param.getAppId())) {
                queryWrapper.like(FeishuApp::getAppId, param.getAppId());
            }
            if (StringUtils.hasText(param.getCompanyName())) {
                queryWrapper.like(FeishuApp::getCompanyName, param.getCompanyName());
            }
            if (param.getIsEnabled() != null) {
                queryWrapper.eq(FeishuApp::getIsEnabled, param.getIsEnabled());
            }

            // 按创建时间倒序
            queryWrapper.orderByDesc(FeishuApp::getCreateTime);

            IPage<FeishuApp> pageResult = feishuAppMapper.selectPage(page, queryWrapper);

            // 转换为VO
            IPage<FeishuAppVO> voPage = pageResult.convert(this::convertToVO);

            log.info("查询飞书应用列表成功，页码: {}, 总记录数: {}", param.getPageNum(), voPage.getTotal());
            return voPage;
        } catch (Exception e) {
            log.error("分页查询飞书应用列表失败", e);
            throw new CommonException("分页查询飞书应用列表失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveOrUpdate(FeishuAppParam param) throws CommonException {
        try {
            FeishuApp entity = new FeishuApp();
            BeanUtils.copyProperties(param, entity);

            boolean result;
            if (param.getId() != null) {
                // 更新
                entity.setUpdateTime(LocalDateTime.now());
                result = feishuAppMapper.updateById(entity) > 0;
                log.info("Updated Feishu app: {}", param.getId());
            } else {
                // 新增
                entity.setCreateTime(LocalDateTime.now());
                entity.setIsEnabled(1);
                result = feishuAppMapper.insert(entity) > 0;
                log.info("Created new Feishu app: {}", entity.getId());
            }

            return result;
        } catch (Exception e) {
            log.error("保存或更新飞书应用失败", e);
            throw new CommonException("保存或更新飞书应用失败: " + e.getMessage());
        }
    }

    @Override
    public FeishuAppVO getDetailById(Long id) throws CommonException {
        try {
            FeishuApp entity = feishuAppMapper.selectById(id);
            if (entity == null) {
                throw new CommonException("飞书应用不存在");
            }
            return convertToVO(entity);
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("查询飞书应用详情失败", e);
            throw new CommonException("查询飞书应用详情失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteById(Long id) throws CommonException {
        try {
            boolean result = feishuAppMapper.deleteById(id) > 0;
            if (!result) {
                throw new CommonException("飞书应用不存在");
            }
            log.info("Deleted Feishu app: {}", id);
            return true;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("删除飞书应用失败", e);
            throw new CommonException("删除飞书应用失败: " + e.getMessage());
        }
    }

    @Override
    public Boolean testConnection(FeishuAppParam param) throws CommonException {
        try {
            if (param.getAppId() == null || param.getAppId().isEmpty()) {
                throw new CommonException("应用ID不能为空");
            }
            if (param.getAppSecret() == null || param.getAppSecret().isEmpty()) {
                throw new CommonException("应用密钥不能为空");
            }

            // 尝试获取租户访问令牌来测试配置是否正确
            String accessToken = feishuApiService.getTenantAccessToken(param.getAppId(), param.getAppSecret());

            if (accessToken != null && !accessToken.isEmpty()) {
                log.info("Successfully tested connection for Feishu app: {}", param.getAppName());
                return true;
            } else {
                throw new CommonException("无法获取访问令牌，请检查应用配置");
            }
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("测试飞书应用配置失败", e);
            throw new CommonException("测试飞书应用配置失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String refreshAccessToken(Long id) throws CommonException {
        try {
            FeishuApp entity = feishuAppMapper.selectById(id);
            if (entity == null) {
                throw new CommonException("飞书应用不存在");
            }

            if (entity.getIsEnabled() == null || entity.getIsEnabled() == 0) {
                throw new CommonException("应用未启用");
            }

            // 调用API获取新的访问令牌
            String accessToken = feishuApiService.getTenantAccessToken(entity.getAppId(), entity.getAppSecret());

            // 计算过期时间（飞书token有效期2小时，提前10分钟刷新）
            LocalDateTime expireTime = LocalDateTime.now().plusHours(2).minusMinutes(10);

            // 更新数据库
            entity.setAccessToken(accessToken);
            entity.setTokenExpireTime(expireTime);
            feishuAppMapper.updateById(entity);

            log.info("刷新访问令牌成功，应用ID: {}", id);
            return accessToken;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("刷新访问令牌失败", e);
            throw new CommonException("刷新访问令牌失败: " + e.getMessage());
        }
    }

    @Override
    public String getAccessToken(Long id) throws CommonException {
        try {
            FeishuApp entity = feishuAppMapper.selectById(id);
            if (entity == null) {
                throw new CommonException("飞书应用不存在");
            }
            if (entity.getIsEnabled() == null || entity.getIsEnabled() == 0) {
                throw new CommonException("应用未启用");
            }

            // 检查token是否存在或是否过期
            if (entity.getAccessToken() == null ||
                entity.getTokenExpireTime() == null ||
                entity.getTokenExpireTime().isBefore(LocalDateTime.now())) {

                // token过期或不存在，自动刷新
                log.info("访问令牌过期或不存在，自动刷新，应用ID: {}", id);
                return refreshAccessToken(id);
            }

            return entity.getAccessToken();
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取访问令牌失败", e);
            throw new CommonException("获取访问令牌失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean toggleEnabled(Long id) throws CommonException {
        try {
            FeishuApp entity = feishuAppMapper.selectById(id);
            if (entity == null) {
                throw new CommonException("飞书应用不存在");
            }

            // 切换启用状态
            Integer newStatus = 1;
            if (entity.getIsEnabled() == 1) {
                newStatus = 0;
            } else {
                newStatus = 1;
            }
            entity.setIsEnabled(newStatus);
            boolean result = feishuAppMapper.updateById(entity) > 0;

            log.info("切换应用启用状态，应用ID: {}, 新状态: {}", id, newStatus);
            return true;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("切换启用状态失败", e);
            throw new CommonException("切换启用状态失败: " + e.getMessage());
        }
    }

    /**
     * 转换为VO对象
     */
    private FeishuAppVO convertToVO(FeishuApp entity) {
        FeishuAppVO vo = new FeishuAppVO();
        BeanUtils.copyProperties(entity, vo);

        // 隐藏部分密钥信息
        if (entity.getAppSecret() != null && entity.getAppSecret().length() > 10) {
            String secret = entity.getAppSecret();
            vo.setAppSecret(secret.substring(0, 6) + "******" + secret.substring(secret.length() - 4));
        }

        return vo;
    }
}
