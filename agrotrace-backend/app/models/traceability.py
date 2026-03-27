"""
Modelo de eventos de trazabilidad para un lote agrícola.
Registra cada paso del ciclo de vida del producto.
"""
import enum
from datetime import datetime
from sqlalchemy import Column, Integer, String, DateTime, ForeignKey, Text, Enum
from sqlalchemy.orm import relationship
from app.database import Base


class EventType(str, enum.Enum):
    sowing = "sowing"               # Siembra
    fertilization = "fertilization" # Fertilización
    irrigation = "irrigation"       # Riego
    pesticide = "pesticide"         # Aplicación de pesticidas
    harvest = "harvest"             # Cosecha
    processing = "processing"       # Procesamiento
    packaging = "packaging"         # Empaque
    transport = "transport"         # Transporte
    storage = "storage"             # Almacenamiento
    distribution = "distribution"   # Distribución


# Etiquetas en español para mostrar en la UI
EVENT_LABELS = {
    EventType.sowing: "Siembra",
    EventType.fertilization: "Fertilización",
    EventType.irrigation: "Riego",
    EventType.pesticide: "Aplicación de pesticidas",
    EventType.harvest: "Cosecha",
    EventType.processing: "Procesamiento",
    EventType.packaging: "Empaque",
    EventType.transport: "Transporte",
    EventType.storage: "Almacenamiento",
    EventType.distribution: "Distribución",
}


class TraceabilityEvent(Base):
    __tablename__ = "traceability_events"

    id = Column(Integer, primary_key=True, index=True)
    lot_id = Column(String(36), ForeignKey("lots.lot_id"), nullable=False, index=True)
    event_type = Column(Enum(EventType), nullable=False)
    description = Column(Text, nullable=True)
    location = Column(String(300), nullable=True)
    timestamp = Column(DateTime, default=datetime.utcnow, nullable=False)
    producer_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    created_at = Column(DateTime, default=datetime.utcnow)

    # Relaciones
    lot = relationship("Lot", back_populates="events")
    producer = relationship("User", back_populates="events")
