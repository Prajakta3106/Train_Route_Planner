@echo off 
set MAVEN_DIR=%%~dp0maven 
call "%%MAVEN_DIR%%\apache-maven-3.9.6\bin\mvn.cmd" clean package -DskipTests 
pause 
