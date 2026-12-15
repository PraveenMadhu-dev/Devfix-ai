FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --chown=10001:10001 target/devfix-ai-0.1.0-SNAPSHOT.jar /app/app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
