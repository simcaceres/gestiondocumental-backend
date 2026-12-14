# Gestión Documental — Backend REST (Spring Boot)

Backend REST de demostración para el módulo **Gestión Documental RR.HH.** de la app
Android **`limpio_model`**. Expone el contrato `GET /documentos` (y variantes) que
consume la pantalla *Documentos en línea* (`DocumentosRemotosScreen`) mediante
Retrofit, además de `GET /documentos/{id}` y `POST /documentos`.

Es una **demo académica**: usa una base de datos **H2 en memoria**, sin
autenticación, con datos semilla que replican el mock del frontend
(`tools/mock_api/documentos.json`). No está pensado para producción (ver
[Seguridad y alcance](#seguridad-y-alcance)).

| Dato | Valor |
|---|---|
| Lenguaje / runtime | Java 21 |
| Framework | Spring Boot 4.2.0 (Web MVC + Data JPA + Validation) |
| Base de datos | H2 en memoria (`jdbc:h2:mem:gestiondb`) |
| Puerto | `8000` (`server.port=8000`) |
| Build | Maven Wrapper incluido (`mvnw` / `mvnw.cmd`) |
| Artefacto | `gestiondocumental-backend-0.0.1-SNAPSHOT.jar` |
| Clase principal | `com.limpio_moviles.gestiondocumental_backend.GestiondocumentalBackendApplication` |

---

## Índice

1. [Requisitos](#requisitos)
2. [Cómo ejecutar](#cómo-ejecutar)
3. [Endpoints](#endpoints)
4. [Contrato JSON](#contrato-json)
5. [Datos semilla](#datos-semilla)
6. [Consola H2](#consola-h2)
7. [Conexión desde Android](#conexión-desde-android)
8. [Troubleshooting](#troubleshooting)
9. [Seguridad y alcance](#seguridad-y-alcance)
10. [Verificación realizada](#verificación-realizada)

---

## Requisitos

- **JDK 21** (`java -version` debe reportar 21).
- **Maven Wrapper incluido** en el repo (`./mvnw`), no hace falta instalar Maven.
- **No requiere base de datos externa**: se usa H2 en memoria y se crea sola al
  arrancar. No necesitas Docker, PostgreSQL ni MySQL (el `compose.yaml` del
  proyecto es del andamiaje de Spring Initializr y **no se usa** para este demo).
- Opcional: **IntelliJ IDEA** para abrir y ejecutar el proyecto con un clic.

---

## Cómo ejecutar

### Opción A — IntelliJ IDEA

1. Abrir la carpeta `/home/simon/Descargas/gestiondocumental-backend` como
   proyecto Maven (IntelliJ detecta el `pom.xml`).
2. Verificar que el SDK del proyecto sea **JDK 21**
   (*File → Project Structure → Project SDK*).
3. Ejecutar la clase
   `GestiondocumentalBackendApplication`
   (`src/main/java/com/limpio_moviles/gestiondocumental_backend/GestiondocumentalBackendApplication.java`)
   con el botón ▶️ (*Run*).
4. La app queda escuchando en **`http://localhost:8000`**.

### Opción B — Línea de comandos (Maven Wrapper)

Modo desarrollo (arranca el servidor directamente):

```bash
./mvnw spring-boot:run
```

O empaquetar y ejecutar el JAR:

```bash
./mvnw -DskipTests package
java -jar target/gestiondocumental-backend-0.0.1-SNAPSHOT.jar
```

> En Windows usar `mvnw.cmd` en lugar de `./mvnw`.

Para comprobar que responde:

```bash
curl -s http://localhost:8000/documentos
```

---

## Endpoints

| Método | Ruta | Descripción | Código éxito |
|---|---|---|---|
| `GET` | `/documentos` | Lista documentos. Admite filtros opcionales `usuarioId`, `estado`, `categoria`. | `200 OK` |
| `GET` | `/documentos/{id}` | Devuelve un documento por id. | `200 OK` / `404` si no existe |
| `POST` | `/documentos` | Crea un documento. | `201 Created` |

### Filtros de `GET /documentos`

Todos son opcionales y se pueden combinar en la query string, pero el backend
aplica **una sola prioridad**: **`usuarioId` > `estado` > `categoria`**. Es decir,
si envías más de uno, se usa el de mayor prioridad y se ignoran los demás.

| Orden | Parámetro | Tipo | Ejemplo |
|---|---|---|---|
| 1 (mayor) | `usuarioId` | `Long` | `/documentos?usuarioId=1` |
| 2 | `estado` | enum `EstadoDocumento` | `/documentos?estado=VIGENTE` |
| 3 (menor) | `categoria` | enum `CategoriaDocumento` | `/documentos?categoria=CONTRATO` |

Sin filtros devuelve todos: `/documentos`.

### Errores

El backend tiene un manejador global (`ManejadorErrores`) que responde siempre
con un cuerpo JSON `{"mensaje": "..."}`:

| Situación | Código | Cuerpo |
|---|---|---|
| `GET /documentos/{id}` con id inexistente | `404 Not Found` | `{"mensaje": "Documento no encontrado con id: 99"}` |
| `POST` con `titulo`/`propietario` vacío o `categoria` nula | `400 Bad Request` | `{"mensaje": "..."}` con el motivo |
| Enum inválido en query o body (p. ej. `?estado=INVALIDO`) | `400 Bad Request` | error de conversión de Spring |

Reglas de validación al crear (`documentoService.guardarDocumento`):

- `titulo` **obligatorio** y no vacío.
- `propietario` **obligatorio** y no vacío.
- `categoria` **obligatoria**.
- `estado` es opcional: si falta se asigna `PENDIENTE_REVISION`.
- `versionActual` es opcional: si falta o es `<= 0` se asigna `1`.
- `id` lo genera la base de datos (no lo envíes en el `POST`).

---

## Contrato JSON

Cada documento tiene **10 campos**, idénticos al contrato de la app Android
(`DocumentoDto`) y al mock `tools/mock_api/documentos.json`.

| Campo JSON | Tipo | ¿Obligatorio al crear? | Descripción | Ejemplo |
|---|---|---|---|---|
| `id` | `Long` | No (lo genera la BD) | Identificador del documento. | `1` |
| `usuarioId` | `Long` | Recomendado | Id del usuario propietario. | `1` |
| `propietario` | `String` | **Sí** | Nombre del dueño. | `"Ana Pérez"` |
| `categoria` | `String` (enum) | **Sí** | Categoría del dominio. | `"CONTRATO"` |
| `titulo` | `String` | **Sí** | Título visible. | `"Contrato de trabajo 2026"` |
| `estado` | `String` (enum) | No (default `PENDIENTE_REVISION`) | Estado del documento. | `"VIGENTE"` |
| `versionActual` | `Integer` | No (default `1`) | Versión vigente. | `1` |
| `fechaVencimiento` | `String` | No | Fecha ISO como texto o `null`. | `"2026-12-31"` |
| `dependencia` | `String` | Recomendado | Unidad organizacional. | `"Atención Primaria"` |
| `archivoNombre` | `String` | No | Nombre del archivo adjunto o `null`. | `"contrato_ana_perez_2026.pdf"` |

> Los campos marcados como "Recomendado" son `@Column(nullable = false)` en la
> entidad, pero la validación de servicio solo exige `titulo`, `propietario` y
> `categoria`. Para evitar un `500` por restricción de BD, envía siempre
> `usuarioId` y `dependencia`.

### Valores válidos de los enums

**`categoria`** (`CategoriaDocumento`):

```
CONTRATO, CERTIFICADO, PERMISO, LICENCIA_MEDICA, ANTECEDENTE_SENSIBLE, REPORTE
```

**`estado`** (`EstadoDocumento`):

```
VIGENTE, PENDIENTE_REVISION, APROBADO, RECHAZADO, ARCHIVADO
```

### Ejemplo de respuesta (un documento)

`GET http://localhost:8000/documentos/1` → `200 OK`

```json
{
  "id": 1,
  "usuarioId": 1,
  "propietario": "Ana Pérez",
  "categoria": "CONTRATO",
  "titulo": "Contrato de trabajo 2026",
  "estado": "VIGENTE",
  "versionActual": 1,
  "fechaVencimiento": "2026-12-31",
  "dependencia": "Atención Primaria",
  "archivoNombre": "contrato_ana_perez_2026.pdf"
}
```

### Ejemplo de `POST /documentos`

```bash
curl -i -X POST http://localhost:8000/documentos \
  -H "Content-Type: application/json" \
  -d '{
    "usuarioId": 2,
    "propietario": "Bruno Díaz",
    "categoria": "CERTIFICADO",
    "titulo": "Certificado de funciones",
    "estado": "PENDIENTE_REVISION",
    "versionActual": 1,
    "fechaVencimiento": null,
    "dependencia": "Atención Primaria",
    "archivoNombre": null
  }'
```

Respuesta: `201 Created` con el documento y su `id` asignado.

---

## Datos semilla

Al arrancar, `DatosIniciales` (`config/DatosIniciales.java`) carga **6 documentos**
que replican exactamente el mock del frontend (`tools/mock_api/documentos.json`).
La carga es **idempotente**: solo inserta si la tabla está vacía, por lo que un
reinicio dentro del mismo contexto no duplica registros. Como H2 es **en
memoria**, cada arranque parte de una base vacía y vuelve a sembrar los 6
documentos de ejemplo.

| id | usuarioId | propietario | categoria | titulo | estado | versionActual | dependencia |
|---|---|---|---|---|---|---|---|
| 1 | 1 | Ana Pérez | `CONTRATO` | Contrato de trabajo 2026 | `VIGENTE` | 1 | Atención Primaria |
| 2 | 1 | Ana Pérez | `LICENCIA_MEDICA` | Licencia médica marzo | `VIGENTE` | 1 | Atención Primaria |
| 3 | 2 | Bruno Díaz | `CERTIFICADO` | Certificado de antigüedad | `APROBADO` | 2 | Atención Primaria |
| 4 | 3 | Carla Soto | `PERMISO` | Solicitud de permiso administrativo | `PENDIENTE_REVISION` | 1 | Recursos Humanos |
| 5 | 1 | Ana Pérez | `ANTECEDENTE_SENSIBLE` | Antecedente personal reservado | `VIGENTE` | 1 | Atención Primaria |
| 6 | 7 | Gabriela Paz | `REPORTE` | Reporte de cumplimiento documental Q1 | `VIGENTE` | 1 | Hospital Base |

---

## Consola H2

La consola web de H2 está habilitada en `spring.h2.console.path=/h2-console`:

- URL: **http://localhost:8000/h2-console**
- JDBC URL: `jdbc:h2:mem:gestiondb`
- User: `sa`
- Password: *(vacío / sin password)*

> La consola está **abierta sin autenticación** y `spring.jpa.hibernate.ddl-auto=update`
> recrea el esquema al arrancar. Es solo para inspección local en el demo.

---

## Conexión desde Android

La app Android lee la URL base de `api.base.url` en `local.properties` (por
defecto `http://10.0.2.2:8000/`) y la expone en `BuildConfig.API_BASE_URL`.

### Emulador (configuración actual)

`10.0.2.2` es el equipo anfitrión visto desde el emulador Android:

```properties
api.base.url=http://10.0.2.2:8000/
```

Es el valor que se está usando hoy y con el que se verificó la integración.

### Dispositivo físico por Wi-Fi (HTTP)

1. Usar la **IP LAN del PC** que corre el backend, por ejemplo `192.168.1.10`.
2. Definir en `local.properties`:

   ```properties
   api.base.url=http://192.168.1.10:8000/
   ```

3. Agregar esa IP a `app/src/main/res/xml/network_security_config.xml` dentro del
   `domain-config` que permite cleartext (sin habilitar cleartext global):

   ```xml
   <domain-config cleartextTrafficPermitted="true">
       <domain includeSubdomains="false">10.0.2.2</domain>
       <domain includeSubdomains="false">192.168.1.10</domain> <!-- IP LAN del PC -->
       <domain includeSubdomains="false">localhost</domain>
       <domain includeSubdomains="false">127.0.0.1</domain>
   </domain-config>
   ```

### Dispositivo físico por USB (adb reverse)

```bash
adb reverse tcp:8000 tcp:8000
```

y en `local.properties`:

```properties
api.base.url=http://127.0.0.1:8000/
```

> ⚠️ **Ojo con los tests:** `ApiConfigTest` prohíbe explícitamente el loopback
> (`127.0.0.1` y `localhost`) en `BASE_URL`, porque en el teléfono el loopback es
> el propio dispositivo y no el PC. Para ejecutar la suite de tests, deja
> `api.base.url=http://10.0.2.2:8000/`. El loopback por USB es solo para probar
> manualmente en un dispositivo físico, no para la suite JVM.

> Tras cambiar `local.properties`, Gradle regenera `BuildConfig.API_BASE_URL`; no
> hace falta editar código fuente ni recompilar a mano la constante.

---

## Troubleshooting

| Síntoma | Causa probable | Solución |
|---|---|---|
| `Port 8000 was already in use` / *Web server failed to start* | Otro proceso ocupa el puerto 8000 (p. ej. el backend FastAPI previo, el mock, u otra instancia). | Detener el proceso (`lsof -i :8000` / `fuser -k 8000/tcp`) o cambiar `server.port`. **No correr dos backends a la vez en el mismo puerto.** |
| `Connection refused` en la app | El backend no está arrancado o la URL/puerto no coinciden. | Verificar `curl http://localhost:8000/documentos` en el PC y que `api.base.url` apunte al host correcto. |
| `CLEARTEXT communication ... not permitted` | La IP/host HTTP no está en la whitelist de `network_security_config.xml`. | Agregar el dominio/IP al `domain-config` (o usar HTTPS). |
| La lista aparece vacía | Base recién creada sin seed, o un filtro que no matchea. | Con H2 el seed corre al arrancar; revisar que no haya un filtro `usuarioId`/`estado`/`categoria` excluyente en la URL. |
| `400 Bad Request` al enviar un enum | Valor de `estado`/`categoria` fuera del enum (p. ej. `?estado=INVALIDO`). | Usar solo los valores válidos listados en [Contrato JSON](#contrato-json). |
| `404 Documento no encontrado` | `GET /documentos/{id}` con un id que no existe. | Comprobar el id con `GET /documentos`. |
| `500` al hacer `POST` | Falta `usuarioId`/`dependencia` (columnas `NOT NULL`) o JSON mal formado. | Enviar el body completo del [ejemplo de POST](#ejemplo-de-post-documentos). |

---

## Seguridad y alcance

Este backend es una **demo académica** de integración, no un servicio de
producción:

- **Sin autenticación ni autorización**: todos los endpoints son públicos.
- **`POST /documentos` abierto**: cualquiera con acceso al puerto puede crear
  documentos.
- **Consola H2 abierta** en `/h2-console` sin credenciales.
- **H2 en memoria**: los datos se pierden al detener el proceso.
- **Sin CORS/HTTPS configurados** para uso real.

Antes de usarlo en un entorno real se debe añadir **Spring Security** (autenticación
y RBAC), deshabilitar o proteger la consola H2, usar una base persistente y un
**perfil local** (`application-local.properties` o `application.yml`) para no
exponer el `server.port` ni credenciales en el perfil por defecto.

---

## Verificación realizada

Estado comprobado de la integración backend ↔ Android:

- `./mvnw clean test` → **1/1 tests OK** (`contextLoads`).
- `./mvnw -DskipTests package` → **BUILD SUCCESSFUL**, JAR generado.
- Arranque en el puerto **8000** con **6 documentos** sembrados; `GET /documentos`,
  `GET /documentos/{id}`, `POST /documentos`, filtros, `404` y `400` funcionando.
- App Android: **104/104 tests** y `assembleDebug` **OK** con
  `api.base.url=http://10.0.2.2:8000/`.

Para el contrato completo y el detalle de la app, ver
`docs/INTEGRACION_API_IT3.md` en el repositorio `limpio_model`.
