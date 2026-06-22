# Spring Boot Backend Service Launcher
$ErrorActionPreference = "Stop"

Write-Host "========================================"
Write-Host "   Starting WMS Backend Service..."
Write-Host "========================================"
Write-Host ""

$projectDir = "e:\wmsproject\project\project\wms"
$classesDir = Join-Path $projectDir "target\classes"
$repoDir = Join-Path $env:USERPROFILE ".m2\repository"

Write-Host "Project directory: $projectDir"
Write-Host "Classes directory: $classesDir"
Write-Host ""

# Set up classpath
$classpath = $classesDir

# Collect all necessary dependencies
Write-Host "Collecting dependencies..."

# Add Spring Boot dependencies
$springBootDirs = @(
    "org/springframework/boot/spring-boot-starter-web",
    "org/springframework/boot/spring-boot",
    "org/springframework/boot/spring-boot-autoconfigure",
    "org/springframework/boot/spring-boot-starter-logging"
)

foreach ($dir in $springBootDirs) {
    $depPath = Join-Path $repoDir $dir
    if (Test-Path $depPath) {
        Get-ChildItem -Path $depPath -Filter "*.jar" | ForEach-Object {
            $classpath += ";" + $_.FullName
        }
    }
}

# Add Spring framework dependencies
$springDirs = @(
    "org/springframework/spring-web",
    "org/springframework/spring-webmvc",
    "org/springframework/spring-context",
    "org/springframework/spring-core",
    "org/springframework/spring-beans",
    "org/springframework/spring-expression",
    "org/springframework/spring-jdbc",
    "org/springframework/spring-tx"
)

foreach ($dir in $springDirs) {
    $depPath = Join-Path $repoDir $dir
    if (Test-Path $depPath) {
        Get-ChildItem -Path $depPath -Filter "*.jar" | ForEach-Object {
            $classpath += ";" + $_.FullName
        }
    }
}

# Add MyBatis Plus dependencies
$mybatisDirs = @(
    "com/baomidou/mybatis-plus-spring-boot4-starter",
    "com/baomidou/mybatis-plus",
    "org/mybatis/mybatis"
)

foreach ($dir in $mybatisDirs) {
    $depPath = Join-Path $repoDir $dir
    if (Test-Path $depPath) {
        Get-ChildItem -Path $depPath -Filter "*.jar" | ForEach-Object {
            $classpath += ";" + $_.FullName
        }
    }
}

# Add MySQL driver
$mysqlPath = Join-Path $repoDir "com/mysql"
if (Test-Path $mysqlPath) {
    Get-ChildItem -Path $mysqlPath -Filter "*.jar" -Recurse | ForEach-Object {
        $classpath += ";" + $_.FullName
    }
}

# Add Lombok
$lombokPath = Join-Path $repoDir "org/projectlombok"
if (Test-Path $lombokPath) {
    Get-ChildItem -Path $lombokPath -Filter "*.jar" -Recurse | ForEach-Object {
        $classpath += ";" + $_.FullName
    }
}

# Add Jackson
$jacksonPath = Join-Path $repoDir "com/fasterxml/jackson"
if (Test-Path $jacksonPath) {
    Get-ChildItem -Path $jacksonPath -Filter "*.jar" -Recurse | ForEach-Object {
        $classpath += ";" + $_.FullName
    }
}

# Add Logback
$logbackPath = Join-Path $repoDir "ch/qos/logback"
if (Test-Path $logbackPath) {
    Get-ChildItem -Path $logbackPath -Filter "*.jar" -Recurse | ForEach-Object {
        $classpath += ";" + $_.FullName
    }
}

# Add SLF4J
$slf4jPath = Join-Path $repoDir "org/slf4j"
if (Test-Path $slf4jPath) {
    Get-ChildItem -Path $slf4jPath -Filter "*.jar" -Recurse | ForEach-Object {
        $classpath += ";" + $_.FullName
    }
}

# Add Apache Commons
$commonsPath = Join-Path $repoDir "commons-logging"
if (Test-Path $commonsPath) {
    Get-ChildItem -Path $commonsPath -Filter "*.jar" -Recurse | ForEach-Object {
        $classpath += ";" + $_.FullName
    }
}

Write-Host "Dependencies collected successfully"
Write-Host ""
Write-Host "Starting Spring Boot service..."
Write-Host "Port: 8090"
Write-Host ""

# Change to project directory and start service
Set-Location $projectDir
java -cp $classpath com.wms.WmsApplication

Write-Host ""
Write-Host "========================================"
Write-Host "   Service stopped"
Write-Host "========================================"