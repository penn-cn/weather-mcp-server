package com.weather.mcp.controller;

import com.weather.mcp.ai.WeatherAiAssistant;
import com.weather.mcp.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * Spring AI 天气控制器
 * 展示如何使用 Spring AI 集成天气服务
 */
@RestController
@RequestMapping("/api/ai/weather")
public class WeatherAiController {

    @Autowired
    private WeatherService weatherService;

    @Autowired
    private WeatherAiAssistant weatherAiAssistant;

    /**
     * AI 天气问答
     * POST /api/ai/weather/chat
     */
    @PostMapping("/chat")
    public Mono<Map<String, Object>> chat(@RequestBody Map<String, Object> request) {
        String city = (String) request.getOrDefault("city", "上海");
        
        return weatherAiAssistant.getWeatherAnswer(city)
                .map(answer -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", true);
                    result.put("city", city);
                    result.put("answer", answer);
                    return result;
                });
    }

    /**
     * 获取当前天气（AI 友好格式）
     * GET /api/ai/weather/current?city=上海
     */
    @GetMapping("/current")
    public Mono<Map<String, Object>> getCurrentWeather(
            @RequestParam(defaultValue = "上海") String city) {
        return weatherService.getCurrentWeather(city)
                .map(weatherInfo -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("city", weatherInfo.get("city"));
                    result.put("timestamp", weatherInfo.get("timestamp"));
                    
                    // AI 友好的格式
                    Map<String, Object> parsed = parseWeatherInfo(weatherInfo);
                    result.put("weather", parsed);
                    
                    return result;
                });
    }

    /**
     * 解析天气信息为 AI 友好格式
     */
    private Map<String, Object> parseWeatherInfo(Map<String, Object> weatherInfo) {
        Map<String, Object> result = new HashMap<>();
        
        if (weatherInfo.get("current") instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> current = (Map<String, Object>) weatherInfo.get("current");
            
            // 提取数值
            String tempStr = (String) current.get("temperature");
            String humidityStr = (String) current.get("humidity");
            String weatherStr = (String) current.get("weather");
            
            result.put("temperature_celsius", extractNumber(tempStr));
            result.put("humidity_percent", extractNumber(humidityStr));
            result.put("description", weatherStr);
            result.put("condition", getWeatherCondition(weatherStr));
        }
        
        return result;
    }

    /**
     * 从字符串提取数值
     */
    private double extractNumber(String str) {
        try {
            return Double.parseDouble(str.replaceAll("[^0-9.-]", ""));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /**
     * 获取天气条件（用于 AI 判断）
     */
    private String getWeatherCondition(String weather) {
        if (weather.contains("晴")) return "CLEAR";
        if (weather.contains("多云") || weather.contains("阴")) return "CLOUDY";
        if (weather.contains("雨")) return "RAINY";
        if (weather.contains("雪")) return "SNOWY";
        if (weather.contains("雾")) return "FOGGY";
        if (weather.contains("雷")) return "THUNDER";
        return "UNKNOWN";
    }
}
