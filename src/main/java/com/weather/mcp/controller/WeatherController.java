package com.weather.mcp.controller;

import com.weather.mcp.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * 天气 API 控制器
 * 提供 RESTful API 供 AI 或其他应用调用
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    /**
     * 获取当前天气
     * GET /api/weather?city=上海
     */
    @GetMapping
    public Mono<Map<String, Object>> getWeather(
            @RequestParam(defaultValue = "上海") String city) {
        return weatherService.getCurrentWeather(city);
    }

    /**
     * 获取天气预报
     * GET /api/weather/forecast?city=上海&days=3
     */
    @GetMapping("/forecast")
    public Mono<Map<String, Object>> getForecast(
            @RequestParam(defaultValue = "上海") String city,
            @RequestParam(defaultValue = "3") Integer days) {
        return weatherService.getForecast(city, days);
    }

    /**
     * 简单天气查询
     * GET /api/weather/simple?city=北京
     */
    @GetMapping("/simple")
    public Mono<Map<String, Object>> getSimpleWeather(
            @RequestParam(defaultValue = "上海") String city) {
        return weatherService.getCurrentWeather(city).map(result -> {
            // 简化返回格式
            Map<String, Object> simple = new HashMap<>();
            simple.put("city", result.get("city"));
            simple.put("temperature", ((Map<String, Object>) result.get("current")).get("temperature"));
            simple.put("weather", ((Map<String, Object>) result.get("current")).get("weather"));
            simple.put("humidity", ((Map<String, Object>) result.get("current")).get("humidity"));
            return simple;
        });
    }

    /**
     * 添加城市坐标
     * POST /api/weather/city
     */
    @PostMapping("/city")
    public Map<String, Object> addCity(
            @RequestParam String city,
            @RequestParam Double lat,
            @RequestParam Double lon) {
        weatherService.addCityCoordinate(city, lat, lon);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "城市坐标已添加: " + city);
        result.put("latitude", lat);
        result.put("longitude", lon);
        return result;
    }

    /**
     * 获取支持的城市列表
     * GET /api/weather/cities
     */
    @GetMapping("/cities")
    public Map<String, Object> getCities() {
        Map<String, Object> result = new HashMap<>();
        result.put("total", 20);
        result.put("cities", new String[]{
                "北京", "上海", "广州", "深圳", "杭州",
                "南京", "成都", "武汉", "西安", "重庆",
                "天津", "苏州", "台北", "香港",
                "New York", "London", "Tokyo", "Paris", "Seoul", "Singapore"
        });
        return result;
    }
}
