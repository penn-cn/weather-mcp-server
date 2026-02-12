#!/bin/bash
# Weather MCP Server 快速启动脚本

echo "🌤️ Weather MCP Server"
echo "===================="
echo ""

# 检查 Maven
if command -v mvn &> /dev/null; then
    echo "✅ Maven 已安装"
    echo ""
    echo "🚀 启动服务..."
    mvn spring-boot:run
else
    echo "❌ Maven 未安装"
    echo ""
    echo "请先安装 Maven:"
    echo "  brew install maven"
    echo ""
    echo "或者直接使用 Docker 运行:"
    echo "  docker run -p 8080:8080 weather-mcp-server"
fi
