package com.cs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 飞书多维表格连接器启动类
 *
 * @author livepulse
 * @since 2026-05-22
 */
@SpringBootApplication(scanBasePackages = {"com.cs", "org.springframework.boot.autoconfigure.admin"})
@EnableDiscoveryClient
@EnableScheduling
public class ConnFeishuMultiTableOpenApp {

    public static void main(String[] args) {
        SpringApplication.run(ConnFeishuMultiTableOpenApp.class, args);
    }
}
