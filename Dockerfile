# Step 1: Build the application with Maven
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app

# Copy pom.xml and download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build production jar
COPY src ./src
RUN mvn clean package -DskipTests

# Step 2: Runtime image with lightweight JRE
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Create directory for persistent H2 database / file uploads
RUN mkdir -p /app/data && chmod 777 /app/data

# Copy packaged jar from builder
COPY --from=builder /app/target/ecomatrix.jar app.jar

# Dynamic port exposure
EXPOSE 8080

# Environment variables
ENV PORT=8080
ENV SPRING_PROFILES_ACTIVE=prod

# Run application
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
