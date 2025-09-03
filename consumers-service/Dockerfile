FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Копіювання JAR файлу
COPY target/consumers-service-1.0-SNAPSHOT.jar app.jar

# Відкриття порту
EXPOSE 8002

# Запуск додатку
ENTRYPOINT ["java", "-jar", "app.jar"]
