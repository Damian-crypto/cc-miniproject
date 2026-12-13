# syntax=docker/dockerfile:1

# Stage 1: Build the application
FROM eclipse-temurin:25-jdk AS builder

WORKDIR /app

# Copy Maven wrapper and pom.xml
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

# Copy source code and build the executable JAR using a persistent Maven cache
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw clean package -DskipTests -B -Dmaven.artifact.threads=2

# Stage 2: Runtime image
FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

# Create a non-root user to run the service
RUN addgroup -S spring && adduser -S spring -G spring

# Copy the built JAR from the builder stage
COPY --from=builder --chown=spring:spring /app/target/*.jar app.jar

USER spring:spring

# Eureka Discovery Server default port
EXPOSE 8761

ENTRYPOINT ["java", "-jar", "app.jar"]
