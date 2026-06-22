@echo off
chcp 65001 > nul
echo ========================================
echo   Starting WMS Backend Service...
echo ========================================
echo.

cd /d "e:\wmsproject\project\project\wms"

echo Project directory: %CD%
echo.
echo Starting Spring Boot service...
echo Port: 8090
echo.

if exist mvnw.cmd (
    echo Using Maven Wrapper...
    mvnw.cmd spring-boot:run -DskipTests
) else (
    echo Maven Wrapper not found, trying direct Java...
    if exist target\classes (
        java -cp target\classes com.wms.WmsApplication
    ) else (
        echo Error: No compiled classes found!
        echo Please build the project first using Maven.
        pause
        exit /b 1
    )
)

echo.
echo ========================================
echo   Service stopped
echo ========================================
pause