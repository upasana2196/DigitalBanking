@echo off
REM PostgreSQL Database Setup Script for Digital Banking
REM This script creates the digital_banking database

echo ========================================
echo PostgreSQL Database Setup
echo ========================================
echo.

REM Check if PostgreSQL is installed
where psql >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: PostgreSQL is not installed or not in PATH
    echo.
    echo Please install PostgreSQL from: https://www.postgresql.org/download/windows/
    echo Make sure to select "Add PostgreSQL to PATH" during installation
    pause
    exit /b 1
)

echo PostgreSQL found!
echo.

REM Set PostgreSQL user (default is postgres)
set PGUSER=postgres
set PGHOST=localhost
set PGPORT=5432
set DBNAME=digital_banking

echo Settings:
echo - Host: %PGHOST%
echo - Port: %PGPORT%
echo - Database: %DBNAME%
echo - User: %PGUSER%
echo.

REM Create the database
echo Creating database '%DBNAME%'...
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -tc "SELECT 1 FROM pg_database WHERE datname = '%DBNAME%'" | findstr /c:"1" >nul

if %ERRORLEVEL% EQU 0 (
    echo Database '%DBNAME%' already exists!
) else (
    echo Database '%DBNAME%' does not exist. Creating...
    psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -c "CREATE DATABASE %DBNAME%;"
    if %ERRORLEVEL% EQU 0 (
        echo SUCCESS: Database '%DBNAME%' created!
    ) else (
        echo ERROR: Failed to create database
        pause
        exit /b 1
    )
)

echo.
echo Verifying tables...
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -d %DBNAME% -tc "\dt" >nul 2>nul

echo.
echo ========================================
echo Setup Complete!
echo ========================================
echo.
echo Next steps:
echo 1. Build the project: mvn clean install -DskipTests
echo 2. Run the application: mvn spring-boot:run
echo 3. Access Swagger UI: http://localhost:8080/swagger-ui.html
echo.
pause

