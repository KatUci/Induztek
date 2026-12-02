# Induztek Protocolos

Aplicación Android para registrar **pruebas eléctricas en terreno** (resistencia de aislación, resistencia de devanados y relación de transformación) sobre equipos como transformadores, celdas y cables de media tensión. El técnico registra el equipo, ingresa las mediciones, toma una foto de la placa y la app genera el **protocolo en PDF**, comparando cada medición con la prueba anterior del mismo equipo. Los protocolos se sincronizan con un **microservicio propio en Spring Boot**.

Proyecto de la asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles** (Evaluación Parcial 4). Los datos de clientes y equipos son ficticios.

## Integrantes

**Grupo 10 - A**

- Uciell Charlot Madrid Bermúdez
- Katalina Alejandra Mora Quiñones

## Funcionalidades

| Pantalla | Qué hace |
|---|---|
| Login | Ingreso con correo y contraseña, validación por campo y mensaje de credenciales incorrectas |
| Equipos | Lista de equipos con buscador por código o cliente |
| Nuevo / editar equipo | Formulario con campos obligatorios validados (código, tipo, cliente, instalación) |
| Ficha del equipo | Datos del equipo, historial de pruebas, editar y eliminar |
| Nueva prueba | Mediciones AT–tierra, BT–tierra y AT–BT con validación, comparación con la prueba anterior y alerta si el valor bajó |
| Cámara | Foto de la placa con CameraX (flash y cambio de cámara) |
| Protocolo | Resumen de la prueba y PDF generado en el teléfono para ver o compartir |
| Protocolos | Lista de protocolos guardados en el teléfono |
| Sincronizar | Sube los protocolos al microservicio y permite **editar** y **borrar** los que están en el servidor (CRUD completo) |
| Equipo | Perfiles de GitHub del equipo de desarrollo (API externa) |

**Otros requisitos cubiertos**

- **Formularios validados:** cada campo marca el error en rojo, con ícono y mensaje. Las validaciones están en los ViewModel.
- **Animaciones:** mensajes de error animados, borde que cambia de color cuando una medición bajó y botón Guardar → Guardando… → Guardado.
- **Persistencia local:** Room (`induztek.db`) con las tablas `equipos` y `pruebas` relacionadas por clave foránea.
- **Recursos nativos:** cámara (CameraX) con permiso en tiempo de ejecución, vibración y generación de PDF con FileProvider.
- **Diseño adaptable:** barra inferior en celular y riel lateral en tablet (WindowSizeClass).

## Endpoints utilizados

### Microservicio propio (Spring Boot + MySQL)

Código en la carpeta [`microservicio/`](microservicio). La app lo consume con **Retrofit** (`data/remote/PruebaApiService.kt`).

Base: `http://localhost:8080` (desde el emulador: `http://10.0.2.2:8080`)

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `/api/v1/pruebas` | Lista de protocolos en el servidor (pantalla Sincronizar) |
| POST | `/api/v1/pruebas` | Sube los protocolos pendientes (botón "Sincronizar ahora") |
| PUT | `/api/v1/pruebas/{id}` | Cambia el resultado y las observaciones (botón "Editar") |
| DELETE | `/api/v1/pruebas/{id}` | Borra un protocolo del servidor (botón "Borrar") |

### API externa (GitHub)

La app la consume con **Retrofit** (`data/github/GithubApiService.kt`), separada del microservicio.

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `https://api.github.com/users/{usuario}` | Foto, nombre, repositorios y seguidores de cada integrante (pantalla Equipo) |

## Arquitectura

```
app/src/main/java/cl/duoc/induztek/
├── data/          Model: entidades Room, DAO, AppDatabase y repositorios
│   ├── remote/       Retrofit del microservicio
│   └── github/       Retrofit de la API de GitHub
├── ui/            ViewModel y estados de formulario (MVVM)
│   ├── navigation/   NavHost y rutas
│   └── screen/       Pantallas en Jetpack Compose
└── util/          PDF, imágenes y vibración

microservicio/src/main/java/cl/duoc/pruebas/
├── model/         Entidad Prueba (tabla "pruebas")
├── repository/    JpaRepository
├── service/       Lógica del CRUD
└── controller/    Endpoints REST
```

## Tecnologías

**App:** Kotlin · Jetpack Compose · Material 3 · Navigation Compose · Room · CameraX · Retrofit · Coil · ViewModel + StateFlow

**Microservicio:** Java 21 · Spring Boot · Spring Web · Spring Data JPA · MySQL

**Pruebas:** JUnit · MockK · kotlinx-coroutines-test

## Pasos para ejecutar

### 1. Microservicio

1. Tener **MySQL** corriendo en el puerto 3306 (la base `induztek_pruebas` se crea sola).
2. En una terminal, dentro de la carpeta `microservicio`:
   ```powershell
   $env:DB_PASSWORD="clave_de_mysql"
   .\mvnw.cmd spring-boot:run
   ```
3. Queda escuchando en `http://localhost:8080`.

### 2. App móvil

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/KatUci/Induztek.git
   ```
2. Abrir la carpeta `Induztek` en **Android Studio** (File → Open) y esperar el **Gradle sync**.
3. Elegir un emulador (Android 8.0 o superior) y presionar **Run ▶**.
4. Ingresar con el usuario de prueba: `tecnico1@induztek.test` / `1234`.
5. Para probar el microservicio: crear una prueba y en **Sincronizar** tocar "Sincronizar ahora".

### 3. Pruebas unitarias

- App: en Android Studio, clic derecho en `app/src/test` → **Run 'Tests'**.
  - `LoginViewModelTest`: el login con datos correctos guarda al técnico.
  - `EquipoRepositoryTest`: el Repository limpia los datos antes de guardar (DAO falso con MockK).
  - `EquipoRepositoryValidacionTest`: validaciones al agregar, actualizar y eliminar equipos.
  - `PruebaRepositoryTest`: sincronización con el microservicio (POST, GET, PUT, DELETE con la API falsa), conversión a JSON (`aDto`) y validaciones al guardar una prueba.
  - `PruebaViewModelSyncTest`: mensajes de la sincronización, con y sin servidor.
  - `GithubViewModelTest`: carga de perfiles de la API externa y manejo del error sin internet.
  - `ValidacionesTest`: errores por campo del login y lectura de mediciones con coma o punto.
  - En total: **32 pruebas** en ViewModel y Repository (JUnit + MockK + coroutines-test).
- Microservicio: `.\mvnw.cmd test` dentro de `microservicio` (`PruebaServiceTest` con Mockito).

## APK firmado

- APK firmado: [`apk/Induztek-release.apk`](apk/Induztek-release.apk)
- Llave: [`app/induztek.jks`](app/induztek.jks) (alias `induztek`)
- Configuración: `signingConfigs` en [`app/build.gradle.kts`](app/build.gradle.kts). Las contraseñas se leen de `keystore.properties`, que no se sube al repositorio.

![APK firmado y llave .jks](docs/capturas/apk-firmado.png)

## Pruebas del microservicio en Postman

![GET lista de pruebas](docs/capturas/postman-get.png)
![POST crear prueba](docs/capturas/postman-post.png)
![PUT modificar prueba](docs/capturas/postman-put.png)
![DELETE borrar prueba](docs/capturas/postman-delete.png)

## Planificación (Trello)

Tablero público: https://trello.com/b/fC6V6ZRv

Cada tarjeta indica la integrante responsable. Listas: **Por hacer**, **En progreso** y **Hecho**.

![Tablero de Trello](docs/capturas/trello.png)
![Tablero de Trello, lista Hecho (continuación)](docs/capturas/trello-2.png)
![Tablero de Trello, lista Hecho (final)](docs/capturas/trello-3.png)
