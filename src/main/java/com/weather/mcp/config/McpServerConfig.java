package com.weather.mcp.config;

import org.springframework.ai.mcp.spec.McpSchema;
import org.springframework.ai.mcp.server.McpServer;
import org.springframework.ai.mcp.server.McpServer.AsyncTaskExecutor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.concurrent.Executor;

/**
 * MCP 服务器配置
 * 使用 Spring AI MCP 服务器
 */
@Configuration
public class McpServerConfig {

    @Bean
    public Executor mcpTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("mcp-");
        executor.initialize();
        return executor;
    }

    @Bean
    public McpServer mcpServer(Executor mcpTaskExecutor) {
        return McpServer.builder(mcpTaskExecutor)
                .name("weather-server")
                .version("1.0.0")
                .build();
    }
}
