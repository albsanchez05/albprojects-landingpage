# --- STAGE 1: Build ---
FROM maven:3.8.5-openjdk-17 AS build

WORKDIR /app

# Copy dependency definition
COPY pom.xml .

# Download dependencies (cached layer for faster subsequent builds)
RUN mvn dependency:go-offline

# Copy application source code
COPY src ./src

# Build executable JAR file
RUN mvn package -DskipTests


# --- STAGE 2: Run ---
FROM eclipse-temurin:17-jre

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system app \
    && useradd --system --gid app --home-dir /app --shell /usr/sbin/nologin app \
    && mkdir -p /app/logs \
    && chown -R app:app /app

WORKDIR /app

# Expose Spring Boot's default HTTP port
EXPOSE 8080

# Copy the compiled JAR using wildcard to match your artifact version automatically
COPY --from=build /app/target/*.jar app.jar

USER app

HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=3 \
    CMD curl --fail --silent http://localhost:8080/actuator/health/readiness || exit 1

# Run the Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]