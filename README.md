# Master Martini - Centro Técnico Gastronómico

App Android con recetas, videos, cursos y eventos para panaderías, pastelerías, heladerías y restaurantes. Todo lo que muestra la app viene de una API REST propia hecha con Spring Boot y MySQL.

Proyecto semestral de **Desarrollo de Aplicaciones Móviles (DSY1105)**, Duoc UC, 2026. Versión 1.0.

## El caso

Master Martini Chile comercializa insumos para alimentos y comparte videos técnicos y recetas con sus clientes. Hoy esos videos se mandan por WhatsApp o se suben a YouTube, así que se pierden entre los mensajes y cuesta enterarse de los cursos y eventos. Además, muchos clientes son emprendedores mayores de 50 años que no se manejan tanto con la tecnología.

La app junta todo en un solo lugar: los clientes encuentran videos por categoría, siguen cursos, se inscriben a eventos y pueden agrandar la letra o subir el contraste. El equipo de marketing administra el contenido desde la misma app, sin tocar código.

## Integrantes

- Paula Barjacoba
- Sofia Vega

## Funcionalidades

- Ingreso y registro con validación de formularios (en el celular y en el servidor)
- Perfil de negocio y perfil de usuario con foto desde la galería
- Inicio con buscador y filtros por categoría, adaptado a celular, tablet y pantalla girada
- Detalle de video con reproductor de YouTube
- Mis guardados con filtros y notas personales, guardados en la cuenta
- Cursos con módulos y progreso según los videos vistos
- Eventos con inscripción, cupos y contacto por WhatsApp
- Recordatorio de videos con notificaciones
- Accesibilidad: tamaño de texto, alto contraste y negrita
- Administración (solo cuentas ADMIN): agregar, editar y borrar videos, cursos y eventos, ver inscritos y cambiar el rol de las cuentas

## Recursos nativos

| Recurso        | Para qué se usa                                                                                                                                                                                           |
| -------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Galería        | Elegir la foto de perfil (`GetContent`, no necesita permiso)                                                                                                                                              |
| Notificaciones | Botón "Recordarme ver este video": a los 30 segundos llega un aviso, aunque la app esté cerrada (`AlarmManager` y `NotificationCompat`; en Android 13 o superior se pide el permiso `POST_NOTIFICATIONS`) |
| WhatsApp       | Botones "Contactar por WhatsApp" en Eventos y "Consultar" en el detalle de un video (abren `wa.me` con un `Intent`)                                                                                       |
| YouTube        | Reproductor dentro del detalle y botón "Abrir en YouTube"                                                                                                                                                 |
| Internet       | Pedir los datos a la API y cargar videos y miniaturas                                                                                                                                                     |

## Tecnologías

**App Android**

- Kotlin y Jetpack Compose (Material 3)
- Arquitectura MVVM con StateFlow
- Navigation Compose
- Retrofit y Gson para consumir la API
- DataStore para la sesión y los ajustes de accesibilidad
- Coil para las imágenes

**API (carpeta `backend/`)**

- Spring Boot 3.5 con Kotlin
- Spring Data JPA y MySQL (Laragon)
- Flyway para crear las tablas y los datos iniciales
- Bean Validation para revisar los datos que llegan
- Swagger (springdoc) para documentar y probar los endpoints
- Kotest y MockK para las pruebas unitarias

## Arquitectura

```text
App Android                                   API Spring Boot                     Base de datos
Pantalla → ViewModel → Repository → Retrofit  →  Controller → Service → Repository  →  MySQL
```

- **Pantalla (Compose):** muestra el estado y avisa lo que hace el usuario.
- **ViewModel:** guarda el estado de la pantalla, valida los formularios y llama al repositorio.
- **Repository:** pide los datos a la API con Retrofit (`ApiService`).
- **Controller:** recibe la petición HTTP y valida los datos.
- **Service:** aplica las reglas (ej: no inscribirse dos veces, cupos, que quede al menos un admin).
- **Repository JPA:** lee y guarda en MySQL.

Si la API responde con un error, la app muestra su mensaje (ej: "Ya existe una cuenta con ese correo"). Si el servidor no responde, la app no muestra datos: cada pantalla los pide de nuevo al abrirse y, si no hay respuesta, muestra un aviso con el botón Reintentar.

En el celular solo se guarda con DataStore la sesión (id, nombre, correo y rol), la foto de perfil y los ajustes de accesibilidad.

## Estructura del proyecto

**App:** `app/src/main/java/com/example/app_gruposopa/`

```text
app_gruposopa/
├── data/
│   ├── local/db/        # DataStore: sesión, foto y accesibilidad
│   ├── remote/          # Retrofit: ApiService, RetrofitInstance, DTO y errores de la API
│   └── repository/      # Contenidos, eventos, usuarios y administración
├── domain/
│   ├── model/           # Modelos de la app y estado de carga
│   └── usecase/         # Filtro de contenidos
├── navigation/          # Rutas, pantallas y eventos de navegación
├── notificaciones/      # Recordatorios de videos
├── ui/
│   ├── components/      # Barra inferior, menú lateral, íconos de validación, carga y error
│   ├── layouts/         # Diseños de Inicio según el tamaño de pantalla
│   ├── screens/         # Pantallas de la app
│   ├── theme/           # Colores, tipografía y tema
│   ├── utils/           # Cálculo del tamaño de pantalla
│   └── viewmodels/      # Estado y validación de cada pantalla
├── MainActivity.kt      # Punto de entrada de la interfaz
└── MasterMartiniApp.kt  # Carga el catálogo e inicia las notificaciones
```

**API:** `backend/src/main/kotlin/cl/mastermartini/api/`

```text
api/
├── config/          # Swagger
├── controller/      # Endpoints REST
├── dto/             # Datos que entran y salen, con sus validaciones
├── exception/       # Errores y respuestas de error en JSON
├── model/           # Entidades (tablas)
├── repository/      # Consultas a MySQL
└── service/         # Reglas de negocio
```

Las tablas y los datos iniciales están en `backend/src/main/resources/db/migration/` (V1 a V4).

## Endpoints principales

Todos parten con `/api/v1`. La lista completa, con ejemplos, está en Swagger.

| Recurso            | Endpoints                                                                                                                                                |
| ------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Videos             | `GET /videos`, `GET /videos/{id}`, `POST /videos`, `PUT /videos/{id}`, `DELETE /videos/{id}`                                                             |
| Cursos             | `GET /cursos`, `GET /cursos/{id}`, `POST /cursos`, `PUT /cursos/{id}`, `DELETE /cursos/{id}`                                                             |
| Eventos            | `GET /eventos`, `GET /eventos/{id}`, `POST /eventos`, `PUT /eventos/{id}`, `DELETE /eventos/{id}`, `GET /eventos/{id}/inscripciones`                     |
| Usuarios           | `POST /usuarios`, `POST /usuarios/login`, `GET /usuarios`, `GET /usuarios/{id}`, `PUT /usuarios/{id}`, `PUT /usuarios/{id}/rol`, `DELETE /usuarios/{id}` |
| Inscripciones      | `POST /inscripciones`, `DELETE /inscripciones/{id}`, `GET /usuarios/{id}/inscripciones`                                                                  |
| Guardados y vistos | `GET/POST /usuarios/{id}/guardados`, `PUT/DELETE /usuarios/{id}/guardados/{videoId}`, `GET/POST /usuarios/{id}/vistos`                                   |
| Listas             | `GET /categorias`, `GET /opciones-negocio`                                                                                                               |

## Flujo de la app

```text
Bienvenida → Ingreso o registro → Perfil de negocio (solo cuentas nuevas) → Inicio
```

Desde Inicio se llega a:

- **Barra inferior:** Inicio, Cursos, Eventos y Perfil
- **Un video:** Detalle, donde se puede guardar, escribir una nota o pedir un recordatorio
- **Menú lateral:** Mis guardados, Seguir viendo, Accesibilidad, asesoría, Sobre Master Martini y, si la cuenta es ADMIN, Administración

## Cómo ejecutar

Requisitos: Android Studio, JDK 21, Laragon (MySQL) y un emulador o celular con Android 7.0 o superior. Se necesita internet para los videos y las miniaturas.

### 1. Base de datos

Abrir Laragon y presionar **Start All**. La API usa el usuario `root` sin clave. La base `master_martini` se crea sola la primera vez que parte la API, con todas sus tablas y datos.

### 2. API

Desde la carpeta `backend/`:

```bash
./gradlew bootRun
```

En Windows con PowerShell es `.\gradlew bootRun`. También se puede abrir `backend/` en IntelliJ y ejecutar `MasterMartiniApiApplication`.

La API queda en `http://localhost:8080`. Swagger está en `http://localhost:8080/swagger-ui.html`.

### 3. App

1. Clonar el repositorio:
   
   ```bash
   git clone https://github.com/SoVegaM/Proyecto_Semestral_SoPa.git
   ```

2. Abrir la carpeta del proyecto en Android Studio y esperar a que termine la sincronización de Gradle.

3. Si Gradle falla por la versión de Java, elegir JDK 21 en **Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK**.

4. Elegir el emulador y presionar **Run**.

La app busca la API en `http://10.0.2.2:8080/`, que en el emulador es el `localhost` del computador. Para usar un celular físico, cambiar `API_URL` en `app/build.gradle.kts` por la IP del computador en la red (ej: `http://192.168.1.10:8080/`).

### Cuenta de administrador

La base parte con una cuenta ADMIN de prueba:

- Correo: `admin@ejemplo.cl`
- Contraseña: `admin123`

Las cuentas que se crean desde la app son CLIENTE. Un admin puede cambiarlas a ADMIN desde Administración > Usuarios.

Los endpoints de administración (agregar, editar y borrar videos, cursos y eventos, ver inscritos y manejar usuarios) piden el encabezado `X-Usuario-Id` con el id de una cuenta ADMIN. La app lo manda sola en cada pedido. Sin ese encabezado el servidor responde 401, y con una cuenta CLIENTE responde 403. Para probarlos en Swagger se escribe `1` (la cuenta admin) en el campo `X-Usuario-Id`.

## APK firmado

El APK de la versión final se genera en Android Studio con **Build > Generate Signed App Bundle or APK > APK**, usando la llave del equipo (`.jks`, alias `master-martini`) y la variante **release**. Queda en `app/release/app-release.apk`.

## Pruebas

Todas usan Kotest y MockK, que reemplaza la base de datos o la API por datos de prueba. Así cada prueba revisa una sola regla, sin depender del servidor.

### API (31 pruebas)

Desde `backend/`:

```bash
./gradlew test
```

| Archivo                  | Qué revisa                                                                                                                                                   |
| ------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `UsuarioServiceTest`     | Registro (correo en minúscula, correo repetido, nombre corto), ingreso con datos malos, perfil de negocio y que siempre quede al menos un admin              |
| `InscripcionServiceTest` | Inscribirse con cupos, no inscribirse dos veces, sin cupos o en un evento que ya pasó, y el bloqueo del evento para que dos personas no tomen el último cupo |
| `EventoServiceTest`      | Fechas pasadas al crear y editar, y no bajar los cupos por debajo de los inscritos                                                                           |
| `VideoServiceTest`       | Listado y filtros, categoría que no existe, duración 0:00, búsqueda con `%` y no borrar el único video de un curso                                           |
| `PermisoServiceTest`     | Que una cuenta ADMIN pase, que una CLIENTE reciba 403 y que sin cuenta o sin encabezado responda 401                                                         |

### App

Pruebas unitarias, desde la carpeta del proyecto:

```bash
./gradlew :app:testDebugUnitTest
```

- `EventosRepositoryTest`: los eventos que llegan de la API se convierten bien al modelo de la app.
- `HomeViewModelTest`: el filtro por categoría de Inicio muestra solo los videos de esa categoría.

Prueba de pantalla (Compose UI Test), con el emulador abierto:

```bash
./gradlew :app:connectedDebugAndroidTest
```

- `EventosScreenTest`: con un ViewModel de prueba, la pantalla de Eventos muestra cada evento con sus cupos.

En Android Studio también se pueden correr con clic derecho en `app/src/test` o `app/src/androidTest` > **Run Tests**.
