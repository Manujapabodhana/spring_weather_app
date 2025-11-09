@echo off
REM run.cmd - safe wrapper to run the project's Maven wrapper from the project directory
REM Usage: run.cmd spring-boot:run
cd /d "%~dp0"
call "%~dp0mvnw.cmd" %*

