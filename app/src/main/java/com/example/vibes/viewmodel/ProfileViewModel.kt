package com.example.vibes.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vibes.data.model.User
import com.example.vibes.data.repository.AuthRepository
import com.example.vibes.data.repository.UserRepository
import com.example.vibes.utils.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isEditing: Boolean = false
)

class ProfileViewModel(
    private val userRepository: UserRepository = UserRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadCurrentUser()
    }

    // Cargar usuario actual
    fun loadCurrentUser() {
        val userId = authRepository.currentUser?.uid ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            when (val result = userRepository.getUserById(userId)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = result.data
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exception.message
                        )
                    }
                }
                is Result.Loading -> { /* Already handled */ }
            }
        }
    }

    // Actualizar perfil
    fun updateProfile(
        name: String? = null,
        age: Int? = null,
        city: String? = null,
        bio: String? = null
    ) {
        val userId = authRepository.currentUser?.uid ?: return

        val updates = mutableMapOf<String, Any>()
        name?.let { updates["name"] = it }
        age?.let { updates["age"] = it }
        city?.let { updates["city"] = it }
        bio?.let { updates["bio"] = it }

        if (updates.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            when (val result = userRepository.updateUser(userId, updates)) {
                is Result.Success -> {
                    loadCurrentUser() // Recargar datos
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Perfil actualizado",
                            isEditing = false
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exception.message
                        )
                    }
                }
                is Result.Loading -> { /* Already handled */ }
            }
        }
    }

    // Subir foto de perfil
    fun uploadProfilePhoto(imageUri: Uri) {
        val userId = authRepository.currentUser?.uid ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            when (val result = userRepository.uploadProfilePhoto(userId, imageUri)) {
                is Result.Success -> {
                    loadCurrentUser() // Recargar para ver la nueva foto
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Foto actualizada"
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exception.message
                        )
                    }
                }
                is Result.Loading -> { /* Already handled */ }
            }
        }
    }

    // Toggle modo edición
    fun toggleEditMode() {
        _uiState.update { it.copy(isEditing = !it.isEditing) }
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
}