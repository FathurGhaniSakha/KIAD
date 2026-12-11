package com.example.kiad.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiad.data.model.User
import com.example.kiad.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Authenticated(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _resetEmailSent = MutableStateFlow<Boolean?>(null)
    val resetEmailSent: StateFlow<Boolean?> = _resetEmailSent.asStateFlow()

    init {
        checkCurrentUser()
    }

    fun checkCurrentUser() {
        val uid = repository.getCurrentUserId()
        if (uid != null) {
            viewModelScope.launch {
                val user = repository.getUserProfile(uid)
                if (user != null) {
                    _currentUser.value = user
                    _authState.value = AuthState.Authenticated(user)
                }
            }
        } else {
            _authState.value = AuthState.Idle
        }
    }

    fun login(email: String, pass: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = repository.loginUser(email, pass)
            result.onSuccess { user ->
                _currentUser.value = user
                _authState.value = AuthState.Authenticated(user)
            }.onFailure { err ->
                _authState.value = AuthState.Error(err.message ?: "Login gagal")
            }
        }
    }

    fun register(name: String, email: String, pass: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = repository.registerUser(name, email, pass)
            result.onSuccess { user ->
                _currentUser.value = user
                _authState.value = AuthState.Authenticated(user)
            }.onFailure { err ->
                _authState.value = AuthState.Error(err.message ?: "Registrasi gagal")
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            _authState.value = AuthState.Error("Masukkan email terlebih dahulu")
            return
        }
        viewModelScope.launch {
            val result = repository.sendPasswordReset(email.trim())
            _resetEmailSent.value = result.isSuccess
            if (result.isFailure) {
                _authState.value = AuthState.Error(
                    result.exceptionOrNull()?.message ?: "Gagal mengirim email reset kata sandi"
                )
            }
        }
    }

    fun clearResetEmailStatus() {
        _resetEmailSent.value = null
    }

    fun logout() {
        repository.logout()
        _currentUser.value = null
        _authState.value = AuthState.Idle
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}
