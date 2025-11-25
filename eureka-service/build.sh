#!/bin/bash

echo "🔨 Building Eureka Server..."
./mvnw clean package -DskipTests

echo "🐳 Building Docker image..."
docker build -t storytail/eureka-server:latest .

echo "✅ Build completed!"