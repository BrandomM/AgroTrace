"""
Punto de entrada principal de AgroTrace API.
Configura la aplicación FastAPI, middleware, rutas y archivos estáticos.
"""
import os
from fastapi import FastAPI
from fastapi.staticfiles import StaticFiles
from fastapi.middleware.cors import CORSMiddleware

from app.database import engine, Base
from app.models import User, Lot, TraceabilityEvent  # noqa: F401 — necesario para que SQLAlchemy registre los modelos
from app.routers import auth, lots, traceability, consumer
from app.core.config import settings

# ─── Inicialización de la BD ────────────────────────────────────────────────
Base.metadata.create_all(bind=engine)

# ─── Directorio para QR codes ───────────────────────────────────────────────
os.makedirs(settings.QR_CODES_DIR, exist_ok=True)

# ─── Aplicación FastAPI ──────────────────────────────────────────────────────
app = FastAPI(
    title=settings.APP_NAME,
    description=(
        "API para el sistema de trazabilidad agrícola AgroTrace.\n\n"
        "**Roles:** `producer` (productor) | `consumer` (consumidor)\n\n"
        "**Autenticación:** JWT Bearer Token\n\n"
        "Registra lotes → agrega eventos → genera QR → consumidor escanea y ve el historial."
    ),
    version="1.0.0",
    docs_url="/docs",
    redoc_url="/redoc",
    contact={"name": "AgroTrace Dev", "email": "dev@agrotrace.com"},
    license_info={"name": "MIT"},
)

# ─── CORS ────────────────────────────────────────────────────────────────────
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],          # En producción: especificar los dominios permitidos
    allow_credentials=False,      # False porque usamos JWT en headers, no cookies.
    allow_methods=["*"],          # allow_origins="*" + allow_credentials=True es inválido por spec CORS.
    allow_headers=["*"],
)

# ─── Archivos estáticos (imágenes QR) ────────────────────────────────────────
app.mount(
    "/qr_codes",
    StaticFiles(directory=settings.QR_CODES_DIR),
    name="qr_codes"
)

# ─── Routers ─────────────────────────────────────────────────────────────────
app.include_router(auth.router,         prefix="/api/auth",         tags=["🔐 Autenticación"])
app.include_router(lots.router,         prefix="/api/lots",         tags=["📦 Lotes (Productor)"])
app.include_router(traceability.router, prefix="/api/traceability", tags=["📋 Trazabilidad (Productor)"])
app.include_router(consumer.router,     prefix="/api/consumer",     tags=["🛒 Consulta (Consumidor)"])


# ─── Endpoints de salud ───────────────────────────────────────────────────────
@app.get("/", tags=["⚕️ Sistema"], summary="Información de la API")
def root():
    return {
        "app": settings.APP_NAME,
        "version": "1.0.0",
        "docs": "/docs",
        "health": "/health"
    }


@app.get("/health", tags=["⚕️ Sistema"], summary="Estado del servidor")
def health_check():
    return {"status": "healthy", "app": settings.APP_NAME}
