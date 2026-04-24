@echo off
setlocal

echo Starting Railway Route Planner Backend...

:: Check if mvn is in PATH
where mvn >nul 2>nul
if %ERRORLEVEL% == 0 (
    echo Maven is installed globally. Using global Maven...
    call mvn spring-boot:run
    pause
    exit /b
)

:: Maven is not installed globally, check local copy
set MAVEN_DIR=%~dp0maven
set MAVEN_VERSION=3.9.6
set MAVEN_ZIP=apache-maven-%MAVEN_VERSION%-bin.zip
set MAVEN_URL=https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/%MAVEN_ZIP%

if not exist "%MAVEN_DIR%\apache-maven-%MAVEN_VERSION%\bin\mvn.cmd" (
    echo Maven not found. Downloading Portable Maven...
    if not exist "%MAVEN_DIR%" mkdir "%MAVEN_DIR%"
    powershell -Command "Invoke-WebRequest -Uri '%MAVEN_URL%' -OutFile '%MAVEN_DIR%\%MAVEN_ZIP%'"
    echo Extracting Maven...
    powershell -Command "Expand-Archive -Path '%MAVEN_DIR%\%MAVEN_ZIP%' -DestinationPath '%MAVEN_DIR%' -Force"
    del "%MAVEN_DIR%\%MAVEN_ZIP%"
)

echo Starting Backend using Portable Maven...
call "%MAVEN_DIR%\apache-maven-%MAVEN_VERSION%\bin\mvn.cmd" spring-boot:run
pause
