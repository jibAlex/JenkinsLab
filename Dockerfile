
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/lunar-lander.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
