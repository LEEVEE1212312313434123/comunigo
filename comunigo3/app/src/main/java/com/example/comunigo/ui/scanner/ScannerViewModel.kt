package com.example.comunigo.ui.scanner

import androidx.lifecycle.ViewModel
import com.example.comunigo.data.model.QrPayloadDto
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class ScannerState {
    object Idle : ScannerState()
    object Processing : ScannerState()
    data class Success(val payload: QrPayloadDto) : ScannerState()
    data class Error(val message: String) : ScannerState()
}

class ScannerViewModel : ViewModel() {

    private val _scannerState = MutableStateFlow<ScannerState>(ScannerState.Idle)
    val scannerState: StateFlow<ScannerState> = _scannerState.asStateFlow()
    
    private val gson = Gson()
    
    fun processQrCode(rawValue: String) {
        // Evitamos dobles escaneos mientras ya estamos procesando uno
        if (_scannerState.value is ScannerState.Processing || _scannerState.value is ScannerState.Success) {
            return
        }
        
        _scannerState.value = ScannerState.Processing
        
        try {
            // Intentamos parsear el JSON extraído
            val payload = gson.fromJson(rawValue, QrPayloadDto::class.java)
            if (payload.type == "profile") {
                if (payload.name.isNotEmpty()) {
                    _scannerState.value = ScannerState.Success(payload)
                } else {
                    _scannerState.value = ScannerState.Error("Código QR de perfil no válido.")
                }
            } else {
                if (payload.unitId.isNotEmpty()) {
                    _scannerState.value = ScannerState.Success(payload)
                } else {
                    _scannerState.value = ScannerState.Error("Código QR no tiene información válida de la unidad.")
                }
            }
        } catch (e: Exception) {
            // Si el QR no es un JSON, asumimos que el texto crudo es el ID de la unidad
            // y aplicamos una tarifa estándar ficticia como fallback
            val payload = QrPayloadDto(unitId = rawValue, routeId = "Desconocida", amount = 15.0)
            _scannerState.value = ScannerState.Success(payload)
        }
    }
    
    fun resetScanner() {
        _scannerState.value = ScannerState.Idle
    }
}
