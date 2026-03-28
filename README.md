# AgroTrace — Sistema de Trazabilidad Agrícola

Sistema para registrar y consultar la trazabilidad completa de productos agrícolas, desde la siembra hasta el consumidor final.

---

## Tabla de contenidos

- [Descripción general](#descripción-general)
- [Arquitectura](#arquitectura)
- [Requisitos previos](#requisitos-previos)
- [Backend — FastAPI](#backend--fastapi)
  - [Instalación](#instalación)
  - [Configuración](#configuración)
  - [Ejecución](#ejecución)
  - [Datos de prueba](#datos-de-prueba)
  - [Endpoints](#endpoints)
  - [Estructura del proyecto](#estructura-del-proyecto-backend)
- [App Android — Kotlin](#app-android--kotlin)
  - [Configuración del proyecto](#configuración-del-proyecto)
  - [Configurar URL del backend](#configurar-url-del-backend)
  - [Compilar e instalar](#compilar-e-instalar)
  - [Estructura del proyecto](#estructura-del-proyecto-android)
- [Flujos de uso](#flujos-de-uso)
- [Modelos de datos](#modelos-de-datos)
- [Seguridad](#seguridad)
- [Despliegue en producción](#despliegue-en-producción)
- [Mejoras futuras](#mejoras-futuras)

---

## Descripción general

AgroTrace permite:

- A los **productores**: registrar lotes de producción, documentar cada etapa del ciclo agrícola (siembra, riego, cosecha, transporte…) y generar un código QR único por lote.
- A los **consumidores**: escanear el QR de cualquier producto y acceder instantáneamente a su historial completo de producción.

**Stack tecnológico:**

| Capa | Tecnología |
|---|---|
| Backend | Python 3.11+, FastAPI, SQLAlchemy, SQLite |
| Autenticación | JWT (python-jose + passlib/bcrypt) |
| Generación QR | qrcode + Pillow |
| App móvil | Kotlin, Android SDK 26+, MVVM |
| HTTP client | Retrofit 2 + OkHttp |
| Escáner QR | ZXing (JourneyApps) |
| Persistencia local | DataStore Preferences |

---

## Arquitectura

```
┌────────────────────────────────────────────────────┐
│                 AgroTrace System                   │
│                                                    │
│  📱 Android App (Kotlin / MVVM)                   │
│  ┌──────────────────┐  ┌────────────────────────┐ │
│  │    Productor     │  │      Consumidor        │ │
│  │  Login/Registro  │  │  Escáner QR            │ │
│  │  Crear lotes     │  │  Ver trazabilidad      │ │
│  │  Agregar eventos │  └────────────────────────┘ │
│  │  Ver código QR   │                              │
│  └──────────────────┘                              │
│          │  Retrofit + JWT Bearer                  │
│          ▼                                         │
│  🐍 FastAPI Backend                               │
│  ┌────────────────────────────────────────────┐   │
│  │  Router → Service → Model/Schema           │   │
│  │  /api/auth  /api/lots  /api/traceability   │   │
│  │             /api/consumer                  │   │
│  ├────────────────────────────────────────────┤   │
│  │         SQLite  ·  qr_codes/               │   │
│  └────────────────────────────────────────────┘   │
└────────────────────────────────────────────────────┘
```

---

## Requisitos previos

### Backend
- Python 3.11 o superior
- pip
- (Opcional) virtualenv o conda

### Android
- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17 estándar (Eclipse Temurin, Amazon Corretto u OpenJDK) — **no usar el JBR incluido en Android Studio**; el JBR carece de los `jmod` completos que necesita AGP para el paso `JdkImageTransform` y provoca un error de `jlink` en el build
- Android SDK 34
- Dispositivo o emulador con Android 8.0+ (API 26+)
- Conexión a la misma red que el servidor backend

> **Configurar el JDK en Android Studio:** File → Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK → seleccionar o descargar un JDK 17 estándar.

---

## Backend — FastAPI

### Instalación

```bash
# 1. Clonar / abrir el proyecto
cd agrotrace-backend

# 2. Crear entorno virtual (recomendado)
python -m venv .venv

# Activar en Windows
.venv\Scripts\activate

# Activar en macOS/Linux
source .venv/bin/activate

# 3. Instalar dependencias
pip install -r requirements.txt
```

### Configuración

Copiar el archivo de ejemplo y ajustar los valores:

```bash
cp .env.example .env
```

Variables disponibles en `.env`:

```env
APP_NAME=AgroTrace API

# Ruta de la base de datos SQLite
DATABASE_URL=sqlite:///./agrotrace.db

# Clave secreta para firmar JWT — cambiar en producción
# Generar con: python -c "import secrets; print(secrets.token_hex(32))"
SECRET_KEY=cambia-esta-clave-secreta-en-produccion

ALGORITHM=HS256

# Minutos de validez del token (43200 = 30 días)
ACCESS_TOKEN_EXPIRE_MINUTES=43200

# Directorio donde se guardan las imágenes QR
QR_CODES_DIR=qr_codes

# URL base pública del servidor (se incrusta en los QR)
BASE_URL=http://localhost:8000
```

> **Importante:** `BASE_URL` debe ser la URL accesible desde el dispositivo móvil.
> En desarrollo local con dispositivo físico, usa tu IP de red: `http://192.168.X.X:8000`

### Ejecución

```bash
# Modo desarrollo (recarga automática)
uvicorn app.main:app --reload

# Especificando host y puerto (para acceso desde dispositivos en la red local)
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

El servidor queda disponible en:
- API: `http://localhost:8000`
- Swagger UI: `http://localhost:8000/docs`
- ReDoc: `http://localhost:8000/redoc`
- QR codes: `http://localhost:8000/qr_codes/{lot_id}.png`

### Datos de prueba

Con el servidor corriendo, ejecutar en otra terminal:

```bash
python seed_data.py
```

Esto crea:
- Un productor: `finca_verde` / `productor123`
- Un consumidor: `consumer_test` / `consumer123`
- Dos lotes con eventos completos de trazabilidad

La salida imprime el `lot_id` del lote principal para probarlo directamente en Swagger o en la app.

> **El script es idempotente:** si los usuarios ya existen (segunda ejecución en adelante), hace login automáticamente en lugar de volver a registrarlos. Se puede ejecutar varias veces sin error ni datos duplicados.

### Endpoints

#### Autenticación

| Método | Ruta | Auth requerida | Descripción |
|--------|------|:--------------:|-------------|
| `POST` | `/api/auth/register` | No | Registrar usuario (productor o consumidor) |
| `POST` | `/api/auth/login` | No | Iniciar sesión — retorna JWT |
| `GET`  | `/api/auth/me` | JWT | Ver perfil del usuario autenticado |

**Ejemplo — Registro:**
```json
POST /api/auth/register
{
  "username": "mi_finca",
  "email": "finca@ejemplo.com",
  "password": "secreto123",
  "role": "producer",
  "full_name": "Juan Pérez"
}
```

**Ejemplo — Login:**
```
POST /api/auth/login
Content-Type: application/x-www-form-urlencoded

username=mi_finca&password=secreto123
```

#### Lotes (requiere rol `producer`)

| Método | Ruta | Descripción |
|--------|------|-------------|
| `POST` | `/api/lots/` | Crear lote — genera UUID y QR automáticamente |
| `GET`  | `/api/lots/` | Listar mis lotes |
| `GET`  | `/api/lots/{lot_id}` | Detalle del lote con eventos |
| `PUT`  | `/api/lots/{lot_id}` | Actualizar datos del lote |

**Ejemplo — Crear lote:**
```json
POST /api/lots/
Authorization: Bearer <token>

{
  "name": "Tomates Cherry - Temporada 2024",
  "description": "Cultivo orgánico sin pesticidas",
  "location": "Finca La Esperanza, Cundinamarca",
  "sowing_date": "2024-01-10T06:00:00",
  "harvest_date": "2024-04-15T06:00:00"
}
```

#### Trazabilidad (requiere rol `producer`)

| Método | Ruta | Descripción |
|--------|------|-------------|
| `POST` | `/api/traceability/{lot_id}/events` | Agregar evento al lote |
| `GET`  | `/api/traceability/{lot_id}/events` | Listar eventos del lote |
| `DELETE` | `/api/traceability/events/{event_id}` | Eliminar evento |

**Tipos de eventos disponibles:**

| Valor | Etiqueta |
|-------|----------|
| `sowing` | Siembra |
| `fertilization` | Fertilización |
| `irrigation` | Riego |
| `pesticide` | Aplicación de pesticidas |
| `harvest` | Cosecha |
| `processing` | Procesamiento |
| `packaging` | Empaque |
| `transport` | Transporte |
| `storage` | Almacenamiento |
| `distribution` | Distribución |

**Ejemplo — Agregar evento:**
```json
POST /api/traceability/{lot_id}/events
Authorization: Bearer <token>

{
  "event_type": "harvest",
  "description": "Cosecha manual de 450 kg. Madurez óptima.",
  "location": "Parcela A, Lote Norte",
  "timestamp": "2024-04-15T06:00:00"
}
```

#### Consumidor (público, sin autenticación)

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET` | `/api/consumer/trace/{lot_id}` | Trazabilidad completa del lote |

Este es el endpoint que se codifica dentro del código QR. Retorna toda la información del lote y su cadena de eventos.

**Respuesta estandarizada:**
```json
{
  "success": true,
  "message": "Trazabilidad del lote 'Tomates Cherry'",
  "data": {
    "lot_id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "Tomates Cherry - Temporada 2024",
    "producer_name": "Juan Pérez",
    "location": "Finca La Esperanza, Cundinamarca",
    "sowing_date": "2024-01-10T06:00:00",
    "harvest_date": "2024-04-15T06:00:00",
    "qr_code_url": "http://localhost:8000/qr_codes/550e8400....png",
    "events": [
      {
        "event_type": "sowing",
        "event_label": "Siembra",
        "description": "Siembra de 500 plantas...",
        "location": "Parcela A",
        "timestamp": "2024-01-10T07:00:00"
      }
    ]
  }
}
```

### Estructura del proyecto backend

```
agrotrace-backend/
├── app/
│   ├── main.py               # Punto de entrada, configuración de FastAPI
│   ├── database.py           # Engine SQLAlchemy y sesión de BD
│   ├── core/
│   │   ├── config.py         # Settings (variables de entorno)
│   │   ├── security.py       # JWT y bcrypt
│   │   └── dependencies.py   # Dependencias inyectables (get_current_user)
│   ├── models/
│   │   ├── user.py           # Modelo User (roles: producer/consumer)
│   │   ├── lot.py            # Modelo Lot (lote de producción)
│   │   └── traceability.py   # Modelo TraceabilityEvent
│   ├── schemas/
│   │   ├── user.py           # Pydantic: UserCreate, UserResponse, Token
│   │   ├── lot.py            # Pydantic: LotCreate, LotResponse, LotWithTrace
│   │   ├── traceability.py   # Pydantic: EventCreate, EventResponse
│   │   └── response.py       # Formato estándar ApiResponse
│   ├── services/
│   │   ├── auth_service.py   # Lógica de registro y autenticación
│   │   ├── lot_service.py    # CRUD de lotes
│   │   ├── traceability_service.py  # CRUD de eventos
│   │   └── qr_service.py    # Generación de imágenes QR
│   └── routers/
│       ├── auth.py           # /api/auth/*
│       ├── lots.py           # /api/lots/*
│       ├── traceability.py   # /api/traceability/*
│       └── consumer.py       # /api/consumer/* (público)
├── qr_codes/                 # Imágenes QR generadas (creado automáticamente)
├── agrotrace.db              # Base de datos SQLite (creada automáticamente)
├── seed_data.py              # Script de datos de prueba
├── requirements.txt
└── .env.example
```

---

## App Android — Kotlin

### Configuración del proyecto

1. Abrir **Android Studio**
2. Seleccionar **File → Open** y elegir la carpeta `agrotrace-android/`
3. Esperar a que Gradle sincronice las dependencias

### Configurar URL del backend

Editar `agrotrace-android/app/build.gradle`, sección `defaultConfig`:

```groovy
// Para emulador de Android Studio:
buildConfigField "String", "BASE_URL", "\"http://10.0.2.2:8000/\""

// Para dispositivo físico en red local:
buildConfigField "String", "BASE_URL", "\"http://192.168.1.X:8000/\""

// Para servidor en producción:
buildConfigField "String", "BASE_URL", "\"https://api.agrotrace.com/\""
```

> Para encontrar tu IP local: ejecutar `ipconfig` (Windows) o `ifconfig` (Mac/Linux) y buscar la dirección IPv4 de tu adaptador de red.

### Compilar e instalar

**Desde Android Studio:**
1. Conectar dispositivo vía USB con depuración USB habilitada, o iniciar un emulador
2. Presionar **Run ▶** (Shift+F10)

**Desde línea de comandos:**
```bash
cd agrotrace-android

# Debug (desarrollo)
./gradlew installDebug

# Release (producción — requiere keystore configurado)
./gradlew assembleRelease
```

**Permisos requeridos en el dispositivo:**
- Internet (configurado en el Manifest)
- Cámara (solicitado en tiempo de ejecución al escanear QR)

### Estructura del proyecto Android

```
agrotrace-android/
├── app/
│   ├── build.gradle                    # Dependencias y configuración
│   └── src/main/
│       ├── AndroidManifest.xml         # Actividades y permisos
│       ├── java/com/agrotrace/app/
│       │   ├── data/
│       │   │   ├── api/
│       │   │   │   ├── ApiService.kt       # Interfaz Retrofit (todos los endpoints)
│       │   │   │   └── RetrofitClient.kt   # Singleton Retrofit + interceptor JWT
│       │   │   ├── models/
│       │   │   │   └── Models.kt           # Data classes (request/response)
│       │   │   └── repository/
│       │   │       ├── AuthRepository.kt   # Lógica de auth
│       │   │       └── LotRepository.kt    # Lógica de lotes y trazabilidad
│       │   ├── ui/
│       │   │   ├── auth/
│       │   │   │   ├── LoginActivity.kt
│       │   │   │   └── RegisterActivity.kt
│       │   │   ├── producer/
│       │   │   │   ├── ProducerDashboardActivity.kt
│       │   │   │   ├── CreateLotActivity.kt
│       │   │   │   ├── LotDetailActivity.kt
│       │   │   │   ├── AddEventActivity.kt
│       │   │   │   ├── LotAdapter.kt
│       │   │   │   └── EventAdapter.kt
│       │   │   └── consumer/
│       │   │       ├── ConsumerScanActivity.kt
│       │   │       └── TraceDetailActivity.kt
│       │   ├── viewmodel/
│       │   │   ├── AuthViewModel.kt
│       │   │   ├── LotViewModel.kt
│       │   │   └── ViewModelFactory.kt
│       │   └── utils/
│       │       ├── Resource.kt         # Wrapper Loading/Success/Error
│       │       ├── SessionManager.kt   # JWT en DataStore
│       │       └── Extensions.kt       # Funciones de extensión Kotlin
│       └── res/
│           ├── layout/                 # XML de pantallas e items
│           ├── values/                 # themes.xml, strings.xml
│           └── drawable/               # spinner_background.xml
├── build.gradle
└── settings.gradle
```

---

## Flujos de uso

### Flujo del Productor

```
1. Abrir app → LoginActivity
2. Iniciar sesión (o Registrarse como "Productor")
3. ProducerDashboardActivity → lista de lotes
4. FAB (+) → CreateLotActivity
   - Ingresar nombre, descripción, ubicación, fechas
   - Tap "CREAR LOTE Y GENERAR QR"
   - El backend crea el lote y genera el QR automáticamente
5. Tap en un lote → LotDetailActivity
   - Ver información y código QR (para imprimir/compartir)
   - FAB (+) → AddEventActivity
     - Seleccionar tipo de evento (Siembra, Cosecha…)
     - Agregar descripción y ubicación
     - Tap "REGISTRAR EVENTO"
6. Repetir paso 5 en cada etapa del ciclo productivo
```

### Flujo del Consumidor

```
1. Abrir app → LoginActivity
2. Iniciar sesión (o Registrarse como "Consumidor")
3. ConsumerScanActivity
4. Opción A — Escanear QR:
   - Tap "ESCANEAR QR"
   - Apuntar cámara al código QR del producto
   - El app extrae el lot_id del contenido del QR
5. Opción B — ID manual:
   - Ingresar el UUID del lote a mano
   - Tap "BUSCAR"
6. TraceDetailActivity
   - Ver nombre del producto, productor, origen
   - Ver línea de tiempo completa de eventos
```

---

## Modelos de datos

### Tabla `users`
| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | INTEGER PK | Identificador interno |
| username | VARCHAR(50) UNIQUE | Nombre de usuario |
| email | VARCHAR(100) UNIQUE | Correo electrónico |
| full_name | VARCHAR(150) | Nombre completo (opcional) |
| hashed_password | VARCHAR(255) | Hash bcrypt |
| role | ENUM | `producer` o `consumer` |
| created_at | DATETIME | Fecha de registro |

### Tabla `lots`
| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | INTEGER PK | Identificador interno |
| lot_id | VARCHAR(36) UNIQUE | UUID v4 del lote |
| name | VARCHAR(200) | Nombre del producto/lote |
| description | TEXT | Descripción general |
| location | VARCHAR(300) | Ubicación (texto libre o coordenadas) |
| sowing_date | DATETIME | Fecha de siembra |
| harvest_date | DATETIME | Fecha de cosecha |
| qr_code_path | VARCHAR(500) | Ruta de la imagen QR |
| producer_id | INTEGER FK | Referencia al productor |
| created_at / updated_at | DATETIME | Auditoría |

### Tabla `traceability_events`
| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | INTEGER PK | Identificador |
| lot_id | VARCHAR(36) FK | Referencia al lote |
| event_type | ENUM | Tipo de evento |
| description | TEXT | Detalle del evento |
| location | VARCHAR(300) | Lugar del evento |
| timestamp | DATETIME | Cuándo ocurrió el evento |
| producer_id | INTEGER FK | Quién lo registró |
| created_at | DATETIME | Cuándo se registró en el sistema |

---

## Seguridad

- Las contraseñas se almacenan con **bcrypt** (factor de coste 12).
- La autenticación usa **JWT** firmado con HMAC-SHA256. El token se transmite en el header `Authorization: Bearer <token>` — no en cookies.
- **CORS** configurado con `allow_credentials=False` y `allow_origins=["*"]`. Esto es correcto porque el JWT viaja en headers, no en cookies; usar `allow_credentials=True` junto con `allow_origins=["*"]` es inválido según la especificación CORS y rompe Swagger UI.
- El endpoint `/api/consumer/trace/{lot_id}` es **público** intencionalmente — cualquier persona con el QR puede consultar la trazabilidad.
- Los endpoints de productor validan que el usuario solo pueda modificar sus propios lotes.
- En producción, cambiar `SECRET_KEY` por un valor aleatorio de al menos 32 bytes:
  ```bash
  python -c "import secrets; print(secrets.token_hex(32))"
  ```

---

## Despliegue en producción

### Backend en servidor Linux (Ubuntu/Debian)

```bash
# 1. Instalar dependencias del sistema
sudo apt update && sudo apt install python3.11 python3-pip nginx -y

# 2. Clonar proyecto y configurar entorno
cd /opt
git clone <repo> agrotrace-backend
cd agrotrace-backend
python3 -m venv .venv && source .venv/bin/activate
pip install -r requirements.txt

# 3. Configurar variables de entorno de producción
cp .env.example .env
# Editar .env con valores reales (SECRET_KEY, BASE_URL con HTTPS, etc.)

# 4. Crear servicio systemd
sudo tee /etc/systemd/system/agrotrace.service > /dev/null <<EOF
[Unit]
Description=AgroTrace FastAPI
After=network.target

[Service]
User=www-data
WorkingDirectory=/opt/agrotrace-backend
Environment="PATH=/opt/agrotrace-backend/.venv/bin"
ExecStart=/opt/agrotrace-backend/.venv/bin/uvicorn app.main:app --host 127.0.0.1 --port 8000 --workers 2
Restart=always

[Install]
WantedBy=multi-user.target
EOF

sudo systemctl daemon-reload
sudo systemctl enable agrotrace
sudo systemctl start agrotrace

# 5. Configurar Nginx como proxy inverso
sudo tee /etc/nginx/sites-available/agrotrace > /dev/null <<EOF
server {
    listen 80;
    server_name api.tudominio.com;

    location / {
        proxy_pass http://127.0.0.1:8000;
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
    }

    location /qr_codes/ {
        alias /opt/agrotrace-backend/qr_codes/;
    }
}
EOF

sudo ln -s /etc/nginx/sites-available/agrotrace /etc/nginx/sites-enabled/
sudo nginx -t && sudo systemctl reload nginx

# 6. Agregar HTTPS con Let's Encrypt
sudo apt install certbot python3-certbot-nginx -y
sudo certbot --nginx -d api.tudominio.com
```

### Cambios adicionales para producción

**En `.env`:**
```env
DATABASE_URL=postgresql://user:password@localhost/agrotrace  # Migrar a PostgreSQL
SECRET_KEY=<clave-aleatoria-de-64-bytes>
BASE_URL=https://api.tudominio.com
```

**En `app/build.gradle` (Android):**
```groovy
buildConfigField "String", "BASE_URL", "\"https://api.tudominio.com/\""
```

**En `AndroidManifest.xml`:** remover `android:usesCleartextTraffic="true"` (no se necesita con HTTPS).

### App Android — Generar APK de producción

1. En Android Studio: **Build → Generate Signed Bundle / APK**
2. Crear o seleccionar un keystore
3. Seleccionar `release` como variante
4. Distribuir el APK resultante

---

## Mejoras futuras

- [ ] Migración a PostgreSQL con Alembic para migraciones de esquema
- [ ] Hilt/Dagger para inyección de dependencias en Android
- [ ] Firma criptográfica de eventos (hash encadenado para garantizar inmutabilidad)
- [ ] Captura de coordenadas GPS automática al registrar un evento
- [ ] Galería de fotos por evento (imagen del cultivo en cada etapa)
- [ ] Notificaciones push al consumidor con actualizaciones del producto
- [ ] Panel web de administración (React/Vue)
- [ ] Exportar trazabilidad a PDF
- [ ] Soporte offline en la app (Room + sincronización posterior)
- [ ] Integración con sistemas de certificación orgánica

---

## Licencia

MIT — Libre para uso académico y comercial con atribución.
