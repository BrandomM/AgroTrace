"""
Servicio de generación de códigos QR para lotes.
El contenido del QR es una URL que apunta al endpoint de trazabilidad del consumidor.
"""
import os
import qrcode
from app.core.config import settings


def generate_qr_code(lot_id: str) -> str:
    """
    Genera un código QR con la URL de trazabilidad del lote.

    Args:
        lot_id: Identificador único UUID del lote.

    Returns:
        Ruta relativa del archivo QR generado.
    """
    # URL que el consumidor usará para ver la trazabilidad
    qr_content = f"{settings.BASE_URL}/api/consumer/trace/{lot_id}"

    qr = qrcode.QRCode(
        version=1,
        error_correction=qrcode.constants.ERROR_CORRECT_H,
        box_size=10,
        border=4,
    )
    qr.add_data(qr_content)
    qr.make(fit=True)

    img = qr.make_image(fill_color="black", back_color="white")

    # Asegurar que el directorio existe
    os.makedirs(settings.QR_CODES_DIR, exist_ok=True)

    file_name = f"{lot_id}.png"
    file_path = os.path.join(settings.QR_CODES_DIR, file_name)
    img.save(file_path)

    return file_path


def get_qr_url(lot_id: str) -> str:
    """Retorna la URL pública del QR para un lote."""
    return f"{settings.BASE_URL}/qr_codes/{lot_id}.png"
