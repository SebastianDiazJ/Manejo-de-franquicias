# Manejo de franquicias API SebasDiaz

API REST reactiva para gestión de franquicias, sucursales y productos. Construida con **Spring Boot 3.2**, **Spring WebFlux** (programación reactiva), **MongoDB** y empaquetada con **Docker**.

---

## Stack Tecnológico

| Tecnología | Propósito |
|---|---|
| Java 17 | Lenguaje base |
| Spring Boot 3.2.5 | Framework principal |
| Spring WebFlux | Programación reactiva non-blocking |
| Project Reactor | Mono/Flux para flujos reactivos |
| MongoDB 7.0 | Base de datos NoSQL |
| Spring Data Reactive MongoDB | Driver reactivo para MongoDB |
| Lombok | Reducción de código boilerplate |
| SpringDoc OpenAPI 2.5 | Documentación Swagger UI |
| Docker + Docker Compose | Empaquetado y orquestación |
| JUnit 5 + Reactor Test | Testing unitario reactivo |

---

## Modelo de Datos

```
Franchise (franquicia)
├── id: String (generado por MongoDB)
├── name: String
└── branches: List<Branch>
    ├── name: String
    └── products: List<Product>
        ├── name: String
        └── stock: int
```

Se utiliza un **modelo de documentos embebidos** (embedded documents) en MongoDB. Las sucursales y productos se almacenan dentro del documento de la franquicia porque:

- No tienen identidad ni sentido fuera del contexto de su franquicia.
- Todas las operaciones acceden a través de la franquicia, permitiendo leer todo en una sola operación.
- Evita la necesidad de JOINs (que MongoDB no maneja de forma nativa eficiente).
- Garantiza consistencia sin transacciones multi-documento.

---

## Requisitos Previos

- **Docker Desktop** (incluye Docker Compose)
  - Descarga: https://www.docker.com/products/docker-desktop/
- **Git** (para clonar el repositorio)
  - Descarga: https://git-scm.com/downloads

> No necesitas instalar Java, Maven ni MongoDB. Docker se encarga de todo.

---

## Despliegue Local

### Opción 1: Docker Compose (Recomendada)

```bash
# 1. Clonar el repositorio
git clone https://github.com/SebastianDiazJ/Manejo-de-franquicias.git
cd franchise-api

# 2. Construir y levantar MongoDB + API en un solo comando desde tu terminal
docker compose up --build

# 3. Esperar a ver en la terminal:
#    "Started FranchiseApiApplication in X seconds"
```

La API estará disponible en:
- **API Base**: http://localhost:8080/api/franchises
- **Swagger UI Recomendado mas intiutivo**: http://localhost:8080/webjars/swagger-ui/index.html

Para detener:
```bash
docker compose down        # Detiene contenedores (conserva datos)
docker compose down -v     # Detiene y elimina datos de MongoDB
```

### Opción 2: Ejecución sin Docker (Manual y mas lento q pereza)

Requiere Java 17+, Maven 3.9+ y MongoDB 7.0 corriendo en localhost:27017.

```bash
# Levantar solo MongoDB con Docker
docker run -d -p 27017:27017 --name mongo mongo:7.0

# Compilar y ejecutar la API
mvn clean package -DskipTests
java -jar target/franchise-api-1.0.0.jar
```

### Variables de Entorno

| Variable | Valor por defecto | Descripción |
|---|---|---|
| `MONGODB_URI` | `mongodb://localhost:27017/franchisedb` | URI de conexión a MongoDB |
| `PORT` | `8080` | Puerto del servidor HTTP |

---

## Endpoints de la API

### Franquicias

| Método | Endpoint | Descripción | Status |
|---|---|---|---|
| `POST` | `/api/franchises` | Crear nueva franquicia | 201 |
| `GET` | `/api/franchises` | Listar todas las franquicias | 200 |
| `GET` | `/api/franchises/{id}` | Obtener franquicia por ID | 200 |
| `PUT` | `/api/franchises/{id}/name` | Actualizar nombre de franquicia | 200 |

### Sucursales

| Método | Endpoint | Descripción | Status |
|---|---|---|---|
| `POST` | `/api/franchises/{id}/branches` | Agregar sucursal a franquicia | 201 |
| `PUT` | `/api/franchises/{id}/branches/{name}/name` | Actualizar nombre de sucursal | 200 |

### Productos

| Método | Endpoint | Descripción | Status |
|---|---|---|---|
| `POST` | `/api/franchises/{id}/branches/{branch}/products` | Agregar producto a sucursal | 201 |
| `DELETE` | `/api/franchises/{id}/branches/{branch}/products/{product}` | Eliminar producto | 204 |
| `PUT` | `/api/franchises/{id}/branches/{branch}/products/{product}/stock` | Modificar stock | 200 |
| `PUT` | `/api/franchises/{id}/branches/{branch}/products/{product}/name` | Actualizar nombre de producto | 200 |

### Consultas

| Método | Endpoint | Descripción | Status |
|---|---|---|---|
| `GET` | `/api/franchises/{id}/top-stock-products` | Producto con más stock por sucursal | 200 |

---

## Ejemplos de Uso fueron los que agregue a base de datos

### Crear una franquicia

```bash
curl -X POST http://localhost:8080/api/franchises \
  -H "Content-Type: application/json" \
  -d '{"name": "TechStore"}'
```

Respuesta:
```json
{
  "id": "69a8a4988ab8b703b11cde57",
  "name": "TechStore",
  "branches": []
}
```

### Agregar sucursales teniendo el ID de la franquicia creada

```bash
curl -X POST http://localhost:8080/api/franchises/{ID}/branches \
  -H "Content-Type: application/json" \
  -d '{"name": "Sucursal Norte"}'
```

```bash
curl -X POST http://localhost:8080/api/franchises/{ID}/branches \
  -H "Content-Type: application/json" \
  -d '{"name": "Sucursal Sur"}'
```

### Agregar productos a una sucursal

```bash
curl -X POST "http://localhost:8080/api/franchises/{ID}/branches/Sucursal%20Norte/products" \
  -H "Content-Type: application/json" \
  -d '{"name": "Laptop HP", "stock": 50}'
```

```bash
curl -X POST "http://localhost:8080/api/franchises/{ID}/branches/Sucursal%20Norte/products" \
  -H "Content-Type: application/json" \
  -d '{"name": "Mouse Logitech", "stock": 200}'
```

### Modificar stock de un producto

```bash
curl -X PUT "http://localhost:8080/api/franchises/{ID}/branches/Sucursal%20Norte/products/Laptop%20HP/stock" \
  -H "Content-Type: application/json" \
  -d '{"stock": 75}'
```

### Eliminar un producto

```bash
curl -X DELETE "http://localhost:8080/api/franchises/{ID}/branches/Sucursal%20Norte/products/Mouse%20Logitech"
```

### Consultar producto con más stock por sucursal

```bash
curl http://localhost:8080/api/franchises/{ID}/top-stock-products
```

Respuesta:
```json
[
  {
    "branchName": "Sucursal Norte",
    "productName": "Mouse Logitech",
    "stock": 200
  },
  {
    "branchName": "Sucursal Sur",
    "productName": "Teclado Mecanico",
    "stock": 150
  }
]
```

### Actualizar nombres (Puntos extra)

```bash
# Actualizar nombre de franquicia
curl -X PUT http://localhost:8080/api/franchises/{ID}/name \
  -H "Content-Type: application/json" \
  -d '{"name": "TechStore Premium"}'

# Actualizar nombre de sucursal
curl -X PUT "http://localhost:8080/api/franchises/{ID}/branches/Sucursal%20Norte/name" \
  -H "Content-Type: application/json" \
  -d '{"name": "Sucursal Nororiente"}'

# Actualizar nombre de producto
curl -X PUT "http://localhost:8080/api/franchises/{ID}/branches/Sucursal%20Norte/products/Laptop%20HP/name" \
  -H "Content-Type: application/json" \
  -d '{"name": "Laptop Gaming"}'
```

### Ejemplos con PowerShell (Windows)

```powershell
# Crear franquicia
Invoke-RestMethod -Method POST -Uri "http://localhost:8080/api/franchises" -ContentType "application/json" -Body '{"name": "TechStore"}'

# Agregar sucursal
Invoke-RestMethod -Method POST -Uri "http://localhost:8080/api/franchises/{ID}/branches" -ContentType "application/json" -Body '{"name": "Sucursal Norte"}'

# Agregar producto
Invoke-RestMethod -Method POST -Uri "http://localhost:8080/api/franchises/{ID}/branches/Sucursal Norte/products" -ContentType "application/json" -Body '{"name": "Laptop HP", "stock": 50}'

# Top stock por sucursal
Invoke-RestMethod -Uri "http://localhost:8080/api/franchises/{ID}/top-stock-products"

# Ver franquicia completa con detalle
Invoke-RestMethod -Uri "http://localhost:8080/api/franchises/{ID}" | ConvertTo-Json -Depth 5
```

---

## Estructura del Proyecto

```
franchise-api/
├── src/main/java/com/franchise/api/
│   ├── FranchiseApiApplication.java       # Clase principal Spring Boot
│   ├── config/
│   │   ├── OpenApiConfig.java             # Configuración Swagger/OpenAPI
│   │   └── WebFluxConfig.java             # Configuración CORS
│   ├── controller/
│   │   └── FranchiseController.java       # Endpoints REST (12 endpoints)
│   ├── dto/
│   │   └── FranchiseDtos.java             # Objetos de transferencia (Request/Response)
│   ├── exception/
│   │   ├── FranchiseExceptions.java       # Excepciones de dominio
│   │   └── GlobalExceptionHandler.java    # Manejo centralizado de errores
│   ├── model/
│   │   ├── Franchise.java                 # Documento raíz MongoDB
│   │   ├── Branch.java                    # Documento embebido (sucursal)
│   │   └── Product.java                   # Documento embebido (producto)
│   ├── repository/
│   │   └── FranchiseRepository.java       # Repositorio reactivo MongoDB
│   └── service/
│       └── FranchiseService.java          # Lógica de negocio
├── src/main/resources/
│   └── application.properties             # Configuración de la aplicación
├── Dockerfile                             # Build multi-stage (Maven → JRE Alpine)
├── docker-compose.yml                     # Orquestación MongoDB + API
├── pom.xml                                # Dependencias Maven
└── README.md
```

---

## Decisiones de Arquitectura

### ¿Por qué Spring WebFlux (Reactivo)?

Spring WebFlux utiliza un modelo non-blocking basado en Project Reactor. A diferencia de Spring MVC (que asigna un thread por request y lo bloquea esperando I/O), WebFlux permite que un thread atienda múltiples requests concurrentemente. Los tipos principales son:

- **Mono\<T\>**: Emite 0 o 1 elemento. Equivalente reactivo de `Optional` o `CompletableFuture`.
- **Flux\<T\>**: Emite 0 a N elementos. Equivalente reactivo de `List` o `Stream`.

Los operadores funcionales (`map`, `flatMap`, `filter`, `switchIfEmpty`) permiten componer pipelines de procesamiento de forma declarativa sin callbacks anidados.

### ¿Por qué MongoDB?

- El modelo documental se alinea naturalmente con la jerarquía Franquicia → Sucursales → Productos.
- Spring Data MongoDB Reactive ofrece un driver non-blocking nativo que se integra con WebFlux.
- El esquema flexible permite evolucionar el modelo sin migraciones de base de datos.

### ¿Por qué Docker Multi-stage Build?

El Dockerfile usa dos etapas:
1. **Build** (`maven:3.9-eclipse-temurin-17-alpine`): Compila el proyecto con Maven.
2. **Runtime** (`eclipse-temurin:17-jre-alpine`): Solo incluye el JRE y el JAR compilado.

Esto reduce la imagen final de ~500MB a ~150MB y no expone el código fuente ni las herramientas de build en la imagen de producción. Adicionalmente, la aplicación corre con un usuario no-root por seguridad.

### Separación en capas

- **Controller**: Recibe HTTP requests, valida inputs (`@Valid`), delega al Service.
- **Service**: Contiene toda la lógica de negocio, orquesta operaciones sobre el Repository.
- **Repository**: Acceso a datos. Extiende `ReactiveMongoRepository` que genera la implementación automáticamente.
- **DTOs**: Separan la capa de transporte de la capa de persistencia, permitiendo evolucionar la API y el modelo de datos independientemente.
- **Exception Handler**: Convierte excepciones en respuestas JSON uniformes con timestamp, status HTTP y mensaje descriptivo.

---

## Manejo de Errores

La API retorna respuestas de error consistentes:

```json
{
  "timestamp": "2026-03-04T21:23:36.274",
  "status": 404,
  "error": "Not Found",
  "message": "Franquicia no encontrada con id: abc123"
}
```

| Código | Cuándo |
|---|---|
| 400 Bad Request | Campos faltantes o inválidos (validación `@NotBlank`, `@Min`) |
| 404 Not Found | Franquicia, sucursal o producto no encontrado |
| 409 Conflict | Nombre duplicado de sucursal o producto |

---

## Checklist de Criterios

### Obligatorios
- [x] Proyecto en Spring Boot
- [x] Endpoint agregar nueva franquicia
- [x] Endpoint agregar nueva sucursal a franquicia
- [x] Endpoint agregar nuevo producto a sucursal
- [x] Endpoint eliminar producto de sucursal
- [x] Endpoint modificar stock de producto
- [x] Endpoint producto con más stock por sucursal para una franquicia
- [x] Sistema de persistencia de datos (MongoDB)

### Puntos Extra
- [x] Empaquetado con Docker (Dockerfile multi-stage + Docker Compose)
- [x] Programación reactiva (Spring WebFlux + Project Reactor)
- [x] Endpoint actualizar nombre de franquicia
- [x] Endpoint actualizar nombre de sucursal
- [x] Endpoint actualizar nombre de producto

### Adicionales implementados
- [x] Documentación Swagger UI interactiva
- [x] Validación de inputs con Bean Validation
- [x] Manejo global de excepciones con respuestas JSON uniformes
- [x] Detección de nombres duplicados (sucursales y productos)
- [x] Configuración CORS
- [x] Documentación README.md completa

---

## Comandos Útiles

```bash
# Levantar todo
docker compose up --build

# Levantar en segundo plano
docker compose up -d --build

# Ver logs de la API
docker compose logs -f api

# Ver logs de MongoDB
docker compose logs -f mongodb

# Detener todo
docker compose down

# Detener y borrar datos
docker compose down -v

# Reconstruir sin caché
docker compose build --no-cache
```
