# Root-level Dockerfile that delegates to the backend directory
# This allows Render to deploy from the repo root while the backend
# code lives in backend/
FROM gradle:8-jdk21 AS builder
WORKDIR /app
COPY backend/settings.gradle.kts backend/build.gradle.kts ./
RUN gradle dependencies --no-daemon || true
COPY backend/src ./src
RUN gradle installDist --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/build/install/turn-backend ./
RUN chmod +x bin/turn-backend
EXPOSE 8080
ENV PORT=8080
CMD ["./bin/turn-backend"]
