Write-Host "========================================"
Write-Host "  WMS 后端服务启动器"
Write-Host "========================================"
Write-Host ""

$projectDir = "E:\TraeProjects\Springboot-vue-wms\Springboot-vue-wms\wms"
$mvnwPath = Join-Path $projectDir "mvnw.cmd"

Write-Host "项目目录: $projectDir"
Write-Host "Maven Wrapper: $mvnwPath"
Write-Host ""

if (-not (Test-Path $mvnwPath)) {
    Write-Host "错误: Maven Wrapper 未找到!" -ForegroundColor Red
    Write-Host "路径: $mvnwPath"
    Read-Host "按任意键退出..."
    exit 1
}

Write-Host "切换到项目目录..."
Set-Location $projectDir

Write-Host ""
Write-Host "正在启动 Spring Boot 服务..."
Write-Host "端口: 8090"
Write-Host ""
Write-Host "等待服务启动完成..."
Write-Host ""

& $mvnwPath spring-boot:run -DskipTests

Write-Host ""
Write-Host "========================================"
Write-Host "  服务已停止"
Write-Host "========================================"
Read-Host "按任意键退出..."
