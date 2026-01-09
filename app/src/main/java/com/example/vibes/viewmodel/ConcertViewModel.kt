package com.example.vibes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vibes.data.model.Concert
import com.example.vibes.data.model.AttendanceStatus
import com.example.vibes.data.repository.AuthRepository
import com.example.vibes.data.repository.ConcertRepository
import com.example.vibes.utils.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ConcertUiState(
    val isLoading: Boolean = false,
    val concerts: List<Concert> = emptyList(),
    val selectedConcert: Concert? = null,
    val userConcerts: List<String> = emptyList(), // IDs de conciertos a los que va el usuario
    val attendeesCount: Int = 0,
    val attendeeIds: List<String> = emptyList(),
    val errorMessage: String? = null
)

class ConcertViewModel(
    private val concertRepository: ConcertRepository = ConcertRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConcertUiState())
    val uiState: StateFlow<ConcertUiState> = _uiState.asStateFlow()

    init {
        loadUserConcerts()
    }

    // Cargar conciertos del usuario
    private fun loadUserConcerts() {
        val userId = authRepository.currentUser?.uid ?: return

        viewModelScope.launch {
            when (val result = concertRepository.getUserConcerts(userId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(userConcerts = result.data) }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(errorMessage = result.exception.message) }
                }
                is Result.Loading -> { /* Already handled */ }
            }
        }
    }

    // Seleccionar un concierto
    fun selectConcert(concert: Concert) {
        _uiState.update { it.copy(selectedConcert = concert) }
        loadConcertDetails(concert.id)
    }

    // Cargar concierto por ID desde Firestore
    fun loadConcertById(concertId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = concertRepository.getConcertById(concertId)) {
                is Result.Success -> {
                    selectConcert(result.data)
                    _uiState.update { it.copy(isLoading = false) }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exception.message
                        )
                    }
                }
                is Result.Loading -> {}
            }
        }
    }

    // Cargar detalles del concierto (asistentes, etc.)
    private fun loadConcertDetails(concertId: String) {
        viewModelScope.launch {
            // Cargar asistentes
            when (val result = concertRepository.getUsersAttending(concertId)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            attendeeIds = result.data,
                            attendeesCount = result.data.size
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(errorMessage = result.exception.message) }
                }
                is Result.Loading -> { /* Already handled */ }
            }
        }
    }

    // Marcar asistencia a concierto
    fun markAttendance(concertId: String) {
        val userId = authRepository.currentUser?.uid ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Primero guardar el concierto en cache
            _uiState.value.selectedConcert?.let { concert ->
                concertRepository.saveConcert(concert)
            }

            // Marcar asistencia
            when (val result = concertRepository.markAttendance(userId, concertId)) {
                is Result.Success -> {
                    loadUserConcerts()
                    loadConcertDetails(concertId)
                    _uiState.update { it.copy(isLoading = false) }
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

    // Cancelar asistencia
    fun cancelAttendance(concertId: String) {
        val userId = authRepository.currentUser?.uid ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            when (val result = concertRepository.cancelAttendance(userId, concertId)) {
                is Result.Success -> {
                    loadUserConcerts()
                    loadConcertDetails(concertId)
                    _uiState.update { it.copy(isLoading = false) }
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

    // Verificar si el usuario va a un concierto
    fun isUserAttending(concertId: String): Boolean {
        return _uiState.value.userConcerts.contains(concertId)
    }

    // Clear error
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
