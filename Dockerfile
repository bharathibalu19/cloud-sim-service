# ---- Build stage ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY src ./src
RUN mkdir -p out \
 && javac -d out $(find src/main -name "*.java") \
 && jar --create --file app.jar --main-class com.bharathi.cloudsim.App -C out .

# ---- Runtime stage (smaller, runs as non-root) ----
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/app.jar .
USER 1001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
