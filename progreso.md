# Progreso del Proyecto — PYME Ventas e Inventario (Backend API)

**Última actualización:** 2026-12-16  
**Stack activo:** Java 21 · Spring Boot 4.1.1 · Neon PostgreSQL · Flyway · MapStruct · Lombok · Springdoc OpenAPI · JUnit 5 / Mockito / AssertJ

---

## Resumen General

| Fase | Módulo(s) | Estado | Progreso |
| :--- | :--- | :--- | :---: |
| **Setup Base** | Proyecto inicial, Maven Wrapper, `.env`, Neon | Completado | 100% |
| **Fase 1** | Base de Datos (Flyway), Errores (`shared/`), Swagger y Tests | Completado | 4 / 4 |
| **Fase 2** | Seguridad Spring Security 6 + JWT (`auth/`) | Pendiente | 0 / 5 |
| **Fase 3** | Catálogo: Categorías y Productos sin imágenes (`catalog/`) | Pendiente | 0 / 4 |
| **Fase 4** | Inventario / Kardex y Ventas Transaccionales (`inventory/`, `sales/`) | Pendiente | 0 / 5 |
| **Fase 5** | Clientes, Fidelización y Analítica (`customers/`, `promotions/`, `analytics/`) | Pendiente | 0 / 5 |
| **Fase 6 (Final)** | Almacenamiento de Imágenes con Cloudinary (`catalog/`) | Pendiente (aplazada al final) | 0 / 4 |

---

## Lo que está construido

### Setup Base
- [x] Estructura inicial de Spring Boot 4.1.1 + Java 21 con Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/`).
- [x] `pom.xml` con dependencias base (WebMVC, Data JPA, Validation, PostgreSQL, Flyway, JJWT, Springdoc OpenAPI, MapStruct, Lombok, Cloudinary, starters de test). *(Nota: `spring-boot-starter-security` está comentado hasta iniciar la Fase 2).*
- [x] `application.properties` configurado con carga de `.env`, HikariCP para Neon Serverless, `ddl-auto=validate` y Flyway habilitado.
- [x] `.env.example` y `.gitignore` protegiendo credenciales (`.env`).
- [x] `PymeBackendApplication.java` y `PymeBackendApplicationTests.java`.

### Fase 1 — Base, Flyway, Manejo Global de Errores y Swagger (`shared/`)
- [x] **1.1 Migración Flyway:** `src/main/resources/db/migration/V1__init_schema.sql` creada y aplicada exitosamente en Neon (8 tablas: `users`, `categories`, `products`, `inventory_movements`, `customers`, `discount_rules`, `sales`, `sale_items`).
- [x] **1.2 Excepciones y manejo global (`ProblemDetail` RFC 7807):**
  - `shared/exception/ResourceNotFoundException.java`
  - `shared/exception/DuplicateResourceException.java`
  - `shared/exception/InsufficientStockException.java`
  - `shared/exception/BusinessRuleException.java`
  - `shared/exception/GlobalExceptionHandler.java` (7 handlers en español: `404`, `400`, `409` duplicidad, `409` stock, `400` validación con mapa `errors`, `409` concurrencia `@Version`, `500` genérico con `@Slf4j`).
- [x] **1.3 Swagger / OpenAPI:** `shared/config/OpenApiConfig.java` (título, versión `v1` y descripción).
- [x] **1.4 Tests unitarios:** `GlobalExceptionHandlerTest.java` (7 pruebas unitarias cubriendo todos los handlers, incluyendo mocking de `MethodArgumentNotValidException` con Mockito).

---

## Lo que falta por construir

### Fase 2 — Seguridad con Spring Security 6 + JWT (`auth/`)
- [ ] **2.1** Descomentar `spring-boot-starter-security` en `pom.xml` + crear `Role` (`OWNER`, `SELLER`), entidad `User` y `UserRepository`.
- [ ] **2.2** Crear `JwtService` (`jjwt` 0.12.x, `HS256`), `CustomUserDetailsService` y `JwtAuthenticationFilter`.
- [ ] **2.3** Crear `SecurityConfig` (`STATELESS`, CORS, `BCrypt`, `@EnableMethodSecurity`, respuestas `401`/`403` en `ProblemDetail`) + habilitar Bearer JWT en `OpenApiConfig`.
- [ ] **2.4** Crear `AuthService`, DTOs y `AuthController` (`POST /api/v1/auth/register-owner`, `POST /api/v1/auth/login`, `POST /api/v1/auth/sellers`, `PATCH /api/v1/auth/sellers/{id}/status`).
- [ ] **2.5** Tests unitarios: `JwtServiceTest` y `AuthServiceTest`.

### Fase 3 — Catálogo: Categorías y Productos sin imágenes (`catalog/`)
- [ ] **3.1** Entidades `Category` y `Product` (con `@Version`), repositorios y mappers MapStruct (`CategoryMapper`, `ProductMapper`).
- [ ] **3.2** `CategoryService` y `CategoryController` (`POST/GET /api/v1/categories`).
- [ ] **3.3** `ProductService` y `ProductController` (`POST /api/v1/products`, `GET /api/v1/products?search=&categoryId=&lowStock=true`, `PUT /api/v1/products/{id}`, `PATCH /api/v1/products/{id}/status`).
- [ ] **3.4** Tests unitarios: `CategoryServiceTest` y `ProductServiceTest`.

### Fase 4 — Inventario (Kardex) y Ventas Transaccionales (`inventory/` y `sales/`)
- [ ] **4.1** Módulo `inventory/`: `MovementType`, `InventoryMovement`, repositorio, servicio y controlador (`POST /api/v1/inventory/adjustments`, `GET /api/v1/inventory/movements`).
- [ ] **4.2** Modelo `sales/`: `SaleStatus`, `Sale`, `SaleItem` (snapshots de precio y costo), repositorios y mappers.
- [ ] **4.3** `SaleService` + `SaleController`: `POST /api/v1/sales` (`@Transactional`, Consumidor Final, validación/descuento de stock con `@Version`, registro automático `OUT_SALE`).
- [ ] **4.4** Consulta y anulación: `GET /api/v1/sales` y `PATCH /api/v1/sales/{id}/cancel` (`OWNER`, reversión de stock + registro `RETURN`).
- [ ] **4.5** Tests unitarios: `InventoryServiceTest` y `SaleServiceTest`.

### Fase 5 — Clientes, Fidelización y Analítica (`customers/`, `promotions/`, `analytics/`)
- [ ] **5.1** Módulo `customers/`: `Customer` (`phone` único), `POST/GET /api/v1/customers?search=`.
- [ ] **5.2** Módulo `promotions/`: `DiscountRule` (`MIN_SPENT`, `MIN_ORDERS`), CRUD (`/api/v1/discount-rules`) y `GET /api/v1/customers/{id}/discount-eligibility`.
- [ ] **5.3** Integrar motor de descuentos en `SaleService`.
- [ ] **5.4** Módulo `analytics/` (solo `OWNER`, excluyendo `CANCELLED`): `top-products`, `low-rotation-products`, `top-customers`, `inactive-vip-customers`, `summary`.
- [ ] **5.5** Tests unitarios: `DiscountEvaluationServiceTest` y `AnalyticsServiceTest`.

### Fase 6 (Final) — Almacenamiento de Imágenes con Cloudinary (`catalog/`)
- [ ] **6.1** Crear cuenta en Cloudinary, configurar variables en `.env` y descomentar `app.cloudinary.*` en `application.properties`.
- [ ] **6.2** Crear `ImageStoragePort`, `ImageFileValidator` (máx. 3 MB, MIME real) y `CloudinaryStorageAdapter`.
- [ ] **6.3** Crear `ProductImageService` y endpoints `PUT/DELETE /api/v1/products/{id}/image` (subida fuera de `@Transactional`, compensación y limpieza de `oldPublicId`).
- [ ] **6.4** Tests unitarios: `ImageFileValidatorTest` y `ProductImageServiceTest`.
