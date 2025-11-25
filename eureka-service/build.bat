@echo off
echo Building Eureka Server...
call mvnw.cmd clean package -DskipTests

echo Building Docker image...
docker build -t storytail/eureka-server:latest .

echo Build completed!
pause