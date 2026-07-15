# ---------- Build Stage ----------
FROM eclipse-temurin:25-jdk AS builder

WORKDIR /app

COPY . .

RUN chmod +x gradlew

RUN ./gradlew clean :create:bootJar :redirect:bootJar --no-daemon

# ---------- Create Service ----------
FROM eclipse-temurin:25-jre AS create

WORKDIR /app

COPY --from=builder /app/create/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","app.jar"]

# ---------- Redirect Service ----------
FROM eclipse-temurin:25-jre AS redirect

WORKDIR /app

COPY --from=builder /app/redirect/build/libs/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java","-jar","app.jar"]