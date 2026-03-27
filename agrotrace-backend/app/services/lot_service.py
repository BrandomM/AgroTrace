"""
Servicio de gestión de lotes de producción.
Incluye creación, actualización y consulta con generación de QR.
"""
import uuid
from typing import List
from sqlalchemy.orm import Session
from fastapi import HTTPException, status
from app.models.lot import Lot
from app.models.user import User
from app.schemas.lot import LotCreate, LotUpdate, LotResponse, LotWithTrace
from app.schemas.traceability import TraceabilityEventResponse
from app.services.qr_service import generate_qr_code, get_qr_url


def create_lot(db: Session, lot_data: LotCreate, producer: User) -> LotResponse:
    """
    Crea un nuevo lote de producción.
    Genera automáticamente el UUID del lote y su código QR.
    """
    lot_id = str(uuid.uuid4())

    # Generar el QR ANTES del commit: si falla el disco, no queda el lote sin QR en BD.
    qr_path = generate_qr_code(lot_id)

    lot = Lot(
        lot_id=lot_id,
        name=lot_data.name,
        description=lot_data.description,
        location=lot_data.location,
        sowing_date=lot_data.sowing_date,
        harvest_date=lot_data.harvest_date,
        qr_code_path=qr_path,
        producer_id=producer.id,
    )
    db.add(lot)
    db.commit()
    db.refresh(lot)

    response = LotResponse.model_validate(lot)
    response.qr_code_url = get_qr_url(lot_id)
    return response


def get_lot_by_id(db: Session, lot_id: str) -> Lot:
    """Obtiene un lote por su UUID. Lanza 404 si no existe."""
    lot = db.query(Lot).filter(Lot.lot_id == lot_id).first()
    if not lot:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"Lote '{lot_id}' no encontrado"
        )
    return lot


def get_producer_lots(db: Session, producer_id: int) -> List[LotResponse]:
    """Retorna todos los lotes de un productor."""
    lots = db.query(Lot).filter(Lot.producer_id == producer_id).order_by(Lot.created_at.desc()).all()
    result = []
    for lot in lots:
        r = LotResponse.model_validate(lot)
        r.qr_code_url = get_qr_url(lot.lot_id)
        result.append(r)
    return result


def update_lot(db: Session, lot_id: str, lot_data: LotUpdate, producer: User) -> LotResponse:
    """Actualiza los datos de un lote. Solo el productor dueño puede actualizarlo."""
    lot = get_lot_by_id(db, lot_id)
    if lot.producer_id != producer.id:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="No tienes permiso para modificar este lote"
        )
    for field, value in lot_data.model_dump(exclude_unset=True).items():
        setattr(lot, field, value)
    db.commit()
    db.refresh(lot)

    response = LotResponse.model_validate(lot)
    response.qr_code_url = get_qr_url(lot_id)
    return response


def get_lot_with_trace(db: Session, lot_id: str) -> LotWithTrace:
    """
    Retorna un lote junto con toda su cadena de trazabilidad.
    Usado por el endpoint del consumidor.
    """
    lot = get_lot_by_id(db, lot_id)

    events = [
        TraceabilityEventResponse.from_orm_with_label(e)
        for e in lot.events
    ]

    result = LotWithTrace.model_validate(lot)
    result.qr_code_url = get_qr_url(lot_id)
    result.producer_name = lot.producer.full_name or lot.producer.username
    result.events = events
    return result
