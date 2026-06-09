package com.neurogine.ui.screen.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.neurogine.data.db.AppDatabase
import com.neurogine.data.db.TransactionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

data class HomeUiState(
    var isLoading: Boolean = false,
    val rawHistoryList: List<TransactionEntity> = emptyList(),
    val filteredList: List<TransactionEntity> = emptyList(),
    val searchQuery: String = "",
    val startDateMillis: Long? = null,
    val endDateMillis: Long? = null,
)

class HomeViewModel(application: Application): AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    val db = AppDatabase.getDatabase(application)
    val transaction = db.transactionDao()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            transaction.getAll().collect { data ->
                _uiState.update {
                    it.copy(
                        rawHistoryList = data
                    )
                }
                applyFilters()
            }
        }
    }

    fun delete(item: TransactionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            transaction.deleteItem(item)
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun setDateFilter(startMillis: Long?, endMillis: Long?) {
        _uiState.update { it.copy(startDateMillis = startMillis, endDateMillis = endMillis) }
        applyFilters()
    }

    private fun applyFilters() {
        val currentState = _uiState.value
        var currentList = currentState.rawHistoryList

        if (currentState.startDateMillis != null && currentState.endDateMillis != null) {
            currentList = currentList.filter { item ->
                val itemDateMillis = parseDateStringToMillis(item.datetime.toString())
                itemDateMillis in currentState.startDateMillis..currentState.endDateMillis
            }
        }

        if (currentState.searchQuery.isNotEmpty()) {
            currentList = currentList.filter { item ->
                item.name.toString().contains(currentState.searchQuery, ignoreCase = true) ||
                        item.notes.toString().contains(currentState.searchQuery, ignoreCase = true)
            }
        }

        _uiState.update { it.copy(filteredList = currentList) }
    }

    private fun parseDateStringToMillis(dateString: String): Long {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            format.parse(dateString)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }
}