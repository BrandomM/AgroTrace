# AgroTrace — Contexto para Claude Code

## Qué es este proyecto

Prototipo de sistema de trazabilidad agrícola. Permite a productores registrar lotes y eventos de ciclo productivo, generar QR por lote, y que consumidores escaneen el QR para ver el historial completo del producto.

Es un **prototipo académico/demo** — las decisiones de diseño priorizan simplicidad sobre escalabilidad.

---

## Estructura del repositorio

```
AgroTrace/
├── agrotrace-backend/     # Python 3.11 + FastAPI
└── agrotrace-android/     # Kotlin + Android SDK 34
```

---

## Backend (`agrotrace-backend/`)

**Stack:** FastAPI · SQLAlchemy ORM · SQLite · JWT (python-jose) · bcrypt (passlib) · qrcode+Pillow

**Arrancar el servidor:**
```bash
cd agrotrace-backend
pip install -r requirements.txt        # solo la primera vez
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

**Cargar datos de prueba** (con el servidor corriendo):
```bash
python seed_data.py
```

**Swagger UI:** `http://localhost:8000/docs`

### Arquitectura en capas

```
Router → Service → Model (SQLAlchemy) / Schema (Pydantic)
```

Cada capa tiene responsabilidad única:
- `routers/` — solo recibe request, llama al service, retorna `success_response()`
- `services/` — toda la lógica de negocio, lanza `HTTPException` si algo falla
- `models/` — definición de tablas SQLAlchemy
- `schemas/` — validación Pydantic de entrada/salida
- `core/` — config, seguridad JWT, dependencias inyectables

### Archivos clave

| Archivo | Rol |
|---|---|
| `app/main.py` | Entry point, monta routers y archivos estáticos |
| `app/database.py` | Engine SQLAlchemy, `get_db()` para inyección |
| `app/core/config.py` | Settings desde `.env` con pydantic-settings |
| `app/core/security.py` | `get_password_hash`, `verify_password`, `create_access_token`, `decode_access_token` |
| `app/core/dependencies.py` | `get_current_user`, `get_current_producer` para proteger rutas |
| `app/services/qr_service.py` | `generate_qr_code(lot_id)` → guarda PNG en `qr_codes/`, `get_qr_url(lot_id)` → URL pública |
| `app/schemas/response.py` | `success_response()` y `error_response()` — todas las rutas usan este formato |

### Rutas disponibles

```
POST   /api/auth/register              — público
POST   /api/auth/login                 — público (form-data)
GET    /api/auth/me                    — JWT

POST   /api/lots/                      — productor
GET    /api/lots/                      — productor
GET    /api/lots/{lot_id}              — productor
PUT    /api/lots/{lot_id}              — productor

POST   /api/traceability/{lot_id}/events    — productor
GET    /api/traceability/{lot_id}/events    — productor
DELETE /api/traceability/events/{event_id} — productor

GET    /api/consumer/trace/{lot_id}    — PÚBLICO (sin auth)
GET    /qr_codes/{lot_id}.png          — PÚBLICO (archivo estático)
```

### Modelos de BD

- `users` — id, username, email, hashed_password, role (`producer`|`consumer`), full_name, created_at
- `lots` — id, lot_id (UUID), name, description, location, sowing_date, harvest_date, qr_code_path, producer_id, created_at, updated_at
- `traceability_events` — id, lot_id (FK→lots.lot_id), event_type (enum 10 valores), description, location, timestamp, producer_id, created_at

### Tipos de eventos (EventType enum)
`sowing`, `fertilization`, `irrigation`, `pesticide`, `harvest`, `processing`, `packaging`, `transport`, `storage`, `distribution`

### Variables de entorno (`.env`)

```env
SECRET_KEY=...                      # cambiar en producción
DATABASE_URL=sqlite:///./agrotrace.db
BASE_URL=http://localhost:8000      # se incrusta en el QR generado
ACCESS_TOKEN_EXPIRE_MINUTES=43200
QR_CODES_DIR=qr_codes
```

### Formato de respuesta de la API

Todas las rutas retornan:
```json
{ "success": true, "message": "...", "data": { ... } }
```

---

## App Android (`agrotrace-android/`)

**Stack:** Kotlin · MVVM · Retrofit 2 · OkHttp · DataStore · ZXing (JourneyApps) · Glide · ViewBinding

**Min SDK:** 26 (Android 8.0) | **Target SDK:** 34

### Configurar URL del backend

`agrotrace-android/app/build.gradle` → `defaultConfig`:
```groovy
// Emulador Android Studio:
buildConfigField "String", "BASE_URL", "\"http://10.0.2.2:8000/\""

// Dispositivo físico (ajustar IP):
buildConfigField "String", "BASE_URL", "\"http://192.168.X.X:8000/\""
```

### Arquitectura MVVM

```
Activity/Fragment
    └── ViewModel (AuthViewModel | LotViewModel)
            └── Repository (AuthRepository | LotRepository)
                    └── ApiService (Retrofit interface)
```

Estados manejados con `Resource<T>` sealed class: `Loading`, `Success(data)`, `Error(message)`.

Sin Hilt — inyección manual mediante `ViewModelFactory`.

### Archivos clave

| Archivo | Rol |
|---|---|
| `data/api/ApiService.kt` | Interfaz Retrofit con todos los endpoints |
| `data/api/RetrofitClient.kt` | Singleton Retrofit; interceptor OkHttp que inyecta JWT en headers |
| `utils/SessionManager.kt` | Guarda/lee token JWT y datos de sesión con DataStore |
| `utils/Resource.kt` | Wrapper `Loading`/`Success`/`Error` para estados async |
| `utils/Extensions.kt` | `toast()`, `visible()`, `gone()`, `toReadableDate()`, `toIsoString()` |
| `viewmodel/ViewModelFactory.kt` | Factory manual para crear ViewModels con sus repositorios |

### Pantallas por rol

**Productor:**
1. `LoginActivity` → `RegisterActivity`
2. `ProducerDashboardActivity` — lista de lotes (RecyclerView + SwipeRefresh + FAB)
3. `CreateLotActivity` — formulario crear lote
4. `LotDetailActivity` — info del lote + imagen QR (Glide) + lista de eventos
5. `AddEventActivity` — spinner de tipo + descripción + ubicación

**Consumidor:**
1. `LoginActivity` → `RegisterActivity`
2. `ConsumerScanActivity` — botón escanear QR (ZXing) o buscar por ID manual
3. `TraceDetailActivity` — historial completo del producto

### Adapters RecyclerView
- `LotAdapter` (ListAdapter + DiffCallback) — usado en dashboard del productor
- `EventAdapter` (ListAdapter + DiffCallback) — reutilizado en detalle del lote y vista del consumidor

### Cómo el escáner QR extrae el lot_id

El QR contiene una URL: `http://<base_url>/api/consumer/trace/<lot_id>`

```kotlin
private val uuidRegex = Regex(
    "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
)
val cleanContent = rawContent.substringBefore("?").substringBefore("#")
val lotId = cleanContent.substringAfterLast("/")
if (uuidRegex.matches(lotId)) { openTraceDetail(lotId) }
```

Se eliminan primero query params y fragmentos del URL, y luego se valida que el segmento sea un UUID v4 válido antes de proceder.

---

## Decisiones de diseño a mantener

- **SQLite** para el prototipo — no migrar a PostgreSQL en este scope
- **Sin Hilt/Dagger** — `ViewModelFactory` manual para mantenerlo simple
- **Sin Room** — no hay persistencia local de lotes, todo viene del backend
- **QR generado antes del commit** — en `lot_service.create_lot()`, el archivo PNG se genera _antes_ de `db.add()` para garantizar atomicidad: si el QR falla, el lote no persiste
- **URL del QR construida en el cliente Android** — `LotDetailActivity` construye la URL de la imagen QR usando `BuildConfig.BASE_URL` (configurado en `build.gradle`) en lugar de la `qr_code_url` que devuelve el servidor; esto evita que `BASE_URL=http://localhost:8000` en el `.env` haga que la imagen sea inaccesible desde el dispositivo
- **QR generado en el backend** — el path se guarda en `lots.qr_code_path`, la URL pública se construye en `qr_service.get_qr_url()`
- **Endpoint consumidor es público** — `/api/consumer/trace/{lot_id}` no requiere JWT por diseño
- **CORS con `allow_credentials=False`** — el JWT viaja en el header `Authorization: Bearer`, no en cookies, por lo que `allow_credentials=False` es correcto y no afecta el funcionamiento
- **`success_response()` en todos los routers** — nunca retornar dicts crudos en las rutas
- **`from_orm_with_label()`** en `TraceabilityEventResponse` — siempre llamar este método (no `model_validate`) para incluir `event_label` en español

---

## Credenciales de prueba (después de ejecutar seed_data.py)

| Rol | Usuario | Contraseña |
|---|---|---|
| Productor | `finca_verde` | `productor123` |
| Consumidor | `consumer_test` | `consumer123` |

`seed_data.py` es **idempotente**: si los usuarios ya existen, hace login en lugar de registrar y continúa sin error. Se puede ejecutar varias veces sin riesgo.

---

## Tareas pendientes / próximos pasos sugeridos

- [ ] Agregar paginación en `GET /api/lots/` para productores con muchos lotes
- [ ] Validación de formato de fecha en `CreateLotActivity` (actualmente texto libre)
- [ ] Compartir imagen QR desde `LotDetailActivity` (Intent de compartir)
- [ ] Endpoint para regenerar el QR de un lote existente
- [ ] Tests unitarios del backend con pytest + httpx
