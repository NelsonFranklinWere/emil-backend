FROM openjdk:21-jdk-slim

WORKDIR /app

COPY target/backend-1.0.0.jar app.jar

RUN mkdir -p /app/uploads/resumes

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]