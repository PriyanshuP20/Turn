FROM gradle:8-jdk21 AS builder
WORKDIR /app
COPY settings.gradle.kts build.gradle.kts ./
RUN gradle dependencies --no-daemon || true
COPY src ./src
RUN gradle installDist --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/build/install/turn-backend/lib ./lib
COPY --from=builder /app/build/install/turn-backend/bin/turn-backend ./turn-backend
RUN chmod +x ./turn-backend
EXPOSE 8080
ENV PORT=8080
CMD ["./turn-backend"]
