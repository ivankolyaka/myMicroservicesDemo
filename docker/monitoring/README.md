 # Prometheus + Grafana Моніторинг

Цей каталог містить конфігурацію для моніторингу мікросервісів за допомогою Prometheus та Grafana.

## Структура

```
monitoring/
├── docker-compose-monitoring.yml  # Окремий Docker Compose для моніторингу
├── prometheus.yml                 # Конфігурація Prometheus
├── grafana/
│   └── provisioning/
│       ├── datasources/
│       │   └── prometheus.yml     # Автоматичне підключення Prometheus
│       └── dashboards/
│           └── dashboard.yml      # Конфігурація дашбордів
└── README.md                     # Ця документація
```

## Запуск моніторингу

### Варіант 1: Разом з усією інфраструктурою
```bash
cd docker
docker-compose up -d
```

### Варіант 2: Тільки моніторинг
```bash
cd docker/monitoring
docker-compose -f docker-compose-monitoring.yml up -d
```

## Доступи

- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3001
  - Логін: admin
  - Пароль: admin123

## Endpoints метрик

Усі мікросервіси надають метрики через `/actuator/prometheus`:

- **Config Service**: http://localhost:8888/actuator/prometheus
- **Discovery Service**: http://localhost:8761/actuator/prometheus
- **API Gateway**: http://localhost:8000/actuator/prometheus
- **Products Service**: http://localhost:8001/actuator/prometheus
- **Consumers Service**: http://localhost:8002/actuator/prometheus

## Стандартні метрики

Кожен сервіс автоматично надає:

- **JVM метрики**: пам'ять, GC, потоки
- **HTTP метрики**: кількість запитів, латентність, статус коди
- **Database метрики**: пул з'єднань, запити
- **Kafka метрики**: топіки, споживачі, продюсери

## Кастомні метрики

### Products Service
- `products_created_total` - загальна кількість створених продуктів
- `products_updated_total` - загальна кількість оновлених продуктів
- `products_deleted_total` - загальна кількість видалених продуктів
- `products_creation_duration` - час створення продукту
- `products_update_duration` - час оновлення продукту

### Приклади запитів Prometheus

```promql
# Кількість HTTP запитів по сервісах
sum(rate(http_server_requests_total[5m])) by (application)

# Середня латентність HTTP запитів
rate(http_server_requests_seconds_sum[5m]) / rate(http_server_requests_seconds_count[5m])

# Використання пам'яті JVM
jvm_memory_used_bytes{area="heap"}

# Кастомні метрики продуктів
products_created_total
rate(products_creation_duration_sum[5m]) / rate(products_creation_duration_count[5m])
```

## Готові дашборди Grafana

Рекомендуються такі дашборди з Grafana Labs:

1. **Spring Boot 2.1 Statistics** (ID: 6756)
2. **JVM Dashboard** (ID: 4701)
3. **Spring Boot Actuator** (ID: 9845)

### Імпорт дашборду:
1. Відкрийте Grafana: http://localhost:3001
2. Логін: admin / admin123
3. Натисніть "+" → "Import"
4. Введіть ID дашборду (наприклад, 6756)
5. Натисніть "Load" і "Import"

## Алерти

Приклади алертів для налаштування:

### Високе використання пам'яті
```yaml
- alert: HighMemoryUsage
  expr: jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"} > 0.8
  for: 5m
  labels:
    severity: warning
  annotations:
    summary: "High memory usage on {{ $labels.application }}"
```

### Високе навантаження HTTP
```yaml
- alert: HighHttpRequestRate
  expr: rate(http_server_requests_total[5m]) > 100
  for: 2m
  labels:
    severity: warning
  annotations:
    summary: "High HTTP request rate on {{ $labels.application }}"
```

## Troubleshooting

### Prometheus не може підключитися до сервісів
1. Перевірте, чи працюють мікросервіси: `curl http://localhost:8001/actuator/health`
2. Перевірте мережу Docker: `docker network ls`
3. Перевірте конфігурацію в `prometheus.yml`

### Grafana не показує дані
1. Перевірте підключення до Prometheus: Grafana → Configuration → Data Sources
2. Перевірте, чи Prometheus збирає метрики: http://localhost:9090/targets
3. Перевірте часовий діапазон у дашборді

### Метрики не з'являються
1. Перевірте, чи додано залежність `micrometer-registry-prometheus`
2. Перевірте конфігурацію `management.endpoints.web.exposure.include`
3. Перевірте логи сервісу на помилки

## Корисні команди

```bash
# Перевірка статусу контейнерів
docker-compose ps

# Логи Prometheus
docker logs prometheus

# Логи Grafana
docker logs grafana

# Перезапуск моніторингу
docker-compose restart prometheus grafana

# Очистка даних
docker-compose down -v
```
