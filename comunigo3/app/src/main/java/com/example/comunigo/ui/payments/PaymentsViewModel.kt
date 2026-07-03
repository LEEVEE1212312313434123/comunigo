package com.example.comunigo.ui.payments

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.comunigo.data.model.PaymentDto
import com.example.comunigo.repository.PaymentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class PaymentsState {
    object Idle : PaymentsState()
    object Loading : PaymentsState()
    data class HistoryLoaded(val payments: List<PaymentDto>) : PaymentsState()
    object PaymentSuccess : PaymentsState()
    data class Error(val message: String) : PaymentsState()
}

class PaymentsViewModel(application: Application) : AndroidViewModel(application) {

    private val paymentRepository = PaymentRepository(application)

    private val _paymentsState = MutableStateFlow<PaymentsState>(PaymentsState.Idle)
    val paymentsState: StateFlow<PaymentsState> = _paymentsState.asStateFlow()

    fun loadHistory() {
        _paymentsState.value = PaymentsState.Loading
        viewModelScope.launch {
            paymentRepository.getPaymentHistory().onSuccess { list ->
                _paymentsState.value = PaymentsState.HistoryLoaded(list)
            }.onFailure { error ->
                _paymentsState.value = PaymentsState.Error(error.message ?: "Error al cargar historial")
            }
        }
    }

    fun processPayment(targetUserId: String, amount: Double, method: String = "qr", direction: String = "pay") {
        _paymentsState.value = PaymentsState.Loading
        viewModelScope.launch {
            paymentRepository.processPayment(targetUserId, amount, method, direction).onSuccess {
                _paymentsState.value = PaymentsState.PaymentSuccess
                // Recargar historial tras el pago exitoso
                loadHistory()
            }.onFailure { error ->
                _paymentsState.value = PaymentsState.Error(error.message ?: "Error al procesar pago")
            }
        }
    }
}
