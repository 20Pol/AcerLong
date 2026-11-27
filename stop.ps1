$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

Write-Host "Deteniendo MySQL..."
docker compose stop mysql
Write-Host "MySQL detenido. Los datos se conservan en el volumen mysql-data."
