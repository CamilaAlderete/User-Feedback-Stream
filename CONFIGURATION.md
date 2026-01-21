# Guía de Configuración

## Perfiles de Aplicación

### Desarrollo (`dev`)

Configuración optimizada para desarrollo local con logging detallado y timeouts cortos.

```yaml
# application-dev.yml
server:
  port: 8080

app:
  topic: user-feedback-dev
  recommender:
    base-url: http://localhost:5000
    timeout: 5s
    max-retries: 3

spring:
  kafka:
    bootstrap-servers: localhost:9094
    consumer:
      group-id: feedback-consumer-group-dev
    listener:
      concurrency: 1

logging:
  level:
    org.example.user_feedback_stream: DEBUG
```

**Uso:**
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Producción (`prod`)

Configuración para ambiente productivo con variables de entorno y configuración robusta.

```yaml
# application-prod.yml
server:
  port: ${SERVER_PORT:8080}

app:
  topic: ${KAFKA_TOPIC:user-feedback}
  recommender:
    base-url: ${RECOMMENDER_URL:http://recommender-service:5000}
    timeout: ${RECOMMENDER_TIMEOUT:10s}

spring:
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS:kafka:9092}
    listener:
      concurrency: 3

logging:
  level:
    org.example.user_feedback_stream: INFO
    root: WARN
```

**Uso:**
```bash
SPRING_PROFILES_ACTIVE=prod ./mvnw spring-boot:run
```

## Variables de Entorno

### Servidor
| Variable | Descripción | Default | Ejemplo |
|----------|-------------|---------|---------|
| `SERVER_PORT` | Puerto HTTP del servidor | `8080` | `8080` |
| `APP_NAME` | Nombre de la aplicación | `User Feedback Stream` | `Feedback Service` |

### Kafka
| Variable | Descripción | Default | Ejemplo |
|----------|-------------|---------|---------|
| `KAFKA_BOOTSTRAP_SERVERS` | Servidores Kafka | `kafka:9092` | `localhost:9092,localhost:9093` |
| `KAFKA_TOPIC` | Tópico para eventos | `user-feedback` | `prod-user-feedback` |

### Servicio Recomendador
| Variable | Descripción | Default | Ejemplo |
|----------|-------------|---------|---------|
| `RECOMMENDER_URL` | URL base del servicio | `http://recommender-service:5000` | `https://recommender.company.com` |
| `RECOMMENDER_PATH` | Endpoint de la API | `/api/feedback/incoming` | `/v2/feedback` |
| `RECOMMENDER_TIMEOUT` | Timeout para requests | `10s` | `30s` |
| `MAX_RETRIES` | Número de reintentos | `5` | `3` |

## Configuración de Kafka

### Producer
```yaml
spring:
  kafka:
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
      retries: 5                    # Reintentos automáticos
      acks: all                     # Confirmación de todas las réplicas
      properties:
        enable.idempotence: true    # Evita duplicados
```

### Consumer
```yaml
spring:
  kafka:
    consumer:
      group-id: feedback-consumer-group
      auto-offset-reset: earliest   # Leer desde el inicio si no hay offset
      enable-auto-commit: false     # Confirmación manual para garantizar procesamiento
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.ErrorHandlingDeserializer
    
    listener:
      ack-mode: manual_immediate    # Confirmar inmediatamente después del procesamiento
      concurrency: 3               # Número de threads consumidores
```

## Logging

### Desarrollo
- Nivel `DEBUG` para la aplicación
- Logs detallados de Kafka
- Formato legible en consola

### Producción
- Nivel `INFO` para la aplicación
- Nivel `WARN` para Kafka y librerías
- Formato compacto

```yaml
logging:
  level:
    org.example.user_feedback_stream: INFO
    org.springframework.kafka: WARN
    root: WARN
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
```

## Actuator (Monitoreo)

### Desarrollo
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,metrics,info
  endpoint:
    health:
      show-details: always
```

### Producción
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,metrics
  endpoint:
    health:
      show-details: when-authorized
```

## Ejemplos de Despliegue

### Docker Compose

```yaml
# docker-compose.yml
version: '3.8'
services:
  feedback-service:
    image: user-feedback-stream:latest
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - KAFKA_BOOTSTRAP_SERVERS=kafka:9092
      - RECOMMENDER_URL=http://recommender:5000
    depends_on:
      - kafka
      - recommender
```

### Kubernetes

```yaml
# deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: feedback-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: feedback-service
  template:
    metadata:
      labels:
        app: feedback-service
    spec:
      containers:
      - name: feedback-service
        image: user-feedback-stream:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "prod"
        - name: KAFKA_BOOTSTRAP_SERVERS
          value: "kafka-service:9092"
        - name: RECOMMENDER_URL
          value: "http://recommender-service:5000"
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
```

## Configuración de Reintentos

El servicio implementa reintentos automáticos:

```java
@Retryable(
  retryFor = {WebClientResponseException.class, RuntimeException.class},
  maxAttempts = 3,
  backoff = @Backoff(delay = 1000, multiplier = 2)
)
```

**Patrón de reintentos:**
- 1er intento: inmediato
- 2do intento: después de 1 segundo
- 3er intento: después de 2 segundos
- Si falla: el mensaje no se confirma y será reprocesado

## Troubleshooting

### Error de conexión a Kafka
```
org.apache.kafka.common.errors.TimeoutException
```
**Solución:** Verificar `KAFKA_BOOTSTRAP_SERVERS`

### Error del servicio recomendador
```
Failed to send feedback event to recommender
```
**Solución:** 
1. Verificar `RECOMMENDER_URL`
2. Comprobar `/actuator/health`
3. Ajustar `RECOMMENDER_TIMEOUT`