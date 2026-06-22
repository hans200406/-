@echo off
chcp 65001
echo ========================================
echo   正在启动 WMS 后端服务...
echo ========================================
echo.
echo 当前目录: %CD%
echo.
echo 正在查找 Maven Wrapper...
if exist "%~dp0mvnw.cmd" (
    echo 找到 mvnw.cmd
    echo.
    echo 正在启动后端服务...
    cd /d "%~dp0"
    call "%~dp0mvnw.cmd" spring-boot:run -DskipTests
) else (
    echo 错误: mvnw.cmd 未找到！
    pause
    exit /b 1
)
echo.
echo ========================================
echo   服务已停止！
echo ========================================
pause
