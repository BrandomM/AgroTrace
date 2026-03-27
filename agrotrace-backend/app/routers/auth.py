"""
Router de autenticación: registro y login de usuarios.
"""
from fastapi import APIRouter, Depends, status
from fastapi.security import OAuth2PasswordRequestForm
from sqlalchemy.orm import Session
from app.database import get_db
from app.schemas.user import UserCreate, UserResponse
from app.schemas.response import ApiResponse, success_response
from app.services import auth_service
from app.core.dependencies import get_current_user
from app.models.user import User

router = APIRouter()


@router.post(
    "/register",
    response_model=ApiResponse,
    status_code=status.HTTP_201_CREATED,
    summary="Registrar nuevo usuario",
    description="Registra un productor o consumidor. El rol debe ser 'producer' o 'consumer'."
)
def register(user_data: UserCreate, db: Session = Depends(get_db)):
    user = auth_service.register_user(db, user_data)
    token = auth_service.create_token_for_user(user)
    user_resp = UserResponse.model_validate(user)
    return success_response(
        data={"access_token": token, "token_type": "bearer", "user": user_resp.model_dump()},
        message="Usuario registrado exitosamente"
    )


@router.post(
    "/login",
    response_model=ApiResponse,
    summary="Iniciar sesión",
    description="Autentica usuario y retorna un JWT. Usa form-data (username + password)."
)
def login(
    form_data: OAuth2PasswordRequestForm = Depends(),
    db: Session = Depends(get_db)
):
    user = auth_service.authenticate_user(db, form_data.username, form_data.password)
    token = auth_service.create_token_for_user(user)
    user_resp = UserResponse.model_validate(user)
    return success_response(
        data={"access_token": token, "token_type": "bearer", "user": user_resp.model_dump()},
        message="Sesión iniciada exitosamente"
    )


@router.get(
    "/me",
    response_model=ApiResponse,
    summary="Perfil del usuario actual",
    description="Retorna los datos del usuario autenticado (requiere JWT)."
)
def get_me(current_user: User = Depends(get_current_user)):
    return success_response(
        data=UserResponse.model_validate(current_user).model_dump(),
        message="Datos del usuario actual"
    )
