
# Use Java 17 runtime
FROM eclipse-temurin:17-jre

# Set working directory inside container
WORKDIR /app

# Copy executable JAR into container
COPY target/college-complaint-system-1.0.0.jar app.jar

# Expose application port
EXPOSE 8082

# Start Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
