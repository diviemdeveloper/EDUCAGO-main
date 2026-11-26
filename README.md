# EDUCAGO API v1

API REST desarrollada con **Spring Boot** y **PostgreSQL 16** con autenticación y control de acceso basado en roles (**RBAC**) mediante **JWT**.

## Stack tecnológico

* **Backend:** Java / Spring Boot (`[versión de Java / Spring Boot]`)
* **Base de datos:** PostgreSQL 16
* **Seguridad:** JWT + RBAC (`[roles del sistema, p. ej. ADMIN, ORGANIZADOR, ESTUDIANTE]`)
* **Pruebas de API:** Colección de Postman (`44/44` tests superados en Collection Runner)

## Requisitos previos

* JDK `[versión]` y Maven/Gradle
* PostgreSQL 16 en ejecución
* Postman (opcional, para ejecutar la colección de pruebas)

## Configuración y ejecución

1. Crea la base de datos en PostgreSQL 16:
   ```sql
   CREATE DATABASE [nombre_bd];
   ```
2. Configura las variables de entorno o `application.properties` / `application.yml`:
    * URL de conexión a PostgreSQL 16 (`[puerto y nombre de BD]`)
    * Usuario y contraseña de base de datos
    * Clave secreta JWT (`[variable de entorno o propiedad]`)
3. Arranca la aplicación:
   ```bash
   ./mvnw spring-boot:run
   ```

## Pruebas con Postman

La colección **EDUCAGO API v1** cubre los flujos principales de la API y valida las reglas de negocio y permisos (incluyendo transiciones de estado de eventos, inscripciones, publicaciones/fotos, asistencia y notificaciones).

* **Estado actual:** `44/44` pruebas en verde en **Collection Runner** (`0` errores).

## Documentación del proyecto

* [Análisis funcional y técnico](docs/analisis.md)
* [Consultas SQL](docs/consultas.sql)
* [Tareas y seguimiento](docs/tareas.md)