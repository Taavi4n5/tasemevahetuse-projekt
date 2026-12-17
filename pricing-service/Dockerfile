FROM docker.io/library/eclipse-temurin:25-jre

WORKDIR /app
RUN install -d -o 10001 -g 10001 /app/data
COPY target/*.jar app.jar

USER 10001:10001
ENTRYPOINT ["java", "-jar", "app.jar"]
