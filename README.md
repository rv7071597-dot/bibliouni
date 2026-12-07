# BiblioUni – API REST segura para bibliotecas universitarias

API RESTful desarrollada con **Java 21** y **Spring Boot 4** para gestionar una biblioteca universitaria: catálogo de libros, cuentas de usuario, préstamos y devoluciones.

Los datos se guardan en **MySQL** mediante **JPA, Hibernate y Spring Data JPA**. El acceso se protege con **JWT** (autenticación sin sesión, con *refresh token*) y **roles** (`ADMIN`, `USUARIO`).

| | |
|---|---|
| **Curso** | Desarrollo de los Componentes del Negocio – IDAT (evaluación final) |
| **Swagger** | http://localhost:8080/swagger-ui.html |
| **Colección Postman** | [`postman/BiblioUni.postman_collection.json`](postman/BiblioUni.postman_collection.json) |

---

## 1. Tecnologías

| Herramienta | Uso |
|---|---|
| Java 21 | Lenguaje |
| Spring Boot 4.1.2 (Web MVC) | API REST |
| Spring Data JPA + Hibernate | Persistencia y mapeo objeto-relacional |
| MySQL 8 | Base de datos relacional |
| Spring Security + JJWT 0.12.6 | Autenticación JWT y control de acceso por roles |
| Jakarta Bean Validation | Validación de datos de entrada |
| springdoc-openapi 3.1.1 | Documentación Swagger con autenticación Bearer |
| JUnit 5, Mockito, MockMvc y H2 | Pruebas automatizadas |
| Postman | Pruebas funcionales |

## 2. Instalación y ejecución

### Requisitos

- **JDK 21** (`java -version`).
- **MySQL 8** en ejecución en `localhost:3306` (MySQL Server, XAMPP o Laragon).
- Git. No hace falta instalar Maven: el proyecto incluye el Maven Wrapper.

### Pasos

```bash
# 1. Clonar el repositorio
git clone <URL-del-repositorio>
cd bibliouni
```

**2. Configurar el acceso a MySQL.** La base `biblioteca_db` y sus tablas **se crean automáticamente**. Por defecto se usa el usuario `root` con la contraseña `root`. Si la tuya es distinta, defínela antes de ejecutar:

```powershell
# Windows (PowerShell)
$env:DB_USER="root"
$env:DB_PASSWORD="tu_contraseña"      # en XAMPP suele ser vacía: $env:DB_PASSWORD=""
```
```bash
# Linux / macOS
export DB_USER=root
export DB_PASSWORD=tu_contraseña
```

**3. Ejecutar:**

```powershell
.\mvnw.cmd spring-boot:run      # Windows
./mvnw spring-boot:run          # Linux / macOS
```

Al iniciar por primera vez se cargan **datos de ejemplo**: 3 usuarios, 5 categorías, 10 libros y 3 préstamos.

**4. Probar:** abre http://localhost:8080/swagger-ui.html o importa la colección de Postman.

### Usuarios de prueba

| Rol | Correo | Contraseña | Situación de ejemplo |
|---|---|---|---|
| ADMIN | `admin@bibliouni.edu.pe` | `Admin2026*` | Administra libros, préstamos y usuarios |
| USUARIO | `maria.lopez@bibliouni.edu.pe` | `Maria2026*` | 1 préstamo activo y 1 devuelto |
| USUARIO | `jorge.salas@bibliouni.edu.pe` | `Jorge2026*` | 1 préstamo **vencido** (no puede pedir más) |

### Variables de configuración

| Variable | Por defecto | Descripción |
|---|---|---|
| `DB_USER` / `DB_PASSWORD` | `root` / `root` | Credenciales de MySQL |
| `JWT_SECRET` | clave de desarrollo | Clave Base64 de 256 bits o más para firmar los JWT |
| `jwt.access-token-expiration-ms` | `3600000` (60 min) | Vigencia del access token |
| `jwt.refresh-token-expiration-days` | `7` | Vigencia del refresh token |

## 3. Modelo de datos

```mermaid
erDiagram
    CATEGORIAS ||--o{ LIBROS : "clasifica (1:N)"
    LIBROS ||--o{ PRESTAMOS : "se presta (1:N)"
    USUARIOS ||--o{ PRESTAMOS : "solicita (1:N)"
    USUARIOS }o--o{ ROLES : "usuario_roles (M:N)"
    USUARIOS ||--o{ REFRESH_TOKENS : "tiene (1:N)"

    USUARIOS {
        bigint id PK
        varchar nombre
        varchar email UK
        varchar password
        varchar codigo_universitario UK
        boolean activo
        datetime fecha_registro
    }
    ROLES {
        bigint id PK
        varchar nombre UK
    }
    CATEGORIAS {
        bigint id PK
        varchar nombre UK
        varchar descripcion
    }
    LIBROS {
        bigint id PK
        varchar isbn UK
        varchar titulo
        varchar autor
        varchar editorial
        int anio_publicacion
        int ejemplares_totales
        int ejemplares_disponibles
        bigint categoria_id FK
        bigint version
    }
    PRESTAMOS {
        bigint id PK
        bigint usuario_id FK
        bigint libro_id FK
        date fecha_prestamo
        date fecha_limite
        date fecha_devolucion
        varchar estado
    }
    REFRESH_TOKENS {
        bigint id PK
        varchar token UK
        bigint usuario_id FK
        datetime fecha_expiracion
        boolean revocado
    }
```

| Relación | Tipo | Mapeo JPA |
|---|---|---|
| Usuario ↔ Rol | Muchos a muchos | `@ManyToMany` + `@JoinTable(usuario_roles)` |
| Usuario → Préstamo | Uno a muchos | `@OneToMany(mappedBy)` / `@ManyToOne` |
| Libro → Préstamo | Uno a muchos | `@OneToMany(mappedBy)` / `@ManyToOne` |
| Categoría → Libro | Uno a muchos | `@ManyToOne` en Libro |
| Usuario → RefreshToken | Uno a muchos | `@ManyToOne` en RefreshToken |

Otros detalles del modelo:
- La **devolución** se registra en el mismo préstamo (`fecha_devolucion` y estado `DEVUELTO`).
- `@Version` en Libro activa el **bloqueo optimista**, para que el stock no quede inconsistente con préstamos simultáneos.

## 4. Estructura del proyecto

```text
src/main/java/com/bibliouni/
├── config/        OpenApiConfig (Swagger + Bearer) · DataInitializer (datos iniciales)
├── controller/    AuthController · LibroController · CategoriaController · PrestamoController · UsuarioController
├── dto/           Records de entrada (con validaciones) y de salida · ErrorResponse
├── exception/     GlobalExceptionHandler (@RestControllerAdvice) y excepciones propias
├── mapper/        BibliotecaMapper: entidad → DTO (la API nunca expone entidades)
├── model/         Entidades JPA: Usuario, Rol, Libro, Categoria, Prestamo, RefreshToken
├── repository/    Interfaces Spring Data JPA con consultas derivadas y @Query
├── security/      SecurityConfig · JwtService · JwtAuthenticationFilter · 401/403 personalizados
└── service/       Interfaces + implementaciones con la lógica y las reglas de negocio
```

Flujo de una petición: **JwtAuthenticationFilter → Controller (`@Valid`, `@PreAuthorize`) → Service (`@Transactional`, reglas) → Repository (JPA) → MySQL**.

## 5. Seguridad

1. `POST /api/auth/login` verifica el correo y la contraseña (cifrada con **BCrypt**) y devuelve:
   - un **access token JWT** (60 min), con el correo, el ID, el nombre y los roles del usuario;
   - un **refresh token** (7 días), guardado en la base de datos.
2. El cliente envía `Authorization: Bearer <accessToken>` en cada petición.
3. **`JwtAuthenticationFilter`** (filtro propio) valida la firma, el emisor y la expiración, y confirma que el usuario siga activo. No hay sesión en el servidor (`STATELESS`).
4. El acceso se controla en **dos niveles**: por ruta en `SecurityConfig` y por método con `@PreAuthorize`.
5. `POST /api/auth/refresh` **rota** el refresh token: el usado queda revocado y no se puede reutilizar.
6. `POST /api/auth/logout` revoca todos los refresh tokens del usuario.
7. Los errores 401 y 403 se responden en JSON con el formato de la API y un mensaje claro:
   - *"El token ha expirado. Use POST /api/auth/refresh…"*
   - *"Acceso denegado: su rol no tiene permiso…"*

## 6. Endpoints y permisos

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/registro` | Público | Registro (recibe rol USUARIO) |
| POST | `/api/auth/login` | Público | Login: access token + refresh token |
| POST | `/api/auth/refresh` | Público | Renueva el access token (rotación) |
| POST | `/api/auth/logout` | Autenticado | Revoca los refresh tokens |
| GET | `/api/libros?texto=&categoriaId=&disponibles=` | ADMIN, USUARIO | Catálogo con filtros |
| GET | `/api/libros/{id}` | ADMIN, USUARIO | Libro por ID |
| POST · PUT · DELETE | `/api/libros[/{id}]` | **ADMIN** | Agregar, editar o eliminar libros |
| GET | `/api/categorias` | ADMIN, USUARIO | Categorías |
| POST · PUT · DELETE | `/api/categorias[/{id}]` | **ADMIN** | Gestión de categorías |
| POST | `/api/prestamos` | **ADMIN** | Registrar préstamo |
| PUT | `/api/prestamos/{id}/devolucion` | **ADMIN** | Registrar devolución |
| GET | `/api/prestamos?estado=` · `/api/prestamos/{id}` · `/api/prestamos/vencidos` | **ADMIN** | Consulta de préstamos |
| GET | `/api/prestamos/mis-prestamos` | **USUARIO**, ADMIN | Historial propio |
| GET | `/api/usuarios/me` | USUARIO, ADMIN | Perfil propio |
| GET · POST | `/api/usuarios` · `/api/usuarios/{id}` | **ADMIN** | Gestión de cuentas |
| PUT | `/api/usuarios/{id}/roles` | **ADMIN** | Asignar roles (M:N) |
| PATCH | `/api/usuarios/{id}/estado` | **ADMIN** | Activar o desactivar |
| GET | `/api/usuarios/{id}/prestamos` | **ADMIN** | Historial de un usuario |

### Reglas de negocio de los préstamos

| Regla | Respuesta si se incumple |
|---|---|
| El libro debe tener ejemplares disponibles | 409 |
| Máximo **3 préstamos activos** por usuario | 409 |
| No se presta si el usuario tiene **préstamos vencidos** | 409 |
| No se presta dos veces el mismo libro al mismo usuario | 409 |
| El usuario debe estar activo | 409 |
| Plazo de 1 a 30 días (14 por defecto) | 400 |
| Prestar descuenta un ejemplar y devolver lo repone, en una sola transacción | – |

## 7. Ejemplos de entrada y salida

### Login

`POST /api/auth/login`
```json
{ "email": "admin@bibliouni.edu.pe", "password": "Admin2026*" }
```
Respuesta **200**:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "q8Zk3...64 caracteres",
  "tipo": "Bearer",
  "expiraEn": 3600,
  "usuario": { "id": 1, "nombre": "Administrador Biblioteca", "email": "admin@bibliouni.edu.pe", "roles": ["ADMIN"], "activo": true }
}
```

### Registrar un préstamo (ADMIN)

`POST /api/prestamos` con `Authorization: Bearer <token>`
```json
{ "usuarioId": 2, "libroId": 3, "diasPrestamo": 7 }
```
Respuesta **201**:
```json
{
  "id": 4, "usuarioId": 2, "usuarioNombre": "María López",
  "libroId": 3, "libroTitulo": "The Pragmatic Programmer",
  "fechaPrestamo": "2026-11-30", "fechaLimite": "2026-12-07", "fechaDevolucion": null,
  "estado": "ACTIVO", "vencido": false
}
```

### Errores (formato único)

```json
{
  "timestamp": "2026-11-30T15:20:41.512",
  "status": 409,
  "error": "Conflict",
  "mensaje": "No hay ejemplares disponibles de «Introduction to Algorithms»",
  "path": "/api/prestamos",
  "detalles": {}
}
```

| Código | Cuándo |
|---|---|
| 400 | Validación fallida (con `detalles` por campo), JSON inválido o parámetro de tipo incorrecto |
| 401 | Sin token, token alterado o expirado, credenciales incorrectas, refresh token revocado |
| 403 | El rol no tiene permiso (por ejemplo, un USUARIO que intenta agregar un libro) |
| 404 | El recurso o la ruta no existe |
| 409 | Regla de negocio, dato duplicado (ISBN, correo) o restricción de la base de datos |
| 500 | Error no previsto |

## 8. Pruebas

### Postman

1. Inicia la aplicación.
2. En Postman, usa **Import** y elige `postman/BiblioUni.postman_collection.json`.
3. Usa **Run collection**.

Los logins guardan los tokens en variables, así que no hay que copiarlos a mano.

| Carpeta | Contenido |
|---|---|
| 1. Autenticación y JWT | Login ADMIN y USUARIO, registro, refresh con rotación, reutilización (401), credenciales incorrectas, validaciones |
| 2. Libros | Catálogo y filtros, CRUD del ADMIN, 403 para USUARIO, 400 por validación, 409 por ISBN duplicado y por historial |
| 3. Categorías | Listado, alta y 409 por categoría con libros |
| 4. Préstamos y devoluciones | Préstamo, stock descontado, devolución, 409 de cada regla de negocio, 404 y 403 |
| 5. Acceso del USUARIO y errores 401/403 | Mis préstamos, perfil, 403 por rol, 401 sin token y con token alterado |
| 6. Gestión de usuarios y cierre de sesión | Alta con rol, cambio de roles (M:N), desactivar, 409 al desactivarse a sí mismo, logout |

**45 peticiones**, todas con scripts de verificación. La colección se puede volver a ejecutar sin reiniciar la base de datos.

### Pruebas automatizadas

```powershell
.\mvnw.cmd test
```

No necesitan MySQL: usan una base **H2 en memoria**.

| Clase | Qué prueba |
|---|---|
| `PrestamoServiceImplTest` | Reglas de préstamo y devolución con Mockito |
| `JwtServiceTest` | Generación del token, rechazo de tokens expirados y de tokens alterados |
| `SeguridadIntegracionTest` | La aplicación completa: 401, 403, login, validaciones, historial propio, 409 y rotación del refresh token |

## 9. Equipo y responsabilidades

| Integrante | Rol | Paquetes y archivos a su cargo |
|---|---|---|
| **Rodrigo Enrique Pichilingue Valverde** | Persistencia y lógica de negocio | `model`, `repository`, `service` (libros, categorías, préstamos, usuarios), `mapper`, `DataInitializer`, configuración de MySQL, `PrestamoServiceImplTest` |
| **Aracely Yobana Porras León** | Seguridad JWT y API REST | `security`, `controller`, `AuthService`, `JwtServiceTest`, `SeguridadIntegracionTest`, gestión del repositorio |
| **Grisel Dayana Merino Garcia** | Validaciones, errores y documentación | `dto`, `exception`, `OpenApiConfig` (Swagger), colección Postman, README e informe técnico |

Cada clase indica en su Javadoc (`@author`) quién es responsable. El diagrama entidad-relación está en [`docs/diagrama-er.png`](docs/diagrama-er.png).

Proyecto académico del curso **Desarrollo de los Componentes del Negocio** – Instituto IDAT.
