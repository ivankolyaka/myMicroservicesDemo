@echo off
echo 🔨 Збірка Maven проектів...

REM Збірка всіх Maven проектів
mvn clean package -DskipTests

echo 🐳 Збірка Docker образів...

REM Збірка Docker образів для мікросервісів
docker build -t microservices-demo/config-service:latest ./config-service
docker build -t microservices-demo/discovery-service:latest ./discovery-service
docker build -t microservices-demo/api-gateway:latest ./api-gateway
docker build -t microservices-demo/products-service:latest ./products-service
docker build -t microservices-demo/consumers-service:latest ./consumers-service

echo ✅ Всі образи успішно створені!

REM Показати створені образи
echo 📋 Створені образи:
docker images | findstr microservices-demo

pause
