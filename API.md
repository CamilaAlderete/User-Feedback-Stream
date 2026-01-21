# API Documentation

## Endpoints

### POST /api/feedback

Envía un evento de feedback de usuario al sistema.

**Request:**
```http
POST /api/feedback
Content-Type: application/json

{
  "userId": 123,
  "itemId": 456,
  "timestamp": 1640995200000
}
```

**Parámetros:**

| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| `userId` | Long | ✅ | ID del usuario (debe ser positivo) |
| `itemId` | Long | ✅ | ID del item (debe ser positivo) |
| `timestamp` | Long | ❌ | Timestamp UNIX (se asigna automáticamente si no se proporciona) |

**Respuestas:**

| Código | Descripción | Ejemplo |
|--------|-------------|---------|
| `202 Accepted` | Evento procesado correctamente | - |
| `400 Bad Request` | Error de validación | Ver ejemplo abajo |
| `500 Internal Server Error` | Error interno del servidor | Ver ejemplo abajo |

**Ejemplo de respuesta 400:**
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

**Ejemplo de respuesta 500:**
```json
{
  "timestamp": "2024-01-01T10:00:00",
  "status": 500,
  "error": "Internal server error",
  "message": "An unexpected error occurred"
}
```

### GET /actuator/health

Verifica el estado de salud del servicio y sus dependencias.

**Response:**
```json
{
  "status": "UP",
  "components": {
    "recommenderService": {
      "status": "UP",
      "details": {
        "recommenderService": "Available"
      }
    },
    "kafka": {
      "status": "UP"
    }
  }
}
```

### GET /actuator/metrics

Obtiene métricas del servicio.

**Response:**
```json
{
  "names": [
    "kafka.producer.record-send-total",
    "kafka.consumer.records-consumed-total",
    "http.server.requests",
    "jvm.memory.used"
  ]
}
```

## Ejemplos de Uso

### cURL

```bash
# Enviar feedback
curl -X POST http://localhost:8080/api/feedback \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 123,
    "itemId": 456
  }'

# Verificar salud
curl http://localhost:8080/actuator/health
```

### HTTPie

```bash
# Enviar feedback
http POST localhost:8080/api/feedback userId:=123 itemId:=456

# Con timestamp específico
http POST localhost:8080/api/feedback \
  userId:=123 \
  itemId:=456 \
  timestamp:=1640995200000
```

### JavaScript

```javascript
// Enviar feedback
const response = await fetch('http://localhost:8080/api/feedback', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({
    userId: 123,
    itemId: 456
  })
});

if (response.ok) {
  console.log('Feedback enviado correctamente');
} else {
  const error = await response.json();
  console.error('Error:', error);
}
```

## Códigos de Error

| Código | Causa | Solución |
|--------|-------|----------|
| `400` | Datos de entrada inválidos | Verificar que userId e itemId sean números positivos |
| `500` | Error interno (Kafka/Recomendador) | Verificar logs y conectividad de servicios |
| `503` | Servicio no disponible | Verificar que Kafka esté ejecutándose |