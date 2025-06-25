# myMicroservicesDemo

Демонстраційний проект мікросервісної архітектури на Java Spring Boot.

## Архітектура

### Системні сервіси:
- **Keycloak** - OAuth2/OIDC аутентифікація та авторизація
- **Apache Kafka** - обмін повідомленнями між сервісами
- **PostgreSQL** - окремі БД для кожного мікросервісу
- **pgAdmin** - UI для управління БД

### Інфраструктурні мікросервіси:
- **Config Service** (порт 8888) - централізована конфігурація
- **Discovery Service** (порт 8761) - Eureka Server для реєстрації сервісів
- **API Gateway** (порт 8000) - єдина точка входу, маршрутизація, безпека

### Бізнес мікросервіси:
- **Products Service** (порт 8001) - управління продуктами
- **Consumers Service** (порт 8002) - управління споживачами

## Технології

- Java 21
- Spring Boot 3.5.3
- Spring Cloud 2025.0.0
- MapStruct для маппінгу DTO
- Flyway для міграцій БД
- OAuth2/OIDC через Keycloak
- Apache Kafka для event-driven архітектури

## Запуск проекту

### 1. Запуск інфраструктури:
```bash
cd docker
docker-compose up -d
```

### 2. Збірка проекту:
```bash
mvn clean install
```

### 3. Запуск сервісів (в окремих терміналах):
```bash
# Config Service (запустити першим)
cd config-service
mvn spring-boot:run

# Discovery Service
cd discovery-service
mvn spring-boot:run

# API Gateway
cd api-gateway
mvn spring-boot:run

# Products Service
cd products-service
mvn spring-boot:run

# Consumers Service
cd consumers-service
mvn spring-boot:run
```

## Доступи

### Keycloak:
- URL: http://localhost:8080
- Admin: admin / admin
- Users:
    - Worker1 / worker123 (роль: wrk_role)
    - Manager1 / manager123 (роль: mngr_role)

### Eureka Dashboard:
- URL: http://localhost:8761
- Credentials: eureka / eureka

### Kafka UI:
- URL: http://localhost:8090

### pgAdmin:
- URL: http://localhost:5050
- Email: admin@admin.com
- Password: admin

### Бази даних:
- Products DB: localhost:5451/DemoProductsDB (products_user/products_pass)
- Consumers DB: localhost:5452/DemoConsumersDB (consumers_user/consumers_pass)

### Config Server: 
http://localhost:8888/actuator/health

### Перевірка Health endpoints 
GET http://localhost:8001/actuator/health  # Products Service
GET http://localhost:8002/actuator/health  # Consumers Service  
GET http://localhost:8000/actuator/health  # API Gateway

## API Endpoints

### Products Service (через API Gateway):
- GET /api/products - отримати всі продукти (wrk_role, mngr_role)
- GET /api/products/{id} - отримати продукт за ID (wrk_role, mngr_role)
- POST /api/products - створити продукт (mngr_role)
- PUT /api/products/{id} - оновити продукт (mngr_role)
- DELETE /api/products/{id} - видалити продукт (mngr_role)

### Consumers Service (через API Gateway):
- GET /api/consumers - отримати всіх споживачів (wrk_role, mngr_role)
- GET /api/consumers/{id} - отримати споживача за ID (wrk_role, mngr_role)
- POST /api/consumers - створити споживача (mngr_role)
- PUT /api/consumers/{id} - оновити споживача (mngr_role)
- DELETE /api/consumers/{id} - видалити споживача (mngr_role)

## Тестування

### 1. Отримання токена:
```bash
curl -X POST http://localhost:8080/realms/microservices-realm/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=microservices-client" \
  -d "client_secret=YourClientSecret" \
  -d "grant_type=password" \
  -d "username=Manager1" \
  -d "password=manager123"
```
з Windows Powershell:
&curl.exe -X POST http://localhost:8080/realms/microservices-realm/protocol/openid-connect/token -H "Content-Type: application/x-www-form-urlencoded" -d "client_id=microservices-client" -d "client_secret=YourClientSecret" -d "grant_type=password" -d "username=Manager1" -d "password=manager123"

### 2. Використання API:
```bash
# Отримати всі продукти
curl -H "Authorization: Bearer {TOKEN}" http://localhost:8000/api/products

з Windows Powershell:
&curl.exe -H "Authorization: Bearer {TOKEN}" http://localhost:8000/api/products

# Створити новий продукт
curl -X POST http://localhost:8000/api/products \
  -H "Authorization: Bearer {TOKEN}" \
  -H "Content-Type: application/json" \
  -d '{
    "productTypeId": 1,
    "productName": "New Laptop",
    "productDescription": "Latest model laptop"
  }'
```
з Windows Powershell:
&curl.exe  - тут проблеми з кавичками, тому мабуть через postman краще (або використовувати json файл для імпорту і зазначати в параметрах)

### 3 .Перевір Kafka events
Після створення продукту перевір Kafka UI на http://localhost:8090 - там мають з'явитися події product-created.


## Особливості реалізації

1. **Безпека**: OAuth2/OIDC через Keycloak з розмежуванням доступу на основі ролей
2. **Event-Driven**: При створенні/оновленні продукту відправляється подія в Kafka
3. **Синхронізація**: Consumers Service підписується на події та синхронізує локальні копії продуктів
4. **Resilience**: Кожен сервіс має власну БД для автономності
5. **Service Discovery**: Динамічне виявлення сервісів через Eureka
6. **Configuration**: Централізована конфігурація через Config Service

## Структура БД

### Products Service (DemoProductsDB):
- t_products - таблиця продуктів
- tc_product_types - довідник типів продуктів

### Consumers Service (DemoConsumersDB):
- t_consumers - таблиця споживачів
- t_products_copy - локальна копія продуктів
- tx_products_consumers - зв'язки продукт-споживач

// ========== .gitignore ==========
# Compiled class file
*.class

# Log file
*.log

# Package Files
*.jar
*.war
*.nar
*.ear
*.zip
*.tar.gz
*.rar

# Maven
target/
pom.xml.tag
pom.xml.releaseBackup
pom.xml.versionsBackup
pom.xml.next
release.properties
dependency-reduced-pom.xml
buildNumber.properties
.mvn/timing.properties
.mvn/wrapper/maven-wrapper.jar

# IDE files
.idea/
*.iml
*.iws
.project
.classpath
.settings/
.vscode/

# OS files
.DS_Store
Thumbs.db

# Docker volumes
docker/postgres_*_data/

#  структуру папок:
```
myMicroservicesDemo/
├── docker/
│   ├── keycloak/
│   └── init-scripts/
├── config-service/
│   └── src/main/
│       ├── java/com/example/config/
│       └── resources/
│           └── configs/
├── discovery-service/
│   └── src/main/
│       ├── java/com/example/discovery/
│       └── resources/
├── api-gateway/
│   └── src/main/
│       ├── java/com/example/gateway/
│       └── resources/
├── products-service/
│   └── src/main/
│       ├── java/com/example/products/
│       └── resources/
│           └── db/migration/
└── consumers-service/
    └── src/main/
        ├── java/com/example/consumers/
        └── resources/
            └── db/migration/
```


## Примітки

- Переконайтеся, що всі порти (8080, 8761, 8888, 8000, 8001, 8002, 5432, 5433, 9092, 8090, 5050) вільні
- Для production використання необхідно змінити паролі та секрети
- Рекомендується використовувати Docker volumes для збереження даних БД
- Для кращої продуктивності можна збільшити кількість партицій Kafka та реплік

Перевірити порти (netstat -an | findstr :8001)
Перевірити логи консолі IntelliJ
Перевірити статус Kafka: docker-compose logs kafka