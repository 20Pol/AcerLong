$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

Write-Host "ADVERTENCIA: se eliminara toda la base acerlong_vws y sus datos."
$confirmacion = Read-Host "Escribe REINICIAR para continuar"
if ($confirmacion -ne "REINICIAR") {
    Write-Host "Operacion cancelada."
    exit
}

Write-Host "Reiniciando base de datos..."
docker exec acerlong-mysql mysql -uroot -proot -e "DROP DATABASE IF EXISTS acerlong_vws; CREATE DATABASE acerlong_vws CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
if ($LASTEXITCODE -ne 0) { throw "No se pudo reiniciar la base. Ejecuta primero .\start.ps1." }
Write-Host "Base reiniciada. Al iniciar la aplicacion se volveran a cargar los datos demo."
