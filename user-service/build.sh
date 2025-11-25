#!/bin/bash

echo "🔨 Building User Service..."

# Clean and package
./mvnw clean package -DskipTests

if [ $? -eq 0 ]; then
    echo "✅ Maven build successful"
    
    # Build Docker image
    echo "🐳 Building Docker image..."
    docker build -t storytail/user-service:latest .
    
    if [ $? -eq 0 ]; then
        echo "✅ Docker image built successfully"
        echo "🎉 Build complete!"
    else
        echo "❌ Docker build failed"
        exit 1
    fi
else
    echo "❌ Maven build failed"
    exit 1
fi