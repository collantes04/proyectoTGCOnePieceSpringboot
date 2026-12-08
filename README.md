# API de gestión de una colección de cartas del TGC de One Piece

API REST desarrollada con **Spring Boot** para gestionar colecciones de cartas del juego de cartas coleccionables (TCG) de One Piece. Los usuarios se registran, inician sesión y construyen sus propias colecciones. Los administradores mantienen el catálogo de cartas y sets.

La autenticación y la autorización se basan en **JWT**, que viaja en una cookie. Este proyecto se hizo para la asignatura Desarrollo en entorno servidor de 2º DAW.

## Índice

1. [Tecnologías](#tecnologías)
2. [Puesta en marcha](#puesta-en-marcha)
3. [Modelo de datos](#modelo-de-datos)
4. [Roles](#roles)
5. [Autenticación](#autenticación)
6. [Permisos por ruta](#permisos-por-ruta)
7. [Endpoints](#endpoints)
8. [Códigos de respuesta](#códigos-de-respuesta)
9. [Mejoras futuras](#mejoras-futuras)

---

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje |
| Spring Boot 4.2.0 | Framework base |
| Spring Web MVC | API REST |
| Spring Data JPA (Hibernate) | Persistencia |
| Spring Security | Autenticación y autorización |
| JJWT 0.13.0 | Creación y validación de JWT |
| Hibernate Validator | Validación de datos |
| PostgreSQL | Base de datos |
| Lombok | Reducción de código repetitivo |
| Maven | Gestión del proyecto |

---

## Puesta en marcha

### 1. Base de datos

Crea una base de datos PostgreSQL llamada `optgcspring`.

### 2. Configuración

Edita `src/main/resources/application.properties`:

```properties
spring.application.name=proyecto
spring.datasource.url=jdbc:postgresql://localhost:5432/optgcspring
spring.datasource.username=TU_USUARIO
spring.datasource.password=TU_CONTRASEÑA
spring.jpa.hibernate.ddl-auto=update
```

Con `ddl-auto=update`, Hibernate crea y actualiza las tablas automáticamente al arrancar.

### 3. Arranque

```bash
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

### 4. Crear un administrador

Al registrarse, todos los usuarios reciben el rol `user`. Para crear un administrador hay que cambiar su rol directamente en la base de datos:

```sql
UPDATE usuario SET roles = 'admin' WHERE email = 'admin@correo.com';
```

---

## Modelo de datos

```mermaid
erDiagram
    USUARIO ||--o{ COLECCION : "tiene"
    COLECCION ||--o{ CARTA_COLECCION : "contiene"
    CARTA ||--o{ CARTA_COLECCION : "aparece en"
    SETC ||--o{ CARTA : "agrupa"
```

| Entidad | Atributos | Descripción |
|---|---|---|
| **Usuario** | `id`, `nombre`, `email` (único), `password`, `roles` | Persona que usa la API. La contraseña se guarda cifrada con BCrypt. |
| **Setc** | `setId`, `nombreSet` (único) | Set o expansión del juego (por ejemplo, OP01). |
| **Carta** | `cartaId`, `nombreCarta`, `atributo`, `color`, `tipoCarta`, `subtipo`, `setId` | Carta del catálogo. Pertenece a un set. |
| **Coleccion** | `idColeccion`, `nombreColeccion`, `idUsuario` | Colección de un usuario. |
| **CartaColeccion** | `idCC`, `idColeccion`, `cartaId`, `cantidad` | Tabla intermedia entre colecciones y cartas. Guarda cuántas copias de cada carta hay en una colección. |

### Relaciones

- **Usuario → Colección:** uno a muchos. Un usuario puede tener varias colecciones.
- **Set → Carta:** uno a muchos. Un set contiene muchas cartas.
- **Colección ↔ Carta:** muchos a muchos, a través de `CartaColeccion`, que además guarda la `cantidad` de copias.

### Borrado en cascada

| Al borrar... | Se borra también... |
|---|---|
| Un **set** | Todas sus cartas |
| Una **colección** | Sus registros en `CartaColeccion` |

Una **carta** que esté en alguna colección, y un **usuario** con colecciones, no tienen borrado en cascada configurado.

### Validaciones

- `email`: obligatorio, con formato de correo válido y único.
- `nombre`: obligatorio.
- `password`: entre 8 y 64 caracteres.

---

## Roles

| Rol | Qué puede hacer |
|---|---|
| **user** | Gestiona sus colecciones: crear una colección y añadir cartas, tanto singulares como repetidas. Consulta el catálogo de cartas y sets. |
| **admin** | Gestiona el catálogo: crea y borra cartas y sets. También puede usar los endpoints de los usuarios. |

---

## Autenticación

1. El usuario se registra en `POST /api/auth/registro`.
2. Inicia sesión en `POST /api/auth/login`. La respuesta incluye una cookie `authTok` con el JWT.
3. En las siguientes peticiones, la cookie `authTok` identifica al usuario.
4. Para cerrar sesión, `POST /api/auth/logout` elimina la cookie.

**Características de la cookie y del token:**

- Nombre de la cookie: `authTok`
- `SameSite=Strict` y ruta `/`
- Duración: 24 horas (86 400 s)
- El JWT lleva el email del usuario y su rol, y caduca a las 24 horas.
- La API es *stateless*: no guarda sesiones en el servidor.

### Cómo hacer peticiones

Si usas un navegador, la cookie se envía automáticamente. Si usas Postman, Insomnia o `curl`, añade la cabecera `Cookie` con el valor del token que te devolvió el login:

```
Cookie: authTok=JWT_VALUE
```

![alt text](image.png)

Ejemplo con `curl`:

```bash
# Login (guarda la cookie en un fichero)
curl -c cookies.txt -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@correo.com","password":"12345678"}'

# Petición autenticada (usa la cookie guardada)
curl -b cookies.txt http://localhost:8080/api/cartas
```

---

## Permisos por ruta

| Ruta | Acceso |
|---|---|
| `/api/auth/**` | Público |
| `/api/admin/**` | Solo `admin` |
| `/api/view/**` | Solo `admin` |
| `/api/colecciones/**` | `user` o `admin` |
| `/api/cartas/**` | `user` o `admin` |
| `/api/sets/**` | `user` o `admin` |
| Cualquier otra ruta (por ejemplo `/api/set/getcartaset/{setId}`) | Usuarios autenticados |

---

## Endpoints

### Autenticación

#### `POST /api/auth/registro`

Registra un usuario nuevo con el rol `user`.

**Body:**
```json
{
  "nombre": "Luffy",
  "email": "luffy@correo.com",
  "password": "mugiwara123"
}
```

**Respuestas:**
- `200 OK`: `Usuario registrado correctamente`
- `400 Bad Request`: el email ya existe o los datos no son válidos (mensaje con el motivo).

#### `POST /api/auth/login`

Inicia sesión y devuelve la cookie `authTok` en la cabecera `Set-Cookie`.

**Body:**
```json
{
  "email": "luffy@correo.com",
  "password": "mugiwara123"
}
```

**Respuestas:**
- `200 OK`: login correcto, con la cookie `authTok`.
- `401 Unauthorized`: usuario no encontrado o contraseña incorrecta.

#### `POST /api/auth/logout`

Elimina la cookie `authTok`. No requiere estar autenticado.

---

### Cartas

#### `GET /api/cartas`

Devuelve todas las cartas del catálogo.

**Acceso:** `user`, `admin`

#### `GET /api/cartas/{idCarta}`

Devuelve una carta por su identificador.

**Acceso:** `user`, `admin`

```
GET /api/cartas/OP01-001
```

#### `GET /api/cartas/verporcolor?color={color}`

Filtra las cartas por color.

**Acceso:** `user`, `admin`

```
GET /api/cartas/verporcolor?color=Rojo
```

#### `POST /api/admin/crearcarta`

Crea una carta nueva en el catálogo.

**Acceso:** solo `admin`

**Body:**
```json
{
  "cartaId": "OP01-001",
  "nombreCarta": "Roronoa Zoro",
  "atributo": "Slash",
  "color": "Rojo",
  "tipoCarta": "Leader",
  "subtipo": "Straw Hat Crew",
  "setId": { "setId": "OP01" }
}
```

**Respuesta:** `200 OK`: `Carta creada con exito`

#### `DELETE /api/admin/borrarCarta/{idCarta}`

Borra una carta del catálogo.

**Acceso:** solo `admin`

```
DELETE /api/admin/borrarCarta/OP01-001
```

**Respuesta:** `200 OK` con `true` si se borró o `false` si no.

---

### Sets

#### `GET /api/sets`

Devuelve todos los sets.

**Acceso:** `user`, `admin`

#### `GET /api/set/getcartaset/{setId}`

Devuelve un set con todas sus cartas.

**Acceso:** cualquier usuario autenticado

```
GET /api/set/getcartaset/OP01
```

**Respuesta:**
```json
{
  "setId": "OP01",
  "nombreSet": "Romance Dawn",
  "cartasSet": [ { "cartaId": "OP01-001", "nombreCarta": "Roronoa Zoro" } ]
}
```

#### `POST /api/admin/crearset`

Crea un set nuevo.

**Acceso:** solo `admin`

**Body:**
```json
{
  "setId": "OP01",
  "nombreSet": "Romance Dawn"
}
```

**Respuesta:** `200 OK`: `Set de cartas creado con exito`

#### `DELETE /api/admin/borrarSet/{idSet}`

Borra un set del catálogo.

**Acceso:** solo `admin`

```
DELETE /api/admin/borrarSet/OP01
```

**Respuesta:** `200 OK` con `true` si se borró o `false` si no.

---

### Colecciones

El usuario se identifica con la cookie `authTok`, por lo que no hace falta enviar su id.

#### `POST /api/colecciones/crear/{nombre}`

Crea una colección con ese nombre para el usuario autenticado.

**Acceso:** `user`, `admin`

```
POST /api/colecciones/crear/MiColeccion
```

**Respuesta:** `true` si se creó, `false` si no.

#### `POST /api/colecciones/addCarta`

Añade una carta a una colección. Si la carta ya estaba en la colección, aumenta su `cantidad`. Así se pueden tener cartas repetidas.

**Acceso:** `user`, `admin`

**Body:**
```json
{
  "nombreCol": "MiColeccion",
  "cartaId": "OP01-001"
}
```

**Respuesta:** `true` si se añadió, `false` si no.

#### `GET /api/colecciones/vercoleccion/{nombre}`

Devuelve una colección con sus cartas.

**Acceso:** `user`, `admin`

```
GET /api/colecciones/vercoleccion/MiColeccion
```

**Respuesta:**
```json
{
  "idUsuario": 1,
  "nombreColeccion": "MiColeccion",
  "cartas": [ { "cartaId": "OP01-001", "nombreCarta": "Roronoa Zoro" } ]
}
```

---

## Códigos de respuesta

| Código | Significado |
|---|---|
| `200 OK` | Operación correcta |
| `400 Bad Request` | Datos inválidos o email ya registrado |
| `401 Unauthorized` | Credenciales incorrectas o petición sin autenticar |
| `403 Forbidden` | El usuario no tiene el rol necesario para esa ruta |

---

## Mejoras futuras

- Endpoints para actualizar (`PUT`) cartas, sets y colecciones, y para borrar colecciones.
- Quitar cartas de una colección.
- Borrado en cascada de cartas en colecciones y de colecciones de un usuario.
- Paginación y ordenamiento en los listados.
- Validaciones en todas las entidades y manejo de excepciones global.
- Renovación del JWT (refresh token).
