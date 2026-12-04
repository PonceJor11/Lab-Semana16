# Evaluación N.° 04 – Implementación e integración de microservicios

**Sistema asignado (nº 17):** Pagos de servicios — Cliente, Servicio, Recibo
**Alumno:** PONCE HUARANCCA, Jordy Williams
**Curso:** Desarrollo de Aplicaciones Web – 4 C24

## Arquitectura

```
                        ┌──────────────────┐
   Postman ───────────► │   api-gateway    │ :8080
                        └────────┬─────────┘
                 lb://nombre     │  (descubre rutas en Eureka)
        ┌────────────────────────┼────────────────────────┐
        ▼                        ▼                        ▼
 cliente-service :8081   servicio-service :8082    recibo-service :8083
   MySQL cliente_db        MySQL servicio_db         MySQL recibo_db
                                                    │  OpenFeign + Resilience4j
                                                    └──► cliente-service / servicio-service
        ▲ todos se registran en ▼
                        ┌──────────────────┐
                        │  eureka-server   │ :8761
                        └──────────────────┘
```

| Proyecto | Puerto | Base de datos | Función |
|---|---|---|---|
| eureka-server | 8761 | – | Registro y descubrimiento |
| api-gateway | 8080 | – | Punto único de entrada (Spring Cloud Gateway) |
| cliente-service | 8081 | cliente_db | CRUD de clientes |
| servicio-service | 8082 | servicio_db | CRUD de servicios (agua, luz, internet…) |
| recibo-service | 8083 | recibo_db | CRUD de recibos + OpenFeign + Circuit Breaker |

Java 17 · Maven · Spring Boot 3.4.5 · Spring Cloud 2024.0.1 · MySQL 8.

## Requisitos

- JDK 17+
- Maven 3.9+
- MySQL 8 en `localhost:3306` (usuario `root`, clave `root`; se cambian con las variables `DB_USER` y `DB_PASSWORD`)

## Instalación y ejecución (perfil `dev`)

1. (Opcional) Ejecuta `database/00-todas-las-bases.sql` en MySQL para crear las 3 bases con datos de ejemplo.
   Si no lo haces, las bases se crean solas (`createDatabaseIfNotExist=true`) y Hibernate crea las tablas (`ddl-auto: update`).
2. Abre una terminal por proyecto y ejecuta **en este orden**:

```bash
cd eureka-server    && mvn spring-boot:run     # 1º  http://localhost:8761
cd cliente-service  && mvn spring-boot:run     # 2º  puerto 8081
cd servicio-service && mvn spring-boot:run     # 3º  puerto 8082
cd recibo-service   && mvn spring-boot:run     # 4º  puerto 8083
cd api-gateway      && mvn spring-boot:run     # 5º  http://localhost:8080
```

3. Entra a http://localhost:8761 y verifica que aparezcan `CLIENTE-SERVICE`, `SERVICIO-SERVICE`, `RECIBO-SERVICE` y `API-GATEWAY`.

> Los perfiles son `dev` (por defecto) y `prod`. Para usar prod: `SPRING_PROFILES_ACTIVE=prod` (lee `DB_URL`, `DB_USER`, `DB_PASSWORD`, `EUREKA_URL`, `PORT`).

### Alternativa: todo con Docker

```bash
docker compose up --build
```
Levanta MySQL (puerto host 3307), Eureka, los 3 microservicios y el Gateway con perfil `prod`.

## Endpoints (siempre vía Gateway `http://localhost:8080`)

| Método | Ruta | Descripción |
|---|---|---|
| GET/POST | `/api/clientes` | Listar / crear |
| GET/PUT/DELETE | `/api/clientes/{id}` | Obtener / actualizar / eliminar |
| GET/POST | `/api/servicios` | Listar / crear |
| GET/PUT/DELETE | `/api/servicios/{id}` | Obtener / actualizar / eliminar |
| GET/POST | `/api/recibos` | Listar / crear |
| GET/PUT/DELETE | `/api/recibos/{id}` | Obtener / actualizar / eliminar |
| GET | `/api/recibos/cliente/{clienteId}` | Recibos de un cliente |
| PATCH | `/api/recibos/{id}/pagar` | Marca el recibo como PAGADO |
| GET | `/api/recibos/{id}/detalle` | **OpenFeign**: recibo + cliente + servicio (con **Circuit Breaker**) |

Códigos HTTP: 200, 201 (crear), 204 (eliminar), 400 (validación, con detalle por campo), 404 (no existe), 409 (DNI / nombre de servicio duplicado), 500.

Ejemplo de cuerpo para crear un recibo:
```json
{ "clienteId": 1, "servicioId": 2, "periodo": "2026-12", "monto": 89.90,
  "fechaEmision": "2026-12-01", "fechaVencimiento": "2026-12-15", "estado": "PENDIENTE" }
```

## Pruebas con Postman

Importa `postman/Evaluacion04-PagosServicios.postman_collection.json`. Ejecuta las carpetas en orden (0 → 6). Las variables `clienteId`, `servicioId` y `reciboId` se llenan solas al crear los registros.

## Cómo demostrar cada parte (evidencias)

- **Parte B – Eureka:** captura de http://localhost:8761 con los servicios registrados.
- **Parte C – Gateway:** carpetas 1, 2 y 3 de Postman (todas usan el puerto 8080).
- **Parte D – OpenFeign:** carpeta 4, `GET /api/recibos/{id}/detalle` devuelve `cliente` y `servicio` completos (`mensaje: "Detalle completo"`).
- **Parte E – Resilience4j:**
  1. Ejecuta el detalle con todo arriba (funcionamiento normal).
  2. **Detén `servicio-service`** (Ctrl+C).
  3. Ejecuta de nuevo `GET /api/recibos/{id}/detalle`: responde **200** con `cliente: null`, `servicio: null` y un mensaje de respuesta alternativa (Fallback).
  4. Repite 3 o más veces: el circuito pasa a **OPEN** (ver `http://localhost:8083/actuator/circuitbreakers` o `/actuator/health`) y responde el fallback de inmediato.
  5. Vuelve a levantar `servicio-service`; tras ~10 s el circuito pasa a HALF_OPEN y luego a CLOSED.

Configuración del Circuit Breaker (`recibo-service/src/main/resources/application.yml`): ventana de 5 llamadas, mínimo 3, umbral de fallos 50 %, 10 s en estado abierto. Un 404 remoto (cliente o servicio inexistente) **no** cuenta como fallo del circuito.

## Despliegue (Railway / Render)

Cada proyecto tiene su `Dockerfile`. Pasos generales (Railway):

1. Sube el proyecto a GitHub (un repositorio con las 5 carpetas, o un repo por carpeta).
2. Crea un servicio MySQL en Railway (uno por microservicio, o una instancia con 3 bases).
3. Despliega primero `eureka-server`, luego los 3 microservicios y al final `api-gateway`, cada uno desde su carpeta (Root Directory) con su Dockerfile.
4. Variables de entorno por servicio:
   - Todos: `SPRING_PROFILES_ACTIVE=prod`
   - Microservicios y Gateway: `EUREKA_URL=https://<url-publica-o-interna-de-eureka>/eureka`
   - Microservicios: `DB_URL=jdbc:mysql://<host>:<puerto>/<base>?useSSL=false&allowPublicKeyRetrieval=true`, `DB_USER`, `DB_PASSWORD`
   - `PORT` lo inyecta la plataforma automáticamente.
5. Prueba el Gateway con su URL pública y toma las capturas para el informe.

## Estructura del repositorio

```
eureka-server/   api-gateway/   cliente-service/   servicio-service/   recibo-service/
database/        postman/       docker-compose.yml README.md
```

Cada microservicio sigue las capas `controller → service → repository → entity`, con DTO (`record`) y validaciones (`jakarta.validation`) y un `GlobalExceptionHandler` para manejo uniforme de errores.
