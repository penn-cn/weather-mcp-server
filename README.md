# 🌤️ Weather MCP Server

基于 Spring AI 思想构建的天气查询服务。

## 📁 项目结构

```
weather-mcp-server/
├── pom.xml                           # Maven 配置
├── README.md                        # 本文档
└── src/main/
    ├── java/com/weather/mcp/
    │   ├── WeatherMcpApplication.java    # 启动类
    │   ├── ai/
    │   │   └── WeatherAiAssistant.java  # Spring AI 集成
    │   ├── config/
    │   │   └── McpServerConfig.java    # MCP 服务器配置
    │   ├── controller/
    │   │   ├── HealthController.java    # 健康检查
    │   │   ├── WeatherAiController.java # AI 友好 API
    │   │   └── WeatherController.java   # REST API
    │   └── service/
    │       └── WeatherService.java      # 天气服务
    └── resources/
        └── application.yml            # 应用配置
```

## 🚀 快速开始

### 1. 安装依赖

```bash
cd weather-mcp-server
./mvnw clean install
```

### 2. 运行服务

```bash
./mvnw spring-boot:run
```

服务将在 http://localhost:8080 启动

## 📡 API 接口

### 获取当前天气

```bash
GET /api/weather?city=上海
```

**参数：**
- `city`: 城市名称（支持中英文）

**响应示例：**
```json
{
  "city": "上海",
  "success": true,
  "current": {
    "temperature": "8°C",
    "feels_like": "6°C",
    "weather": "多云",
    "humidity": "65%",
    "wind_speed": "15 km/h"
  },
  "timestamp": "2026-02-11T15:00:00"
}
```

### 获取天气预报

```bash
GET /api/weather/forecast?city=上海&days=3
```

### AI 天气问答

```bash
POST /api/ai/weather/chat
Content-Type: application/json

{
  "city": "上海"
}
```

### 健康检查

```bash
GET /health
```

## 🌏 支持的城市

| 中国城市 | 国际城市 |
|---------|---------|
| 北京 | New York |
| 上海 | London |
| 广州 | Tokyo |
| 深圳 | Paris |
| 杭州 | Seoul |
| 成都 | Singapore |
| 武汉 | ... |
| 南京 | |
| 西安 | |
| 重庆 | |
| 天津 | |
| 台北 | |
| 香港 | |

## 🔧 技术栈

- **框架**: Spring Boot 3.3
- **AI**: Spring AI (集成 OpenAI)
- **HTTP Client**: WebClient (Reactive)
- **API**: Open-Meteo (免费，无需 API Key)

## 🏗️ 架构设计

```
┌─────────────────────────────────────────────────────┐
│                   Weather MCP Server                  │
├─────────────────────────────────────────────────────┤
│  REST API Layer                                      │
│  ├── WeatherController     → 标准 REST API           │
│  ├── WeatherAiController  → AI 友好格式              │
│  └── HealthController      → 健康检查                │
├─────────────────────────────────────────────────────┤
│  Service Layer                                       │
│  └── WeatherService      → 天气数据处理             │
├─────────────────────────────────────────────────────┤
│  AI Integration                                     │
│  └── WeatherAiAssistant → Spring AI 集成            │
├─────────────────────────────────────────────────────┤
│  External API                                       │
│  └── Open-Meteo API    → 天气数据源                 │
└─────────────────────────────────────────────────────┘
```

## 🎯 使用场景

### 1. AI 助手集成

```java
@Autowired
private WeatherService weatherService;

// 在 AI 助手中调用
public String getWeatherForAssistant(String city) {
    return weatherService.getCurrentWeather(city)
            .map(info -> formatForAi(info))
            .block();
}
```

### 2. MCP 工具

这个服务可以作为 MCP 工具供 AI 调用：

```json
{
  "name": "get_weather",
  "description": "获取城市天气信息",
  "url": "http://localhost:8080/api/weather"
}
```

### 3. 独立天气服务

直接调用 REST API 获取天气数据：

```bash
curl http://localhost:8080/api/weather?city=上海
```

## 📝 配置

编辑 `src/main/resources/application.yml`:

```yaml
server:
  port: 8080

# OpenAI 配置（可选）
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY:your-api-key}

# 天气 API 配置
weather:
  api:
    base-url: https://api.open-meteo.com
```

## 🧪 测试

```bash
# 测试天气查询
curl http://localhost:8080/api/weather?city=上海

# 测试天气预报
curl http://localhost:8080/api/weather/forecast?city=北京&days=3

# 健康检查
curl http://localhost:8080/health
```

## 📄 License

MIT
