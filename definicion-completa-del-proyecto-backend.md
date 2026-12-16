# Sistema de Inventario, Ventas y Fidelización para Microemprendedores (Backend API)

---

## 1. Visión del Proyecto y Propuesta de Valor

Este proyecto consiste en el desarrollo de una **API REST en Spring Boot** diseñada para digitalizar la operación diaria de microemprendimientos comerciales (tiendas de ropa, cafeterías, tiendas de barrio, ventas por redes sociales) cuyos dueños **no tienen conocimientos técnicos ni contables**.

### Problema que resuelve

Muchos emprendedores llevan su inventario en cuadernos o hojas de cálculo, lo que genera descontrol de stock, desconocimiento de sus márgenes reales de ganancia y pérdida de clientes frecuentes por falta de seguimiento.

### Principio de diseño (Cero fricción operativa)

Basado en referentes probados para pequeños comercios (**Loyverse POS**, **Treinta** y **Kyte**), el backend absorbe toda la complejidad técnica (cálculos, control de stock, trazabilidad, reglas de descuento y analítica) para que el futuro frontend sea extremadamente simple:

* **Registro ágil:** Solo se exigen los campos mínimos indispensables (nombre, precio y stock inicial).
* **Ventas flexibles:** Soporta tanto ventas rápidas a clientes anónimos (*Consumidor Final*) como ventas asociadas a clientes registrados.
* **Seguridad ante errores humanos:** Nunca se borran ventas físicamente; se anulan con reversión automática de stock.

---

## 2. Actores: Quién Usa y Quién Interviene en el Sistema

### A. Usuarios del Negocio (Interactúan con la API mediante el futuro Frontend)

1. **Dueño / Administrador (`OWNER`):** Emprendedor propietario del negocio. Configura el catálogo, repone inventario, define reglas de descuento, gestiona vendedores, consulta ganancias y anula ventas si ocurre un error.
2. **Vendedor / Cajero (`SELLER`):** Personal operativo encargado de atender ventas diarias, consultar disponibilidad/precios, registrar nuevos clientes y verificar si califican a descuentos. No tiene acceso a costos, márgenes ni modificaciones del catálogo.
3. **Cliente Final (Entidad pasiva):** No inicia sesión en el sistema en el MVP. Es identificado rápidamente en caja por su **número de teléfono** para acumular historial de compras y recibir descuentos de fidelidad.

### B. Equipo de Desarrollo (Construcción del Proyecto)

1. **Desarrollador (Tú):** Responsable de programar, probar y tomar decisiones sobre el código.
2. **Agente de IA (Mentor Técnico):** Opera por defecto en modo `MENTOR` (guía, revisa código y da pistas sin escribir soluciones completas) y cambia a modo `INTERVENIR` únicamente bajo petición explícita.

---

## 3. Matriz de Roles y Permisos

El acceso a los endpoints se controla a nivel de método mediante `@EnableMethodSecurity` y `@PreAuthorize`.

| Módulo / Acción | `OWNER` | `SELLER` | Público |
| :--- | :---: | :---: | :---: |
| Login (`POST /api/v1/auth/login`) | Sí | Sí | Sí |
| Registro inicial de dueño (`POST /api/v1/auth/register-owner`) | — | — | Sí *(solo si no existe dueño)* |
| Crear, listar o desactivar vendedores (`SELLER`) | Sí | No | No |
| Ver, buscar productos y consultar alertas de stock bajo | Sí | Sí | No |
| Crear, editar o desactivar productos y categorías | Sí | No | No |
| Subir, reemplazar o eliminar imágenes en Cloudinary | Sí | No | No |
| Ver Kardex (historial de movimientos) y registrar reposiciones/mermas | Sí | No | No |
| Registrar clientes, buscarlos por teléfono y consultar descuento | Sí | Sí | No |
| Crear, editar o desactivar reglas de descuento (`discount_rules`) | Sí | No | No |
| Registrar ventas y consultar listado/detalle de ventas | Sí | Sí | No |
| Anular ventas (`PATCH /api/v1/sales/{id}/cancel`) | Sí | No | No |
| Ver reportes y analítica (top productos, top clientes, ganancias) | Sí | No | No |

---

## 4. Seguridad y Autenticación (Spring Security 6 + JWT)

* **Arquitectura:** API `STATELESS` (`SessionCreationPolicy.STATELESS`), CSRF deshabilitado y configuración CORS lista para el futuro frontend.
* **Encriptación de contraseñas:** `BCryptPasswordEncoder`.
* **Generación de JWT:**
  * Librería: `jjwt` (0.12.x) con firma `HS256`.
  * Secreto y expiración inyectados por variables de entorno: `JWT_SECRET` (mínimo 256 bits en Base64) y `JWT_EXPIRATION_MS` (ej. 24 horas para el MVP).
  * **Claims incluidos:** `sub` (email), `userId`, `role` (`ROLE_OWNER` o `ROLE_SELLER`), `iat`, `exp`.
  * **Respuesta de login:** JSON con `accessToken`, `tokenType: "Bearer"`, `expiresIn` y datos básicos (`name`, `role`).
* **Validación en cada petición:**
  * `JwtAuthenticationFilter` (extiende `OncePerRequestFilter`) intercepta el header `Authorization: Bearer {token}`, valida firma/expiración y carga el usuario en `SecurityContextHolder`.
* **Manejo de errores de seguridad:**
  * `AuthenticationEntryPoint` (`401 Unauthorized`) y `AccessDeniedHandler` (`403 Forbidden`) devuelven respuestas JSON estandarizadas con `ProblemDetail` (RFC 7807) y mensajes claros en español.
* **Pruebas en Swagger UI:** Configuración de `SecurityScheme` tipo `Bearer JWT` en Springdoc OpenAPI.

---

## 5. Stack Tecnológico y Arquitectura

* **Lenguaje y Framework:** Java 21 + Spring Boot 3.x (Spring Web, Spring Data JPA, Spring Security, Jakarta Bean Validation, Springdoc OpenAPI).
* **Base de Datos:** Neon (PostgreSQL Serverless) + Flyway (`ddl-auto: validate`).
* **Mapeo:** MapStruct (separación estricta entre entidades JPA y DTOs).
* **Almacenamiento de Imágenes:** Cloudinary (`com.cloudinary:cloudinary-http5` v2.x).
* **Estructura del Proyecto (Package by Feature):**
  * `auth/` — Usuarios, roles, login, `JwtService` y filtro de seguridad.
  * `catalog/` — Productos, categorías y puerto `ImageStoragePort`.
  * `inventory/` — Movimientos de stock (Kardex), reposiciones y alertas.
  * `customers/` — Gestión rápida de clientes y perfil acumulado.
  * `promotions/` — Reglas de fidelización y motor evaluador de descuentos.
  * `sales/` — Núcleo transaccional de ventas y anulaciones.
  * `analytics/` — Consultas agregadas para rankings y reportes.
  * `shared/` — `@RestControllerAdvice` global (`ProblemDetail`), configuración OpenAPI y utilidades comunes.

---

## 6. Base de Datos (Neon PostgreSQL) y Modelo Relacional

### Configuración recomendada para Neon Serverless

* **Conexión segura:** Cadena JDBC con `?sslmode=require` y credenciales exclusivamente en variables de entorno.
* **Flyway:** Versionado estricto (`V1__init_schema.sql`, etc.). Si la aplicación usa el endpoint *pooled* (PgBouncer), `spring.flyway.url` debe apuntar al endpoint **directo** de Neon para evitar bloqueos en *advisory locks*.
* **HikariCP:** Pool conservador (`maximum-pool-size: 5` en desarrollo/MVP), `connection-timeout: 30000` (tolerancia a *cold starts* de Neon) y `max-lifetime` controlado.
* **Entornos:** Uso de ramas de Neon (`dev` para desarrollo y `main` para producción).

### Entidades y Campos Principales

| Tabla | Campos Clave | Reglas e Integridad |
| :--- | :--- | :--- |
| **`users`** | `id`, `name`, `email` (UNIQUE), `password_hash`, `role` (`OWNER`, `SELLER`), `active`, `created_at` | Control de acceso y auditoría de quién registra cada venta. |
| **`categories`** | `id`, `name` (UNIQUE), `description`, `active` | Agrupación opcional del catálogo. |
| **`products`** | `id`, `category_id` (FK, nullable), `name`, `description`, `sku` (UNIQUE, nullable), `cost_price` (nullable), `sale_price`, `stock`, `min_stock`, `unit_type`, `image_url` (nullable), `image_public_id` (nullable), `active`, `version`, `created_at`, `updated_at` | Obligatorios al crear: `name`, `sale_price`, `stock`. `@Version` previene condiciones de carrera en ventas simultáneas. |
| **`inventory_movements`** | `id`, `product_id` (FK), `user_id` (FK), `type` (`IN`, `OUT_SALE`, `ADJUSTMENT`, `RETURN`), `quantity`, `previous_stock`, `new_stock`, `reason`, `created_at` | Kardex inmutable que registra toda variación de inventario. |
| **`customers`** | `id`, `name`, `phone` (UNIQUE), `email` (nullable), `notes`, `active`, `created_at` | Identificación rápida por teléfono sin duplicados. |
| **`discount_rules`** | `id`, `name`, `criteria_type` (`MIN_SPENT`, `MIN_ORDERS`), `threshold_value`, `period_days`, `discount_percent`, `active` | Reglas configurables por el dueño para premiar clientes fieles. |
| **`sales`** | `id`, `customer_id` (FK, nullable), `user_id` (FK), `discount_rule_id` (FK, nullable), `subtotal`, `discount_amount`, `total`, `payment_method`, `status` (`COMPLETED`, `CANCELLED`), `created_at` | `customer_id` nulo = *Consumidor Final*. Nunca se elimina físicamente. |
| **`sale_items`** | `id`, `sale_id` (FK), `product_id` (FK), `quantity`, `unit_price_snapshot`, `unit_cost_snapshot`, `line_total` | Congela precio y costo del momento de la venta para proteger reportes históricos. |

### Relaciones Principales

* `categories` **1 : N** `products` (opcional).
* `products` **1 : N** `inventory_movements`.
* `users` **1 : N** `sales` y `users` **1 : N** `inventory_movements`.
* `customers` **1 : N** `sales` (opcional).
* `discount_rules` **1 : N** `sales` (opcional).
* `sales` **1 : N** `sale_items` **N : 1** `products`.

---

## 7. Estrategia de Almacenamiento de Imágenes (Cloudinary + Neon)

Para evitar guardar binarios en PostgreSQL y prevenir archivos huérfanos en la nube:

1. **Desacoplamiento:** Se define la interfaz `ImageStoragePort` (`upload(file, folder)` y `delete(publicId)`) implementada por `CloudinaryStorageAdapter`.
2. **Persistencia doble en Neon:** La tabla `products` guarda `image_url` (`secure_url` HTTPS para el frontend) e `image_public_id` (clave interna necesaria para borrar o reemplazar el archivo en Cloudinary).
3. **Separación de endpoints:** Crear un producto (`POST /api/v1/products`) recibe solo JSON y nunca exige imagen. La foto se gestiona de forma independiente en `PUT/DELETE /api/v1/products/{id}/image`.
4. **Flujo seguro de subida/reemplazo:**
   * Validar que el producto exista, que el archivo no esté vacío, tamaño máximo (ej. 3 MB) y tipo MIME real (`image/jpeg`, `image/png`, `image/webp`).
   * Subir la imagen a Cloudinary (carpeta `emprendedores/products`) **fuera** de transacciones `@Transactional` largas para no retener conexiones de Neon.
   * Actualizar `image_url` e `image_public_id` en Neon dentro de una transacción corta.
   * **Compensación:** Si falla el guardado en Neon, eliminar inmediatamente el `newPublicId` en Cloudinary.
   * **Limpieza:** Si el guardado en Neon tiene éxito y el producto tenía un `oldPublicId`, eliminar la imagen anterior en Cloudinary.

---

## 8. Contratos REST Principales (API v1)

### Autenticación (`auth`)

* `POST /api/v1/auth/register-owner` — Registro del dueño inicial (público solo si no hay dueños).
* `POST /api/v1/auth/login` — Autenticación y emisión de JWT.
* `POST /api/v1/auth/sellers` — Crear cuenta de vendedor (`OWNER`).
* `PATCH /api/v1/auth/sellers/{id}/status` — Activar/desactivar vendedor (`OWNER`).

### Catálogo e Imágenes (`catalog`)

* `POST /api/v1/categories` | `GET /api/v1/categories` — Gestión de categorías.
* `POST /api/v1/products` — Crear producto (JSON, sin imagen obligatoria).
* `GET /api/v1/products?search=&categoryId=&lowStock=true` — Listado, búsqueda rápida y filtro de stock bajo.
* `PUT /api/v1/products/{id}` | `PATCH /api/v1/products/{id}/status` — Editar o desactivar producto.
* `PUT /api/v1/products/{id}/image` — Subir o reemplazar imagen (`multipart/form-data`).
* `DELETE /api/v1/products/{id}/image` — Eliminar imagen en Cloudinary y limpiar URL en Neon.

### Inventario (`inventory`)

* `POST /api/v1/inventory/adjustments` — Registrar reposición (`IN`) o ajuste/merma (`ADJUSTMENT`).
* `GET /api/v1/inventory/movements?productId=&from=&to=` — Consultar Kardex.

### Clientes y Fidelización (`customers` & `promotions`)

* `POST /api/v1/customers` | `GET /api/v1/customers?search=` — Registro y búsqueda rápida por teléfono/nombre.
* `GET /api/v1/customers/{id}/discount-eligibility` — Evalúa si el cliente califica a descuento y devuelve la mejor regla aplicable.
* `POST /api/v1/discount-rules` | `GET /api/v1/discount-rules` | `PATCH /api/v1/discount-rules/{id}/status` — Gestión de reglas de fidelidad.

### Ventas (`sales`)

* `POST /api/v1/sales` — Transacción atómica (`@Transactional`): valida stock, aplica descuento, congela precios/costos en `sale_items`, descuenta stock y registra `OUT_SALE` en `inventory_movements`.
* `GET /api/v1/sales?from=&to=&customerId=&status=` — Historial de ventas.
* `PATCH /api/v1/sales/{id}/cancel` — Anula la venta (`CANCELLED`), devuelve unidades al stock y registra movimiento `RETURN`.

---

## 9. Métricas y Endpoints Analíticos (`analytics`)

Todos los endpoints analíticos son exclusivos para `OWNER`, excluyen ventas con estado `CANCELLED` y aceptan filtros por rango de fechas (`from`, `to`):

1. **Top Productos Más Vendidos (`GET /api/v1/analytics/top-products?from=&to=&sortBy=quantity|revenue&limit=10`):** Ranking por unidades vendidas o ingresos generados.
2. **Productos de Baja Rotación (`GET /api/v1/analytics/low-rotation-products?from=&to=`):** Identifica inventario estancado con stock disponible y pocas o nulas ventas.
3. **Ranking de Mejores Compradores (`GET /api/v1/analytics/top-customers?from=&to=&limit=10`):** Lista de clientes con mayor monto acumulado, cantidad de compras y fecha de última visita.
4. **Clientes VIP Inactivos (`GET /api/v1/analytics/inactive-vip-customers?inactiveDays=30`):** Buenos compradores históricos que no han regresado en los últimos X días (útil para campañas de reactivación).
5. **Resumen Financiero (`GET /api/v1/analytics/summary?from=&to=`):** Total de ventas completadas, ingresos brutos, total otorgado en descuentos, ticket promedio y ganancia bruta estimada (calculada usando `unit_price_snapshot - unit_cost_snapshot`).
6. **Alertas de Reposición (`GET /api/v1/products?lowStock=true`):** Productos activos donde `stock <= min_stock`.

---

## 10. Plan de Implementación por Hitos y Protocolo con el Agente de IA

### Hoja de Ruta Incremental

* **Hito 1 — Base, Neon y Migraciones:** Setup Spring Boot 3 + Java 21, conexión a Neon (rama `dev`), HikariCP, Flyway (`V1__init_schema.sql`) y `@RestControllerAdvice` (`ProblemDetail`).
* **Hito 2 — Seguridad JWT:** `BCrypt`, `JwtService`, `JwtAuthenticationFilter`, endpoints de auth, `@PreAuthorize`, respuestas 401/403 y Bearer Auth en Swagger UI.
* **Hito 3 — Catálogo:** CRUD de categorías y productos (sin imágenes), validaciones mínimas y alertas de stock bajo.
* **Hito 4 — Cloudinary:** `ImageStoragePort`, `CloudinaryStorageAdapter`, validación MIME/tamaño y endpoints `PUT/DELETE /products/{id}/image`.
* **Hito 5 — Ventas e Inventario:** Ventas transaccionales (`@Transactional`), `@Version` en `products`, Kardex automático y anulación con reversión de stock.
* **Hito 6 — Clientes, Descuentos y Analítica:** CRUD de clientes, motor de `discount_rules` integrado a ventas y endpoints analíticos.

### Protocolo de Trabajo con el Agente de IA

* **Modo `MENTOR` (Por defecto):** Tú escribes el código; el agente propone micro-tareas, revisa tus archivos (`[REVISAR]`), señala errores y da pistas (`[PISTA]`) sin escribir clases completas.
* **Modo `INTERVENIR` (Bajo demanda):** Cuando escribas `[INTERVENIR]` o pidas explícitamente editar/implementar código, el agente ejecuta el cambio directamente sin restricciones ni sermones, y vuelve automáticamente a modo `MENTOR` en el siguiente turno.