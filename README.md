# EventPass — Microservicio de Autenticación y Usuarios

Microservicio REST de **EventPass** encargado de gestionar **usuarios, comunas y regiones**.

El servicio está desarrollado con **Java 21**, **Spring Boot**, **Spring Data JPA** y forma parte de una arquitectura distribuida basada en microservicios.

Este repositorio corresponde al proyecto académico de la asignatura **Java: Diseño y Construcción de Soluciones Nativas en Nube (JVY0101)**.

---

## 1. Funcionalidades

El microservicio permite:

- Crear, consultar, actualizar y eliminar regiones.
- Crear, consultar, actualizar y eliminar comunas.
- Asociar comunas a regiones existentes.
- Crear, consultar, actualizar y eliminar usuarios.
- Asociar usuarios a comunas existentes.
- Registrar usuarios con roles como:
  - `COMPRADOR`
  - `STAFF_DE_PUERTA`
- Almacenar contraseñas utilizando BCrypt.
- Asignar automáticamente la fecha de creación de los usuarios.
- Persistir información mediante una base de datos MySQL en el entorno Docker.
- Exponer endpoints REST para integración con otros componentes de EventPass.

---

## 2. Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje principal |
| Spring Boot | Framework de desarrollo |
| Spring Web MVC | Implementación de API REST |
| Spring Data JPA | Persistencia y acceso a datos |
| Hibernate | ORM |
| MySQL | Base de datos del entorno Docker |
| BCrypt | Hash de contraseñas |
| Maven | Gestión de dependencias y compilación |
| Docker | Contenerización del microservicio |
| Docker Compose | Orquestación local |
| JUnit / Spring Boot Test | Pruebas automatizadas |

---

## 3. Arquitectura del microservicio

El proyecto utiliza una arquitectura organizada por capas.

```text
src/
├── main/
│   ├── java/
│   │   └── com/alonsoravanalrubenvelazquez/
│   │       └── ep_ms_java_autenticacion_usuarios/
│   │
│   │           ├── controllers/
│   │           │   ├── RegionRestController.java
│   │           │   ├── ComunaRestController.java
│   │           │   └── UsuarioRestController.java
│   │           │
│   │           ├── services/
│   │           │   ├── RegionService.java
│   │           │   ├── RegionServiceImpl.java
│   │           │   ├── ComunaService.java
│   │           │   ├── ComunaServiceImpl.java
│   │           │   ├── UsuarioService.java
│   │           │   └── UsuarioServiceImpl.java
│   │           │
│   │           ├── repositories/
│   │           │   ├── RegionRepository.java
│   │           │   ├── ComunaRepository.java
│   │           │   └── UsuarioRepository.java
│   │           │
│   │           ├── entities/
│   │           │   ├── Region.java
│   │           │   ├── Comuna.java
│   │           │   └── Usuario.java
│   │           │
│   │           ├── security/
│   │           │   └── SecurityConfig.java
│   │           │
│   │           └── EpMsJavaAutenticacionUsuariosApplication.java
│   │
│   └── resources/
│       └── application.properties
│
└── test/
```

### Responsabilidad de las capas

- **Controller:** recibe las solicitudes HTTP y entrega las respuestas de la API.
- **Service:** contiene las reglas de negocio.
- **Repository:** permite acceder a los datos mediante Spring Data JPA.
- **Entity:** representa las entidades persistidas en la base de datos.
- **Security:** contiene la configuración relacionada con seguridad y codificación de contraseñas.

---

## 4. Modelo de datos

### Región

Una región contiene múltiples comunas.

Campos principales:

```text
id
nombre
```

Relación:

```text
Region 1 ───── N Comuna
```

---

### Comuna

Cada comuna pertenece a una región y puede contener múltiples usuarios.

Campos principales:

```text
id
nombre
region
```

Relaciones:

```text
Region 1 ───── N Comuna
Comuna 1 ───── N Usuario
```

---

### Usuario

El usuario contiene información personal y de acceso al sistema.

Campos principales:

```text
id
rut
pnombre
snombre
apellidos
email
contrasena
rol
activo
fechaCreacion
fechaNacimiento
direccion
comuna
```

El campo `email` debe ser único.

Las contraseñas se almacenan utilizando un hash generado mediante **BCrypt**.

---

## 5. Requisitos

Para ejecutar el proyecto se requiere:

- JDK 21
- Git
- Docker Desktop
- Docker Compose
- Maven o Maven Wrapper
- Postman u otro cliente REST

Comprobar Java:

```bash
java -version
```

Comprobar Docker:

```bash
docker version
```

---

## 6. Clonar el repositorio

```bash
git clone https://github.com/AlonsoRavanal/ep-ms-java-autenticacion-usuarios.git
```

Ingresar al proyecto:

```bash
cd ep-ms-java-autenticacion-usuarios
```

---

## 7. Compilación

En Windows:

```cmd
mvnw.cmd clean package
```

En Linux o macOS:

```bash
./mvnw clean package
```

Si la compilación finaliza correctamente, Maven generará el archivo ejecutable dentro de:

```text
target/
```

---

## 8. Ejecución local

El microservicio utiliza el puerto:

```text
8081
```

URL base:

```text
http://localhost:8081
```

### Ejecución mediante Maven

En Windows:

```cmd
mvnw.cmd spring-boot:run
```

En Linux/macOS:

```bash
./mvnw spring-boot:run
```

---

## 9. Ejecución mediante Docker Compose

EventPass dispone de un archivo `docker-compose.yml` general que permite levantar los distintos microservicios junto con sus respectivas bases de datos.

Para este microservicio se utilizan principalmente:

```text
usuarios
mysql-usuarios
```

El contenedor del microservicio expone:

```text
8081:8081
```

La base de datos MySQL se ejecuta en un contenedor independiente.

Desde el repositorio de infraestructura de EventPass:

```bash
docker compose up -d
```

Comprobar el estado:

```bash
docker compose ps
```

Una ejecución correcta debería mostrar:

```text
eventpass-usuarios-1         Up
eventpass-mysql-usuarios-1   Up (healthy)
```

Para detener el entorno:

```bash
docker compose down
```

---

## 10. Base de datos MySQL

Dentro del entorno Docker, el microservicio utiliza una instancia MySQL independiente.

Servicio:

```text
mysql-usuarios
```

Esto permite mantener separada la persistencia de Usuarios respecto de las bases utilizadas por:

- Eventos
- Órdenes
- Tickets

La aplicación obtiene los datos de conexión mediante su configuración de Spring Boot y las variables definidas para el entorno Docker.

No se deben almacenar credenciales reales directamente en el repositorio.

---

## 11. Endpoints REST

### Regiones

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/regiones` | Listar regiones |
| `GET` | `/api/regiones/{id}` | Obtener una región |
| `POST` | `/api/regiones` | Crear una región |
| `PUT` | `/api/regiones/{id}` | Actualizar una región |
| `DELETE` | `/api/regiones/{id}` | Eliminar una región |

---

### Comunas

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/comunas` | Listar comunas |
| `GET` | `/api/comunas/{id}` | Obtener una comuna |
| `POST` | `/api/comunas` | Crear una comuna |
| `PUT` | `/api/comunas/{id}` | Actualizar una comuna |
| `DELETE` | `/api/comunas/{id}` | Eliminar una comuna |

---

### Usuarios

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/usuarios` | Listar usuarios |
| `GET` | `/api/usuarios/{id}` | Obtener usuario |
| `POST` | `/api/usuarios` | Crear usuario |
| `PUT` | `/api/usuarios/{id}` | Actualizar usuario |
| `DELETE` | `/api/usuarios/{id}` | Eliminar usuario |

---

## 12. Pruebas con Postman

Para las operaciones `POST` y `PUT` utilizar:

```text
Content-Type: application/json
```

Se recomienda crear los registros en el siguiente orden:

```text
Región
  ↓
Comuna
  ↓
Usuario
```

Esto se debe a las relaciones existentes entre las entidades.

---

### Crear una región

```http
POST http://localhost:8081/api/regiones
```

Body:

```json
{
  "nombre": "Región Metropolitana de Santiago"
}
```

Resultado esperado:

```text
201 Created
```

---

### Crear una comuna

```http
POST http://localhost:8081/api/comunas
```

Body:

```json
{
  "nombre": "Maipú",
  "region": {
    "id": 1
  }
}
```

El ID debe corresponder a una región existente.

Resultado esperado:

```text
201 Created
```

---

### Crear un usuario

```http
POST http://localhost:8081/api/usuarios
```

Body de ejemplo:

```json
{
  "rut": "11111111-1",
  "pnombre": "Usuario",
  "snombre": "De",
  "apellidos": "Prueba",
  "email": "usuario.prueba@example.com",
  "contrasena": "ClaveDePrueba123!",
  "rol": "COMPRADOR",
  "activo": true,
  "fechaNacimiento": "2000-05-15",
  "direccion": "Dirección de prueba",
  "comuna": {
    "id": 1
  }
}
```

Utilizar solamente datos ficticios durante las pruebas.

---

## 13. Consultas de prueba

### Listar regiones

```http
GET http://localhost:8081/api/regiones
```

### Listar comunas

```http
GET http://localhost:8081/api/comunas
```

### Listar usuarios

```http
GET http://localhost:8081/api/usuarios
```

### Obtener usuario por ID

```http
GET http://localhost:8081/api/usuarios/1
```

---

## 14. Actualizar un usuario

```http
PUT http://localhost:8081/api/usuarios/1
```

Ejemplo:

```json
{
  "rut": "11111111-1",
  "pnombre": "Usuario",
  "snombre": "De",
  "apellidos": "Prueba Actualizada",
  "email": "usuario.prueba@example.com",
  "rol": "COMPRADOR",
  "activo": true,
  "fechaNacimiento": "2000-05-15",
  "direccion": "Nueva dirección",
  "comuna": {
    "id": 1
  }
}
```

Si la implementación vigente conserva el comportamiento original del servicio, una contraseña omitida o vacía conserva el hash anterior y una nueva contraseña válida se vuelve a codificar con BCrypt.

---

## 15. Eliminar un usuario

```http
DELETE http://localhost:8081/api/usuarios/1
```

Para un usuario existente, la operación devuelve:

```text
204 No Content
```

---

## 16. Respuestas HTTP

Entre las respuestas utilizadas por la API se encuentran:

| Código | Significado |
|---|---|
| `200 OK` | Consulta o actualización correcta |
| `201 Created` | Recurso creado |
| `204 No Content` | Eliminación correcta |
| `400 Bad Request` | Datos incompletos o inválidos |
| `404 Not Found` | Recurso relacionado o ID inexistente |

Ejemplos:

- Comuna sin región: `400 Bad Request`.
- Región inexistente al crear comuna: `404 Not Found`.
- Usuario sin comuna: `400 Bad Request`.
- Comuna inexistente al crear usuario: `404 Not Found`.
- Usuario inexistente: `404 Not Found`.

---

## 17. Seguridad

Las contraseñas de los usuarios se procesan utilizando:

```text
BCryptPasswordEncoder
```

Esto evita almacenar contraseñas en texto plano.

Las credenciales, tokens y secretos utilizados en ambientes locales o cloud no deben incluirse directamente en el código fuente ni almacenarse en GitHub.

> La configuración exacta de autenticación y autorización debe mantenerse sincronizada con la implementación vigente de `SecurityConfig`. Este README no asume la existencia de un flujo JWT completo sin verificar previamente dicha configuración.

---

## 18. Integración con EventPass

El microservicio de Usuarios forma parte de la arquitectura general:

```text
EventPass
│
├── Autenticación y Usuarios :8081
├── Eventos                  :8082
├── Órdenes                  :8083
└── Tickets                  :8084
```

Durante el desarrollo local, los servicios pueden levantarse conjuntamente mediante Docker Compose.

Cada microservicio dispone de su propia persistencia para reducir el acoplamiento entre componentes.

---

## 19. Docker

El repositorio incluye un `Dockerfile` para generar la imagen del microservicio.

Construcción:

```bash
docker build -t eventpass-usuarios:1.0 .
```

El servicio puede utilizarse posteriormente desde el `docker-compose.yml` general de EventPass.

Para comprobar la ejecución:

```bash
docker ps
```

El contenedor debería exponer:

```text
0.0.0.0:8081->8081/tcp
```

---

## 20. Pruebas y empaquetado

Ejecutar las pruebas:

```cmd
mvnw.cmd test
```

Compilar y empaquetar:

```cmd
mvnw.cmd clean package
```

Comprobar el JAR generado:

```cmd
dir target\*.jar
```

---

## 21. Repositorios relacionados

EventPass está dividido en distintos repositorios:

- Microservicio de Autenticación y Usuarios.
- Microservicio de Eventos.
- Microservicio de Órdenes.
- Microservicio de Tickets.
- Repositorio de infraestructura, Docker Compose y función serverless.

---

## Proyecto académico

**Proyecto:** EventPass  
**Microservicio:** Autenticación y Usuarios  
**Asignatura:** Java: Diseño y Construcción de Soluciones Nativas en Nube — JVY0101
