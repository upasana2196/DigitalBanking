@echo off
REM Digital Banking Docker Quick Start Script for Windows CMD

setlocal enabledelayedexpansion

if "%1%"=="" (
    echo.
    echo ====================================
    echo Digital Banking Docker Quick Start
    echo ====================================
    echo.
    echo Usage: DEPLOY_DOCKER.bat [action]
    echo.
    echo Available actions:
    echo   start    - Start all services
    echo   stop     - Stop all services
    echo   restart  - Restart all services
    echo   logs     - View application logs
    echo   status   - Show service status
    echo   clean    - Remove all containers and volumes
    echo   rebuild  - Rebuild and restart application
    echo.
    exit /b 0
)

if "%1%"=="start" (
    echo Starting Digital Banking Application...
    docker-compose up -d
    if !errorlevel! equ 0 (
        echo.
        echo Services started successfully!
        echo Waiting for services to initialize...
        timeout /t 10 /nobreak
        docker-compose ps
        echo.
        echo Access the application:
        echo   API:              http://localhost:8080
        echo   Swagger UI:       http://localhost:8080/swagger-ui.html
        echo   Health Check:     http://localhost:8080/actuator/health
    )
)

if "%1%"=="stop" (
    echo Stopping services...
    docker-compose stop
)

if "%1%"=="restart" (
    echo Restarting services...
    docker-compose restart
    timeout /t 10 /nobreak
    docker-compose ps
)

if "%1%"=="logs" (
    echo Displaying application logs (Ctrl+C to exit)...
    docker-compose logs -f --tail=100 digital-banking-app
)

if "%1%"=="status" (
    docker-compose ps
)

if "%1%"=="clean" (
    echo WARNING: This will delete all containers and database data!
    set /p confirm="Type 'yes' to confirm: "
    if "!confirm!"=="yes" (
        docker-compose down -v
        echo Cleanup completed
    ) else (
        echo Operation cancelled
    )
)

if "%1%"=="rebuild" (
    echo Rebuilding application...
    docker-compose build --no-cache digital-banking-app
    if !errorlevel! equ 0 (
        echo Starting rebuilt application...
        docker-compose up -d digital-banking-app
        timeout /t 15 /nobreak
        docker-compose ps
    )
)

endlocal

