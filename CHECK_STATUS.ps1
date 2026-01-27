#!/usr/bin/env powershell

<#
.SYNOPSIS
    Docker Status Checker - Monitor startup progress
.DESCRIPTION
    Shows current status of all Docker containers
.EXAMPLE
    .\CHECK_STATUS.ps1
#>

$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path

function Write-Header {
    param([string]$Message)
    Write-Host "`n" -ForegroundColor White
    Write-Host "╔════════════════════════════════════╗" -ForegroundColor Cyan
    Write-Host "║ $Message" -ForegroundColor Cyan
    Write-Host "╚════════════════════════════════════╝" -ForegroundColor Cyan
}

function Write-Good {
    param([string]$Message)
    Write-Host "✅ $Message" -ForegroundColor Green
}

function Write-Bad {
    param([string]$Message)
    Write-Host "❌ $Message" -ForegroundColor Red
}

function Write-Info {
    param([string]$Message)
    Write-Host "ℹ️  $Message" -ForegroundColor Cyan
}

function Write-Warning {
    param([string]$Message)
    Write-Host "⚠️  $Message" -ForegroundColor Yellow
}

Write-Header "🐳 DOCKER STATUS CHECKER"

Write-Host ""
Write-Info "Checking Docker daemon..."
if (docker ps >$null 2>&1) {
    Write-Good "Docker daemon is running"
} else {
    Write-Bad "Docker daemon is NOT running"
    Write-Host "`nPlease start Docker Desktop and try again." -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Info "Checking containers..."
Write-Host ""

Set-Location $ProjectRoot
$output = docker-compose ps 2>&1

if ($LASTEXITCODE -eq 0) {
    Write-Host $output

    # Parse container status
    $lines = $output -split "`n"
    $runningCount = 0
    $healthyCount = 0

    foreach ($line in $lines) {
        if ($line -like "*Up*" -and $line -notlike "*NAME*") {
            $runningCount++
            if ($line -like "*healthy*") {
                $healthyCount++
            }
        }
    }

    Write-Host ""
    Write-Info "Summary:"
    Write-Host "  Running containers: $runningCount" -ForegroundColor Cyan
    Write-Host "  Healthy containers: $healthyCount" -ForegroundColor Cyan

    if ($runningCount -eq 4 -and $healthyCount -eq 2) {
        Write-Host ""
        Write-Good "All services are healthy!"
        Write-Host ""
        Write-Host "🌐 Access Points:" -ForegroundColor Green
        Write-Host "  • API:        http://localhost:8080" -ForegroundColor Cyan
        Write-Host "  • Swagger UI: http://localhost:8080/swagger-ui.html" -ForegroundColor Cyan
        Write-Host "  • Health:     http://localhost:8080/actuator/health" -ForegroundColor Cyan
    } elseif ($runningCount -eq 4) {
        Write-Warning "Services are starting... Please wait 1-2 more minutes"
    } else {
        Write-Warning "Services are still starting ($runningCount/4 running)"
    }
} else {
    Write-Bad "Failed to get container status"
    Write-Info "Ensure Docker Compose services are started:"
    Write-Host "  .\DEPLOY_DOCKER.ps1 -Action start" -ForegroundColor Yellow
}

Write-Host ""
Write-Info "For detailed logs, run:"
Write-Host "  .\DEPLOY_DOCKER.ps1 -Action logs" -ForegroundColor Yellow
Write-Host ""

