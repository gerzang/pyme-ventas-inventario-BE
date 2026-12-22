# Progreso del Proyecto — PYME Ventas e Inventario (Backend API)

**Última actualización:** 2026-12-22  
**Stack activo:** Java 21 · Spring Boot 4.1.1 · Neon PostgreSQL · Flyway · Spring Security 6 · JJWT 0.12.6 · MapStruct · Lombok · Springdoc OpenAPI · JUnit 5 / Mockito / AssertJ  
**Estructura de paquetes adoptada:** Por capas (`entity/`, `repository/`, `security/`, `config/`, `dto/request/`, `dto/response/`, `service/`, `controller/`, `mapper/`, `shared/`)

---

## Resumen General

| Fase | Módulo(s) | Estado | Progreso |
| :--- | :--- | :--- | :---: |
| **Setup Base** | Proyecto inicial, Maven Wrapper, `.env`, Neon | Completado | 100% |
| **Fase 1** | Base de Datos (Flyway), Errores (`shared/`), Swagger y Tests | Completado | 4 / 4 |
| **Fase 2** | Seguridad Spring Security 6 + JWT (`auth`) | Completado | 5 / 5 |
| **Fase 3** | Catálogo: Categorías y Productos sin imágenes | En progreso | 2.8 / 4 |
| **Fase 4** | Inventario / Kardex y Ventas Transaccionales | Pendiente | 0 / 5 |
| **Fase 5** | Clientes, Fidelización y Analítica | Pendiente | 0 / 5 |
| **Fase 6 (Final)** | Almacenamiento de Imágenes con Cloudinary | Pendiente (aplazada al final) | 0 / 4 |

---

## Lo que está construido

### Setup Base
- [x] Estructura inicial de Spring Boot 4.1.1 + Java 21 con Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/`).
- [x] `pom.xml` con todas las dependencias activas (WebMVC, Data JPA, Validation, Security, PostgreSQL, Flyway, JJWT, Springdoc OpenAPI, MapStruct, Lombok, Cloudinary, starters de test).
- [x] `application.properties` configurado con carga de `.env`, HikariCP para Neon Serverless, `ddl-auto=validate` y Flyway habilitado.
- [x] `.env.example` y `.gitignore` protegiendo credenciales (`.env`).
- [x] `PymeBackendApplication.java` y `PymeBackendApplicationTests.java`.

### Fase 1 — Base, Flyway, Manejo Global de Errores y Swagger (`shared/`)
- [x] **1.1 Migración Flyway:** `src/main/resources/db/migration/V1__init_schema.sql` aplicada exitosamente en Neon (8 tablas).
- [x] **1.2 Excepciones y manejo global (`ProblemDetail` RFC 7807):**
  - `shared/exception/ResourceNotFoundException.java`
  - `shared/exception/DuplicateResourceException.java`
  - `shared/exception/InsufficientStockException.java`
  - `shared/exception/BusinessRuleException.java`
  - `shared/exception/GlobalExceptionHandler.java` (9 handlers en español: `404`, `400`, `409` duplicidad, `409` stock, `400` validación con mapa `errors`, `409` concurrencia `@Version`, `403 AccessDeniedException`, `401 AuthenticationException`, `500` genérico con `@Slf4j`).
- [x] **1.3 Swagger / OpenAPI:** `shared/config/OpenApiConfig.java` (título, versión `v1`, descripción y esquema `bearerAuth` JWT).
- [x] **1.4 Tests unitarios:** `GlobalExceptionHandlerTest.java` (9 pruebas unitarias en verde).

### Fase 2 — Seguridad con Spring Security 6 + JWT (COMPLETADA)
- [x] **2.1 Seguridad activada y modelo de usuarios:** `Role.java`, `User.java`, `IUserRepository.java`.
- [x] **2.2 Núcleo JWT y Filtro:** `JwtService.java`, `CustomUserDetailsService.java`, `JwtAuthenticationFilter.java`.
- [x] **2.3 Configuración de Seguridad y Swagger Bearer Auth:** `SecurityConfig.java` (`STATELESS`, `@EnableMethodSecurity`, CORS, `BCrypt`, `401`/`403` `ProblemDetail`) + `bearerAuth` en `OpenApiConfig.java`.
- [x] **2.4 DTOs, Servicio y Controlador:**
  - `dto/request/` (`RegisterOwnerRequest`, `LoginRequest`, `CreateSellerRequest`, `UpdateUserStatusRequest`)
  - `dto/response/` (`AuthResponse`, `UserResponse`)
  - `service/AuthService.java` (`registerOwner`, `login`, `createSeller`, `updateSellerStatus`)
  - `controller/AuthController.java` (`POST /register-owner`, `POST /login`, `POST /sellers`, `PATCH /sellers/{id}/status`) — verificado en vivo en Swagger UI.
- [x] **2.5 Tests unitarios:** `JwtServiceTest.java` (5 tests) y `AuthServiceTest.java` (5 tests con Mockito) — total **19 tests unitarios** construidos.

### Fase 3 — Catálogo: Categorías y Productos sin imágenes (en progreso)
- [x] **3.1 Entidades, Repositorios, DTOs y Mappers MapStruct:**
  - `entity/Category.java` y `entity/Product.java` (con `@ManyToOne`, `BigDecimal`, `@Version`, `@PrePersist`/`@PreUpdate`).
  - `repository/ICategoryRepository.java` y `repository/IProductRepository.java` (incluyendo `@Query` `findAllWithCategory()` con `LEFT JOIN FETCH`).
  - `dto/request/` (`CategoryRequest`, `ProductRequest`, `UpdateProductStatusRequest`) y `dto/response/` (`CategoryResponse`, `ProductResponse`).
  - `mapper/CategoryMapper.java` y `mapper/ProductMapper.java` (`toResponse` para `OWNER` y `toSellerResponse` ocultando `costPrice` para `SELLER`).
- [x] **3.2 Servicio y Controlador de Categorías:**
  - `service/CategoryService.java` (`create`, `findAll(boolean includeInactive)`).
  - `controller/CategoryController.java` (`POST /api/v1/categories`, `GET /api/v1/categories?includeInactive=false`).
- [ ] **3.3 Servicio y Controlador de Productos (en progreso):**
  - [x] `service/ProductService.java` **completo** (`create`, `findAll` con helpers limpios de filtrado y visibilidad por rol, `update`, `updateStatus`).
  - [x] `controller/ProductController.java`: implementado `POST /api/v1/products`.
  - [ ] Pendiente en `controller/ProductController.java`: `GET /api/v1/products` (filtros + `Authentication`), `PUT /api/v1/products/{id}` y `PATCH /api/v1/products/{id}/status` + prueba en Swagger UI.

---

## Lo que falta por construir

### Restante de Fase 3 — Catálogo: Productos sin imágenes
- [ ] Completar **3.3** (3 endpoints restantes en `ProductController` + prueba en Swagger UI).
- [ ] **3.4** Tests unitarios: `CategoryServiceTest` y `ProductServiceTest` (alineados con la plantilla del generador de tests de IntelliJ).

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
