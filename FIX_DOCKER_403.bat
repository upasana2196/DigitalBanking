@echo off
REM Fix for Docker 403 Forbidden Error
REM This script cleans and prepares Docker for a fresh deployment

echo.
echo ╔════════════════════════════════════════════════════════╗
echo ║     DOCKER 403 FIX - Clean & Retry Deployment         ║
echo ╚════════════════════════════════════════════════════════╝
echo.

echo [1] Cleaning Docker cache...
echo WARNING: This will delete unused Docker images and volumes
echo.
docker system prune -a --volumes
echo.

echo [2] Waiting for Docker to stabilize...
timeout /t 5 /nobreak
echo.

echo [3] Checking Docker status...
docker ps >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ Docker is running
) else (
    echo ✗ Docker is NOT running
    echo Please start Docker Desktop and run this script again
    pause
    exit /b 1
)

echo.
echo [4] Ready to start deployment
echo.
echo Next steps:
echo 1. Press Enter to continue
echo 2. The deployment will start
echo 3. Wait 5-15 minutes for first startup
echo 4. Don't close this window
echo.

pause

echo Starting Digital Banking deployment...
echo.

cd C:\Users\TA927SJ\IdeaProjects\DigitalBanking

docker-compose up -d

if %errorlevel% equ 0 (
    echo.
    echo ╔════════════════════════════════════════════════════════╗
    echo ║          ✓ DEPLOYMENT STARTED SUCCESSFULLY             ║
    echo ╚════════════════════════════════════════════════════════╝
    echo.
    echo Waiting for services to initialize...
    timeout /t 10 /nobreak

    echo.
    echo Service Status:
    docker-compose ps

    echo.
    echo When ready, open:
    echo   http://localhost:8080/swagger-ui.html
) else (
    echo.
    echo ✗ Deployment failed
    echo Try one of these:
    echo   1. Restart Docker Desktop completely
    echo   2. Run this script again
    echo   3. Check your internet connection
)

echo.
pause

