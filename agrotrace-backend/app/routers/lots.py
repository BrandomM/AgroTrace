"""
Router de lotes de producción (solo para Productores).
"""
from fastapi import APIRouter, Depends, status
from sqlalchemy.orm import Session
from app.database import get_db
from app.schemas.lot import LotCreate, LotUpdate
from app.schemas.response import ApiResponse, success_response
from app.services import lot_service
from app.core.dependencies import get_current_producer
from app.models.user import User

router = APIRouter()


@router.post(
    "/",
    response_model=ApiResponse,
    status_code=status.HTTP_201_CREATED,
    summary="Crear nuevo lote",
    description="Crea un lote de producción y genera automáticamente su código QR."
)
def create_lot(
    lot_data: LotCreate,
    db: Session = Depends(get_db),
    producer: User = Depends(get_current_producer)
):
    lot = lot_service.create_lot(db, lot_data, producer)
    return success_response(data=lot.model_dump(), message="Lote creado exitosamente")


@router.get(
    "/",
    response_model=ApiResponse,
    summary="Listar mis lotes",
    description="Retorna todos los lotes registrados por el productor autenticado."
)
def list_my_lots(
    db: Session = Depends(get_db),
    producer: User = Depends(get_current_producer)
):
    lots = lot_service.get_producer_lots(db, producer.id)
    return success_response(
        data=[l.model_dump() for l in lots],
        message=f"{len(lots)} lote(s) encontrado(s)"
    )


@router.get(
    "/{lot_id}",
    response_model=ApiResponse,
    summary="Ver detalle de un lote",
    description="Retorna el lote con toda su cadena de trazabilidad."
)
def get_lot(
    lot_id: str,
    db: Session = Depends(get_db),
    producer: User = Depends(get_current_producer)
):
    lot = lot_service.get_lot_with_trace(db, lot_id)
    return success_response(data=lot.model_dump(), message="Lote encontrado")


@router.put(
    "/{lot_id}",
    response_model=ApiResponse,
    summary="Actualizar lote",
    description="Actualiza los datos del lote. Solo el dueño puede modificarlo."
)
def update_lot(
    lot_id: str,
    lot_data: LotUpdate,
    db: Session = Depends(get_db),
    producer: User = Depends(get_current_producer)
):
    lot = lot_service.update_lot(db, lot_id, lot_data, producer)
    return success_response(data=lot.model_dump(), message="Lote actualizado exitosamente")
