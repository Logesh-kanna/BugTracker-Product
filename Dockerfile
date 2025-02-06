FROM openjdk:17-jdk-slim
WORKDIR /bugtracker-product
COPY target/BugTracker-0.0.1-SNAPSHOT.jar /bugtracker-product/app.jar
EXPOSE 8082
ENTRYPOINT [ "java", "-jar", "app.jar" ]