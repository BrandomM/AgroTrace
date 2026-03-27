"""
Esquemas genéricos para respuestas estandarizadas de la API.
Todas las respuestas siguen el mismo formato JSON para facilitar
el manejo en el cliente Android.
"""
from pydantic import BaseModel
from typing import Any, Optional


class ApiResponse(BaseModel):
    """Respuesta estándar de la API."""
    success: bool
    message: str
    data: Optional[Any] = None


class PaginatedResponse(BaseModel):
    """Respuesta paginada."""
    success: bool
    message: str
    data: Optional[Any] = None
    total: int = 0
    page: int = 1
    per_page: int = 20


def success_response(data: Any = None, message: str = "Operación exitosa") -> dict:
    """Genera una respuesta exitosa estandarizada."""
    return {"success": True, "message": message, "data": data}


def error_response(message: str, data: Any = None) -> dict:
    """Genera una respuesta de error estandarizada."""
    return {"success": False, "message": message, "data": data}
