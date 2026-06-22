@echo off
chcp 65001
echo ========================================
echo   正在启动 WMS 后端服务...
echo ========================================
echo.

set "PROJECT_DIR=e:\wmsproject\project\project\wms"
set "CLASSES_DIR=%PROJECT_DIR%\target\classes"
set "REPO_DIR=%USERPROFILE%\.m2\repository"

echo 项目目录: %PROJECT_DIR%
echo 类文件目录: %CLASSES_DIR%
echo.

set "CLASSPATH=%CLASSES_DIR%"

rem 添加所有Maven依赖
for /r "%REPO_DIR%" %%f in (*.jar) do (
    set "CLASSPATH=!CLASSPATH!;%%f"
)

echo 类路径设置完成
echo.
echo 正在启动服务...
echo.

cd /d "%PROJECT_DIR%"
java -cp "%CLASSPATH%" com.wms.WmsApplication

echo.
echo ========================================
echo   服务已停止！
echo ========================================
pause