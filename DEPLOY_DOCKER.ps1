#!/usr/bin/env powershell

<#
.SYNOPSIS
    Docker Deployment Script for Digital Banking Application
.DESCRIPTION
    Automates Docker container build, startup, and management
.PARAMETER Action
    Action to perform: start, stop, restart, logs, clean, status, rebuild
.EXAMPLE
    .\DEPLOY_DOCKER.ps1 -Action start
    .\DEPLOY_DOCKER.ps1 -Action logs
    .\DEPLOY_DOCKER.ps1 -Action rebuild
#>

param(
    [Parameter(Mandatory=$true)]
    [ValidateSet("start", "stop", "restart", "logs", "clean", "status", "rebuild", "help")]
    [string]$Action
)

$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$DockerComposeFile = Join-Path $ProjectRoot "docker-compose.yml"

function Write-Header {
    param([string]$Message)
    Write-Host "`n" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host $Message -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
}

function Write-Success {
    param([string]$Message)
    Write-Host "✓ $Message" -ForegroundColor Green
}

function Write-Error {
    param([string]$Message)
    Write-Host "✗ $Message" -ForegroundColor Red
}

function Write-Info {
    param([string]$Message)
    Write-Host "ℹ $Message" -ForegroundColor Cyan
}

function Test-Prerequisites {
    Write-Header "Checking Prerequisites"

    # Check Docker
    if (-not (docker --version 2>$null)) {
        Write-Error "Docker is not installed or not in PATH"
        exit 1
    }
    Write-Success "Docker is installed: $(docker --version)"

    # Check Docker Compose
    if (-not (docker-compose --version 2>$null)) {
        Write-Error "Docker Compose is not installed or not in PATH"
        exit 1
    }
    Write-Success "Docker Compose is installed: $(docker-compose --version)"

    # Check docker-compose.yml
    if (-not (Test-Path $DockerComposeFile)) {
        Write-Error "docker-compose.yml not found at: $DockerComposeFile"
        exit 1
    }
    Write-Success "docker-compose.yml found"

    # Check Docker daemon
    try {
        docker ps >$null 2>&1
        Write-Success "Docker daemon is running"
    }
    catch {
        Write-Error "Docker daemon is not running. Please start Docker Desktop."
        exit 1
    }
}

function Start-Services {
    Write-Header "Starting Digital Banking Application"
    Write-Info "Building images and starting containers..."

    Set-Location $ProjectRoot
    docker-compose up -d

    if ($LASTEXITCODE -eq 0) {
        Write-Success "Containers started successfully"
        Write-Info "Waiting for services to initialize..."
        Start-Sleep -Seconds 10
        Show-ServiceStatus
        Show-AccessInfo
    }
    else {
        Write-Error "Failed to start containers"
        exit 1
    }
}

function Stop-Services {
    Write-Header "Stopping Digital Banking Application"

    Set-Location $ProjectRoot
    docker-compose stop

    if ($LASTEXITCODE -eq 0) {
        Write-Success "Services stopped successfully"
    }
    else {
        Write-Error "Failed to stop services"
        exit 1
    }
}

function Restart-Services {
    Write-Header "Restarting Digital Banking Application"

    Set-Location $ProjectRoot
    docker-compose restart

    if ($LASTEXITCODE -eq 0) {
        Write-Success "Services restarted successfully"
        Write-Info "Waiting for services to initialize..."
        Start-Sleep -Seconds 10
        Show-ServiceStatus
    }
    else {
        Write-Error "Failed to restart services"
        exit 1
    }
}

function Show-ServiceStatus {
    Write-Header "Service Status"

    Set-Location $ProjectRoot
    docker-compose ps
}

function Show-Logs {
    Write-Header "Application Logs"
    Write-Info "Displaying last 100 lines (Ctrl+C to exit)..."

    Set-Location $ProjectRoot
    docker-compose logs -f --tail=100 digital-banking-app
}

function Clean-Resources {
    Write-Header "Cleaning Docker Resources"
    Write-Info "This will remove all containers and volumes (WARNING: Database data will be lost!)"

    $confirm = Read-Host "Are you sure? Type 'yes' to confirm"

    if ($confirm -ne "yes") {
        Write-Info "Operation cancelled"
        return
    }

    Set-Location $ProjectRoot
    Write-Info "Stopping services..."
    docker-compose down -v

    if ($LASTEXITCODE -eq 0) {
        Write-Success "Resources cleaned successfully"

        Write-Info "Removing unused Docker resources..."
        docker image prune -f >$null 2>&1
        docker volume prune -f >$null 2>&1
        docker network prune -f >$null 2>&1

        Write-Success "Docker cleanup completed"
    }
    else {
        Write-Error "Failed to clean resources"
        exit 1
    }
}

function Rebuild-Application {
    Write-Header "Rebuilding Application"

    Set-Location $ProjectRoot
    Write-Info "Building without cache..."
    docker-compose build --no-cache digital-banking-app

    if ($LASTEXITCODE -eq 0) {
        Write-Success "Build completed successfully"
        Write-Info "Starting application with new image..."
        docker-compose up -d digital-banking-app

        if ($LASTEXITCODE -eq 0) {
            Write-Success "Application started with rebuilt image"
            Write-Info "Waiting for application to initialize..."
            Start-Sleep -Seconds 15
            Show-ServiceStatus
            Show-AccessInfo
        }
    }
    else {
        Write-Error "Build failed"
        exit 1
    }
}

function Show-AccessInfo {
    Write-Header "Application Access Information"
    Write-Info "Once services are fully initialized (2-3 minutes):"
    Write-Info ""
    Write-Info "  API Base URL:        http://localhost:8080"
    Write-Info "  Swagger UI:          http://localhost:8080/swagger-ui.html"
    Write-Info "  API Documentation:   http://localhost:8080/api-docs"
    Write-Info "  Health Check:        http://localhost:8080/actuator/health"
    Write-Info ""
    Write-Info "  PostgreSQL:          localhost:5432"
    Write-Info "    User:              postgres"
    Write-Info "    Password:          postgres"
    Write-Info "    Database:          digital_banking"
    Write-Info ""
    Write-Info "  Kafka:               localhost:9092"
    Write-Info "  Zookeeper:           localhost:2181"
    Write-Info ""
}

function Show-Help {
    Write-Header "Digital Banking Docker Deployment Script"
    Write-Info ""
    Write-Info "Usage: .\DEPLOY_DOCKER.ps1 -Action <action>"
    Write-Info ""
    Write-Info "Available Actions:"
    Write-Info "  start    - Build and start all services"
    Write-Info "  stop     - Stop all running services"
    Write-Info "  restart  - Restart all services"
    Write-Info "  logs     - View application logs (real-time)"
    Write-Info "  status   - Show status of all services"
    Write-Info "  rebuild  - Rebuild application image and restart"
    Write-Info "  clean    - Remove all containers and volumes (WARNING: Deletes data)"
    Write-Info "  help     - Show this help message"
    Write-Info ""
    Write-Info "Examples:"
    Write-Info "  .\DEPLOY_DOCKER.ps1 -Action start"
    Write-Info "  .\DEPLOY_DOCKER.ps1 -Action logs"
    Write-Info "  .\DEPLOY_DOCKER.ps1 -Action rebuild"
    Write-Info ""
}

# Main execution
switch ($Action) {
    "help" {
        Show-Help
    }
    "start" {
        Test-Prerequisites
        Start-Services
    }
    "stop" {
        Stop-Services
    }
    "restart" {
        Restart-Services
    }
    "logs" {
        Show-Logs
    }
    "status" {
        Show-ServiceStatus
    }
    "rebuild" {
        Test-Prerequisites
        Rebuild-Application
    }
    "clean" {
        Clean-Resources
    }
}

Write-Host "`n"

