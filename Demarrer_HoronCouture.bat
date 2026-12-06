
@echo off
cd /d "%~dp0"

start "HoronCouture - Serveur" cmd /k "mvnw.cmd spring-boot:run"

:ATTENDRE
timeout /t 2 /nobreak >nul
curl --silent --output nul --fail http://localhost:8080/
if errorlevel 1 goto ATTENDRE

start "" "http://localhost:8080/"
exit
