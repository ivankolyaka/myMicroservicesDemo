FROM openjdk:21-jre-slim

WORKDIR /app

# Копіювання JAR файлу
COPY target/discovery-service-1.0-SNAPSHOT.jar app.jar

# Відкриття порту
EXPOSE 8761

# Запуск додатку
ENTRYPOINT ["java", "-jar", "app.jar"]
