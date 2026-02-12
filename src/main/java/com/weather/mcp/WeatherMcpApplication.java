package com.weather.mcp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 天气 MCP 服务
 * 使用 Spring AI 思想构建的天气查询服务
 */
@SpringBootApplication
@RestController
public class WeatherMcpApplication {

    private final WebClient weatherClient = WebClient.builder()
            .baseUrl("https://api.open-meteo.com")
            .build();

    public static void main(String[] args) {
        SpringApplication.run(WeatherMcpApplication.class, args);
    }

    /**
     * 获取天气信息
     */
    @GetMapping("/api/weather")
    public Mono<Map<String, Object>> getWeather(
            @RequestParam(defaultValue = "31.2304") Double lat,
            @RequestParam(defaultValue = "121.4737") Double lon,
            @RequestParam(defaultValue = "1") Integer days) {

        return weatherClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1/forecast")
                        .queryParam("latitude", lat)
                        .queryParam("longitude", lon)
                        .queryParam("current", "temperature_2m,relative_humidity_2m,apparent_temperature,weather_code")
                        .queryParam("daily", "temperature_2m_max,temperature_2m_min,sunrise,sunset,weather_code")
                        .queryParam("timezone", "auto")
                        .queryParam("forecast_days", Math.min(days, 7))
                        .build())
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", true);
                    result.put("timestamp", LocalDateTime.now().toString());
                    result.put("location", Map.of(
                            "latitude", lat,
                            "longitude", lon
                    ));
                    result.put("data", response);
                    return result;
                });
    }

    /**
     * 简单天气查询（兼容 AI 调用）
     */
    @GetMapping("/api/weather/simple")
    public Mono<Map<String, Object>> getSimpleWeather(
            @RequestParam(defaultValue = "shanghai") String city) {

        Map<String, Double> cityCoords = getCityCoordinates(city);
        
        return weatherClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1/forecast")
                        .queryParam("latitude", cityCoords.getOrDefault("lat", 31.2304))
                        .queryParam("longitude", cityCoords.getOrDefault("lon", 121.4737))
                        .queryParam("current", "temperature_2m,relative_humidity_2m,weather_code")
                        .queryParam("timezone", "auto")
                        .build())
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("city", city);
                    result.put("success", true);
                    result.put("temperature", getNestedValue(response, "current", "temperature_2m") + "°C");
                    result.put("humidity", getNestedValue(response, "current", "relative_humidity_2m") + "%");
                    result.put("weather", getWeatherDescription(
                            ((Number) getNestedValue(response, "current", "weather_code")).intValue()));
                    result.put("timestamp", LocalDateTime.now().toString());
                    return result;
                });
    }

    /**
     * 健康检查
     */
    @GetMapping("/api/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("service", "weather-mcp-server");
        result.put("timestamp", LocalDateTime.now().toString());
        return result;
    }

    /**
     * 获取城市坐标
     */
    private Map<String, Double> getCityCoordinates(String city) {
        Map<String, Double> coords = new HashMap<>();
        coords.put("lat", 31.2304);
        coords.put("lon", 121.4737);
        
        switch (city.toLowerCase()) {
            case "beijing", "北京" -> { coords.put("lat", 39.9042); coords.put("lon", 116.4074); }
            case "shanghai", "上海" -> { coords.put("lat", 31.2304); coords.put("lon", 121.4737); }
            case "guangzhou", "广州" -> { coords.put("lat", 23.1291); coords.put("lon", 113.2644); }
            case "shenzhen", "深圳" -> { coords.put("lat", 22.5431); coords.put("lon", 114.0579); }
            case "hangzhou", "杭州" -> { coords.put("lat", 30.2741); coords.put("lon", 120.1551); }
            case "chengdu", "成都" -> { coords.put("lat", 30.5728); coords.put("lon", 104.0668); }
        }
        
        return coords;
    }

    /**
     * 获取嵌套值
     */
    private Object getNestedValue(Map<?, ?> map, String... keys) {
        Object current = map;
        for (String key : keys) {
            if (current instanceof Map) {
                current = ((Map<?, ?>) current).get(key);
            } else {
                return null;
            }
        }
        return current;
    }

    /**
     * 天气代码转描述
     */
    private String getWeatherDescription(int code) {
        return switch (code) {
            case 0 -> "晴朗";
            case 1 -> "基本晴朗";
            case 2 -> "多云";
            case 3 -> "阴天";
            case 45, 48 -> "雾";
            case 51, 53, 55 -> "毛毛雨";
            case 61, 63, 65 -> "雨";
            case 71, 73, 75 -> "雪";
            case 80, 81, 82 -> "阵雨";
            case 95, 96, 99 -> "雷暴";
            default -> "未知天气";
        };
    }
}
