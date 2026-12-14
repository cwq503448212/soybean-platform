@echo off
setlocal
title Tiantai Hospital Smart Platform dev startup

rem ==========================================================
rem  Tiantai Hospital Smart Platform startup script
rem  backend : http://localhost:8080
rem  frontend: http://localhost:9527
rem ==========================================================

set "SCRIPT_DIR=%~dp0"
for %%I in ("%SCRIPT_DIR%..") do set "ROOT=%%~fI"
set "SERVER_DIR=%ROOT%\soybean-server"
set "ADMIN_DIR=%ROOT%\soybean-admin"
set "JAVA_EXE=D:\soft\java13\bin\java.exe"
set "JAR_FILE=%SERVER_DIR%\target\soybean-server-1.0.0.jar"

echo ==========================================================
echo   Tiantai Hospital Smart Platform startup
echo   backend : http://localhost:8080
echo   frontend: http://localhost:9527
echo   accounts: Super / Admin / User  (password 123456)
echo ==========================================================
echo.

if not exist "%JAVA_EXE%" (
    echo [ERROR] JDK13 not found: %JAVA_EXE%
    echo         edit JAVA_EXE in this script
    echo.
    pause
    exit /b 1
)

if not exist "%ADMIN_DIR%\package.json" (
    echo [ERROR] frontend dir not found: %ADMIN_DIR%
    echo.
    pause
    exit /b 1
)

where pnpm >nul 2>nul
if errorlevel 1 (
    echo [ERROR] pnpm not found, please install Node.js and pnpm first
    echo.
    pause
    exit /b 1
)

if exist "%JAR_FILE%" (
    echo [1/3] backend jar found, skip build
) else (
    echo [1/3] backend jar not found, building with maven ...
    pushd "%SERVER_DIR%"
    call mvn -o -DskipTests package
    popd
    if not exist "%JAR_FILE%" (
        echo.
        echo [ERROR] maven build failed, check the output above
        echo.
        pause
        exit /b 1
    )
)

echo [2/3] starting backend on port 8080 ...
start "soybean-server 8080" /d "%SERVER_DIR%" cmd /k ""%JAVA_EXE%" -jar "%JAR_FILE%""

echo [3/3] starting frontend on port 9527 ...
start "soybean-admin 9527" /d "%ADMIN_DIR%" cmd /k pnpm dev

echo.
echo backend window  : soybean-server 8080  (first start takes 70-90s,
echo                   wait for "Started SoybeanServerApplication")
echo frontend window : soybean-admin 9527  (browser opens automatically)
echo.
echo stop: press Ctrl+C or close each window
echo.
pause
