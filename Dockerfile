# ── Stage 1: Build with Maven ──────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
# Download dependencies first (cached layer)
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn package -DskipTests -q

# ── Stage 2: Run with slim JRE ─────────────────────────────
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Directory for resume uploads
RUN mkdir -p uploads/resumes
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
