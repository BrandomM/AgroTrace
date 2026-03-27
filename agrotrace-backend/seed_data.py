"""
Script para poblar la base de datos con datos de prueba (seed).
Ejecutar con: python seed_data.py

Es idempotente: si los usuarios ya existen, hace login en lugar de registrarse.
"""
import requests

BASE_URL = "http://localhost:8000"
HEADERS = {"Content-Type": "application/json"}


def post(path: str, data: dict, token: str = None) -> dict:
    headers = HEADERS.copy()
    if token:
        headers["Authorization"] = f"Bearer {token}"
    resp = requests.post(f"{BASE_URL}{path}", json=data, headers=headers)
    result = resp.json()
    print(f"POST {path} → {resp.status_code}: {result.get('message', '')}")
    return result


def get(path: str, token: str = None) -> dict:
    headers = {}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    resp = requests.get(f"{BASE_URL}{path}", headers=headers)
    return resp.json()


def register_or_login(username: str, email: str, password: str, role: str, full_name: str) -> str:
    """
    Intenta registrar el usuario. Si ya existe, hace login.
    Retorna el access_token del usuario.
    """
    result = post("/api/auth/register", {
        "username": username,
        "email": email,
        "password": password,
        "role": role,
        "full_name": full_name,
    })
    token = result.get("data", {}).get("access_token", "")
    if token:
        return token

    # Si el registro falló (usuario ya existe), hacer login
    print(f"  → Usuario ya existe, haciendo login con '{username}'...")
    resp = requests.post(
        f"{BASE_URL}/api/auth/login",
        data={"username": username, "password": password},
    )
    login_result = resp.json()
    print(f"  LOGIN → {resp.status_code}: {login_result.get('message', '')}")
    return login_result.get("data", {}).get("access_token", "")


if __name__ == "__main__":
    print("=" * 60)
    print("AgroTrace - Carga de datos de prueba")
    print("=" * 60)

    # ── 1. Registrar o loguear productor ───────────────────────────
    print("\n[1] Registrando productor (o haciendo login si ya existe)...")
    producer_token = register_or_login(
        username="finca_verde",
        email="productor@agrotrace.com",
        password="productor123",
        role="producer",
        full_name="Carlos Medina - Finca Verde",
    )

    if not producer_token:
        print("ERROR: No se pudo obtener token del productor. ¿Está el servidor corriendo?")
        exit(1)

    # ── 2. Registrar o loguear consumidor ─────────────────────────
    print("\n[2] Registrando consumidor (o haciendo login si ya existe)...")
    register_or_login(
        username="consumer_test",
        email="consumidor@agrotrace.com",
        password="consumer123",
        role="consumer",
        full_name="María García",
    )

    # ── 3. Crear lote de Tomates ───────────────────────────────────
    print("\n[3] Creando lote de Tomates...")
    lot1 = post("/api/lots/", {
        "name": "Tomates Cherry - Lote Temporada 2024",
        "description": "Cultivo orgánico de tomates cherry, variedad Sweet 100, sin pesticidas químicos.",
        "location": "Finca Verde, Vereda El Charco, Cundinamarca, Colombia",
        "sowing_date": "2024-01-10T06:00:00",
        "harvest_date": "2024-04-15T06:00:00"
    }, producer_token)

    lot1_id = lot1.get("data", {}).get("lot_id", "")
    print(f"   → lot_id: {lot1_id}")
    print(f"   → QR URL: {lot1.get('data', {}).get('qr_code_url', '')}")

    # ── 4. Agregar eventos de trazabilidad al lote 1 ──────────────
    print("\n[4] Agregando eventos de trazabilidad...")

    events = [
        {
            "event_type": "sowing",
            "description": "Siembra de 500 plantas de tomate cherry variedad Sweet 100. Suelo preparado con compost orgánico.",
            "location": "Parcela A, Lote Norte",
            "timestamp": "2024-01-10T07:00:00"
        },
        {
            "event_type": "irrigation",
            "description": "Sistema de riego por goteo instalado. Frecuencia: cada 2 días. Agua de pozo certificada.",
            "location": "Parcela A, Lote Norte",
            "timestamp": "2024-01-12T08:00:00"
        },
        {
            "event_type": "fertilization",
            "description": "Aplicación de fertilizante orgánico (humus de lombriz) al 100% del cultivo.",
            "location": "Parcela A, Lote Norte",
            "timestamp": "2024-02-01T07:30:00"
        },
        {
            "event_type": "harvest",
            "description": "Cosecha manual selectiva de 450 kg de tomates cherry. Madurez óptima verificada.",
            "location": "Parcela A, Lote Norte",
            "timestamp": "2024-04-15T06:00:00"
        },
        {
            "event_type": "processing",
            "description": "Lavado, selección y clasificación por tamaño. Temperatura controlada: 8°C.",
            "location": "Centro de Acopio Finca Verde",
            "timestamp": "2024-04-15T14:00:00"
        },
        {
            "event_type": "packaging",
            "description": "Empaque en canastillas de 500g con código de lote impreso. Total: 900 unidades.",
            "location": "Centro de Acopio Finca Verde",
            "timestamp": "2024-04-16T08:00:00"
        },
        {
            "event_type": "transport",
            "description": "Transporte en vehículo refrigerado (4°C) hacia mercado de Bogotá. Distancia: 85 km.",
            "location": "Ruta: Cundinamarca → Bogotá D.C.",
            "timestamp": "2024-04-17T05:00:00"
        },
        {
            "event_type": "distribution",
            "description": "Entrega al punto de venta: Supermercado EcoFresh, Chapinero, Bogotá.",
            "location": "Supermercado EcoFresh, Cra 7 # 56-20, Bogotá",
            "timestamp": "2024-04-17T09:00:00"
        }
    ]

    for event in events:
        post(f"/api/traceability/{lot1_id}/events", event, producer_token)

    # ── 5. Crear un segundo lote ───────────────────────────────────
    print("\n[5] Creando segundo lote (Lechugas)...")
    lot2 = post("/api/lots/", {
        "name": "Lechuga Crespa - Lote Hidropónico",
        "description": "Producción hidropónica de lechuga crespa. Sistema NFT. Sin tierra.",
        "location": "Invernadero Principal, Finca Verde",
        "sowing_date": "2024-03-01T07:00:00",
    }, producer_token)

    lot2_id = lot2.get("data", {}).get("lot_id", "")

    post(f"/api/traceability/{lot2_id}/events", {
        "event_type": "sowing",
        "description": "Siembra en tableros hidropónicos. Solución nutritiva balanceada pH 6.2.",
        "location": "Invernadero Principal - Canal A",
        "timestamp": "2024-03-01T07:00:00"
    }, producer_token)

    # ── 6. Verificar trazabilidad como consumidor ──────────────────
    print(f"\n[6] Consultando trazabilidad (endpoint consumidor)...")
    trace = get(f"/api/consumer/trace/{lot1_id}")
    data = trace.get("data", {})
    print(f"   → Producto: {data.get('name')}")
    print(f"   → Productor: {data.get('producer_name')}")
    print(f"   → Total eventos: {len(data.get('events', []))}")
    for e in data.get("events", []):
        print(f"     • [{e['timestamp'][:10]}] {e['event_label']}: {(e.get('description') or '')[:50]}...")

    print("\n" + "=" * 60)
    print("✅ Datos de prueba cargados exitosamente")
    print(f"\n🔗 Ver trazabilidad en: {BASE_URL}/api/consumer/trace/{lot1_id}")
    print(f"📋 Documentación Swagger: {BASE_URL}/docs")
    print("\n👤 Credenciales de prueba:")
    print("   Productor → usuario: finca_verde | contraseña: productor123")
    print("   Consumidor → usuario: consumer_test | contraseña: consumer123")
    print("=" * 60)
