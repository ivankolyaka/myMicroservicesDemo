#!/bin/bash

# Скрипт для збірки Docker образів всіх мікросервісів

echo "🔨 Збірка Maven проектів..."

# Збірка всіх Maven проектів
mvn clean package -DskipTests

echo "🐳 Збірка Docker образів..."

# Збірка Docker образів для мікросервісів
docker build -t microservices-demo/config-service:latest ./config-service
docker build -t microservices-demo/discovery-service:latest ./discovery-service
docker build -t microservices-demo/api-gateway:latest ./api-gateway
docker build -t microservices-demo/products-service:latest ./products-service
docker build -t microservices-demo/consumers-service:latest ./consumers-service

echo "✅ Всі образи успішно створені!"

# Показати створені образи
echo "📋 Створені образи:"
docker images | grep microservices-demo
