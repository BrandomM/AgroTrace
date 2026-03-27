"""
Esquemas Pydantic para eventos de trazabilidad.
"""
from pydantic import BaseModel
from datetime import datetime
from typing import Optional
from app.models.traceability import EventType, EVENT_LABELS


class TraceabilityEventCreate(BaseModel):
    event_type: EventType
    description: Optional[str] = None
    location: Optional[str] = None
    timestamp: Optional[datetime] = None  # Si no se envía, usa la hora actual


class TraceabilityEventResponse(BaseModel):
    id: int
    lot_id: str
    event_type: EventType
    event_label: Optional[str] = None  # Etiqueta en español
    description: Optional[str]
    location: Optional[str]
    timestamp: datetime
    producer_id: int
    created_at: datetime

    model_config = {"from_attributes": True}

    @classmethod
    def from_orm_with_label(cls, obj) -> "TraceabilityEventResponse":
        instance = cls.model_validate(obj)
        instance.event_label = EVENT_LABELS.get(obj.event_type, obj.event_type.value)
        return instance
