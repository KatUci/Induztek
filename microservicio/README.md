# Microservicio de pruebas (Spring Boot)

Microservicio que guarda en **MySQL** los protocolos de pruebas eléctricas que envía la app Induztek. La app lo usa desde la pantalla **Sincronizar** con Retrofit.

## Tecnologías

Java 21 · Spring Boot · Spring Web · Spring Data JPA · MySQL · JUnit 5 + Mockito

## Estructura (Controller → Service → Repository)

```
src/main/java/cl/duoc/pruebas/
├── model/Prueba.java                 Entidad JPA (tabla "pruebas")
├── repository/PruebaRepository.java  JpaRepository: acceso a MySQL
├── service/PruebaService.java        Lógica del CRUD
└── controller/PruebaController.java  Endpoints REST
```

## Endpoints

Base: `http://localhost:8080/api/v1/pruebas`

| Método | Ruta | Qué hace | Respuesta |
|---|---|---|---|
| GET | `/api/v1/pruebas` | Lista todas las pruebas | 200 |
| GET | `/api/v1/pruebas/{id}` | Una prueba por id | 200 o 404 |
| POST | `/api/v1/pruebas` | Crea una prueba y la devuelve con su id | 201 |
| PUT | `/api/v1/pruebas/{id}` | Modifica una prueba y la devuelve | 200 o 404 |
| DELETE | `/api/v1/pruebas/{id}` | Borra una prueba | 204 o 404 |

Ejemplo de JSON (POST y PUT):

```json
{
  "equipoCodigo": "TR-001",
  "tipoPrueba": "Resistencia de aislación",
  "fecha": 1764633600000,
  "atTierra": 1500.0,
  "btTierra": 1200.0,
  "atBt": 1800.0,
  "resultado": "Aprobado",
  "observaciones": null,
  "tecnico": "tecnico1"
}
```

## Pasos para ejecutar

1. Tener **MySQL** corriendo en el puerto 3306. La base `induztek_pruebas` y la tabla `pruebas` se crean solas.
2. En una terminal, dentro de la carpeta `microservicio`, indicar la clave de MySQL y levantar el servicio:
   ```powershell
   $env:DB_PASSWORD="tu_clave_de_mysql"
   .\mvnw.cmd spring-boot:run
   ```
3. Queda escuchando en `http://localhost:8080`. Desde el emulador, la app lo llama con `http://10.0.2.2:8080`.

## Pruebas unitarias

```powershell
.\mvnw.cmd test
```

`PruebaServiceTest` prueba el Service con un repository falso (Mockito), así que no necesita MySQL.
