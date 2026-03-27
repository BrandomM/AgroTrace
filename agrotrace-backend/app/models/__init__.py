# Exporta todos los modelos para que SQLAlchemy los detecte al crear tablas
from app.models.user import User, UserRole
from app.models.lot import Lot
from app.models.traceability import TraceabilityEvent, EventType, EVENT_LABELS

__all__ = ["User", "UserRole", "Lot", "TraceabilityEvent", "EventType", "EVENT_LABELS"]
