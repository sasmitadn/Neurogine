package com.neurogine.ui.screen.add

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.neurogine.data.db.AppDatabase
import com.neurogine.data.db.TransactionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddTransactionViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(TransactionFormState())
    val state = _state.asStateFlow()
    val db = AppDatabase.getDatabase(application)

    fun onEvent(event: TransactionFormEvent) {
        when (event) {
            is TransactionFormEvent.OnNameChange -> _state.update { it.copy(name = event.name, nameError = null) }
            is TransactionFormEvent.OnAmountChange -> _state.update { it.copy(amount = event.amount, amountError = null) }
            is TransactionFormEvent.OnTypeChange -> _state.update { it.copy(type = event.type) }
            is TransactionFormEvent.OnNotesChange -> _state.update { it.copy(notes = event.notes) }
            is TransactionFormEvent.OnDatetimeChange -> _state.update { it.copy(datetime = event.datetime, datetimeError = null) }
            TransactionFormEvent.SaveTransaction -> submitData()
        }
    }

    fun submitData(): Boolean {
        val currentState = _state.value
        val hasError = validateInput(currentState)

        if (!hasError) {
            val entity = TransactionEntity(
                name = currentState.name,
                notes = currentState.notes,
                type = currentState.type,
                amount = currentState.amount,
                datetime = currentState.datetime
            )
            viewModelScope.launch { db.transactionDao().insert(entity) }
        }
        return !hasError
    }

    private fun validateInput(state: TransactionFormState): Boolean {
        var hasError = false
        if (state.name.isBlank()) {
            _state.update { it.copy(nameError = "Nama tidak boleh kosong") }
            hasError = true
        }
        if (state.amount.toDoubleOrNull() == null || state.amount.toDouble() <= 0) {
            _state.update { it.copy(amountError = "Nominal tidak valid") }
            hasError = true
        }
        if (state.datetime.isBlank()) {
            _state.update { it.copy(datetimeError = "Tanggal wajib diisi") }
            hasError = true
        }
        return hasError
    }
}