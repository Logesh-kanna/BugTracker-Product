# Use OpenJDK 17 slim as the base image
FROM openjdk:17-jdk-slim

# Set the working directory inside the container
WORKDIR /bugtracker-product

# Copy the entire project directory to the container
COPY . /bugtracker-product/

# Install Maven to build the jar (if necessary)
RUN apt-get update && apt-get install -y maven

# Build the app using Maven (skip tests for faster builds)
RUN mvn clean package -DskipTests

# Expose the correct port (8761 in your case)
EXPOSE 8081

# Run the Spring Boot application with the built .jar file
ENTRYPOINT ["java", "-jar", "/bugtracker-product/target/BugTracker-0.0.1-SNAPSHOT.jar"]
