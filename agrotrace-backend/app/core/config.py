"""
Configuración central de la aplicación.
Usa variables de entorno con valores por defecto para el prototipo.
"""
from pydantic_settings import BaseSettings


class Settings(BaseSettings):
    APP_NAME: str = "AgroTrace API"
    DATABASE_URL: str = "sqlite:///./agrotrace.db"
    SECRET_KEY: str = "agrotrace-secret-key-change-in-production"
    ALGORITHM: str = "HS256"
    ACCESS_TOKEN_EXPIRE_MINUTES: int = 43200  # 30 días
    QR_CODES_DIR: str = "qr_codes"
    BASE_URL: str = "http://localhost:8000"

    class Config:
        env_file = ".env"
        case_sensitive = True


settings = Settings()
