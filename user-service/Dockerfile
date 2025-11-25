FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/user-service-0.1.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]