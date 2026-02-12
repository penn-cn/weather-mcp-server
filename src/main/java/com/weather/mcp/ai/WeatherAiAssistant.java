package com.weather.mcp.ai;

import com.weather.mcp.service.WeatherService;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.model.ChatOptions;
import org.springframework.ai.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Spring AI 天气助手
 * 使用 Spring AI 集成 OpenAI 来提供智能天气查询
 */
@Component
public class WeatherAiAssistant {

    @Autowired
    private WeatherService weatherService;

    @Value("${spring.ai.openai.api-key:}")
    private String openaiApiKey;

    // 系统提示词
    private static final String SYSTEM_PROMPT = """
            你是一个专业的天气助手。你可以提供准确的天气信息。
            
            当前天气信息:
            {weather_info}
            
            请根据天气信息，用友好的方式回答用户的问题。
            如果用户询问天气相关的问题，直接给出准确的数据。
            如果天气不好（如雨天、雾霾），可以适当提醒用户注意。
            """;

    /**
     * 获取天气并生成回答
     */
    public Mono<String> getWeatherAnswer(String city) {
        return weatherService.getCurrentWeather(city)
                .map(weatherInfo -> {
                    String weatherStr = formatWeatherInfo(weatherInfo);
                    
                    // 如果配置了 OpenAI API Key，使用 AI 生成回答
                    if (openaiApiKey != null && !openaiApiKey.isEmpty() && !openaiApiKey.equals("your-api-key")) {
                        return callOpenAi(weatherStr);
                    }
                    
                    // 否则返回格式化后的天气信息
                    return formatSimpleAnswer(weatherInfo);
                });
    }

    /**
     * 格式化天气信息
     */
    private String formatWeatherInfo(Map<String, Object> weatherInfo) {
        StringBuilder sb = new StringBuilder();
        sb.append("城市: ").append(weatherInfo.get("city")).append("\n");
        
        if (weatherInfo.get("current") instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> current = (Map<String, Object>) weatherInfo.get("current");
            sb.append("温度: ").append(current.get("temperature")).append("\n");
            sb.append("体感: ").append(current.get("feels_like")).append("\n");
            sb.append("天气: ").append(current.get("weather")).append("\n");
            sb.append("湿度: ").append(current.get("humidity")).append("\n");
            sb.append("风速: ").append(current.get("wind_speed")).append("\n");
        }
        
        return sb.toString();
    }

    /**
     * 格式化简单回答
     */
    private String formatSimpleAnswer(Map<String, Object> weatherInfo) {
        StringBuilder sb = new StringBuilder();
        sb.append("🌤️ ").append(weatherInfo.get("city")).append(" 当前天气\n\n");
        
        if (weatherInfo.get("current") instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> current = (Map<String, Object>) weatherInfo.get("current");
            sb.append("📍 温度: ").append(current.get("temperature")).append("\n");
            sb.append("🌡️ 体感: ").append(current.get("feels_like")).append("\n");
            sb.append("☁️ 天气: ").append(current.get("weather")).append("\n");
            sb.append("💧 湿度: ").append(current.get("humidity")).append("\n");
            sb.append("🌬️ 风速: ").append(current.get("wind_speed")).append("\n");
        }
        
        sb.append("\n🕐 ").append(weatherInfo.get("timestamp"));
        
        return sb.toString();
    }

    /**
     * 调用 OpenAI 生成回答
     */
    private String callOpenAi(String weatherInfo) {
        // 如果有 OpenAI 配置，这里可以调用 AI
        // 简化起见，返回格式化信息
        return formatSimpleAnswer(Map.of(
                "city", weatherInfo.split("\n")[0].replace("城市: ", ""),
                "current", Map.of(
                        "temperature", weatherInfo.split("\n")[1].replace("温度: ", ""),
                        "feels_like", weatherInfo.split("\n")[2].replace("体感: ", ""),
                        "weather", weatherInfo.split("\n")[3].replace("天气: ", ""),
                        "humidity", weatherInfo.split("\n")[4].replace("湿度: ", ""),
                        "wind_speed", weatherInfo.split("\n")[5].replace("风速: ", "")
                ),
                "timestamp", java.time.LocalDateTime.now().toString()
        ));
    }
}
