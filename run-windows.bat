@echo off
cd /d "%~dp0"
where mvn >nul 2>nul
if errorlevel 1 (
  echo No se encontro Maven. Instala Maven 3.6.3 o superior o abre este proyecto desde un IDE con soporte Maven.
  pause
  exit /b 1
)
mvn spring-boot:run
