"""
Esquemas Pydantic para Lotes de producción.
"""
from pydantic import BaseModel
from datetime import datetime
from typing import Optional, List
from app.schemas.traceability import TraceabilityEventResponse


class LotCreate(BaseModel):
    name: str
    description: Optional[str] = None
    location: Optional[str] = None
    sowing_date: Optional[datetime] = None
    harvest_date: Optional[datetime] = None


class LotUpdate(BaseModel):
    name: Optional[str] = None
    description: Optional[str] = None
    location: Optional[str] = None
    sowing_date: Optional[datetime] = None
    harvest_date: Optional[datetime] = None


class LotResponse(BaseModel):
    id: int
    lot_id: str
    name: str
    description: Optional[str]
    location: Optional[str]
    sowing_date: Optional[datetime]
    harvest_date: Optional[datetime]
    qr_code_path: Optional[str]
    qr_code_url: Optional[str] = None   # URL completa para acceder al QR
    producer_id: int
    created_at: datetime
    updated_at: datetime

    model_config = {"from_attributes": True}


class LotWithTrace(LotResponse):
    """Lote con su cadena completa de trazabilidad."""
    producer_name: Optional[str] = None
    events: List[TraceabilityEventResponse] = []
