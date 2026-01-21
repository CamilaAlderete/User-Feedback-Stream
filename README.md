# User Feedback Stream

Microservicio Spring Boot para procesar feedback de usuarios usando Apache Kafka como stream de eventos y enviarlos a un servicio recomendador.

## 📋 Descripción

Este servicio recibe eventos de feedback de usuarios vía REST API, los publica en Kafka, los consume y los reenvía a un servicio de recomendaciones externo.

**Flujo:**
```
Cliente → REST API → Kafka → Consumer → Servicio Recomendador
```

## 🚀 Inicio Rápido

### Prerrequisitos

- Java 17+
- Maven 3.6+
- Apache Kafka 2.8+

### Instalación

```bash
# Clonar el repositorio
git clone <repository-url>
cd user-feedback-stream

# Compilar
./mvnw clean compile

# Ejecutar
./mvnw spring-boot:run
```

## 🔧 Configuración

### Desarrollo (Perfil `dev`)
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Producción (Perfil `prod`)
```bash
# Con variables de entorno
export KAFKA_BOOTSTRAP_SERVERS=kafka:9092
export RECOMMENDER_URL=http://recommender:5000
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

### Variables de Entorno (Producción)

| Variable | Descripción | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Puerto del servidor | 8080 |
| `KAFKA_BOOTSTRAP_SERVERS` | Servidores Kafka | kafka:9092 |
| `KAFKA_TOPIC` | Tópico de eventos | user-feedback |
| `RECOMMENDER_URL` | URL servicio recomendador | http://recommender-service:5000 |
| `RECOMMENDER_PATH` | Endpoint recomendador | /api/feedback/incoming |
| `RECOMMENDER_TIMEOUT` | Timeout requests | 10s |

## 🌐 API

### Enviar Feedback

```http
POST /api/feedback
Content-Type: application/json

{
  "userId": 123,
  "itemId": 456,
  "timestamp": 1640995200000
}
```

**Respuesta exitosa:** `202 Accepted`

**Errores de validación:** `400 Bad Request`
```json
{
  "timestamp": "2024-01-01T10:00:00",
  "status": 400,
  "error": "Validation failed",
  "errors": {
    "userId": "User ID is required",
    "itemId": "Item ID must be positive"
  }
}
```

## 📊 Monitoreo

### Health Check
```http
GET /actuator/health
```

### Métricas
```http
GET /actuator/metrics
```

## 🏗️ Arquitectura

### Componentes

- **FeedbackController**: REST API para recibir eventos
- **FeedbackProducer**: Publica eventos en Kafka
- **FeedbackConsumer**: Consume eventos y los reenvía
- **WebClient**: Cliente HTTP para servicio recomendador

### Características de Robustez

- ✅ **Validación de entrada** con Bean Validation
- ✅ **Logging estructurado** con SLF4J
- ✅ **Reintentos automáticos** con backoff exponencial
- ✅ **Manejo de errores** centralizado
- ✅ **Health checks** para dependencias
- ✅ **Configuración por ambiente**

## 🐳 Docker

```dockerfile
# Ejemplo Dockerfile
FROM openjdk:17-jre-slim
COPY target/user-feedback-stream-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```bash
# Build y run
docker build -t user-feedback-stream .
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e KAFKA_BOOTSTRAP_SERVERS=kafka:9092 \
  user-feedback-stream
```

## 🧪 Testing

```bash
# Ejecutar tests
./mvnw test

# Test de integración
./mvnw verify
```

## 📝 Logs

En desarrollo verás logs detallados:
```
2024-01-01 10:00:00 [main] INFO  o.e.u.UserFeedbackStreamApplication - Starting application
2024-01-01 10:00:01 [kafka-consumer] INFO  o.e.u.k.FeedbackConsumer - Consumed feedback event: key=123, userId=123
```

## 🔍 Troubleshooting

**Kafka no disponible:**
```
Failed to send feedback event: key=123
```
- Verificar `KAFKA_BOOTSTRAP_SERVERS`
- Comprobar conectividad de red

**Servicio recomendador no responde:**
```
Failed to send feedback event to recommender for user: 123
```
- Verificar `RECOMMENDER_URL`
- Revisar health check: `/actuator/health`

## 📚 Dependencias Principales

- Spring Boot 3.3.2
- Spring Kafka
- Spring WebFlux
- Spring Retry
- Spring Boot Actuator
- Lombok