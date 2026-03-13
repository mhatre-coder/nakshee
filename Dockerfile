# Build stage
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom first for better layer caching
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline

# Copy source and build
COPY src ./src
RUN mvn -q -DskipTests clean package

# Run stage
FROM eclipse-temurin:17-jre
WORKDIR /app

# Spring Boot exposes 8080 by default in your application.properties
EXPOSE 8080

# Copy the built jar (works with standard Spring Boot packaging)
COPY --from=build /app/target/*.jar /app/app.jar

# Optional: smaller memory footprint defaults for containers
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]