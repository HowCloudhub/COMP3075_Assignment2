FROM eclipse-temurin:21-jdk AS builder


WORKDIR /app


COPY build.gradle.kts settings.gradle.kts ./
COPY gradlew gradlew.bat ./
COPY gradle ./gradle


# Copy build files and user-service source code
COPY room-service/build.gradle.kts ./room-service/
COPY user-service/build.gradle.kts ./user-service/
COPY booking-service/build.gradle.kts ./booking-service/
COPY user-service/src ./user-service/src


RUN chmod +x ./gradlew
RUN ./gradlew :user-service:clean :user-service:bootJar -x test --no-daemon



FROM eclipse-temurin:21-jre


WORKDIR /app


RUN groupadd -r appgroup && useradd -r -g appgroup appuser
COPY --from=builder /app/user-service/build/libs/*.jar app.jar
RUN chown -R appuser:appgroup /app


USER appuser
EXPOSE 8083


ENTRYPOINT ["java", "-jar", "app.jar"]
