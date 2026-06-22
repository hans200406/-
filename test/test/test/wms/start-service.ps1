# Spring Boot 后端服务启动脚本
$ErrorActionPreference = "Stop"

Write-Host "========================================"
Write-Host "   正在启动 WMS 后端服务..."
Write-Host "========================================"
Write-Host ""

$projectDir = "e:\wmsproject\project\project\wms"
$classesDir = Join-Path $projectDir "target\classes"
$repoDir = Join-Path $env:USERPROFILE ".m2\repository"

Write-Host "项目目录: $projectDir"
Write-Host "类文件目录: $classesDir"
Write-Host ""

# 设置classpath
$classpath = $classesDir

# 添加所有Maven依赖
Write-Host "正在收集依赖..."
$jarFiles = Get-ChildItem -Path $repoDir -Filter "*.jar" -Recurse
foreach ($jar in $jarFiles) {
    $classpath += ";" + $jar.FullName
}

Write-Host "依赖收集完成，共 $($jarFiles.Count) 个JAR包"
Write-Host ""
Write-Host "正在启动服务..."
Write-Host ""

# 切换到项目目录并启动服务
Set-Location $projectDir
java -cp $classpath com.wms.WmsApplication

Write-Host ""
Write-Host "========================================"
Write-Host "   服务已停止！"
Write-Host "========================================"