"""
Router público para consumidores.
No requiere autenticación — acceso mediante el código QR escaneado.
"""
from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session
from app.database import get_db
from app.schemas.response import ApiResponse, success_response
from app.services import lot_service

router = APIRouter()


@router.get(
    "/trace/{lot_id}",
    response_model=ApiResponse,
    summary="Consultar trazabilidad de un producto",
    description=(
        "Endpoint público. El consumidor escanea el QR y obtiene la trazabilidad "
        "completa del lote: datos del productor, fechas, ubicación y eventos. "
        "No requiere autenticación."
    )
)
def get_trace(lot_id: str, db: Session = Depends(get_db)):
    """
    Retorna la cadena de trazabilidad completa de un lote a partir de su ID.
    Este es el endpoint que se codifica en el QR.
    """
    lot = lot_service.get_lot_with_trace(db, lot_id)
    return success_response(
        data=lot.model_dump(),
        message=f"Trazabilidad del lote '{lot.name}'"
    )
