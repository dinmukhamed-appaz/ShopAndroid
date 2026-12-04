package com.example.shopapp.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopapp.model.Receipt
import com.example.shopapp.repository.CartRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ReceiptUiState {
    data object Loading : ReceiptUiState
    data class Success(val receipt: Receipt) : ReceiptUiState
    data class Error(val message: String) : ReceiptUiState
}

class ReceiptViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val _uiState = MutableStateFlow<ReceiptUiState>(ReceiptUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        val orderId = savedStateHandle.get<Long>("orderId")

        if (orderId == null) {
            _uiState.value = ReceiptUiState.Error("Order ID is missing")
        } else {
            loadReceipt(orderId)
        }
    }

    private fun loadReceipt(orderId: Long) {
        viewModelScope.launch {
            _uiState.value = try {
                val receipt = CartRepository.getReceipt(orderId)

                if (receipt == null) {
                    ReceiptUiState.Error("Receipt not found")
                } else {
                    ReceiptUiState.Success(receipt)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ReceiptUiState.Error("Could not load receipt")
            }
        }
    }
}