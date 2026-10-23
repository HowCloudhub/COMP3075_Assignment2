

# Stage 1: Build stage
FROM eclipse-temurin:21-jdk AS build

# Set working directory
WORKDIR /app

# === Copy root-level Gradle files (build context = microservices-parent/) ===
COPY ./build.gradle.kts ./settings.gradle.kts ./
COPY ./gradlew ./gradlew.bat ./
COPY ./gradle ./gradle

# === Copy build descriptors for ALL modules (Gradle configures every module in
#     settings.gradle.kts at startup, even when only one module is being built) ===
COPY ./room-service/build.gradle.kts   ./room-service/build.gradle.kts
COPY ./product-service/build.gradle.kts ./product-service/build.gradle.kts

# === Copy source only for the module being built ===
COPY ./room-service/src ./room-service/src

# Give execute permission to Gradle wrapper
RUN chmod +x ./gradlew

# Build only the room-service module
RUN ./gradlew :room-service:clean :room-service:bootJar --no-daemon

# Stage 2: Runtime stage
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy the built JAR
COPY --from=build /app/room-service/build/libs/*.jar app.jar

EXPOSE 8090

ENTRYPOINT ["java", "-jar", "app.jar"]