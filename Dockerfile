FROM amazoncorretto:21-alpine
WORKDIR /app
COPY spring-mcp-tasks.jar app.jar
EXPOSE 8100
ENTRYPOINT ["java", "-jar", "app.jar"]
