package com.agrotrace.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.agrotrace.app.data.api.RetrofitClient
import com.agrotrace.app.data.repository.AuthRepository
import com.agrotrace.app.data.repository.LotRepository

/**
 * Factory para crear ViewModels con sus dependencias inyectadas.
 * Evita usar Hilt/Dagger para mantener el prototipo simple.
 */
class ViewModelFactory : ViewModelProvider.Factory {

    private val authRepository = AuthRepository(RetrofitClient.instance)
    private val lotRepository  = LotRepository(RetrofitClient.instance)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(authRepository) as T
            modelClass.isAssignableFrom(LotViewModel::class.java) ->
                LotViewModel(lotRepository) as T
            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}
