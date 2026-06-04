FROM gradle:8.6-jdk17-alpine as builder
WORKDIR /app
COPY . .
RUN gradle build -x test --no-daemon

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/build/libs/liverpool-orders-*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
