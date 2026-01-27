@echo off
REM Docker Status Checker - Windows CMD Version
REM This script checks if Docker is running and shows container status

echo.
echo ╔════════════════════════════════════════════════════════╗
echo ║          🐳 DOCKER STATUS CHECKER - CMD VERSION         ║
echo ╚════════════════════════════════════════════════════════╝
echo.

REM Check if Docker is installed and running
echo [1] Checking Docker Installation...
docker --version >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ Docker is installed
    echo.
    echo Docker Version:
    docker --version
) else (
    echo ✗ Docker is NOT installed or not in PATH
    echo Please install Docker Desktop from: https://www.docker.com/products/docker-desktop
    echo.
    pause
    exit /b 1
)

echo.
echo [2] Checking Docker Daemon Status...
docker ps >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ Docker daemon is RUNNING
) else (
    echo ✗ Docker daemon is NOT running
    echo Please start Docker Desktop
    echo.
    pause
    exit /b 1
)

echo.
echo [3] Listing Running Containers...
echo.
docker ps
echo.

echo [4] Listing All Containers (including stopped)...
echo.
docker ps -a
echo.

echo [5] Docker System Information...
echo.
docker info --format "Containers: {{.Containers}} | Images: {{.Images}} | Server Version: {{.ServerVersion}}"
echo.

echo [6] Docker Compose Status (if available)...
docker-compose --version >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ Docker Compose is installed
    echo.
    docker-compose --version
) else (
    echo ✗ Docker Compose is NOT installed
)

echo.
echo ╔════════════════════════════════════════════════════════╗
echo ║                   STATUS CHECK COMPLETE                 ║
echo ╚════════════════════════════════════════════════════════╝
echo.

pause

