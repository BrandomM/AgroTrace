"""
Router de eventos de trazabilidad (solo para Productores).
"""
from fastapi import APIRouter, Depends, status
from sqlalchemy.orm import Session
from app.database import get_db
from app.schemas.traceability import TraceabilityEventCreate
from app.schemas.response import ApiResponse, success_response
from app.services import traceability_service
from app.core.dependencies import get_current_producer
from app.models.user import User

router = APIRouter()


@router.post(
    "/{lot_id}/events",
    response_model=ApiResponse,
    status_code=status.HTTP_201_CREATED,
    summary="Agregar evento de trazabilidad",
    description=(
        "Agrega un nuevo evento al lote. Tipos disponibles: "
        "sowing, fertilization, irrigation, pesticide, harvest, "
        "processing, packaging, transport, storage, distribution"
    )
)
def add_event(
    lot_id: str,
    event_data: TraceabilityEventCreate,
    db: Session = Depends(get_db),
    producer: User = Depends(get_current_producer)
):
    event = traceability_service.add_event(db, lot_id, event_data, producer)
    return success_response(data=event.model_dump(), message="Evento registrado exitosamente")


@router.get(
    "/{lot_id}/events",
    response_model=ApiResponse,
    summary="Listar eventos de un lote",
    description="Retorna todos los eventos de trazabilidad de un lote ordenados cronológicamente."
)
def get_events(
    lot_id: str,
    db: Session = Depends(get_db),
    producer: User = Depends(get_current_producer)
):
    events = traceability_service.get_lot_events(db, lot_id)
    return success_response(
        data=[e.model_dump() for e in events],
        message=f"{len(events)} evento(s) encontrado(s)"
    )


@router.delete(
    "/events/{event_id}",
    response_model=ApiResponse,
    summary="Eliminar evento",
    description="Elimina un evento de trazabilidad. Solo el creador puede eliminarlo."
)
def delete_event(
    event_id: int,
    db: Session = Depends(get_db),
    producer: User = Depends(get_current_producer)
):
    traceability_service.delete_event(db, event_id, producer)
    return success_response(message="Evento eliminado exitosamente")
