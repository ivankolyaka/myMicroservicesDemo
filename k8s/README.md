# Розгортання мікросервісного додатку в Kubernetes з Helm

## Передумови

### Необхідне ПЗ
- **Docker Desktop** з включеним Kubernetes
- **Helm 3.x**
- **kubectl**
- **Maven 3.6+**
- **Java 21**

### Перевірка встановлення
```bash
# Перевірити Docker
docker --version
docker-compose --version

# Перевірити Kubernetes
kubectl version --client
kubectl cluster-info

# Перевірити Helm
helm version

# Перевірити Maven
mvn --version
```

## Крок 1: Підготовка середовища

### 1.1 Включення Kubernetes в Docker Desktop
1. Відкрийте Docker Desktop
2. Перейдіть в Settings → Kubernetes
3. Поставте галочку "Enable Kubernetes"
4. Натисніть "Apply & Restart"

### 1.2 Перевірка кластера
```bash
kubectl get nodes
kubectl get namespaces
```

## Крок 2: Збірка Docker образів

### 2.1 Збірка через скрипт (Windows)
```cmd
cd D:\Projects\java\myMicroservicesDemo
k8s\build-images.bat
```

### 2.2 Збірка вручну
```bash
# Перейти в корінь проекту
cd D:\Projects\java\myMicroservicesDemo

# Збудувати всі Maven проекти
mvn clean package -DskipTests

# Збудувати Docker образи
docker build -t microservices-demo/config-service:latest ./config-service
docker build -t microservices-demo/discovery-service:latest ./discovery-service
docker build -t microservices-demo/api-gateway:latest ./api-gateway
docker build -t microservices-demo/products-service:latest ./products-service
docker build -t microservices-demo/consumers-service:latest ./consumers-service
```

### 2.3 Перевірка створених образів
```bash
docker images | findstr microservices-demo
```

## Крок 3: Розгортання з Helm

### 3.1 Перейти в папку Helm
```bash
cd D:\Projects\java\myMicroservicesDemo\k8s\helm
```

### 3.2 Встановити Helm chart
```bash
# Встановити додаток
helm install microservices-demo ./microservices-demo

# Або з custom namespace
helm install microservices-demo ./microservices-demo --create-namespace --namespace microservices-demo
```

### 3.3 Перевірка розгортання
```bash
# Перевірити статус Helm релізу
helm status microservices-demo

# Перевірити pods
kubectl get pods -n microservices-demo

# Перевірити сервіси
kubectl get services -n microservices-demo

# Отримати детальну інформацію про pods
kubectl describe pods -n microservices-demo
```

## Крок 4: Моніторинг розгортання

### 4.1 Спостереження за статусом pods
```bash
# Дивитись в реальному часі
kubectl get pods -n microservices-demo -w

# Логи конкретного pod'а
kubectl logs -f <pod-name> -n microservices-demo

# Приклад для config-service
kubectl logs -f deployment/config-service -n microservices-demo
```

### 4.2 Перевірка готовності сервісів
```bash
# Перевірити всі deployment'и
kubectl get deployments -n microservices-demo

# Перевірити статус кожного сервісу
kubectl rollout status deployment/config-service -n microservices-demo
kubectl rollout status deployment/discovery-service -n microservices-demo
kubectl rollout status deployment/postgres-products -n microservices-demo
```

## Крок 5: Доступ до додатків

### 5.1 Отримання портів NodePort
```bash
kubectl get services -n microservices-demo
```

### 5.2 Доступ до основних сервісів

#### API Gateway
```bash
# Отримати порт для API Gateway
kubectl get service api-gateway -n microservices-demo -o jsonpath='{.spec.ports[0].nodePort}'

# Доступ: http://localhost:<nodePort>
```

#### Eureka Server (Discovery Service)
```bash
# Отримати порт для Eureka
kubectl get service discovery-service -n microservices-demo -o jsonpath='{.spec.ports[0].nodePort}'

# Доступ: http://localhost:<nodePort>
```

#### Keycloak
```bash
# Отримати порт для Keycloak
kubectl get service keycloak -n microservices-demo -o jsonpath='{.spec.ports[0].nodePort}'

# Доступ: http://localhost:<nodePort>
# Логін: admin / admin
```

#### Kafka UI
```bash
# Отримати порт для Kafka UI
kubectl get service kafka-ui -n microservices-demo -o jsonpath='{.spec.ports[0].nodePort}'

# Доступ: http://localhost:<nodePort>
```

#### PgAdmin
```bash
# Отримати порт для PgAdmin
kubectl get service pgadmin -n microservices-demo -o jsonpath='{.spec.ports[0].nodePort}'

# Доступ: http://localhost:<nodePort>
# Логін: admin@admin.com / admin
```

#### Prometheus
```bash
# Отримати порт для Prometheus
kubectl get service prometheus -n microservices-demo -o jsonpath='{.spec.ports[0].nodePort}'

# Доступ: http://localhost:<nodePort>
```

#### Grafana
```bash
# Отримати порт для Grafana
kubectl get service grafana -n microservices-demo -o jsonpath='{.spec.ports[0].nodePort}'

# Доступ: http://localhost:<nodePort>
# Логін: admin / admin123
```

## Крок 6: Тестування додатку

### 6.1 Перевірка стану сервісів через Eureka
1. Відкрийте Eureka Dashboard: `http://localhost:<discovery-service-port>`
2. Перевірте, що всі сервіси зареєстровані

### 6.2 Тестування через API Gateway
```bash
# Отримати список продуктів
curl http://localhost:<api-gateway-port>/products

# Отримати список споживачів
curl http://localhost:<api-gateway-port>/consumers

# Перевірити health endpoint
curl http://localhost:<api-gateway-port>/actuator/health
```

### 6.3 Перевірка баз даних через PgAdmin
1. Відкрийте PgAdmin: `http://localhost:<pgadmin-port>`
2. Додайте сервери PostgreSQL:
   - **Products DB**: `postgres-products:5432`, user: `products_user`, pass: `products_pass`
   - **Consumers DB**: `postgres-consumers:5432`, user: `consumers_user`, pass: `consumers_pass`

## Крок 7: Оновлення та управління

### 7.1 Оновлення конфігурації
```bash
# Оновити Helm release
helm upgrade microservices-demo ./microservices-demo

# Оновити з новими значеннями
helm upgrade microservices-demo ./microservices-demo --set infrastructure.apiGateway.replicas=2
```

### 7.2 Масштабування
```bash
# Збільшити кількість replicas
kubectl scale deployment api-gateway --replicas=3 -n microservices-demo

# Або через Helm
helm upgrade microservices-demo ./microservices-demo --set infrastructure.apiGateway.replicas=3
```

## Крок 8: Очищення

### 8.1 Видалення Helm release
```bash
helm uninstall microservices-demo
```

### 8.2 Видалення namespace
```bash
kubectl delete namespace microservices-demo
```

### 8.3 Очищення Docker образів
```bash
docker rmi $(docker images microservices-demo/* -q)
```

## Troubleshooting

### Проблема: Pod не запускається
```bash
# Перевірити опис pod'а
kubectl describe pod <pod-name> -n microservices-demo

# Перевірити логи
kubectl logs <pod-name> -n microservices-demo

# Перевірити events
kubectl get events -n microservices-demo --sort-by=.metadata.creationTimestamp
```

### Проблема: Сервіс недоступний
```bash
# Перевірити endpoints
kubectl get endpoints -n microservices-demo

# Перевірити port-forward для тестування
kubectl port-forward service/api-gateway 8080:8000 -n microservices-demo
```

### Проблема: База даних не підключається
```bash
# Перевірити статус PostgreSQL pods
kubectl get pods -l app=postgres-products -n microservices-demo

# Підключитись до контейнера для перевірки
kubectl exec -it deployment/postgres-products -n microservices-demo -- psql -U products_user -d DemoProductsDB
```

## Корисні команди

### Моніторинг ресурсів
```bash
# CPU та Memory usage
kubectl top pods -n microservices-demo
kubectl top nodes

# Детальна інформація про кластер
kubectl describe nodes
```

### Логи та діагностика
```bash
# Логи всіх контейнерів в pod'і
kubectl logs <pod-name> --all-containers -n microservices-demo

# Останні 100 рядків логів
kubectl logs <pod-name> --tail=100 -n microservices-demo

# Експорт всіх ресурсів
kubectl get all -n microservices-demo -o yaml > microservices-backup.yaml
```

### Інші корисні команди
```bash
# переглянути всі Helm релізи
helm list --all-namespaces
# переглянути всі ресурси в певному namespace
kubectl get all -n microservices-demo
# спостерігати за pods в реальному часі
kubectl get pods -n microservices-demo -w

# видалити namespace з force
kubectl delete namespace microservices-demo
kubectl delete namespace microservices-demo --force --grace-period=0
helm uninstall microservices-demo --namespace microservices-demo 

# видалити окремий pod з  namespace
kubectl delete pod -l app=consumers-service -n microservices-demo

helm install microservices-demo ./microservices-demo --create-namespace --namespace microservices-demo
helm upgrade microservices-demo ./microservices-demo --namespace microservices-demo 

# переглянути логи певного pod'а
kubectl logs api-gateway-c8676645c-4wnr2 -n microservices-demo --tail=20  
#  
kubectl logs -f deployment/config-service -n microservices-demo
```


## Структура проекту

```
k8s/
├── helm/
│   └── microservices-demo/
│       ├── Chart.yaml                    # Метадані Helm chart
│       ├── values.yaml                   # Конфігураційні значення
│       └── templates/                    # Kubernetes маніфести
│           ├── namespace.yaml            # Namespace
│           ├── postgres-configmap.yaml   # ConfigMap для БД
│           ├── postgres.yaml             # PostgreSQL deployments
│           ├── kafka.yaml                # Kafka та Zookeeper
│           ├── keycloak.yaml             # Keycloak
│           ├── config-service.yaml       # Config Service
│           ├── discovery-service.yaml    # Discovery Service
│           ├── api-gateway.yaml          # API Gateway
│           ├── products-service.yaml     # Products Service
│           ├── consumers-service.yaml    # Consumers Service
│           ├── prometheus.yaml           # Prometheus
│           ├── grafana.yaml              # Grafana
│           └── admin-tools.yaml          # Kafka UI та PgAdmin
├── build-images.bat                      # Скрипт збірки для Windows
└── build-images.sh                       # Скрипт збірки для Linux/Mac
```

Це повна конфігурація для розгортання вашого мікросервісного додатку в Kubernetes з використанням Helm!
