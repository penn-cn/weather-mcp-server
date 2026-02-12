package com.weather.mcp.service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 天气服务
 * 使用 Open-Meteo API（免费，无需 API Key）
 */
@Service
public class WeatherService {

    private final WebClient weatherClient = WebClient.builder()
            .baseUrl("https://api.open-meteo.com")
            .build();

    // 城市坐标缓存
    private static final Map<String, double[]> CITY_COORDS = new ConcurrentHashMap<>();

    static {
        // 中国城市
        CITY_COORDS.put("北京", new double[]{39.9042, 116.4074});
        CITY_COORDS.put("beijing", new double[]{39.9042, 116.4074});
        CITY_COORDS.put("上海", new double[]{31.2304, 121.4737});
        CITY_COORDS.put("shanghai", new double[]{31.2304, 121.4737});
        CITY_COORDS.put("广州", new double[]{23.1291, 113.2644});
        CITY_COORDS.put("guangzhou", new double[]{23.1291, 113.2644});
        CITY_COORDS.put("深圳", new double[]{22.5431, 114.0579});
        CITY_COORDS.put("shenzhen", new double[]{22.5431, 114.0579});
        CITY_COORDS.put("杭州", new double[]{30.2741, 120.1551});
        CITY_COORDS.put("hangzhou", new double[]{30.2741, 120.1551});
        CITY_COORDS.put("南京", new double[]{32.0603, 118.7969});
        CITY_COORDS.put("nanjing", new double[]{32.0603, 118.7969});
        CITY_COORDS.put("成都", new double[]{30.5728, 104.0668});
        CITY_COORDS.put("chengdu", new double[]{30.5728, 104.0668});
        CITY_COORDS.put("武汉", new double[]{30.5928, 114.3055});
        CITY_COORDS.put("wuhan", new double[]{30.5928, 114.3055});
        CITY_COORDS.put("西安", new double[]{34.3416, 108.9398});
        CITY_COORDS.put("xian", new double[]{34.3416, 108.9398});
        CITY_COORDS.put("重庆", new double[]{29.5630, 106.5516});
        CITY_COORDS.put("chongqing", new double[]{29.5630, 106.5516});
        CITY_COORDS.put("天津", new double[]{39.0842, 117.2009});
        CITY_COORDS.put("tianjin", new double[]{39.0842, 117.2009});
        CITY_COORDS.put("苏州", new double[]{31.2989, 120.5853});
        CITY_COORDS.put("suzhou", new double[]{31.2989, 120.5853});
        CITY_COORDS.put("台北", new double[]{25.0330, 121.5654});
        CITY_COORDS.put("taipei", new double[]{25.0330, 121.5654});
        CITY_COORDS.put("香港", new double[]{22.3193, 114.1694});
        CITY_COORDS.put("hongkong", new double[]{22.3193, 114.1694});
        
        // 国际城市
        CITY_COORDS.put("new york", new double[]{40.7128, -74.0060});
        CITY_COORDS.put("london", new double[]{51.5074, -0.1278});
        CITY_COORDS.put("tokyo", new double[]{35.6762, 139.6503});
        CITY_COORDS.put("paris", new double[]{48.8566, 2.3522});
        CITY_COORDS.put("sydney", new double[]{-33.8688, 151.2093});
        CITY_COORDS.put("seoul", new double[]{37.5665, 126.9780});
        CITY_COORDS.put("singapore", new double[]{1.3521, 103.8198});
    }

    /**
     * 获取当前天气
     */
    public Mono<Map<String, Object>> getCurrentWeather(String city) {
        double[] coords = getCityCoordinates(city);
        
        return weatherClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1/forecast")
                        .queryParam("latitude", coords[0])
                        .queryParam("longitude", coords[1])
                        .queryParam("current", 
                                "temperature_2m,relative_humidity_2m,apparent_temperature," +
                                "precipitation,rain,showers,snowfall,weather_code," +
                                "cloud_cover,wind_speed_10m")
                        .queryParam("timezone", "auto")
                        .build())
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("city", city);
                    result.put("success", true);
                    result.put("timestamp", LocalDateTime.now().toString());
                    result.put("latitude", coords[0]);
                    result.put("longitude", coords[1]);
                    
                    // 当前天气
                    Map<String, Object> current = new HashMap<>();
                    current.put("temperature", getNestedValue(response, "current", "temperature_2m") + "°C");
                    current.put("feels_like", getNestedValue(response, "current", "apparent_temperature") + "°C");
                    current.put("humidity", getNestedValue(response, "current", "relative_humidity_2m") + "%");
                    current.put("weather", getWeatherDescription(
                            ((Number) getNestedValue(response, "current", "weather_code")).intValue()));
                    current.put("precipitation", getNestedValue(response, "current", "precipitation") + " mm");
                    current.put("cloud_cover", getNestedValue(response, "current", "cloud_cover") + "%");
                    current.put("wind_speed", getNestedValue(response, "current", "wind_speed_10m") + " km/h");
                    result.put("current", current);
                    
                    return result;
                });
    }

    /**
     * 获取天气预报
     */
    public Mono<Map<String, Object>> getForecast(String city, int days) {
        double[] coords = getCityCoordinates(city);
        
        return weatherClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1/forecast")
                        .queryParam("latitude", coords[0])
                        .queryParam("longitude", coords[1])
                        .queryParam("daily", 
                                "temperature_2m_max,temperature_2m_min," +
                                "sunrise,sunset,uv_index_max,weather_code," +
                                "precipitation_sum,precipitation_probability_max")
                        .queryParam("timezone", "auto")
                        .queryParam("forecast_days", Math.min(Math.max(days, 1), 7))
                        .build())
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("city", city);
                    result.put("success", true);
                    result.put("timestamp", LocalDateTime.now().toString());
                    result.put("latitude", coords[0]);
                    result.put("longitude", coords[1]);
                    result.put("timezone", response.get("timezone"));
                    result.put("forecast_days", Math.min(Math.max(days, 1), 7));
                    result.put("data", response.get("daily"));
                    return result;
                });
    }

    /**
     * 获取城市坐标
     */
    private double[] getCityCoordinates(String city) {
        return CITY_COORDS.getOrDefault(city, CITY_COORDS.get("上海"));
    }

    /**
     * 添加城市坐标
     */
    public void addCityCoordinate(String city, double lat, double lon) {
        CITY_COORDS.put(city, new double[]{lat, lon});
        CITY_COORDS.put(city.toLowerCase(), new double[]{lat, lon});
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
                return "N/A";
            }
        }
        return current != null ? current : "N/A";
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
            default -> "未知天气 (" + code + ")";
        };
    }
}
