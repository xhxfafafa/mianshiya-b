package com.yupi.mianshiya.config;

import com.volcengine.ark.runtime.service.ArkService;
import lombok.Data;
import okhttp3.ConnectionPool;
import okhttp3.Dispatcher;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
@ConfigurationProperties(prefix = "ai")
@Data
public class AiConfig {

    /**
     * API Key
     */
    private String apiKey;

    /**
     * 接口地址
     */
    private String baseUrl;

    /**
     * 默认模型
     */
    private String model;

    /**
     * 注册 ArkService Bean
     */
    @Bean
    public ArkService arkService() {
        ConnectionPool connectionPool = new ConnectionPool(5, 1, TimeUnit.SECONDS);
        Dispatcher dispatcher = new Dispatcher();
        dispatcher.setMaxRequests(20);
        dispatcher.setMaxRequestsPerHost(5);

        return ArkService.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .connectionPool(connectionPool)
                .dispatcher(dispatcher)
                .build();
    }
}