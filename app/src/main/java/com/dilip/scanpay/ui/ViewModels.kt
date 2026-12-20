package com.dilip.scanpay.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dilip.scanpay.data.TransactionDao
import com.dilip.scanpay.data.TransactionEntity
import com.dilip.scanpay.domain.BasketRepository
import com.dilip.scanpay.domain.CartLine
import com.dilip.scanpay.domain.CheckoutOutcome
import com.dilip.scanpay.domain.CheckoutUseCase
import com.dilip.scanpay.domain.ScanResult
import com.dilip.scanpay.domain.asMoney
import com.dilip.scanpay.domain.totalMinor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BasketUiState(
    val lines: List<CartLine> = emptyList(),
    val paying: Boolean = false,
) {
    val totalMinor: Long get() = lines.totalMinor()
}

@HiltViewModel
class BasketViewModel @Inject constructor(
    private val repository: BasketRepository,
    private val checkout: CheckoutUseCase,
) : ViewModel() {

    private val paying = MutableStateFlow(false)

    val state: StateFlow<BasketUiState> =
        combine(repository.observeLines(), paying) { lines, busy -> BasketUiState(lines, busy) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BasketUiState())

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    fun onScanned(code: String) {
        viewModelScope.launch {
            when (val result = repository.addByBarcode(code)) {
                is ScanResult.Added -> _messages.send("Added ${result.name}")
                is ScanResult.NotFound -> _messages.send("Unknown barcode ${result.code}")
            }
        }
    }

    fun changeQty(barcode: String, delta: Int) {
        viewModelScope.launch { repository.changeQty(barcode, delta) }
    }

    fun pay() {
        if (paying.value) return // guard against double taps
        val total = state.value.totalMinor
        if (total <= 0) return
        viewModelScope.launch {
            paying.value = true
            try {
                when (val outcome = checkout(total)) {
                    is CheckoutOutcome.Success ->
                        _messages.send("Paid ${total.asMoney()}  (ref ${outcome.reference})")
                    is CheckoutOutcome.Failed -> _messages.send("Payment failed: ${outcome.reason}")
                }
            } finally {
                paying.value = false
            }
        }
    }
}

@HiltViewModel
class HistoryViewModel @Inject constructor(dao: TransactionDao) : ViewModel() {
    val transactions: StateFlow<List<TransactionEntity>> =
        dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
