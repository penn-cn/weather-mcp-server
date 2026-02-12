package com.weather.mcp.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查控制器
 */
@RestController
public class HealthController {

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("service", "weather-mcp-server");
        result.put("version", "1.0.0");
        result.put("timestamp", LocalDateTime.now().toString());
        return result;
    }

    @GetMapping("/")
    public Map<String, Object> info() {
        Map<String, Object> result = new HashMap<>();
        result.put("service", "Weather MCP Server");
        result.put("version", "1.0.0");
        result.put("description", "基于 Spring AI 思想的天气查询服务");
        result.put("endpoints", Map.of(
                "weather", "GET /api/weather?city=上海",
                "forecast", "GET /api/weather/forecast?city=上海&days=3",
                "ai-chat", "POST /api/ai/weather/chat {\"city\": \"上海\"}",
                "health", "GET /health"
        ));
        result.put("documentation", "查看 /api/weather/cities 获取支持的城市列表");
        return result;
    }
}
