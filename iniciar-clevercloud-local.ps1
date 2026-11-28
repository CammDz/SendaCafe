$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $projectRoot
Write-Host 'SendaCafe - Conexion local con MySQL de Clever Cloud' -ForegroundColor Cyan
Write-Host 'Los valores se solicitan solo en esta ventana y no se guardan en el proyecto.' -ForegroundColor Yellow
$env:SPRING_PROFILES_ACTIVE = 'clevercloud'
$env:MYSQL_ADDON_HOST = Read-Host 'MYSQL_ADDON_HOST (host del add-on)'
$env:MYSQL_ADDON_PORT = Read-Host 'MYSQL_ADDON_PORT [3306]'
if ([string]::IsNullOrWhiteSpace($env:MYSQL_ADDON_PORT)) { $env:MYSQL_ADDON_PORT = '3306' }
$env:MYSQL_ADDON_DB = Read-Host 'MYSQL_ADDON_DB (base de datos)'
$env:MYSQL_ADDON_USER = Read-Host 'MYSQL_ADDON_USER (usuario)'
$secure = Read-Host 'MYSQL_ADDON_PASSWORD (no se muestra)' -AsSecureString
$env:MYSQL_ADDON_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure))
Write-Host 'Iniciando Spring Boot con el perfil clevercloud...' -ForegroundColor Green
mvn spring-boot:run
