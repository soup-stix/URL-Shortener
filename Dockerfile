# Build
FROM eclipse-temurin:25-jdk AS builder

WORKDIR /app

COPY . .

RUN chmod +x gradlew
RUN ./gradlew clean :create:bootJar :redirect:bootJar --no-daemon

# Create
FROM eclipse-temurin:25-jre AS create

WORKDIR /app

COPY --from=builder /app/create/build/libs/*.jar app.jar

ENTRYPOINT ["java","-jar","/app/app.jar"]

# Redirect
FROM eclipse-temurin:25-jre AS redirect

WORKDIR /app

COPY --from=builder /app/redirect/build/libs/*.jar app.jar

ENTRYPOINT ["java","-jar","/app/app.jar"]