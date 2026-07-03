package com.example.comunigo.ui.sos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comunigo.data.model.SosAlertDto
import com.example.comunigo.repository.SosRepository
import com.example.comunigo.utils.LocationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SosState {
    object Idle : SosState()
    object Sending : SosState()
    data class Sent(val alert: SosAlertDto) : SosState()
    data class Error(val message: String) : SosState()
}

class SosViewModel : ViewModel() {

    private val _state = MutableStateFlow<SosState>(SosState.Idle)
    val state: StateFlow<SosState> = _state.asStateFlow()

    private val repository by lazy { SosRepository(appContext) }

    /**
     * Obtiene la última ubicación y envía una alerta SOS.
     */
    fun triggerSos() {
        _state.value = SosState.Sending
        LocationHelper.getLastLocation(appContext) { location ->
            val userId = com.example.comunigo.utils.TokenManager(appContext).getUserId() ?: ""
            if (location != null) {
                val alert = SosAlertDto(
                    userId = userId,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    status = "sent"
                )
                viewModelScope.launch {
                    repository.sendSos(alert).onSuccess {
                        _state.value = SosState.Sent(it)
                    }.onFailure { e ->
                        _state.value = SosState.Error(e.message ?: "Error al enviar SOS")
                    }
                }
            } else {
                _state.value = SosState.Error("No se pudo obtener la ubicación")
            }
        }
    }

    // Context required para LocationHelper; se inyecta en la aplicación o se pasa cuando se crea el ViewModel
    // Para simplificar, usamos una variable estática que debe ser inicializada en la Activity antes de usar.
    companion object {
        lateinit var appContext: android.content.Context
    }
}
