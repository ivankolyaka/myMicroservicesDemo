# Swagger/OpenAPI Integration Guide

## Огляд

Інтеграція Swagger/OpenAPI для мікросервісної архітектури була успішно реалізована для:
- **Products Service** - основний сервіс управління продуктами
- **API Gateway** - централізована точка входу з агрегацією документації

## Використання SpringDoc OpenAPI 2.6.0

### Основні можливості
- Автоматична генерація OpenAPI 3.0 специфікації
- Інтерактивний Swagger UI інтерфейс
- JWT авторизація через Keycloak
- Детальна документація API endpoints
- Агрегація документації з кількох сервісів

## Доступ до документації

### Products Service (порт 8001)
- **Swagger UI**: http://localhost:8001/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8001/v3/api-docs

### API Gateway (порт 8000)
- **Swagger UI**: http://localhost:8000/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8000/v3/api-docs
- **Список сервісів**: http://localhost:8000/services

## Функціональність

### API Gateway
Тепер API Gateway має власну Swagger документацію з наступними endpoint'ами:

#### Інформаційні endpoint'и
- `GET /services` - список всіх доступних мікросервісів з їх Swagger UI посиланнями
- `GET /gateway/health` - стан API Gateway

### Products Service API
Документує наступні endpoints:

#### Публічні endpoint'и (демо)
- `GET /getDemoInfo` - інформація про користувача
- `GET /getDemoInfoFromConsumer` - міжсервісна комунікація

#### CRUD операції з продуктами
- `GET /` - отримати всі продукти
- `GET /{id}` - отримати продукт за ID
- `POST /` - створити новий продукт (тільки менеджери)
- `PUT /{id}` - оновити продукт (тільки менеджери)
- `DELETE /{id}` - видалити продукт (тільки менеджери)

#### Спеціальні endpoint'и
- `GET /by-type/{typeId}` - продукти за типом
- `GET /{idProduct}/consumers` - споживачі продукту

### Безпека
- JWT авторизація через Keycloak
- Ролі: `wrk_role` (працівник), `mngr_role` (менеджер)
- Всі endpoints захищені відповідними анотаціями `@PreAuthorize`

## Схеми даних

### ProductDto
```json
{
  "idProduct": 1,
  "productTypeId": 1,
  "productName": "iPhone 15 Pro",
  "productDescription": "Новітній смартфон від Apple",
  "productTypeName": "Смартфони"
}
```

### CreateProductDto
```json
{
  "productTypeId": 1,
  "productName": "iPhone 15 Pro",
  "productDescription": "Новітній смартфон від Apple"
}
```

### ConsumerDto
```json
{
  "idConsumer": 1,
  "consumerTypeId": 1,
  "consumerName": "ТОВ \"Інноваційні технології\""
}
```

## Авторизація в Swagger UI

1. Відкрийте Swagger UI
2. Натисніть кнопку "Authorize" у верхній частині
3. Введіть JWT токен у форматі: `Bearer <your-jwt-token>`
4. Натисніть "Authorize"

### Отримання JWT токену
```bash
# Приклад запиту до Keycloak для отримання токену
curl -X POST http://localhost:8080/realms/microservices-realm/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=microservices-client" \
  -d "username=manager" \
  -d "password=manager"
```

## Кращі практики реалізації

### 1. Структура проекту
- Окремі конфігураційні класи для кожного сервісу
- Детальні анотації на контролерах та DTO
- Централізоване управління версіями залежностей

### 2. Документація API
- `@Tag` для групування endpoints
- `@Operation` для опису кожного методу
- `@ApiResponse` для документування відповідей
- `@Parameter` для опису параметрів
- `@Schema` для DTO класів

### 3. Безпека
- Глобальне налаштування JWT авторизації
- Документування ролей та дозволів
- Чіткий опис requirements для кожного endpoint

### 4. Агрегація в API Gateway
- Проксування документації з мікросервісів
- Централізований доступ через Swagger UI
- Список доступних сервісів

## Налаштування конфігурації

### SpringDoc властивості
```yaml
springdoc:
  api-docs:
    path: /v3/api-docs
    enabled: true
  swagger-ui:
    path: /swagger-ui.html
    enabled: true
  show-actuator: true
  group-configs:
    - group: products
      display-name: Products API
      packages-to-scan:
        - com.ivankolyaka.demo.products.controller
```

## Запуск та тестування

1. Запустіть усі сервіси (Config, Discovery, API Gateway, Products Service)
2. Відкрийте http://localhost:8000/swagger-ui.html
3. Авторизуйтесь через JWT токен
4. Тестуйте API endpoints

## Розширення

Для додавання Swagger до інших сервісів:
1. Додайте `springdoc-openapi-starter-webmvc-ui` залежність
2. Створіть `OpenApiConfig` клас
3. Додайте анотації до контролерів
4. Оновіть конфігурацію в `application.yml`
5. Додайте сервіс до API Gateway агрегації
