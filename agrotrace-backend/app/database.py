"""
Configuración de la base de datos con SQLAlchemy.
Usa SQLite para el prototipo — cambiar DATABASE_URL para producción.
"""
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, DeclarativeBase
from app.core.config import settings

engine = create_engine(
    settings.DATABASE_URL,
    connect_args={"check_same_thread": False},  # Requerido solo para SQLite
)

SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)


class Base(DeclarativeBase):
    pass


def get_db():
    """Generador de sesiones de BD para inyección de dependencias."""
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()
