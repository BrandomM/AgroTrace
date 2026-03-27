package com.agrotrace.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agrotrace.app.data.models.AuthData
import com.agrotrace.app.data.models.RegisterRequest
import com.agrotrace.app.data.repository.AuthRepository
import com.agrotrace.app.utils.Resource
import kotlinx.coroutines.launch

/**
 * ViewModel de autenticación.
 * Expone LiveData con estados de carga/éxito/error para la UI.
 */
class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _loginState = MutableLiveData<Resource<AuthData>>()
    val loginState: LiveData<Resource<AuthData>> = _loginState

    private val _registerState = MutableLiveData<Resource<AuthData>>()
    val registerState: LiveData<Resource<AuthData>> = _registerState

    fun login(username: String, password: String) {
        _loginState.value = Resource.Loading
        viewModelScope.launch {
            _loginState.value = repository.login(username.trim(), password)
        }
    }

    fun register(username: String, email: String, password: String, role: String, fullName: String?) {
        _registerState.value = Resource.Loading
        viewModelScope.launch {
            val request = RegisterRequest(
                username = username.trim(),
                email = email.trim(),
                password = password,
                role = role,
                fullName = fullName?.trim()
            )
            _registerState.value = repository.register(request)
        }
    }
}
