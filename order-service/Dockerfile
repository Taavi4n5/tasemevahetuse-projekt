FROM docker.io/library/eclipse-temurin:25-jre

WORKDIR /app
COPY target/*.jar app.jar

USER 10001:10001
ENTRYPOINT ["java", "-jar", "app.jar"]
