# myMicroservicesDemo

Демонстраційний проект мікросервісної архітектури на Java Spring Boot.

## Архітектура

### Системні сервіси:
- **Keycloak** - OAuth2/OIDC аутентифікація та авторизація (порт 8080)
- **Apache Kafka** - обмін повідомленнями між сервісами (порт 8090)
- **PostgreSQL** - окремі БД для кожного мікросервісу (5451 для Products, 5452 для Consumers)
- **pgAdmin** - UI для управління БД (порт 5050)
- **Kafka UI** - UI для моніторингу Kafka
- **Prometheus & Grafana** - моніторинг та візуалізація метрик


### Інфраструктурні мікросервіси:
- **Config Service** (порт 8888) - централізована конфігурація
- **Discovery Service** (порт 8761) - Eureka Server для реєстрації сервісів
- **API Gateway** (порт 8000) - єдина точка входу, маршрутизація, безпека

### Бізнес мікросервіси:
- **Products Service** (порт 8001) - управління продуктами
- **Consumers Service** (порт 8002) - управління споживачами



### Окремий фронтенд додаток:
- **my-next-demo-react** - React.js додаток для взаємодії з API (порт 3000)

##   Оркестрація через Docker Compose:
- docker\Docker-Compose - для запуску всієї інфраструктури та сервісів
- Dockerfile - для кожного сервісу
- docker\init-scripts\** - для початкової настройки БД і заповння довідників та тестових даних
- resource\db.migration\** - для міграцій БД через Flyway у кожному сервісі
- docker\realm-export.json - початкові налаштування realm, клієнтів, ролей, користувачів Keycloak 
-  Volumes - для збереження даних БД та конфігурацій

##   Оркестрація через  Kubernetes-Helm (опціонально):   
- дивись документацію в k8s/README.md

## Додаткова документація  (Prometheus, Grafana, Swagger) 
- docker\monitoring\readme.md - опис моніторингу через Prometheus та Grafana.
- swagger_integration.md - опис інтеграції Swagger UI .

## Додаткові налаштування Keycloak
- при першому запуску через Docker Compose, Keycloak автоматично імпортує realm-export.json
- при запуску через Kubernetes-Helm, Keycloak стартує "чистим" (без realm, клієнтів, ролей, користувачів), і тому додатково потрібно імпортувати realm-export.json в Keycloak вручну (через UI або CLI), бо в Helm поки що не реалізовано автоматичний імпорт.

## Додаткові налаштування PostgreSQL
- при першому запуску через Docker Compose, PostgreSQL автоматично виконує скрипти з docker\init-scripts\** для створення БД, користувачів(потібно дописати).
-  далі при кожному запуску сервісів, Flyway автоматично виконує міграції з ресурсів ресурс\db.migration\** для створення таблиць та довідників.
- при запуску через Kubernetes-Helm, PostgreSQL стартує "чистим" (без БД, користувачів, таблиць та довідників) і тому додатково потрібно виконати відповідні скрипти (по створенню баз даних, користувачів) з docker\init-scripts вручну (скрипти потрібно ще дописати) через pgAdmin або psql CLI, бо в Helm поки що не реалізовано автоматичне виконання скриптів.

## Технології

- Java 21
- Spring Boot 3.5.3
- Spring Cloud 2025.0.0
- MapStruct для маппінгу DTO
- Flyway для міграцій БД
- OAuth2/OIDC через Keycloak
- Apache Kafka для event-driven архітектури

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
### 2. Використання API:
```bash
# Отримати всі продукти
curl -H "Authorization: Bearer {TOKEN}" http://localhost:8000/api/products
```
```bash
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
### 3. Перевір Kafka events
Після створення продукту перевір Kafka UI на http://localhost:8090 - там мають з'явитися події product-created.

### 4. Тестування через фронтенд додаток(my-next-demo-react) на React.js, Typescryp, TailwindCss (буде виконуватись окремо, в рамках тестування фронтенд додатку "my-next-demo-react").


## Особливості реалізації

1. **Безпека**: OAuth2/OIDC через Keycloak з розмежуванням доступу на основі ролей
2. **Event-Driven**: При створенні/оновленні продукту відправляється подія в Kafka
3. **Синхронізація**: Consumers Service підписується на події та синхронізує локальні копії продуктів
4. **Resilience**: Кожен сервіс має власну БД для автономності
5. **Service Discovery**: Динамічне виявлення сервісів через Eureka
6. **Configuration**: Централізована конфігурація через Config Service (крім Eureka)

## Структура БД

### Products Service (DemoProductsDB):
- t_products - таблиця продуктів
- tc_product_types - довідник типів продуктів

### Consumers Service (DemoConsumersDB):
- t_consumers - таблиця споживачів
- t_products_copy - локальна копія продуктів
- tx_products_consumers - зв'язки продукт-споживач



# Примітки
Разом з фронтендом додаток матиме таку архітектуру безпеки (на прикладі одного сервісу):

React (localhost:3000)
│
▼
API Gateway (localhost:8000) ←── OIDC Keycloak (localhost:8080)
│
▼
Product Service (localhost:8001)

spring cloud API-Gateway сервіс (localhos:8000) - єдина точка входу, маршрутизація, безпека(OIDC-Keycloak(localhos:8080));
бекенд сервіс - ProductService(localhos:8001);
фронтенд на React+Typescript (localhos:3000)
API-Gateway: забезпечує спочатку перенаправлення на форму логіну до сервера авторизації, потім прийом запитів і автоматичне
направлення токену в заголовках цих запитів до інших сервісів (наприклад до Products-service),
потім отримання відповіді і перенаправлення користувачу.



#  спрощена структуру папок:
```
myMicroservicesDemo/
├── docker/
│   ├── keycloak/
│   ├── monitoring/
│   └── init-scripts/
├── k8s/
│   └── helm/
│       └── microservice-demo/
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