package com.agrotrace.app.data.repository

import com.agrotrace.app.data.api.ApiService
import com.agrotrace.app.data.models.AuthData
import com.agrotrace.app.data.models.RegisterRequest
import com.agrotrace.app.utils.Resource

/**
 * Repositorio de autenticación.
 * Separa la lógica de red del ViewModel.
 */
class AuthRepository(private val api: ApiService) {

    suspend fun login(username: String, password: String): Resource<AuthData> {
        return try {
            val response = api.login(username, password)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!)
            } else {
                Resource.Error(response.body()?.message ?: "Error al iniciar sesión")
            }
        } catch (e: Exception) {
            Resource.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun register(request: RegisterRequest): Resource<AuthData> {
        return try {
            val response = api.register(request)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!)
            } else {
                Resource.Error(response.body()?.message ?: "Error al registrarse")
            }
        } catch (e: Exception) {
            Resource.Error("Error de conexión: ${e.localizedMessage}")
        }
    }
}
