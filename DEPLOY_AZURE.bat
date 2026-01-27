@echo off
REM Quick start script for Azure deployment of Digital Banking Application

setlocal enabledelayedexpansion

REM Default values
set ACTION=%1
set RESOURCE_GROUP=digital-banking-rg
set LOCATION=southeastasia
set ACR_NAME=digitalbankingacr
set IMAGE_TAG=1.0.0
set DEPLOYMENT_TYPE=aci

if "%ACTION%"=="" (
    set ACTION=all
)

echo.
echo ╔══════════════════════════════════════════════════════════════════════════╗
echo ║   Digital Banking Application - Azure Deployment Quick Start             ║
echo ╚══════════════════════════════════════════════════════════════════════════╝
echo.
echo Available Actions:
echo   1. setup          - Create Azure resources (RG, ACR, PostgreSQL)
echo   2. build          - Build Docker image locally
echo   3. push           - Push Docker image to ACR
echo   4. deploy-aci     - Deploy to Azure Container Instances
echo   5. deploy-app-service - Deploy to Azure App Service
echo   6. all            - Execute all steps (setup + build + push + deploy-aci)
echo.
echo Usage:
echo   %0 [action] [resource-group] [location] [acr-name] [deployment-type]
echo.
echo Examples:
echo   %0 all
echo   %0 setup
echo   %0 build
echo   %0 push
echo   %0 deploy-aci
echo.

if "%ACTION%"=="help" goto :showHelp

REM Execute PowerShell script with parameters
powershell -NoProfile -ExecutionPolicy Bypass -File "DEPLOY_AZURE.ps1" `
    -Action %ACTION% `
    -ResourceGroup %RESOURCE_GROUP% `
    -Location %LOCATION% `
    -AcrName %ACR_NAME% `
    -ImageTag %IMAGE_TAG% `
    -DeploymentType %DEPLOYMENT_TYPE%

goto :end

:showHelp
echo.
echo Detailed Help for Azure Deployment
echo ====================================
echo.
echo PREREQUISITES:
echo   - Azure CLI (https://aka.ms/azure-cli)
echo   - Docker Desktop (https://www.docker.com/products/docker-desktop)
echo   - Maven 3.6+ (https://maven.apache.org)
echo   - PowerShell 5.1+
echo   - Azure Subscription
echo.
echo QUICK START GUIDE:
echo.
echo 1. Login to Azure:
echo    az login
echo.
echo 2. Deploy everything (first time):
echo    .\DEPLOY_AZURE.bat all
echo.
echo 3. Rebuild and redeploy:
echo    .\DEPLOY_AZURE.bat build
echo    .\DEPLOY_AZURE.bat push
echo.
echo 4. Check deployment status:
echo    az container logs --resource-group digital-banking-rg --name digital-banking-app --follow
echo.
echo CONFIGURATION:
echo   Edit the following in DEPLOY_AZURE.ps1:
echo   - ResourceGroup: digital-banking-rg
echo   - Location: southeastasia (use 'az account list-locations' to see all)
echo   - AcrName: digitalbankingacr (must be globally unique, lowercase)
echo   - DeploymentType: aci (or app-service)
echo.
echo USEFUL COMMANDS:
echo.
echo   # List all Azure resources
echo   az resource list --resource-group digital-banking-rg --output table
echo.
echo   # Get application URL (ACI)
echo   az container show --resource-group digital-banking-rg --name digital-banking-app --query ipAddress.fqdn
echo.
echo   # Stream application logs
echo   az container logs --resource-group digital-banking-rg --name digital-banking-app --follow
echo.
echo   # Stop container
echo   az container stop --resource-group digital-banking-rg --name digital-banking-app
echo.
echo   # Delete all resources
echo   az group delete --name digital-banking-rg --yes
echo.
echo TROUBLESHOOTING:
echo.
echo   Q: Image push failed
echo   A: Verify ACR login: az acr login --name digitalbankingacr
echo.
echo   Q: Container won't start
echo   A: Check logs: az container logs --resource-group digital-banking-rg --name digital-banking-app
echo.
echo   Q: Database connection error
echo   A: Verify firewall rules: az postgres server firewall-rule list --resource-group digital-banking-rg --server-name [server-name]
echo.

:end
pause

