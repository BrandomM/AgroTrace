"""
Modelo de base de datos para Lotes de producción agrícola.
Cada lote tiene un identificador único (UUID) y un QR asociado.
"""
from datetime import datetime
from sqlalchemy import Column, Integer, String, DateTime, ForeignKey, Text
from sqlalchemy.orm import relationship
from app.database import Base


class Lot(Base):
    __tablename__ = "lots"

    id = Column(Integer, primary_key=True, index=True)
    lot_id = Column(String(36), unique=True, index=True, nullable=False)  # UUID v4
    name = Column(String(200), nullable=False)
    description = Column(Text, nullable=True)
    location = Column(String(300), nullable=True)  # Texto libre o "lat,lon"
    sowing_date = Column(DateTime, nullable=True)
    harvest_date = Column(DateTime, nullable=True)
    qr_code_path = Column(String(500), nullable=True)  # Ruta relativa del archivo QR
    producer_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    created_at = Column(DateTime, default=datetime.utcnow)
    updated_at = Column(DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)

    # Relaciones
    producer = relationship("User", back_populates="lots")
    events = relationship(
        "TraceabilityEvent",
        back_populates="lot",
        order_by="TraceabilityEvent.timestamp",
        cascade="all, delete-orphan"
    )
