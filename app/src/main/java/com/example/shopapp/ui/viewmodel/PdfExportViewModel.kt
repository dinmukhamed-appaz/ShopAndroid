package com.example.shopapp.ui.viewmodel

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopapp.model.Receipt
import com.example.shopapp.util.ReceiptPdfWriter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PdfSaveState {
    data object Idle : PdfSaveState
    data object Saving : PdfSaveState
    data object Success : PdfSaveState
    data class Error(val message: String) : PdfSaveState
}

class PdfExportViewModel : ViewModel() {

    private val _state = MutableStateFlow<PdfSaveState>(PdfSaveState.Idle)
    val state: StateFlow<PdfSaveState> = _state.asStateFlow()

    fun onLocationChosen(uri: Uri?, receipt: Receipt, resolver: ContentResolver) {
        if (uri == null) return

        viewModelScope.launch {
            _state.value = PdfSaveState.Saving
            try {
                ReceiptPdfWriter.save(resolver, uri, receipt)
                _state.value = PdfSaveState.Success
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                runCatching { DocumentsContract.deleteDocument(resolver, uri) } // убрать битый файл
                _state.value = PdfSaveState.Error(e.message ?: "Could not save PDF")
            }
        }
    }

    fun onMessageShown() {
        _state.value = PdfSaveState.Idle
    }
}