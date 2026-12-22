# --- Build stage ---
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x gradlew

# Download dependencies in a separate layer so they are cached until build files change
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew --no-daemon dependencies --configuration runtimeClasspath || true

COPY src ./src
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew --no-daemon clean bootJar

# --- Layer extraction stage ---
FROM eclipse-temurin:21-jre AS layers
WORKDIR /extract

COPY --from=build /workspace/build/libs/*.jar application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --destination /extract/layers

# --- Runtime stage ---
FROM eclipse-temurin:21-jre

RUN groupadd --system app && useradd --system --gid app --home-dir /app --create-home app
WORKDIR /app

COPY --from=layers --chown=app:app /extract/layers/dependencies/ ./
COPY --from=layers --chown=app:app /extract/layers/spring-boot-loader/ ./
COPY --from=layers --chown=app:app /extract/layers/snapshot-dependencies/ ./
COPY --from=layers --chown=app:app /extract/layers/application/ ./

USER app
EXPOSE 8081 8082

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-XX:+ExitOnOutOfMemoryError", "-jar", "application.jar"]
