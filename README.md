# AuthApp - Sistema de Autenticación y Gestión de Usuarios

Aplicación completa de autenticación con roles (**CLIENT / ADMIN**) que permite registro, inicio de sesión, gestión de perfil y panel de administración para control total de usuarios.

## Acceso a la aplicación en producción

La aplicación está desplegada y disponible online:

* **Frontend (Vercel):** https://sistema-gestion-usuarios-con-roles.vercel.app
* **Backend (Railway):** https://sistemagestion-usuariosconroles-production.up.railway.app

> **Nota:** El backend requiere que las peticiones provengan de orígenes permitidos (frontend en Vercel o localhost). Si intentas acceder directamente a algunos endpoints desde el navegador, es posible encontrar restricciones CORS, lo cual es un comportamiento esperado.

---

## Tecnologías utilizadas

* **Backend:** Spring Boot 3.5.14, Java 17, Spring Data JPA, PostgreSQL, Lombok
* **Frontend:** HTML5, CSS3, Bootstrap 5, JavaScript Vanilla
* **Base de datos:** PostgreSQL (Neon.tech)
* **Despliegue:** Vercel (Frontend) y Railway (Backend)

---

## Requisitos previos (para ejecución local)

* Java 17 instalado (`java -version`)
* Maven instalado (`mvn -version`)
* PostgreSQL en funcionamiento (opcional si usas Neon)
* Navegador web moderno
* Opcional: extensión Live Server para VS Code

---

## Configuración de la base de datos

La aplicación ya incluye una conexión a PostgreSQL en Neon.tech.

Si deseas usar una base de datos local, modifica:

```text
src/main/resources/application.properties
```

Actualiza los valores:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/tu_base_datos
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contraseña
```

La base de datos se creará automáticamente mediante:

```properties
spring.jpa.hibernate.ddl-auto=update
```

---

## Ejecución del backend (local)

Ubícate en la carpeta raíz del backend (donde está `pom.xml`) y ejecuta:

```bash
mvn spring-boot:run
```

La API quedará disponible en:

```text
http://localhost:9090
```

También puedes generar un JAR:

```bash
mvn clean package
java -jar target/auth-backend-api-0.0.1-SNAPSHOT.jar
```

---

## Ejecución del frontend (local)

El frontend es una aplicación estática (HTML, CSS y JavaScript).

### Opción 1: Live Server (Recomendado)

1. Instala la extensión **Live Server**.
2. Abre la carpeta del frontend.
3. Haz clic derecho sobre `index.html`.
4. Selecciona **Open with Live Server**.

La aplicación se abrirá en:

```text
http://127.0.0.1:5500
```

### Opción 2: Python

```bash
python -m http.server 8000
```

Accede a:

```text
http://localhost:8000
```

### Opción 3: Node.js

```bash
npx http-server -p 5500
```

> **Importante:** El backend está configurado para aceptar peticiones desde `http://127.0.0.1:5500`, `http://localhost:5500` y el frontend desplegado en Vercel.

---

## Documentación de la API (Swagger)

La aplicación incluye documentación interactiva mediante Swagger/OpenAPI.

### Swagger UI

```text
http://localhost:9090/swagger-ui/index.html
```

Desde Swagger podrás:

* Consultar todos los endpoints.
* Revisar modelos de datos.
* Ejecutar peticiones de prueba.
* Ver parámetros y respuestas esperadas.

### Especificación OpenAPI (JSON)

```text
http://localhost:9090/v3/api-docs
```

Esta especificación puede importarse en:

* Postman
* Insomnia
* Swagger Editor
* OpenAPI Generator

---

## Uso de la aplicación


### Usuarios de prueba precargados

La base de datos ya incluye los siguientes usuarios para facilitar las pruebas:

| Cedula | Email               | Username  | Contraseña  | Rol     |
|--------|---------------------|-----------|-------------|---------|
| 1000   | admin@example.com   | JoyAdmin  | admin123*   | ADMIN   |
| 1001   | pedro@example.com   | Pedro     | pedro123*   | CLIENT  |

Puedes iniciar sesión directamente con estas credenciales sin necesidad de registrarte.

### Registro de nuevo usuario

1. Accede a la página de registro.
2. Completa:

   * Nombre
   * Correo electrónico
   * Contraseña
3. Se genera automáticamente una cédula basada en timestamp.
4. El rol asignado por defecto es `CLIENT`.

### Inicio de sesión

La página principal (`index.html`) corresponde al formulario de autenticación.

1. Ingresa correo electrónico y contraseña.
2. Si el usuario es `ADMIN`, será redirigido al panel administrativo.
3. Si es `CLIENT`, accederá a su dashboard personal.

---

## Dashboard de Usuario (CLIENT)

Permite:

* Consultar información personal.
* Editar perfil.
* Actualizar contraseña.
* Deshabilitar la cuenta propia.

---

## Panel de Administración (ADMIN)

Permite:

* Consultar todos los usuarios.
* Buscar usuarios por nombre o correo.
* Filtrar por rol.
* Ver estadísticas generales.
* Crear nuevos usuarios.
* Editar usuarios existentes.
* Cambiar estado de cuentas.
* Eliminar usuarios (excepto la propia cuenta).

---

## Credenciales de ejemplo

Puedes crear un administrador mediante:

```bash
curl -X POST https://sistemagestion-usuariosconroles-production.up.railway.app/api/admin/users \
  -H "Content-Type: application/json" \
  -d '{
    "cedula": 123456789,
    "username": "admin",
    "email": "admin@email.com",
    "password": "admin123",
    "userType": "ADMIN"
  }'
```

Credenciales:

```text
Email: admin@email.com
Contraseña: admin123
```

---

## Endpoints principales (API REST)

| Método | Endpoint                                 | Descripción                |
| ------ | ---------------------------------------- | -------------------------- |
| POST   | `/api/auth/register`                     | Registro de usuario        |
| POST   | `/api/auth/login`                        | Inicio de sesión           |
| PUT    | `/api/auth/{cedula}`                     | Actualizar perfil propio   |
| POST   | `/api/auth/{cedula}/disable`             | Deshabilitar cuenta propia |
| GET    | `/api/admin/users`                       | Listar usuarios            |
| GET    | `/api/admin/users/search?query=`         | Buscar usuarios            |
| POST   | `/api/admin/users`                       | Crear usuario              |
| PUT    | `/api/admin/users/{cedula}`              | Actualizar usuario         |
| DELETE | `/api/admin/users/{cedula}?adminCedula=` | Eliminar usuario           |

> Para ejemplos detallados de uso consulta Swagger UI.

---

## Manejo de errores

Errores de negocio:

```json
{
  "error": "mensaje descriptivo"
}
```

Códigos utilizados:

* **400** → Error de validación o negocio.
* **404** → Recurso no encontrado.
* **500** → Error interno del servidor.

---

## Posibles problemas y soluciones

### 1. Error de CORS

Verifica que el frontend se ejecute desde:

* http://127.0.0.1:5500
* http://localhost:5500
* https://sistema-gestion-usuarios-con-roles.vercel.app

Si agregas un nuevo frontend:

```java
.allowedOrigins(
    "http://127.0.0.1:5500",
    "http://localhost:5500",
    "https://tu-frontend.vercel.app"
)
```

### 2. Error "body stream already read"

Asegúrate de procesar la respuesta usando:

```javascript
response.text()
```

y luego convertirla manualmente a JSON.

### 3. La contraseña no se actualiza

Verifica:

* Existencia del campo `editPassword`.
* Envío condicional del atributo `password`.
* Ausencia de `@NotBlank` en `UpdateUserRequest`.

### 4. Usuario deshabilitado

Un administrador puede reactivarlo desde la edición cambiando el estado de la cuenta.

---

## Despliegue en la nube

### Frontend (Vercel)

Archivo:

```text
frontend/vercel.json
```

Configuración:

```json
{
  "rewrites": [
    {
      "source": "/(.*)",
      "destination": "/index.html"
    }
  ]
}
```

Configuración en Vercel:

* Root Directory: `frontend`

---

### Backend (Railway)

Archivo:

```text
backend/system.properties
```

Contenido:

```properties
java.runtime.version=17
```

Configuración en Railway:

* Root Directory: `backend`
* Variable de entorno:

```text
PORT=8080
```

La aplicación utiliza PostgreSQL alojado en Neon.tech.

---

## URLs finales

### Frontend

```text
https://sistema-gestion-usuarios-con-roles.vercel.app
```

### Backend

```text
https://sistemagestion-usuariosconroles-production.up.railway.app
```

---

## Estructura del proyecto

```text
backend/
├── src/main/java/.../
│   ├── config/
│   │   ├── CorsConfig
│   │   └── GlobalExceptionHandler
│   ├── controller/
│   │   ├── AuthController
│   │   └── AdminController
│   ├── entity/
│   │   ├── User
│   │   └── UserType
│   ├── entity/dto/
│   │   ├── AuthRequest
│   │   ├── RegisterUserRequest
│   │   ├── UpdateUserRequest
│   │   └── UserSummaryResponse
│   ├── repository/
│   │   └── UserRepository
│   └── services/
│       └── AuthService
└── src/main/resources/
    └── application.properties

frontend/
├── index.html
├── dashboard.html
├── admin.html
├── registration.html
├── vercel.json
├── css/
├── js/
└── img/
```

---

## Mejoras futuras sugeridas

* Encriptación de contraseñas con BCrypt.
* Paginación de usuarios.
* JWT Authentication.
* Refresh Tokens.
* Recuperación de contraseña por correo.
* Historial de accesos.
* Auditoría administrativa.

---

## Licencia

Proyecto académico desarrollado con fines educativos y sin fines comerciales.