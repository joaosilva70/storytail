@echo off

echo Building User Service...

call mvnw.cmd clean package -DskipTests

if %ERRORLEVEL% EQU 0 (
  echo Maven build successful
  
  echo Building Docker image...
  docker build -t storytail/user-service:latest .
  
  if %ERRORLEVEL% EQU 0 (
    echo Docker image built successfully
    echo Build complete!
    ) else (
    echo Docker build failed
    exit /b 1
  )
  ) else (
  echo Maven build failed
  exit /b 1
)
