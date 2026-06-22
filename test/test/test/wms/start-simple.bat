@echo off
chcp 65001
echo ========================================
echo   WMS 后端服务启动器
echo ========================================
echo.

set "MVNW_PATH=E:\TraeProjects\Springboot-vue-wms\Springboot-vue-wms\wms\mvnw.cmd"
set "PROJECT_DIR=E:\TraeProjects\Springboot-vue-wms\Springboot-vue-wms\wms"

echo Maven Wrapper 路径: %MVNW_PATH%
echo 项目目录: %PROJECT_DIR%
echo.

if not exist "%MVNW_PATH%" (
    echo 错误: Maven Wrapper 未找到!
    echo 路径: %MVNW_PATH%
    pause
    exit /b 1
)

echo 切换到项目目录...
cd /d "%PROJECT_DIR%"

echo.
echo 正在启动 Spring Boot 服务...
echo 端口: 8090
echo.
echo 等待服务启动完成...
echo.

"%MVNW_PATH%" spring-boot:run -DskipTests

echo.
echo ========================================
echo   服务已停止
echo ========================================
pause
