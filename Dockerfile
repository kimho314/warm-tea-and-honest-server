# ---------- Build Stage ----------
FROM gradle:9.3-jdk25 AS builder

WORKDIR /build

COPY build.gradle settings.gradle ./
COPY gradle ./gradle

RUN gradle dependencies --no-daemon

COPY . .

RUN gradle bootJar --no-daemon


# ---------- Runtime Stage ----------
FROM eclipse-temurin:25-jre-jammy

WORKDIR /app

COPY --from=builder /build/build/libs/*.jar app.jar

# create public directory
RUN mkdir -p /app/public \
    && chmod -R 755 /app/public

USER root

EXPOSE 8080

# JVM tuning for container
ENTRYPOINT ["java", \
"-XX:MaxRAMPercentage=80", \
"-XX:+UseG1GC", \
"-Dspring.profiles.active=prod", \
"-jar", \
"/app/app.jar"]