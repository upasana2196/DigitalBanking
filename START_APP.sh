#!/bin/bash
# Quick Start Script for Digital Banking Application

echo "========================================="
echo "Digital Banking Application - Quick Start"
echo "========================================="
echo ""

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 17+"
    exit 1
fi

echo "✓ Java detected"

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed. Please install Maven 3.6+"
    exit 1
fi

echo "✓ Maven detected"

# Clean and build
echo ""
echo "Building application..."
cd "C:\Users\TA927SJ\IdeaProjects\DigitalBanking"
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "❌ Build failed"
    exit 1
fi

echo "✓ Build successful"

# Check PostgreSQL
echo ""
echo "Checking PostgreSQL connection..."
if ! nc -z localhost 5432; then
    echo "⚠️  Warning: PostgreSQL not running on localhost:5432"
    echo "Please ensure PostgreSQL is running"
fi

# Check Kafka
echo "Checking Kafka connection..."
if ! nc -z localhost 9092; then
    echo "⚠️  Warning: Kafka not running on localhost:9092"
    echo "Please ensure Kafka is running"
fi

echo ""
echo "========================================="
echo "Starting Digital Banking Application..."
echo "========================================="
echo ""
echo "Application will be available at:"
echo "  API: http://localhost:8080"
echo "  Swagger UI: http://localhost:8080/swagger-ui.html"
echo ""

mvn spring-boot:run

