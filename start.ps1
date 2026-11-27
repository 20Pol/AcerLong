$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

function Start-DockerDesktop {
    $paths = @(
        "$Env:ProgramFiles\Docker\Docker\Docker Desktop.exe",
        "${Env:ProgramFiles(x86)}\Docker\Docker\Docker Desktop.exe",
        "$Env:LOCALAPPDATA\Docker\Docker Desktop.exe"
    ) | Where-Object { $_ -and (Test-Path $_) }

    if ($paths.Count -gt 0) {
        Start-Process $paths[0] | Out-Null
    }
}

Write-Host "Comprobando Docker..."
docker info *> $null
if ($LASTEXITCODE -ne 0) {
    Start-DockerDesktop
    $ready = $false
    for ($i = 0; $i -lt 60; $i++) {
        docker info *> $null
        if ($LASTEXITCODE -eq 0) { $ready = $true; break }
        Start-Sleep -Seconds 2
    }
    if (-not $ready) { throw "Docker no quedo disponible. Inicia Docker Desktop manualmente y vuelve a ejecutar .\start.ps1" }
}

$mysqlExists = docker ps -a --filter "name=^/acerlong-mysql$" --format "{{.Names}}"
if ($mysqlExists) {
    docker start acerlong-mysql | Out-Null
} else {
    docker compose up -d mysql
}

Write-Host "Esperando a que MySQL acepte conexiones..."
$mysqlReady = $false
for ($i = 0; $i -lt 60; $i++) {
    docker exec acerlong-mysql sh -lc "MYSQL_PWD=root mysqladmin ping -h localhost --silent" *> $null
    if ($LASTEXITCODE -eq 0) { $mysqlReady = $true; break }
    Start-Sleep -Seconds 2
}
if (-not $mysqlReady) { throw "MySQL no quedo disponible. Revisa: docker logs acerlong-mysql" }

$javaCandidates = @(
    $Env:JAVA_HOME,
    'D:\Android Studio\jbr',
    'C:\Program Files\Java\jdk-21',
    'C:\Program Files\Microsoft\jdk-21'
)

$javaFound = $null
foreach ($candidate in $javaCandidates) {
    if ($candidate -and (Test-Path $candidate)) {
        $javaFound = $candidate
        break
    }
}

if ($javaFound) {
    $env:JAVA_HOME = $javaFound
} elseif (Get-Command java -ErrorAction SilentlyContinue) {
    $javaExe = (Get-Command java).Source
    $env:JAVA_HOME = Split-Path (Split-Path $javaExe -Parent) -Parent
} else {
    throw 'No se encontro Java 21. Instala JDK 21 o configura JAVA_HOME.'
}

[Environment]::SetEnvironmentVariable('JAVA_HOME', $env:JAVA_HOME, 'Process')

$env:DB_USER = if ($env:DB_USER) { $env:DB_USER } else { "root" }
$env:DB_PASS = if ($env:DB_PASS) { $env:DB_PASS } else { "root" }

Write-Host "JAVA_HOME=${env:JAVA_HOME}"
Write-Host "Iniciando AcerLong VWS en http://localhost:8080"
& ".\mvnw.cmd" spring-boot:run
