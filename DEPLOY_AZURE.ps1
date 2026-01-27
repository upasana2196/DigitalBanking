# Azure Deployment Script for Digital Banking Application
# This script automates the deployment of the application to Azure

param(
    [Parameter(Mandatory=$false)]
    [ValidateSet("setup", "build", "push", "deploy-aci", "deploy-app-service", "all")]
    [string]$Action = "all",

    [Parameter(Mandatory=$false)]
    [string]$ResourceGroup = "digital-banking-rg",

    [Parameter(Mandatory=$false)]
    [string]$Location = "southeastasia",

    [Parameter(Mandatory=$false)]
    [string]$AcrName = "digitalbankingacr",

    [Parameter(Mandatory=$false)]
    [string]$ImageTag = "1.0.0",

    [Parameter(Mandatory=$false)]
    [string]$DeploymentType = "aci"  # "aci" or "app-service"
)

# Color output functions
function Write-Success {
    param([string]$Message)
    Write-Host "✓ $Message" -ForegroundColor Green
}

function Write-Info {
    param([string]$Message)
    Write-Host "ℹ $Message" -ForegroundColor Blue
}

function Write-Warning {
    param([string]$Message)
    Write-Host "⚠ $Message" -ForegroundColor Yellow
}

function Write-Error {
    param([string]$Message)
    Write-Host "✗ $Message" -ForegroundColor Red
}

# Check prerequisites
function Check-Prerequisites {
    Write-Info "Checking prerequisites..."

    # Check Azure CLI
    if (-not (Get-Command az -ErrorAction SilentlyContinue)) {
        Write-Error "Azure CLI is not installed. Please install it from https://aka.ms/azure-cli"
        exit 1
    }
    Write-Success "Azure CLI found"

    # Check Docker
    if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
        Write-Error "Docker is not installed. Please install it from https://www.docker.com/products/docker-desktop"
        exit 1
    }
    Write-Success "Docker found"

    # Check Maven
    if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
        Write-Error "Maven is not installed. Please install it from https://maven.apache.org/download.cgi"
        exit 1
    }
    Write-Success "Maven found"

    # Check Azure login
    $azureUser = az account show -o json 2>$null | ConvertFrom-Json
    if (-not $azureUser) {
        Write-Warning "You are not logged in to Azure. Attempting to login..."
        az login
    } else {
        Write-Success "Logged in to Azure as $($azureUser.user.name)"
    }
}

# Setup Azure resources
function Setup-AzureResources {
    Write-Info "Setting up Azure resources..."

    # Create resource group
    Write-Info "Creating resource group: $ResourceGroup"
    az group create --name $ResourceGroup --location $Location
    Write-Success "Resource group created"

    # Create ACR
    Write-Info "Creating Azure Container Registry: $AcrName"
    az acr create --resource-group $ResourceGroup --name $AcrName --sku Basic
    Write-Success "ACR created"

    # Create PostgreSQL Database
    $serverName = "digital-banking-db-server-$([math]::Floor([datetime]::UtcNow.Ticks / 10000000) % 10000)"
    $dbName = "digital_banking"
    $adminUser = "dbadmin"
    $adminPassword = "SecurePassword@2026"

    Write-Info "Creating PostgreSQL server: $serverName"
    az postgres server create `
        --resource-group $ResourceGroup `
        --name $serverName `
        --location $Location `
        --admin-user $adminUser `
        --admin-password $adminPassword `
        --sku-name B_Gen5_1 `
        --storage-size 51200 `
        --version 11
    Write-Success "PostgreSQL server created"

    # Create database
    Write-Info "Creating database: $dbName"
    az postgres db create `
        --resource-group $ResourceGroup `
        --server-name $serverName `
        --name $dbName
    Write-Success "Database created"

    # Configure firewall
    Write-Info "Configuring firewall rules..."
    az postgres server firewall-rule create `
        --resource-group $ResourceGroup `
        --server-name $serverName `
        --name AllowAzureServices `
        --start-ip-address 0.0.0.0 `
        --end-ip-address 0.0.0.0
    Write-Success "Firewall rules configured"

    # Save connection details
    $connectionDetails = @{
        ServerName = $serverName
        DatabaseName = $dbName
        AdminUser = $adminUser
        AdminPassword = $adminPassword
        ResourceGroup = $ResourceGroup
    }

    $connectionDetails | ConvertTo-Json | Out-File "azure-connection-details.json"
    Write-Success "Connection details saved to azure-connection-details.json"
}

# Build Docker image
function Build-DockerImage {
    Write-Info "Building Docker image..."

    # Build application
    Write-Info "Building Spring Boot application..."
    mvn clean package -DskipTests -q
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Maven build failed"
        exit 1
    }
    Write-Success "Application build completed"

    # Build Docker image
    $imageName = "digital-banking"
    Write-Info "Building Docker image: $imageName`:$ImageTag"
    docker build -t $imageName`:$ImageTag .
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Docker build failed"
        exit 1
    }
    Write-Success "Docker image built"
}

# Push image to ACR
function Push-ToACR {
    Write-Info "Pushing image to Azure Container Registry..."

    # Login to ACR
    Write-Info "Logging in to ACR: $AcrName"
    az acr login --name $AcrName
    Write-Success "ACR login successful"

    # Get ACR login server
    $acrLoginServer = "$AcrName.azurecr.io"
    $imageName = "digital-banking"

    # Tag image
    Write-Info "Tagging image for ACR"
    docker tag $imageName`:$ImageTag $acrLoginServer/$imageName`:$ImageTag
    docker tag $imageName`:$ImageTag $acrLoginServer/$imageName`:latest
    Write-Success "Image tagged"

    # Push image
    Write-Info "Pushing image to ACR"
    docker push $acrLoginServer/$imageName`:$ImageTag
    docker push $acrLoginServer/$imageName`:latest
    Write-Success "Image pushed to ACR"

    # Verify
    Write-Info "Verifying image in ACR"
    az acr repository show-tags --name $AcrName --repository $imageName --output table
}

# Deploy to Azure Container Instances
function Deploy-ToACI {
    Write-Info "Deploying to Azure Container Instances..."

    $containerName = "digital-banking-app"
    $imageName = "digital-banking"
    $acrLoginServer = "$AcrName.azurecr.io"

    # Get ACR credentials
    Write-Info "Retrieving ACR credentials"
    $acrPassword = az acr credential show -n $AcrName --query passwords[0].value -o tsv
    $acrUsername = az acr credential show -n $AcrName --query username -o tsv
    Write-Success "ACR credentials retrieved"

    # Load connection details
    if (Test-Path "azure-connection-details.json") {
        $connDetails = Get-Content "azure-connection-details.json" | ConvertFrom-Json
        $dbServer = $connDetails.ServerName
        $dbName = $connDetails.DatabaseName
        $dbUser = $connDetails.AdminUser
        $dbPassword = $connDetails.AdminPassword
    } else {
        $dbServer = "digital-banking-db-server"
        $dbUser = "dbadmin"
        $dbPassword = "SecurePassword@2026"
        $dbName = "digital_banking"
    }

    # Create container
    Write-Info "Creating container instance: $containerName"
    az container create `
        --resource-group $ResourceGroup `
        --name $containerName `
        --image "$acrLoginServer/$imageName`:$ImageTag" `
        --registry-login-server "$acrLoginServer" `
        --registry-username $acrUsername `
        --registry-password $acrPassword `
        --dns-name-label digital-banking-app `
        --ports 8080 `
        --environment-variables `
            SPRING_PROFILES_ACTIVE=docker `
            "SPRING_DATASOURCE_URL=jdbc:postgresql://$dbServer.postgres.database.azure.com:5432/$dbName?user=$dbUser@$dbServer&password=$dbPassword&sslmode=require" `
            "SPRING_DATASOURCE_USERNAME=$dbUser@$dbServer" `
            "SPRING_DATASOURCE_PASSWORD=$dbPassword" `
            SPRING_JPA_HIBERNATE_DDL_AUTO=validate `
            SPRING_FLYWAY_ENABLED=true `
            JWT_SECRET="MySecretKeyForDigitalBankingApplicationWhichIsAtLeast256BitsLong!" `
            OTP_SERVICE_URL="http://localhost:9090" `
        --memory 1 `
        --cpu 1

    if ($LASTEXITCODE -ne 0) {
        Write-Error "Container creation failed"
        exit 1
    }
    Write-Success "Container created"

    # Get FQDN
    Write-Info "Waiting for container to be ready..."
    Start-Sleep -Seconds 10
    $fqdn = az container show --resource-group $ResourceGroup --name $containerName --query ipAddress.fqdn -o tsv
    Write-Success "Container is running at: http://$fqdn:8080"
}

# Deploy to Azure App Service
function Deploy-ToAppService {
    Write-Info "Deploying to Azure App Service..."

    $appServicePlan = "digital-banking-plan"
    $appServiceName = "digital-banking-app-$([math]::Floor([datetime]::UtcNow.Ticks / 10000000) % 10000)"
    $imageName = "digital-banking"
    $acrLoginServer = "$AcrName.azurecr.io"

    # Get ACR credentials
    Write-Info "Retrieving ACR credentials"
    $acrPassword = az acr credential show -n $AcrName --query passwords[0].value -o tsv
    $acrUsername = az acr credential show -n $AcrName --query username -o tsv
    Write-Success "ACR credentials retrieved"

    # Create App Service Plan
    Write-Info "Creating App Service Plan: $appServicePlan"
    az appservice plan create `
        --name $appServicePlan `
        --resource-group $ResourceGroup `
        --sku B1 `
        --is-linux
    Write-Success "App Service Plan created"

    # Create Web App
    Write-Info "Creating Web App: $appServiceName"
    az webapp create `
        --resource-group $ResourceGroup `
        --plan $appServicePlan `
        --name $appServiceName `
        --deployment-container-image-name "$acrLoginServer/$imageName`:$ImageTag"
    Write-Success "Web App created"

    # Configure container
    Write-Info "Configuring container registry"
    az webapp config container set `
        --name $appServiceName `
        --resource-group $ResourceGroup `
        --docker-custom-image-name "$acrLoginServer/$imageName`:$ImageTag" `
        --docker-registry-server-url "https://$acrLoginServer" `
        --docker-registry-server-user $acrUsername `
        --docker-registry-server-password $acrPassword
    Write-Success "Container configured"

    # Load connection details
    if (Test-Path "azure-connection-details.json") {
        $connDetails = Get-Content "azure-connection-details.json" | ConvertFrom-Json
        $dbServer = $connDetails.ServerName
        $dbName = $connDetails.DatabaseName
        $dbUser = $connDetails.AdminUser
        $dbPassword = $connDetails.AdminPassword
    } else {
        $dbServer = "digital-banking-db-server"
        $dbUser = "dbadmin"
        $dbPassword = "SecurePassword@2026"
        $dbName = "digital_banking"
    }

    # Configure app settings
    Write-Info "Configuring application settings"
    az webapp config appsettings set `
        --resource-group $ResourceGroup `
        --name $appServiceName `
        --settings `
            SPRING_PROFILES_ACTIVE=docker `
            "SPRING_DATASOURCE_URL=jdbc:postgresql://$dbServer.postgres.database.azure.com:5432/$dbName?user=$dbUser@$dbServer&password=$dbPassword&sslmode=require" `
            "SPRING_DATASOURCE_USERNAME=$dbUser@$dbServer" `
            "SPRING_DATASOURCE_PASSWORD=$dbPassword" `
            SPRING_JPA_HIBERNATE_DDL_AUTO=validate `
            SPRING_FLYWAY_ENABLED=true `
            JWT_SECRET="MySecretKeyForDigitalBankingApplicationWhichIsAtLeast256BitsLong!" `
            WEBSITES_PORT=8080
    Write-Success "Application settings configured"

    Write-Success "App Service deployed: https://$appServiceName.azurewebsites.net"
}

# Main execution
Write-Host "╔═══════════════════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║     Digital Banking Application - Azure Deployment Script                 ║" -ForegroundColor Cyan
Write-Host "╚═══════════════════════════════════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""

try {
    Check-Prerequisites

    switch ($Action) {
        "setup" {
            Setup-AzureResources
        }
        "build" {
            Build-DockerImage
        }
        "push" {
            Push-ToACR
        }
        "deploy-aci" {
            Deploy-ToACI
        }
        "deploy-app-service" {
            Deploy-ToAppService
        }
        "all" {
            Setup-AzureResources
            Build-DockerImage
            Push-ToACR

            if ($DeploymentType -eq "app-service") {
                Deploy-ToAppService
            } else {
                Deploy-ToACI
            }
        }
    }

    Write-Host ""
    Write-Success "Deployment completed successfully!"
    Write-Info "Check the application logs with: az container logs --resource-group $ResourceGroup --name digital-banking-app --follow"
}
catch {
    Write-Error "An error occurred: $_"
    exit 1
}

