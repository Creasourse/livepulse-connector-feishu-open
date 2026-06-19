package com.cs.service;

import com.cs.dto.FeishuApiResponse;
import com.cs.dto.FeishuTableListResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Scanner;

/**
 * 飞书测试辅助服务
 * 帮助动态获取和配置测试所需的参数
 *
 * @author livepulse
 * @since 2026-05-22
 */
@Slf4j
@Service
public class FeishuTestHelperService {

    @Autowired
    private FeishuApiService feishuApiService;

    /**
     * 交互式获取 app_token
     * 通过命令行交互让用户输入或选择 app_token
     *
     * @return app_token
     */
    public String getAppTokenInteractively() {
        return getAppTokenInteractively(null, null);
    }

    /**
     * 交互式获取 app_token（指定凭证）
     *
     * @param appId     应用ID
     * @param appSecret 应用密钥
     * @return app_token
     */
    public String getAppTokenInteractively(String appId, String appSecret) {
        log.info("========================================");
        log.info("飞书多维表格 app_token 配置助手");
        log.info("========================================");
        log.info("");

        Scanner scanner = new Scanner(System.in);

        try {
            // 如果提供了凭证，先验证
            if (appId != null && appSecret != null) {
                log.info("正在验证应用凭证...");
                try {
                    String accessToken = feishuApiService.getTenantAccessToken(appId, appSecret);
                    log.info("✅ 应用凭证验证成功");
                    log.info("");
                } catch (Exception e) {
                    log.error("❌ 应用凭证验证失败: {}", e.getMessage());
                    log.error("   请检查 app_id 和 app_secret 是否正确");
                    return null;
                }
            }

            // 显示获取 app_token 的方法
            log.info("如何获取多维表格的 app_token:");
            log.info("");
            log.info("方法1: 从飞书多维表格URL获取");
            log.info("  1. 在浏览器中打开你的飞书多维表格");
            log.info("  2. URL格式: https://xxx.feishu.cn/base/bascnVWXjYZabcdefg/workspace");
            log.info("                                    ↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑");
            log.info("  3. 复制 'bascn' 开头的完整字符串");
            log.info("");
            log.info("方法2: 使用已知的 app_token");
            log.info("  如果你已经知道某个多维表格的 app_token，直接输入即可");
            log.info("");
            log.info("========================================");
            log.info("");

            // 提示用户输入
            log.info("请输入 app_token (或输入 'q' 退出):");
            String appToken = scanner.nextLine().trim();

            // 退出检查
            if ("q".equalsIgnoreCase(appToken)) {
                log.info("用户取消输入");
                return null;
            }

            // 验证 app_token 格式
            if (appToken.isEmpty()) {
                log.error("❌ app_token 不能为空");
                return null;
            }

            if (!appToken.startsWith("bascn")) {
                log.warn("⚠️  app_token 格式可能不正确，应以 'bascn' 开头");
                log.warn("   当前值: {}", appToken);
                log.info("");
                log.info("是否继续使用此值? (y/n)");
                String confirm = scanner.nextLine().trim();
                if (!"y".equalsIgnoreCase(confirm)) {
                    log.info("已取消");
                    return null;
                }
            }

            // 如果有凭证，尝试验证 app_token
            if (appId != null && appSecret != null) {
                log.info("");
                log.info("正在验证 app_token...");
                try {
                    String accessToken = feishuApiService.getTenantAccessToken(appId, appSecret);
                    FeishuApiResponse<FeishuTableListResponse> response =
                            feishuApiService.getTableList(accessToken, appToken);

                    if (response != null && response.getCode() == 0) {
                        log.info("✅ app_token 验证成功!");
                        log.info("");
                        if (response.getData() != null && response.getData().getItems() != null) {
                            log.info("找到 {} 个数据表:", response.getData().getItems().size());
                            for (var table : response.getData().getItems()) {
                                log.info("  - {} (ID: {})", table.getName(), table.getTableId());
                            }
                        }
                        log.info("");
                        log.info("✅ 配置完成! app_token: {}", appToken);
                        return appToken;
                    } else {
                        log.error("❌ app_token 验证失败");
                        if (response != null) {
                            log.error("   错误码: {}", response.getCode());
                            log.error("   错误消息: {}", response.getMsg());
                        }
                        log.info("");
                        log.info("是否仍要使用此 app_token? (y/n)");
                        String confirm = scanner.nextLine().trim();
                        if ("y".equalsIgnoreCase(confirm)) {
                            return appToken;
                        }
                        return null;
                    }
                } catch (Exception e) {
                    log.error("❌ 验证失败: {}", e.getMessage());
                    log.info("");
                    log.info("是否仍要使用此 app_token? (y/n)");
                    String confirm = scanner.nextLine().trim();
                    if ("y".equalsIgnoreCase(confirm)) {
                        return appToken;
                    }
                    return null;
                }
            }

            // 没有凭证，直接返回
            log.info("✅ 配置完成! app_token: {}", appToken);
            return appToken;

        } finally {
            scanner.close();
        }
    }

    /**
     * 测试 app_token 是否有效
     *
     * @param appId     应用ID
     * @param appSecret 应用密钥
     * @param appToken  多维表格 app_token
     * @return 是否有效
     */
    public boolean testAppToken(String appId, String appSecret, String appToken) {
        try {
            String accessToken = feishuApiService.getTenantAccessToken(appId, appSecret);
            FeishuApiResponse<FeishuTableListResponse> response =
                    feishuApiService.getTableList(accessToken, appToken);

            return response != null && response.getCode() == 0;
        } catch (Exception e) {
            log.error("测试失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 获取可用的数据表列表
     *
     * @param appId     应用ID
     * @param appSecret 应用密钥
     * @param appToken  多维表格 app_token
     * @return 数据表列表
     */
    public FeishuTableListResponse getTableList(String appId, String appSecret, String appToken) {
        try {
            String accessToken = feishuApiService.getTenantAccessToken(appId, appSecret);
            FeishuApiResponse<FeishuTableListResponse> response =
                    feishuApiService.getTableList(accessToken, appToken);

            if (response != null && response.getCode() == 0) {
                return response.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("获取数据表列表失败: {}", e.getMessage());
            return null;
        }
    }
}
