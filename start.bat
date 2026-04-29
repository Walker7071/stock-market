@echo off

REM Sprawdzenie czy podano port
if "%~1"=="" (
    echo Usage: start.bat ^<PORT^>
    exit /b 1
)

set APP_PORT=%1

REM Uruchomienie dokera
echo Starting application on port %APP_PORT%...
docker-compose up --build -d

echo Application is ready! You can test it at: http://localhost:%APP_PORT%