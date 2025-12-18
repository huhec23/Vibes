package com.example.vibes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vibes.data.repository.AuthRepository
import com.example.vibes.utils.Result
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val currentUser: FirebaseUser? = null,
    val email: String = "",
    val password: String = "",
    val name: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkAuthState()
    }

    // Verificar estado de autenticación
    private fun checkAuthState() {
        val currentUser = repository.currentUser
        _uiState.update {
            it.copy(
                isAuthenticated = currentUser != null,
                currentUser = currentUser
            )
        }
    }

    // Actualizar campos
    fun updateEmail(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name, errorMessage = null) }
    }

    // Sign Up
    fun signUp() {
        val state = _uiState.value

        // Validaciones
        if (state.name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "El nombre no puede estar vacío") }
            return
        }

        if (state.email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "El email no puede estar vacío") }
            return
        }

        if (state.password.length < 6) {
            _uiState.update { it.copy(errorMessage = "La contraseña debe tener al menos 6 caracteres") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.signUpWithEmail(state.email, state.password, state.name)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            currentUser = result.data,
                            successMessage = "¡Cuenta creada con éxito!"
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = getErrorMessage(result.exception)
                        )
                    }
                }
                is Result.Loading -> { /* Already handled */ }
            }
        }
    }

    // Sign In
    fun signIn() {
        val state = _uiState.value

        if (state.email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "El email no puede estar vacío") }
            return
        }

        if (state.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "La contraseña no puede estar vacía") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.signInWithEmail(state.email, state.password)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            currentUser = result.data,
                            successMessage = "¡Bienvenido!"
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = getErrorMessage(result.exception)
                        )
                    }
                }
                is Result.Loading -> { /* Already handled */ }
            }
        }
    }

    // Sign In with Google
    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.signInWithGoogle(idToken)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            currentUser = result.data,
                            successMessage = "¡Bienvenido!"
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = getErrorMessage(result.exception)
                        )
                    }
                }
                is Result.Loading -> { /* Already handled */ }
            }
        }
    }

    // Reset Password
    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Introduce tu email") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.resetPassword(email)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Email de recuperación enviado"
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = getErrorMessage(result.exception)
                        )
                    }
                }
                is Result.Loading -> { /* Already handled */ }
            }
        }
    }

    // Sign Out
    fun signOut() {
        repository.signOut()
        _uiState.update {
            AuthUiState() // Reset to initial state
        }
    }

    // Clear messages
    fun clearMessages() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null
            )
        }
    }

    // Helper para mensajes de error amigables
    private fun getErrorMessage(exception: Exception): String {
        return when {
            exception.message?.contains("network", ignoreCase = true) == true ->
                "Error de conexión. Verifica tu internet"
            exception.message?.contains("password", ignoreCase = true) == true ->
                "Contraseña incorrecta"
            exception.message?.contains("user-not-found", ignoreCase = true) == true ->
                "Usuario no encontrado"
            exception.message?.contains("email-already-in-use", ignoreCase = true) == true ->
                "Este email ya está registrado"
            exception.message?.contains("invalid-email", ignoreCase = true) == true ->
                "Email inválido"
            exception.message?.contains("weak-password", ignoreCase = true) == true ->
                "Contraseña muy débil"
            else -> exception.message ?: "Error desconocido"
        }
    }
}