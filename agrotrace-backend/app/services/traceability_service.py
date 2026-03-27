"""
Servicio para gestión de eventos de trazabilidad de lotes.
"""
from datetime import datetime, timezone
from typing import List
from sqlalchemy.orm import Session
from fastapi import HTTPException, status
from app.models.traceability import TraceabilityEvent
from app.models.user import User
from app.schemas.traceability import TraceabilityEventCreate, TraceabilityEventResponse
from app.services.lot_service import get_lot_by_id


def add_event(
    db: Session,
    lot_id: str,
    event_data: TraceabilityEventCreate,
    producer: User
) -> TraceabilityEventResponse:
    """
    Agrega un evento de trazabilidad a un lote.
    Solo el productor dueño del lote puede agregar eventos.
    """
    lot = get_lot_by_id(db, lot_id)
    if lot.producer_id != producer.id:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="No tienes permiso para agregar eventos a este lote"
        )

    event = TraceabilityEvent(
        lot_id=lot_id,
        event_type=event_data.event_type,
        description=event_data.description,
        location=event_data.location,
        timestamp=event_data.timestamp or datetime.now(timezone.utc).replace(tzinfo=None),
        producer_id=producer.id,
    )
    db.add(event)
    db.commit()
    db.refresh(event)

    return TraceabilityEventResponse.from_orm_with_label(event)


def get_lot_events(db: Session, lot_id: str) -> List[TraceabilityEventResponse]:
    """Retorna todos los eventos de un lote ordenados por timestamp."""
    # Verificar que el lote existe
    get_lot_by_id(db, lot_id)

    events = (
        db.query(TraceabilityEvent)
        .filter(TraceabilityEvent.lot_id == lot_id)
        .order_by(TraceabilityEvent.timestamp)
        .all()
    )
    return [TraceabilityEventResponse.from_orm_with_label(e) for e in events]


def delete_event(db: Session, event_id: int, producer: User) -> None:
    """Elimina un evento. Solo el productor que lo creó puede eliminarlo."""
    event = db.query(TraceabilityEvent).filter(TraceabilityEvent.id == event_id).first()
    if not event:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Evento no encontrado")
    if event.producer_id != producer.id:
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="Sin permiso para eliminar este evento")
    db.delete(event)
    db.commit()
