package com.example.vibes.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vibes.data.model.Concert
import com.example.vibes.data.repository.AuthRepository
import com.example.vibes.data.repository.ConcertApiRepository
import com.example.vibes.data.repository.ConcertRepository
import com.example.vibes.utils.LocationHelper
import com.example.vibes.utils.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val concerts: List<Concert> = emptyList(),
    val userConcerts: Set<String> = emptySet(),
    val errorMessage: String? = null,
    val city: String = "Detecting location...",
    val hasLocationPermission: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null
)

class HomeViewModel(
    private val concertApiRepository: ConcertApiRepository = ConcertApiRepository(),
    private val concertRepository: ConcertRepository = ConcertRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var locationHelper: LocationHelper? = null

    fun initialize(context: Context) {
        locationHelper = LocationHelper(context)
        val hasPermission = locationHelper?.hasLocationPermission() ?: false

        _uiState.update { it.copy(hasLocationPermission = hasPermission) }

        loadUserConcerts()

        if (hasPermission) {
            loadConcertsByLocation()
        } else {
            // Fallback a Valencia si no hay permisos
            loadConcerts("Valencia")
        }
    }

    // Cargar conciertos por ubicación
    fun loadConcertsByLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val location = locationHelper?.getCurrentLocation()

            if (location != null) {
                _uiState.update {
                    it.copy(
                        city = location.city,
                        latitude = location.latitude,
                        longitude = location.longitude
                    )
                }

                when (val result = concertApiRepository.searchConcertsByLocation(
                    latitude = location.latitude,
                    longitude = location.longitude
                )) {
                    is Result.Success -> {
                        result.data.forEach { concert ->
                            concertRepository.saveConcert(concert)
                        }

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                concerts = result.data
                            )
                        }
                    }
                    is Result.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Error: ${result.exception.message}"
                            )
                        }
                    }
                    is Result.Loading -> {}
                }
            } else {
                // Fallback si no se puede obtener ubicación
                loadConcerts("Valencia")
            }
        }
    }

    // Cargar conciertos por ciudad (fallback)
    fun loadConcerts(city: String = "Valencia") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, city = city) }

            when (val result = concertApiRepository.searchConcerts(city)) {
                is Result.Success -> {
                    result.data.forEach { concert ->
                        concertRepository.saveConcert(concert)
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            concerts = result.data
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error: ${result.exception.message}"
                        )
                    }
                }
                is Result.Loading -> {}
            }
        }
    }

    // Cargar conciertos del usuario
    private fun loadUserConcerts() {
        val userId = authRepository.currentUser?.uid ?: return

        viewModelScope.launch {
            when (val result = concertRepository.getUserConcerts(userId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(userConcerts = result.data.toSet()) }
                }
                is Result.Error -> {}
                is Result.Loading -> {}
            }
        }
    }

    // Toggle asistencia
    fun toggleAttendance(concert: Concert) {
        val userId = authRepository.currentUser?.uid ?: return
        val isGoing = _uiState.value.userConcerts.contains(concert.id)

        viewModelScope.launch {
            if (isGoing) {
                when (concertRepository.cancelAttendance(userId, concert.id)) {
                    is Result.Success -> {
                        _uiState.update {
                            it.copy(userConcerts = it.userConcerts - concert.id)
                        }
                    }
                    is Result.Error -> {}
                    is Result.Loading -> {}
                }
            } else {
                concertRepository.saveConcert(concert)
                when (concertRepository.markAttendance(userId, concert.id)) {
                    is Result.Success -> {
                        _uiState.update {
                            it.copy(userConcerts = it.userConcerts + concert.id)
                        }
                    }
                    is Result.Error -> {}
                    is Result.Loading -> {}
                }
            }
        }
    }

    // Refrescar
    fun refresh() {
        loadUserConcerts()

        if (_uiState.value.hasLocationPermission) {
            loadConcertsByLocation()
        } else {
            loadConcerts(_uiState.value.city)
        }
    }

    // Actualizar permisos
    fun onLocationPermissionGranted() {
        _uiState.update { it.copy(hasLocationPermission = true) }
        loadConcertsByLocation()
    }

    // Limpiar error
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}