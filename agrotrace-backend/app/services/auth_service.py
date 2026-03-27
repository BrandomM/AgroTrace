"""
Servicio de autenticación: registro, login y gestión de tokens.
"""
from sqlalchemy.orm import Session
from fastapi import HTTPException, status
from app.models.user import User, UserRole
from app.schemas.user import UserCreate
from app.core.security import get_password_hash, verify_password, create_access_token


def register_user(db: Session, user_data: UserCreate) -> User:
    """
    Registra un nuevo usuario en la base de datos.
    Lanza HTTPException si el username o email ya existen.
    """
    # Verificar username único
    if db.query(User).filter(User.username == user_data.username).first():
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=f"El username '{user_data.username}' ya está registrado"
        )

    # Verificar email único
    if db.query(User).filter(User.email == user_data.email).first():
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=f"El email '{user_data.email}' ya está registrado"
        )

    hashed_pw = get_password_hash(user_data.password)
    user = User(
        username=user_data.username,
        email=user_data.email,
        full_name=user_data.full_name,
        hashed_password=hashed_pw,
        role=user_data.role,
    )
    db.add(user)
    db.commit()
    db.refresh(user)
    return user


def authenticate_user(db: Session, username: str, password: str) -> User:
    """
    Autentica un usuario. Lanza HTTPException si las credenciales son inválidas.
    """
    user = db.query(User).filter(User.username == username.lower()).first()
    if not user or not verify_password(password, user.hashed_password):
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Usuario o contraseña incorrectos",
            headers={"WWW-Authenticate": "Bearer"},
        )
    return user


def create_token_for_user(user: User) -> str:
    """Genera un JWT para el usuario dado."""
    return create_access_token(data={"sub": user.username, "role": user.role.value})
