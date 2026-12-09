# 🛡️ MS-Security (`ms-security`)

Microservicio de autenticación, autorización y gestión de identidades (IAM) desarrollado en **Java** con **Spring Boot**. El sistema implementa un modelo completo de control de acceso basado en roles y permisos (**RBAC**), autenticación multifactor (**2FA/OTP** vía correo electrónico), emisión y validación de tokens **JWT**, integración con **Firebase** y auditoría de accesos denegados.

---

## 📋 ¿Qué hace este proyecto? (Análisis Funcional y Técnico)

A partir de la estructura y componentes del código fuente, este microservicio centraliza la seguridad de una arquitectura distribuida ofreciendo las siguientes capacidades:

### 1. Autenticación y Gestión de Sesiones
* **Login tradicional y 2FA:** Gestiona el inicio de sesión (`SecurityController`, `SessionsController`, `Session2FAService`) soportando verificación en dos pasos mediante códigos OTP generados dinámicamente (`OptService`) y enviados por correo electrónico (`EmailService` usando plantillas HTML como `LoginTemplate` y `TwoFATemplate`).
* **Tokens JWT:** Genera, firma y valida JSON Web Tokens (`JwtService`) para mantener sesiones sin estado (*stateless*).
* **Cifrado de contraseñas:** Protege las credenciales de los usuarios mediante `EncryptionService`.
* **Integración con Firebase:** Permite validar identidades y sincronizar usuarios externos a través de Firebase Admin/Auth (`FirebaseConfig`, `FirebaseService`, `FirebaseUserInfo`).

### 2. Autorización Dinámica (RBAC Granular)
* **Modelo de Entidades:** Implementa un esquema relacional/documental completo compuesto por:
  * `User` y `Profile`: Información de cuenta y perfil extendido del usuario.
  * `Role` y `UserRole`: Asignación de uno o múltiples roles a un usuario.
  * `Permission` y `RolePermission`: Definición de rutas/métodos HTTP permitidos por cada rol.
* **Interceptor de Seguridad (`SecurityInterceptor` & `ValidatorsService`):** Intercepta las peticiones entrantes (registrado en `WebConfig`), extrae el token JWT, verifica la identidad del usuario y valida en tiempo real si alguno de sus roles tiene permiso sobre la URL y el método HTTP solicitado.
* **Auditoría de Permisos Solicitados (`RequestedPermission`):** Registra intentos de acceso o solicitudes de permisos para trazabilidad y control administrativo.

### 3. Gestión de Errores y Despliegue
* **Manejo Global de Excepciones:** Captura excepciones personalizadas de seguridad (`SecurityExceptionPers`) y errores generales a través de `GlobalExceptionHandler` para devolver respuestas HTTP estandarizadas.
* **Contenerización:** Incluye `Dockerfile` y `docker-compose.yml` listos para empaquetar y desplegar el servicio junto con su base de datos o dependencias.

---

## 🏗️ Arquitectura del Proyecto

```text
ms-security/
├── src/main/java/jdr/ms_security/
│   ├── Configurations/      # Configuración de Firebase y WebMvc (CORS e Interceptores)
│   ├── Controllers/         # Endpoints REST (Auth, Users, Roles, Permissions, Sessions, Email)
│   ├── Exceptions/          # Excepciones personalizadas de seguridad
│   ├── Interceptors/        # Interceptor HTTP para validación de JWT y permisos RBAC
│   ├── Models/              # Entidades del dominio (User, Role, Permission, Session, Profile, etc.)
│   ├── Repositories/        # Interfaces de acceso a datos (Spring Data)
│   ├── Services/            # Lógica de negocio (JWT, 2FA/OTP, Firebase, Email, Cifrado, Validaciones)
│   └── utils/               # Plantillas HTML para notificaciones por correo (Login y 2FA)
├── src/main/resources/
│   └── application.properties
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

---

## 🚀 Requisitos Previos

* **Java JDK 17** 
* **Maven 3.8+** (o utilizar el wrapper `./mvnw` incluido)
* **Docker y Docker Compose** (opcional, para despliegue en contenedores)
* Base de datos configurada en `application.properties` (MongoDB)
* Credenciales de **Firebase** (archivo JSON de cuenta de servicio) y servidor **SMTP** para envío de correos 2FA.

---

## ⚙️ Configuración

Edita el archivo `src/main/resources/application.properties` (o define las variables de entorno equivalentes en `docker-compose.yml`) con tus credenciales:

```properties
# Puerto del servidor
server.port=8080

# Configuración de Base de Datos
# spring.data.mongodb.uri=mongodb://localhost:27017/ms_security

# Configuración JWT
# Define la variable de entorno JWT_SECRET con una clave aleatoria de mínimo 64 caracteres
jwt.secret=${JWT_SECRET}
jwt.expiration=3600000

# Configuración de Correo (SMTP para 2FA y notificaciones)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=tu_correo@gmail.com
spring.mail.password=tu_contraseña_de_aplicacion
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

---

## ▶️ Ejecución

### Ejecución local con Maven Wrapper
```bash
# Dar permisos de ejecución (Linux/macOS)
chmod +x mvnw

# Compilar y ejecutar
./mvnw spring-boot:run
```

### Ejecución con Docker Compose
```bash
docker-compose up --build -d
```

---

## 🔌 Módulos / Endpoints Principales

| Controlador | Responsabilidad Principal |
| :--- | :--- |
| **`SecurityController`** | Login, validación de credenciales, flujo 2FA y validación de permisos de acceso. |
| **`SessionsController`** | Administración de sesiones activas, tokens y expiración. |
| **`UsersController`** | CRUD de usuarios, cambio de contraseñas y consulta de perfiles. |
| **`ProfilesController`** | Gestión de datos adicionales del perfil de usuario. |
| **`RolesController`** | CRUD de roles del sistema (ej. `ADMIN`, `USER`). |
| **`PermissionsController`** | CRUD de permisos (endpoints y métodos HTTP protegidos). |
| **`UserRoleController`** | Asignación y revocación de roles a usuarios. |
| **`RolePermissionController`** | Asignación y revocación de permisos a roles. |
| **`RequestedPermissionController`** | Consulta y gestión de solicitudes/intentos de acceso a recursos. |
| **`EmailController`** | Pruebas y envío de notificaciones por correo electrónico. |

---

## 🔒 Flujo de Seguridad (Interceptor)

1. El cliente realiza una petición HTTP enviando el header `Authorization: Bearer <token>`.
2. `SecurityInterceptor` intercepta la petición antes de llegar al controlador.
3. `ValidatorsService` decodifica el JWT mediante `JwtService`, obtiene el usuario y consulta sus roles (`UserRoleRepository`) y permisos asociados (`RolePermissionRepository`).
4. Si la ruta y el método HTTP coinciden con un permiso asignado al rol del usuario, se permite el paso; de lo contrario, se rechaza la solicitud (`401 Unauthorized` / `403 Forbidden`) y se registra el evento.
