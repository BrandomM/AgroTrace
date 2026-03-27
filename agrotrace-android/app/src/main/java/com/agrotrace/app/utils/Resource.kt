package com.agrotrace.app.utils

/**
 * Wrapper genérico para resultados de operaciones asíncronas.
 * Permite manejar estados de carga, éxito y error de forma uniforme.
 */
sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
    object Loading : Resource<Nothing>()
}
