@echo off
chcp 65001
echo ========================================
echo   正在启动 WMS 后端服务...
echo ========================================
echo.

set "MAVEN_OPTS=-Xms512m -Xmx1024m"
set "PATH=C:\Program Files\apache-maven-3.9.6\bin;%PATH%"

cd /d "e:\wmsproject\project\project\wms"

echo 正在使用Maven启动Spring Boot...
echo.

mvn spring-boot:run

echo.
echo ========================================
echo   服务已停止！
echo ========================================
pause