FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Копіювання JAR файлу
COPY target/config-service-1.0-SNAPSHOT.jar app.jar

# Відкриття порту
EXPOSE 8888

# Запуск додатку
ENTRYPOINT ["java", "-jar", "app.jar"]
