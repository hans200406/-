@echo off
chcp 65001
echo ========================================
echo   正在启动 WMS 后端服务...
echo ========================================
echo.

set "PROJECT_DIR=E:\TraeProjects\Springboot-vue-wms\Springboot-vue-wms\wms"
set "CLASSES_DIR=%PROJECT_DIR%\target\classes"
set "REPO_DIR=%USERPROFILE%\.m2\repository"

echo 项目目录: %PROJECT_DIR%
echo 类文件目录: %CLASSES_DIR%
echo.

set "CLASSPATH=%CLASSES_DIR%"

rem 添加 Spring Boot 相关依赖
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\org\springframework\boot\spring-boot-starter-web\4.0.4\spring-boot-starter-web-4.0.4.jar"
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\org\springframework\boot\spring-boot\4.0.4\spring-boot-4.0.4.jar"
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\org\springframework\boot\spring-boot-autoconfigure\4.0.4\spring-boot-autoconfigure-4.0.4.jar"
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\org\springframework\spring-web\6.1.5\spring-web-6.1.5.jar"
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\org\springframework\spring-webmvc\6.1.5\spring-webmvc-6.1.5.jar"
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\org\springframework\spring-context\6.1.5\spring-context-6.1.5.jar"
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\org\springframework\spring-core\6.1.5\spring-core-6.1.5.jar"
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\org\springframework\spring-beans\6.1.5\spring-beans-6.1.5.jar"
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\org\springframework\spring-expression\6.1.5\spring-expression-6.1.5.jar"

rem 添加 MySQL 驱动
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\com\mysql\mysql-connector-j\8.3.0\mysql-connector-j-8.3.0.jar"

rem 添加 MyBatis-Plus
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\com\baomidou\mybatis-plus-spring-boot4-starter\3.5.15\mybatis-plus-spring-boot4-starter-3.5.15.jar"
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\com\baomidou\mybatis-plus\3.5.15\mybatis-plus-3.5.15.jar"
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\org\mybatis\mybatis\3.5.15\mybatis-3.5.15.jar"

rem 添加 Lombok
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\org\projectlombok\lombok\1.18.30\lombok-1.18.30.jar"

rem 添加 Jackson
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\com\fasterxml\jackson\core\jackson-databind\2.16.1\jackson-databind-2.16.1.jar"
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\com\fasterxml\jackson\core\jackson-core\2.16.1\jackson-core-2.16.1.jar"
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\com\fasterxml\jackson\core\jackson-annotations\2.16.1\jackson-annotations-2.16.1.jar"

rem 添加其他依赖
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\org\aspectj\aspectjweaver\1.9.22.1\aspectjweaver-1.9.22.1.jar"
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\org\apache\poi\poi\5.2.5\poi-5.2.5.jar"
set "CLASSPATH=%CLASSPATH%;%REPO_DIR%\org\apache\poi\poi-ooxml\5.2.5\poi-ooxml-5.2.5.jar"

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
