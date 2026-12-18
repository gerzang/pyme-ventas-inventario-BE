# Progreso del Proyecto — PYME Ventas e Inventario (Backend API)

**Última actualización:** 2026-12-18  
**Stack activo:** Java 21 · Spring Boot 4.1.1 · Neon PostgreSQL · Flyway · Spring Security 6 · JJWT 0.12.6 · MapStruct · Lombok · Springdoc OpenAPI · JUnit 5 / Mockito / AssertJ  
**Estructura de paquetes adoptada:** Por capas (`entity/`, `repository/`, `security/`, `config/`, `dto/request/`, `dto/response/`, `service/`, `controller/`, `shared/`)

---

## Resumen General

| Fase | Módulo(s) | Estado | Progreso |
| :--- | :--- | :--- | :---: |
| **Setup Base** | Proyecto inicial, Maven Wrapper, `.env`, Neon | Completado | 100% |
| **Fase 1** | Base de Datos (Flyway), Errores (`shared/`), Swagger y Tests | Completado | 4 / 4 |
| **Fase 2** | Seguridad Spring Security 6 + JWT (`auth`) | En progreso | 3.5 / 5 |
| **Fase 3** | Catálogo: Categorías y Productos sin imágenes | Pendiente | 0 / 4 |
| **Fase 4** | Inventario / Kardex y Ventas Transaccionales | Pendiente | 0 / 5 |
| **Fase 5** | Clientes, Fidelización y Analítica | Pendiente | 0 / 5 |
| **Fase 6 (Final)** | Almacenamiento de Imágenes con Cloudinary | Pendiente (aplazada al final) | 0 / 4 |

---

## Lo que está construido

### Setup Base
- [x] Estructura inicial de Spring Boot 4.1.1 + Java 21 con Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/`).
- [x] `pom.xml` con todas las dependencias activas (incluyendo `spring-boot-starter-security` ya descomentada).
- [x] `application.properties` configurado con carga de `.env`, HikariCP para Neon Serverless, `ddl-auto=validate` y Flyway habilitado.
- [x] `.env.example` y `.gitignore` protegiendo credenciales (`.env`).
- [x] `PymeBackendApplication.java` y `PymeBackendApplicationTests.java`.

### Fase 1 — Base, Flyway, Manejo Global de Errores y Swagger (`shared/`)
- [x] **1.1 Migración Flyway:** `src/main/resources/db/migration/V1__init_schema.sql` creada y aplicada exitosamente en Neon (8 tablas).
- [x] **1.2 Excepciones y manejo global (`ProblemDetail` RFC 7807):**
  - `shared/exception/ResourceNotFoundException.java`
  - `shared/exception/DuplicateResourceException.java`
  - `shared/exception/InsufficientStockException.java`
  - `shared/exception/BusinessRuleException.java`
  - `shared/exception/GlobalExceptionHandler.java` (9 handlers en español: `404`, `400`, `409` duplicidad, `409` stock, `400` validación con mapa `errors`, `409` concurrencia `@Version`, `403 AccessDeniedException`, `401 AuthenticationException`, `500` genérico con `@Slf4j`).
- [x] **1.3 Swagger / OpenAPI:** `shared/config/OpenApiConfig.java` (título, versión `v1`, descripción y esquema `bearerAuth` JWT).
- [x] **1.4 Tests unitarios:** `GlobalExceptionHandlerTest.java` (9 pruebas unitarias cubriendo todos los handlers, incluyendo `AccessDeniedException`, `AuthenticationException` y mocking de `MethodArgumentNotValidException` con Mockito).

### Fase 2 — Seguridad con Spring Security 6 + JWT (en progreso)
- [x] **2.1 Seguridad activada y modelo de usuarios:**
  - `spring-boot-starter-security` habilitada en `pom.xml`.
  - `entity/Role.java` (`OWNER`, `SELLER`).
  - `entity/User.java` (mapeada y validada contra `users` en Neon).
  - `repository/IUserRepository.java` (`findByEmail`, `existsByEmail`, `existsByRole`).
- [x] **2.2 Núcleo JWT y Filtro:**
  - `security/JwtService.java` (HS256 con secreto Base64, claims `sub`, `userId`, `role`, validación y expiración).
  - `security/CustomUserDetailsService.java` (traductor de `User` a `UserDetails`, respetando `active`).
  - `security/JwtAuthenticationFilter.java` (`OncePerRequestFilter`).
- [x] **2.3 Configuración de Seguridad y Swagger Bearer Auth:**
  - `config/SecurityConfig.java` (`STATELESS`, `@EnableMethodSecurity`, CORS, `BCryptPasswordEncoder`, `AuthenticationManager`, `401`/`403` en `ProblemDetail`).
  - `shared/config/OpenApiConfig.java` actualizado con botón **Authorize** (`bearerAuth`).
- [ ] **2.4 DTOs, `AuthService` y `AuthController` (en progreso):**
  - [x] 6 DTOs creados en `dto/request/` (`RegisterOwnerRequest`, `LoginRequest`, `CreateSellerRequest`, `UpdateUserStatusRequest`) y `dto/response/` (`AuthResponse`, `UserResponse`).
  - [x] `service/AuthService.java`: método `registerOwner` implementado *(pendiente ajustar 2 líneas: `.email(email)` y `generateToken(saved)`)*.
  - [ ] Pendiente en `AuthResponse.java`: renombrar `Role rol` → `Role role`.
  - [ ] Pendiente en `service/AuthService.java`: métodos `login`, `createSeller` y `updateSellerStatus`.
  - [ ] Pendiente: `controller/AuthController.java` (`POST /register-owner`, `POST /login`, `POST /sellers`, `PATCH /sellers/{id}/status`) y prueba en Swagger UI.

---

## Lo que falta por construir

### Restante de Fase 2 — Seguridad con Spring Security 6 + JWT
- [ ] Completar **2.4** (`AuthService` + `AuthController` + prueba en Swagger UI).
- [ ] **2.5** Tests unitarios: `JwtServiceTest` y `AuthServiceTest`.

### Fase 3 — Catálogo: Categorías y Productos sin imágenes
- [ ] **3.1** Entidades `Category` y `Product` (con `@Version`), repositorios y mappers MapStruct (`CategoryMapper`, `ProductMapper`).
- [ ] **3.2** `CategoryService` y `CategoryController` (`POST/GET /api/v1/categories`).
- [ ] **3.3** `ProductService` y `ProductController` (`POST /api/v1/products`, `GET /api/v1/products?search=&categoryId=&lowStock=true`, `PUT /api/v1/products/{id}`, `PATCH /api/v1/products/{id}/status`).
- [ ] **3.4** Tests unitarios: `CategoryServiceTest` y `ProductServiceTest`.

### Fase 4 — Inventario (Kardex) y Ventas Transaccionales
- [ ] **4.1** Inventario: `MovementType`, `InventoryMovement`, repositorio, servicio y controlador (`POST /api/v1/inventory/adjustments`, `GET /api/v1/inventory/movements`).
- [ ] **4.2** Modelo de ventas: `SaleStatus`, `Sale`, `SaleItem` (snapshots de precio y costo), repositorios y mappers.
- [ ] **4.3** `SaleService` + `SaleController`: `POST /api/v1/sales` (`@Transactional`, Consumidor Final, validación/descuento de stock con `@Version`, registro automático `OUT_SALE`).
- [ ] **4.4** Consulta y anulación: `GET /api/v1/sales` y `PATCH /api/v1/sales/{id}/cancel` (`OWNER`, reversión de stock + registro `RETURN`).
- [ ] **4.5** Tests unitarios: `InventoryServiceTest` y `SaleServiceTest`.

### Fase 5 — Clientes, Fidelización y Analítica
- [ ] **5.1** Clientes: `Customer` (`phone` único), `POST/GET /api/v1/customers?search=`.
- [ ] **5.2** Promociones: `DiscountRule` (`MIN_SPENT`, `MIN_ORDERS`), CRUD (`/api/v1/discount-rules`) y `GET /api/v1/customers/{id}/discount-eligibility`.
- [ ] **5.3** Integrar motor de descuentos en `SaleService`.
- [ ] **5.4** Analítica (solo `OWNER`, excluyendo `CANCELLED`): `top-products`, `low-rotation-products`, `top-customers`, `inactive-vip-customers`, `summary`.
- [ ] **5.5** Tests unitarios: `DiscountEvaluationServiceTest` y `AnalyticsServiceTest`.

### Fase 6 (Final) — Almacenamiento de Imágenes con Cloudinary
- [ ] **6.1** Crear cuenta en Cloudinary, configurar variables en `.env` y descomentar `app.cloudinary.*` en `application.properties`.
- [ ] **6.2** Crear `ImageStoragePort`, `ImageFileValidator` (máx. 3 MB, MIME real) y `CloudinaryStorageAdapter`.
- [ ] **6.3** Crear `ProductImageService` y endpoints `PUT/DELETE /api/v1/products/{id}/image` (subida fuera de `@Transactional`, compensación y limpieza de `oldPublicId`).
- [ ] **6.4** Tests unitarios: `ImageFileValidatorTest` y `ProductImageServiceTest`.
