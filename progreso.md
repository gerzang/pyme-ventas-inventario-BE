# Progreso del Proyecto — PYME Ventas e Inventario (Backend API)

**Última actualización:** 2026-12-30  
**Stack activo:** Java 21 · Spring Boot 4.1.1 · Neon PostgreSQL · Flyway · Spring Security 6 · JJWT 0.12.6 · MapStruct · Lombok · Springdoc OpenAPI · JUnit 5 / Mockito / AssertJ  
**Estructura de paquetes adoptada:** Por capas (`entity/`, `repository/`, `security/`, `config/`, `dto/request/`, `dto/response/`, `service/`, `controller/`, `mapper/`, `shared/`)  
**Estándar de calidad obligatorio:** **100% de cobertura** (métodos, líneas y ramas / `Branch 100%`) en todas las clases desarrolladas en cada fase.

---

## Resumen General

| Fase | Módulo(s) | Estado | Progreso |
| :--- | :--- | :--- | :---: |
| **Setup Base** | Proyecto inicial, Maven Wrapper, `.env`, Neon | Completado | 100% |
| **Fase 1** | Base de Datos (Flyway), Errores (`shared/`), Swagger y Tests | Completado | 4 / 4 |
| **Fase 2** | Seguridad Spring Security 6 + JWT (`auth`) | Completado | 5 / 5 |
| **Fase 3** | Catálogo: Categorías y Productos sin imágenes | Completado | 4 / 4 |
| **Fase 4** | Inventario / Kardex y Ventas Transaccionales | En progreso | 4 / 5 |
| **Fase 5** | Clientes, Fidelización y Analítica | Pendiente | 0 / 5 |
| **Fase 6 (Final)** | Almacenamiento de Imágenes con Cloudinary | Pendiente (aplazada al final) | 0 / 4 |

---

## Lo que está construido

### Setup Base
- [x] Estructura inicial de Spring Boot 4.1.1 + Java 21 con Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/`).
- [x] `pom.xml` con todas las dependencias activas.
- [x] `application.properties` configurado con carga de `.env`, HikariCP para Neon Serverless, `ddl-auto=validate` y Flyway habilitado.
- [x] `.env.example`, `.gitignore` (incluyendo `.env` y `htmlReport/`) y `README.md` (con usuarios de prueba `OWNER` y `SELLER`).
- [x] `PymeBackendApplication.java` y `PymeBackendApplicationTests.java`.

### Fase 1 — Base, Flyway, Manejo Global de Errores y Swagger (`shared/`) (COMPLETADA — 100% Coverage)
- [x] **1.1 Migración Flyway:** `src/main/resources/db/migration/V1__init_schema.sql` aplicada en Neon (8 tablas).
- [x] **1.2 Excepciones y manejo global (`ProblemDetail` RFC 7807):** 4 excepciones + `GlobalExceptionHandler.java` (9 handlers en español).
- [x] **1.3 Swagger / OpenAPI:** `shared/config/OpenApiConfig.java` (`bearerAuth` JWT).
- [x] **1.4 Tests (100%):** `GlobalExceptionHandlerTest.java` (9 tests).

### Fase 2 — Seguridad con Spring Security 6 + JWT (COMPLETADA — 100% Coverage)
- [x] **2.1 Modelo de usuarios:** `Role.java`, `User.java`, `IUserRepository.java`.
- [x] **2.2 Núcleo JWT y Filtro:** `JwtService.java`, `CustomUserDetailsService.java`, `JwtAuthenticationFilter.java`.
- [x] **2.3 Configuración de Seguridad:** `SecurityConfig.java` (`STATELESS`, `@EnableMethodSecurity`, CORS, `BCrypt`, `401`/`403` `ProblemDetail`).
- [x] **2.4 DTOs, Servicio y Controlador:** `AuthService.java`, `AuthController.java` y 6 DTOs.
- [x] **2.5 Tests (100%):** `JwtServiceTest` (6), `CustomUserDetailsServiceTest` (3), `JwtAuthenticationFilterTest` (8), `AuthServiceTest` (8), `AuthControllerTest` (4), `SecurityConfigTest` (2).

### Fase 3 — Catálogo: Categorías y Productos sin imágenes (COMPLETADA — 100% Coverage)
- [x] **3.1 Entidades, Repositorios, DTOs y Mappers MapStruct:** `Category`, `Product` (`@Version`), `ICategoryRepository`, `IProductRepository`, 5 DTOs, `CategoryMapper`, `ProductMapper`.
- [x] **3.2 Categorías:** `CategoryService.java` y `CategoryController.java`.
- [x] **3.3 Productos:** `ProductService.java` y `ProductController.java`.
- [x] **3.4 Tests (100%):** `CategoryServiceTest` (4), `ProductServiceTest` (15), `CategoryControllerTest` (2), `ProductControllerTest` (7), `CategoryMapperTest` (2), `ProductMapperTest` (5), `EntityLifecycleTest` (3).

### Fase 4 — Inventario (Kardex) y Ventas Transaccionales (en progreso — 4 / 5)
- [x] **4.1 Módulo de Inventario / Kardex:**
  - `entity/MovementType.java` (`IN`, `OUT_SALE`, `ADJUSTMENT`, `RETURN`) y `entity/InventoryMovement.java`.
  - `repository/IInventoryMovementRepository.java` (`findAllWithProductAndUser`).
  - `dto/request/InventoryAdjustmentRequest.java`, `dto/response/InventoryMovementResponse.java` y `mapper/InventoryMovementMapper.java`.
  - `service/InventoryService.java` (`registerAdjustment`, `recordMovement`, `findMovements`) y `controller/InventoryController.java` (`POST /api/v1/inventory/adjustments`, `GET /api/v1/inventory/movements`).
- [x] **4.2 Modelo, DTOs y Mapper de Ventas:**
  - `entity/SaleStatus.java` (`COMPLETED`, `CANCELLED`), `entity/Sale.java` (`@OneToMany` + `addItem`), `entity/SaleItem.java` (snapshots de precio y costo).
  - `repository/ISaleRepository.java` (`findAllWithDetails`, `findByIdWithDetails`).
  - `dto/request/` (`SaleItemRequest`, `CreateSaleRequest`), `dto/response/` (`SaleItemResponse`, `SaleResponse`) y `mapper/SaleMapper.java`.
- [x] **4.3 Registro transaccional de ventas:** `SaleService.createSale` (`@Transactional`, Consumidor Final, validación de producto activo y stock, descuento de stock y registro automático `OUT_SALE` en Kardex).
- [x] **4.4 Consulta y anulación de ventas:** `SaleService.findSales`, `SaleService.cancelSale` (reversión de stock + registro `RETURN` en Kardex) y `controller/SaleController.java` (`POST /api/v1/sales`, `GET /api/v1/sales`, `PATCH /api/v1/sales/{id}/cancel`) — verificado en vivo en Swagger UI.
- [ ] **4.5 Pendiente:** Tests unitarios al **100% de cobertura** (métodos, líneas y ramas) de todo lo construido en la Fase 4 (`InventoryServiceTest`, `SaleServiceTest`, `InventoryControllerTest`, `SaleControllerTest`, `InventoryMovementMapperTest`, `SaleMapperTest` y `EntityLifecycleTest` actualizado).

---

## Lo que falta por construir (exigiendo 100% coverage en cada fase)

### Restante de Fase 4
- [ ] **4.5** Tests al 100% de métodos, líneas y ramas de Kardex y Ventas.

### Fase 5 — Clientes, Fidelización y Analítica
- [ ] **5.1** Clientes: `Customer` (`phone` único), `POST/GET /api/v1/customers?search=`.
- [ ] **5.2** Promociones: `DiscountRule` (`MIN_SPENT`, `MIN_ORDERS`), CRUD (`/api/v1/discount-rules`) y `GET /api/v1/customers/{id}/discount-eligibility`.
- [ ] **5.3** Integrar motor de descuentos en `SaleService`.
- [ ] **5.4** Analítica (solo `OWNER`, excluyendo `CANCELLED`): `top-products`, `low-rotation-products`, `top-customers`, `inactive-vip-customers`, `summary`.
- [ ] **5.5** Tests al 100% de métodos, líneas y ramas.

### Fase 6 (Final) — Almacenamiento de Imágenes con Cloudinary
- [ ] **6.1** Crear cuenta en Cloudinary, configurar variables en `.env` y descomentar `app.cloudinary.*` en `application.properties`.
- [ ] **6.2** Crear `ImageStoragePort`, `ImageFileValidator` (máx. 3 MB, MIME real) y `CloudinaryStorageAdapter`.
- [ ] **6.3** Crear `ProductImageService` y endpoints `PUT/DELETE /api/v1/products/{id}/image` (subida fuera de `@Transactional`, compensación y limpieza de `oldPublicId`).
- [ ] **6.4** Tests al 100% de métodos, líneas y ramas.
