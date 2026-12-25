# ---------- Build Stage ----------
FROM gradle:9.3-jdk25 AS builder

WORKDIR /build

COPY build.gradle settings.gradle ./
COPY gradle ./gradle

RUN for attempt in 1 2 3; do \
      gradle dependencies --no-daemon && break; \
      if [ "$attempt" -eq 3 ]; then exit 1; fi; \
      sleep $((attempt * 30)); \
    done

COPY . .

RUN for attempt in 1 2 3; do \
      gradle bootJar --no-daemon && break; \
      if [ "$attempt" -eq 3 ]; then exit 1; fi; \
      sleep $((attempt * 30)); \
    done


# ---------- Runtime Stage ----------
FROM eclipse-temurin:25-jre-jammy

WORKDIR /app

# create non-root user
RUN useradd -ms /bin/bash springuser

COPY --from=builder /build/build/libs/*.jar app.jar

# create public directory and set permissions
RUN mkdir -p /app/public \
    && chown -R springuser:springuser /app \
    && chmod -R 755 /app/public

# security
RUN chown springuser:springuser app.jar
USER springuser

EXPOSE 8080

# JVM tuning for container
ENTRYPOINT ["java", \
"-XX:MaxRAMPercentage=90", \
"-Dspring.profiles.active=prod", \
"-jar", \
"/app/app.jar"]