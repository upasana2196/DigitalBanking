# Digital Banking Application - Quick Start Script (PowerShell)
# Run: powershell -ExecutionPolicy Bypass -File START_APP.ps1

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "Digital Banking Application - Quick Start" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

# Check if Java is installed
try {
    $javaVersion = java -version 2>&1
    Write-Host "✓ Java detected" -ForegroundColor Green
    Write-Host "  Version: $(java -version 2>&1 | Select-Object -First 1)" -ForegroundColor Gray
} catch {
    Write-Host "❌ Java is not installed. Please install Java 17+" -ForegroundColor Red
    exit 1
}

# Check if Maven is installed
try {
    $mvnVersion = mvn -version 2>&1 | Select-Object -First 1
    Write-Host "✓ Maven detected" -ForegroundColor Green
    Write-Host "  $mvnVersion" -ForegroundColor Gray
} catch {
    Write-Host "❌ Maven is not installed. Please install Maven 3.6+" -ForegroundColor Red
    exit 1
}

# Navigate to project directory
$projectDir = "C:\Users\TA927SJ\IdeaProjects\DigitalBanking"
if (-not (Test-Path $projectDir)) {
    Write-Host "❌ Project directory not found: $projectDir" -ForegroundColor Red
    exit 1
}

Set-Location $projectDir

# Clean and build
Write-Host ""
Write-Host "Building application..." -ForegroundColor Yellow
mvn clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Build failed" -ForegroundColor Red
    exit 1
}

Write-Host "✓ Build successful" -ForegroundColor Green

# Check PostgreSQL
Write-Host ""
Write-Host "Checking PostgreSQL connection..." -ForegroundColor Yellow
try {
    $tcpClient = New-Object System.Net.Sockets.TcpClient
    $tcpClient.Connect("localhost", 5432)
    $tcpClient.Close()
    Write-Host "✓ PostgreSQL is running" -ForegroundColor Green
} catch {
    Write-Host "⚠️  Warning: PostgreSQL not detected on localhost:5432" -ForegroundColor Yellow
    Write-Host "   Please ensure PostgreSQL is running before starting the app" -ForegroundColor Yellow
}

# Check Kafka
Write-Host "Checking Kafka connection..." -ForegroundColor Yellow
try {
    $tcpClient = New-Object System.Net.Sockets.TcpClient
    $tcpClient.Connect("localhost", 9092)
    $tcpClient.Close()
    Write-Host "✓ Kafka is running" -ForegroundColor Green
} catch {
    Write-Host "⚠️  Warning: Kafka not detected on localhost:9092" -ForegroundColor Yellow
    Write-Host "   Please ensure Kafka is running before starting the app" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "Starting Digital Banking Application..." -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Application will be available at:" -ForegroundColor Green
Write-Host "  API Base: http://localhost:8080" -ForegroundColor Green
Write-Host "  Swagger UI: http://localhost:8080/swagger-ui.html" -ForegroundColor Green
Write-Host "  API Docs: http://localhost:8080/api-docs" -ForegroundColor Green
Write-Host ""
Write-Host "Press Ctrl+C to stop the application" -ForegroundColor Yellow
Write-Host ""

mvn spring-boot:run

