# AuthApp - Sistema de Autenticación y Gestión de Usuarios

Aplicación completa de autenticación con roles (CLIENT / ADMIN) que permite registro, inicio de sesión, gestión de perfil y panel de administración para control total de usuarios.

## Tecnologías utilizadas

* **Backend**: Spring Boot 3.5.14, Java 17, Spring Data JPA, PostgreSQL, Lombok
* **Frontend**: HTML5, CSS3, Bootstrap 5, JavaScript vanilla
* **Base de datos**: PostgreSQL (Neon.tech o local)

## Requisitos previos

* Java 17 instalado (`java -version`)
* Maven instalado (`mvn -version`)
* PostgreSQL en funcionamiento (o usar la instancia remota proporcionada)
* Navegador web moderno (Chrome, Firefox, Edge)
* Opcional: extensión Live Server para VS Code (para frontend)

## Configuración de la base de datos

La aplicación ya incluye una conexión a una base de datos PostgreSQL en la nube (Neon.tech). Si deseas usar tu propia base de datos local, modifica el archivo:

```text
src/main/resources/application.properties
```

Cambia las siguientes líneas:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/tu_base_datos
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contraseña
```

La base de datos se creará automáticamente al ejecutar la aplicación (opción `spring.jpa.hibernate.ddl-auto=update`).

## Ejecución del backend

1. Abre una terminal en la raíz del proyecto backend (donde está el archivo `pom.xml`).
2. Ejecuta el siguiente comando para compilar y ejecutar:

```bash
mvn spring-boot:run
```

El backend se iniciará en:

```text
http://localhost:9090
```

También puedes generar un archivo JAR y ejecutarlo:

```bash
mvn clean package
java -jar target/auth-backend-api-0.0.1-SNAPSHOT.jar
```

## Ejecución del frontend

El frontend es estático (HTML, CSS, JS). Necesitas servirlo desde un servidor web local.

### Opción 1: Live Server (Recomendado)

* Instala la extensión **Live Server** en VS Code.
* Abre la carpeta del frontend (donde están `admin.html`, `dashboard.html`, `login.html`, etc.).
* Haz clic derecho sobre cualquier HTML y selecciona **Open with Live Server**.
* El frontend se abrirá en:

```text
http://127.0.0.1:5500
```

### Opción 2: Python SimpleHTTPServer

```bash
# En la carpeta del frontend
python -m http.server 8000
```

Luego accede a:

```text
http://localhost:8000
```

### Opción 3: Servir con Node.js (http-server)

```bash
npx http-server -p 5500
```

> **Importante:** El backend está configurado con CORS para aceptar peticiones desde `http://127.0.0.1:5500` y `http://localhost:5500`. Si usas otro puerto, debes modificar `CorsConfig.java`.

## Documentación de la API (Swagger)

La aplicación incluye documentación interactiva de la API mediante Swagger/OpenAPI.

Una vez que el backend esté en ejecución, puedes acceder a la documentación desde tu navegador:

### Swagger UI

```text
http://localhost:9090/swagger-ui/index.html
```

Desde esta interfaz podrás:

- Consultar todos los endpoints disponibles.
- Ver los parámetros requeridos por cada operación.
- Revisar los modelos de petición y respuesta.
- Ejecutar peticiones directamente desde el navegador.
- Probar los servicios de autenticación y administración sin herramientas externas.

### Especificación OpenAPI (JSON)

También puedes acceder a la definición OpenAPI en formato JSON:

```text
http://localhost:9090/v3/api-docs
```

Esta especificación puede importarse en herramientas como:

- Postman
- Insomnia
- Swagger Editor
- OpenAPI Generator

para generar colecciones, clientes HTTP o documentación adicional.

> **Nota:** Swagger UI solo estará disponible cuando el backend esté ejecutándose correctamente en el puerto `9090`.

## Uso de la aplicación

### Registro de nuevo usuario

1. Accede a:

```text
http://127.0.0.1:5500/registration.html
```

2. Completa el formulario (nombre, email, contraseña).
3. Al registrarse, se genera automáticamente una cédula (timestamp).
4. El rol por defecto es `CLIENT`.

### Inicio de sesión

1. Ve a:

```text
http://127.0.0.1:5500/login.html
```

2. Ingresa email y contraseña.
3. Si el usuario tiene rol `ADMIN`, será redirigido al panel de administración; si es `CLIENT`, al dashboard de usuario.

### Dashboard de usuario (CLIENT)

* Ver información de la cuenta (nombre, email, rol, estado).
* Editar perfil (nombre, email, cambiar contraseña opcionalmente).
* Deshabilitar su propia cuenta (solicitará confirmación).

### Panel de administración (ADMIN)

* Listado de todos los usuarios con búsqueda y filtro por rol.
* Estadísticas: total de usuarios, activos y administradores.
* Crear nuevos usuarios (asignando rol CLIENT o ADMIN).
* Editar cualquier usuario:

  * Nombre
  * Email
  * Rol
  * Estado (Activo/Suspendido)
  * Contraseña opcional (dejar en blanco para no cambiarla)
* Eliminar usuarios (no puede eliminarse a sí mismo).

## Credenciales de ejemplo (para pruebas rápidas)

Puedes registrar un usuario normal o crear un administrador directamente desde el panel si ya tienes un administrador inicial.

Para facilitar las pruebas, el backend permite crear un usuario administrador mediante una petición POST a `/api/admin/users` con rol `ADMIN`.

Ejemplo usando `curl`:

```bash
curl -X POST http://localhost:9090/api/admin/users \
  -H "Content-Type: application/json" \
  -d '{
    "cedula": 123456789,
    "username": "admin",
    "email": "admin@email.com",
    "password": "admin123",
    "userType": "ADMIN"
  }'
```

Luego inicia sesión con:

```text
Email: admin@email.com
Contraseña: admin123
```

## Endpoints principales (API REST)

| Método | Endpoint                                 | Descripción                                     |
| ------ | ---------------------------------------- | ----------------------------------------------- |
| POST   | `/api/auth/register`                     | Registro de nuevo usuario (rol CLIENT)          |
| POST   | `/api/auth/login`                        | Inicio de sesión y retorno de datos del usuario |
| PUT    | `/api/auth/{cedula}`                     | Actualizar perfil propio                        |
| POST   | `/api/auth/{cedula}/disable`             | Deshabilitar cuenta propia                      |
| GET    | `/api/admin/users`                       | Listar todos los usuarios                       |
| GET    | `/api/admin/users/search?query=`         | Buscar usuarios por nombre o email              |
| POST   | `/api/admin/users`                       | Crear usuario (admin puede asignar rol)         |
| PUT    | `/api/admin/users/{cedula}`              | Actualizar cualquier usuario                    |
| DELETE | `/api/admin/users/{cedula}?adminCedula=` | Eliminar usuario evitando autoeliminación       |

## Manejo de errores

* Los errores de negocio (credenciales incorrectas, usuarios duplicados, etc.) devuelven código HTTP `400`.
* Formato de respuesta:

```json
{
  "error": "mensaje descriptivo"
}
```

* El frontend muestra estos mensajes mediante alertas flotantes.
* Las excepciones no controladas devuelven código HTTP `500`.

## Posibles problemas y soluciones

### 1. CORS bloquea las peticiones

Asegúrate de que el frontend se sirva desde:

```text
http://127.0.0.1:5500
```

o

```text
http://localhost:5500
```

Si necesitas otro origen, modifica `CorsConfig.java`:

```java
.allowedOrigins(
    "http://127.0.0.1:5500",
    "http://localhost:5500",
    "http://tu-otro-origen"
)
```

### 2. Error "body stream already read" en el frontend

El archivo `common.js` ya está corregido para leer el cuerpo de la respuesta una sola vez. Si el problema persiste, verifica que se esté utilizando:

```javascript
response.text()
```

y posteriormente realizar el parseo manual a JSON.

### 3. La contraseña no se actualiza en edición de administrador

Verifica que:

* En `admin.html` exista el campo:

```html
<input id="editPassword">
```

* En `admin.js` se envíe `password` únicamente cuando el campo tenga contenido.
* En el backend:

  * `UpdateUserRequest` tenga el campo `password` sin `@NotBlank`.
  * El servicio actualice la contraseña solo cuando reciba un valor no vacío.

### 4. Un usuario deshabilitado no puede volver a habilitarse

Un administrador puede editar el usuario y cambiar el campo **Estado**. Esto actualiza el valor de `enabled` en la base de datos.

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
├── admin.html
├── dashboard.html
├── login.html
├── registration.html
├── css/
│   ├── main.css
│   ├── admin.css
│   ├── dashboard.css
│   └── login.css
├── js/
│   ├── common.js
│   ├── admin.js
│   ├── dashboard.js
│   ├── login.js
│   └── registration.js
└── img/
    ├── videoFondo.mp4
    └── favicon.png
```

## Mejoras futuras sugeridas

* Encriptar contraseñas utilizando BCrypt.
* Agregar paginación en la tabla de usuarios.
* Implementar autenticación basada en JWT.
* Incorporar refresco automático de tokens.
* Permitir restablecimiento de contraseña mediante correo electrónico.
* Registrar fecha de creación y último acceso del usuario.
* Añadir auditoría de acciones administrativas.

## Licencia

Proyecto académico desarrollado con fines educativos y sin fines comerciales.
