#!/bin/bash

# Sprawdzenie czy podano port
if [ -z "$1" ]; then
  echo "Usage: ./start.sh <PORT>"
  exit 1
fi

export APP_PORT=$1

# Uruchomienie dokera
echo "Starting application on port $APP_PORT..."
docker-compose up --build -d

echo "Application is ready! You can test it at: http://localhost:$APP_PORT"