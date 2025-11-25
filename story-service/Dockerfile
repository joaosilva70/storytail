FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY target/story-service-0.1.0.jar app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8083/actuator/health/liveness || exit 1