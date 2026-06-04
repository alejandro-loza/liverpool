# Liverpool Orders API

Sistema robusto de gestión de pedidos masivos con soporte para millones de registros, integración con API SEPOMEX y notificaciones asíncronas.

## Stack Técnico

- **Java 17+** | **Spring Boot 3.3** | **MongoDB 7**
- **Gradle** | **Spock 2.4** (tests)
- **DDD Hexagonal** | **OpenAPI/Swagger**

## Deployment con Docker Compose

```bash
docker compose up --build
```

**Servicios:**
- `mongodb` en puerto 27017
- `app` (API) en puerto 8080

**Swagger UI:** http://localhost:8080/swagger-ui.html

**Datos de prueba:** cargados automáticamente vía `scripts/init-mongo.js`

## Endpoints principales

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `POST` | `/api/v1/users` | Crea usuario (enriquecido con SEPOMEX) |
| `GET` | `/api/v1/users/{id}` | Obtiene usuario |
| `POST` | `/api/v1/orders` | Crea pedido + dispara notificación async |
| `GET` | `/api/v1/orders/{id}` | Obtiene resumen del pedido |
| `GET` | `/api/v1/orders/search?q=producto` | Búsqueda full-text de pedidos |

## Ejemplos de uso (curl)

### Crear usuario
```bash
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Juan Pérez López",
    "email": "juan.perez@example.com",
    "street": "Av. Insurgentes 123",
    "postalCode": "06600"
  }' | jq .
```

### Obtener usuario
```bash
curl -X GET "http://localhost:8080/api/v1/users/user-seed-1" | jq .
```

### Crear pedido
```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user-seed-1",
    "items": [
      {
        "productCode": "ELEC-001",
        "productName": "iPhone 15 Pro",
        "quantity": 1,
        "price": 29999.00
      }
    ]
  }' | jq .
```

### Obtener pedido
```bash
curl -X GET "http://localhost:8080/api/v1/orders/order-seed-1" | jq .
```

### Buscar pedidos por producto
```bash
# Buscar "iPhone"
curl -X GET "http://localhost:8080/api/v1/orders/search?q=iPhone&page=0&size=10" | jq .

# Buscar "Samsung"
curl -X GET "http://localhost:8080/api/v1/orders/search?q=Samsung&page=0&size=10" | jq .

# Buscar "Camisa"
curl -X GET "http://localhost:8080/api/v1/orders/search?q=Camisa&page=0&size=10" | jq .
```

**Datos pre-cargados (seed data):**
- Usuario: `user-seed-1` (María González), `user-seed-2` (Carlos Ramírez)
- Pedido: `order-seed-1` (iPhone + AirPods), `order-seed-2` (Camisas)

## Decisiones Arquitectónicas

Consultar **ARCHITECTURE.md** para detalles sobre:
- Validación de usuario al crear pedido
- Desnormalización selectiva de datos
- Búsqueda eficiente con índices de texto MongoDB
- Caché Caffeine para resolver límite de SEPOMEX (1 req/min)
- Notificaciones async con SLA de 5 minutos

## Desarrollo Local

Sin Docker:

```bash
# Compilar
./gradlew build

# Tests
./gradlew test

# Ejecutar
./gradlew bootRun
```

MongoDB debe estar corriendo en `mongodb://localhost:27017/liverpool_orders`
