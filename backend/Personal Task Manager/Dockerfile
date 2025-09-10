# ===== Backend (Spring Boot) Multi-stage Dockerfile =====

# --- Build stage ---
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy only pom first to leverage Docker layer caching
COPY pom.xml ./
RUN mvn -q -e -B -DskipTests dependency:go-offline

# Copy source and build
COPY src ./src
RUN mvn -q -e -B -DskipTests package

# --- Runtime stage ---
FROM eclipse-temurin:21-jre
WORKDIR /app

# Non-root user for security
RUN useradd -r -u 1001 spring && mkdir -p /app && chown -R spring:spring /app
USER spring

# Copy built jar
COPY --from=build /app/target/PersonalTaskManager-0.0.1-SNAPSHOT.jar app.jar

# Expose port
EXPOSE 8080

# Default envs (can be overridden by compose)
ENV SPRING_PROFILES_ACTIVE=prod \
    SERVER_PORT=8080

# Run
ENTRYPOINT ["java","-XX:+UseZGC","-XX:MaxRAMPercentage=75.0","-jar","/app/app.jar"]


