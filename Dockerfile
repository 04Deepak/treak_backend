# Stage 1: Build the application
# Use a slim Java JDK image with Maven for building
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder

# Set the working directory
WORKDIR /app

# Copy the pom.xml file first to cache dependencies
COPY pom.xml .

# Download dependencies (only if pom.xml changes)
RUN mvn dependency:go-offline

# Copy the rest of the application source code
COPY src ./src

# Build the Spring Boot application, skip tests for faster build
RUN mvn clean install -DskipTests

# Stage 2: Run the application
# Use a minimal JRE image for running the application
FROM eclipse-temurin:21-jre-alpine

# Set the working directory
WORKDIR /app

# Copy the JAR file from the builder stage
COPY --from=builder /app/target/*.jar app.jar

# Expose the port your Spring Boot app runs on
EXPOSE 9090

# Command to run the application
# Activate the 'prod' profile to use application-prod.properties
CMD ["java", "-Dspring.profiles.active=prod", "-jar", "app.jar"]