@echo off
cd /d "%~dp0"
set /p SPRING_DATASOURCE_USERNAME=Usuario do MySQL (Enter = root): 
if "%SPRING_DATASOURCE_USERNAME%"=="" set SPRING_DATASOURCE_USERNAME=root
set /p SPRING_DATASOURCE_PASSWORD=Senha do MySQL: 
set SPRING_PROFILES_ACTIVE=mysql
call mvnw.cmd spring-boot:run
pause
