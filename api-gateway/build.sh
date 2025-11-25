#!/bin/bash

# API Gateway - Build Script
# StoryTail AI Project

set -e  # Exit on error

echo "=========================================="
echo "  StoryTail AI - API Gateway Builder"
echo "=========================================="
echo ""

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuration
IMAGE_NAME="storytail/api-gateway"
IMAGE_TAG="latest"
FULL_IMAGE="${IMAGE_NAME}:${IMAGE_TAG}"

# Step 1: Clean previous builds
echo -e "${YELLOW}[1/4]${NC} Cleaning previous builds..."
mvn clean
echo -e "${GREEN}✓${NC} Clean completed"
echo ""

# Step 2: Run tests
echo -e "${YELLOW}[2/4]${NC} Running tests..."
if mvn test; then
    echo -e "${GREEN}✓${NC} All tests passed"
else
    echo -e "${RED}✗${NC} Tests failed!"
    exit 1
fi
echo ""

# Step 3: Package application
echo -e "${YELLOW}[3/4]${NC} Packaging application..."
mvn package -DskipTests
echo -e "${GREEN}✓${NC} JAR created successfully"
echo ""

# Step 4: Build Docker image
echo -e "${YELLOW}[4/4]${NC} Building Docker image..."
docker build -t ${FULL_IMAGE} .
echo -e "${GREEN}✓${NC} Docker image built: ${FULL_IMAGE}"
echo ""

# Summary
echo "=========================================="
echo -e "${GREEN}  Build completed successfully!${NC}"
echo "=========================================="
echo ""
echo "Next steps:"
echo "  1. Start services:    docker-compose up -d"
echo "  2. View logs:         docker-compose logs -f api-gateway"
echo "  3. Check health:      curl http://localhost:8080/actuator/health"
echo ""
echo "Image created: ${FULL_IMAGE}"
echo ""