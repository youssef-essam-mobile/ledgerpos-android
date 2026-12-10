package com.youssef.ledgerpos.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youssef.ledgerpos.data.repository.SalesRepository
import com.youssef.ledgerpos.domain.model.Sale
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HistoryUiState(
    val sales: List<Sale> = emptyList(),
    val revenueMinor: Long = 0L,
    val taxMinor: Long = 0L,
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    repository: SalesRepository,
) : ViewModel() {

    val state: StateFlow<HistoryUiState> =
        combine(repository.observeSales(), repository.observeRevenueMinor()) { sales, revenue ->
            HistoryUiState(
                sales = sales,
                revenueMinor = revenue,
                taxMinor = sales.sumOf { it.taxMinor },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())
}
