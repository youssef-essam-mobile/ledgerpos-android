package com.youssef.ledgerpos.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youssef.ledgerpos.data.repository.CatalogRepository
import com.youssef.ledgerpos.data.repository.SyncResult
import com.youssef.ledgerpos.domain.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CatalogUiState(
    val products: List<Product> = emptyList(),
    val query: String = "",
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
)

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val repository: CatalogRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val isSyncing = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)

    val state: StateFlow<CatalogUiState> =
        combine(repository.observeProducts(query.value), query, isSyncing, statusMessage) { products, text, syncing, message ->
            CatalogUiState(products = products, query = text, isSyncing = syncing, statusMessage = message)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CatalogUiState())

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun dismissMessage() {
        statusMessage.value = null
    }

    fun sync() {
        if (isSyncing.value) return
        viewModelScope.launch {
            isSyncing.value = true
            statusMessage.value = when (val result = repository.refresh()) {
                is SyncResult.Success -> "Catalogue updated: ${result.imported} products"
                is SyncResult.Failure -> "Sync failed: ${result.reason}"
            }
            isSyncing.value = false
        }
    }
}
