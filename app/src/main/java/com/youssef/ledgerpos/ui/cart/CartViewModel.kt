package com.youssef.ledgerpos.ui.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youssef.ledgerpos.data.repository.CatalogRepository
import com.youssef.ledgerpos.data.repository.SalesRepository
import com.youssef.ledgerpos.domain.CartSession
import com.youssef.ledgerpos.domain.CartTotals
import com.youssef.ledgerpos.domain.CheckoutException
import com.youssef.ledgerpos.domain.CheckoutUseCase
import com.youssef.ledgerpos.domain.model.PaymentMethod
import com.youssef.ledgerpos.domain.model.Product
import com.youssef.ledgerpos.domain.model.CartLine
import com.youssef.ledgerpos.domain.model.Sale
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val checkoutUseCase: CheckoutUseCase,
    private val salesRepository: SalesRepository,
    private val catalogRepository: CatalogRepository,
) : ViewModel() {

    private val _cart = MutableStateFlow(CartSession())
    val lines: StateFlow<List<CartLine>> = _cart
        .map { it.lines }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _totals = MutableStateFlow(checkoutUseCase.totals(emptyList()))
    val totals: StateFlow<CartTotals> = _totals.asStateFlow()

    private val _lastSale = MutableStateFlow<Sale?>(null)
    val lastSale: StateFlow<Sale?> = _lastSale.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun add(product: Product) = update { it.add(product) }

    fun increment(productId: String) = update { it.increment(productId) }

    fun decrement(productId: String) = update { it.decrement(productId) }

    fun clear() = update { it.cleared() }

    fun dismissReceipt() {
        _lastSale.value = null
    }

    fun dismissError() {
        _error.value = null
    }

    fun checkout(payment: PaymentMethod, cashReceivedMinor: Long = 0L) {
        viewModelScope.launch {
            try {
                val sale = checkoutUseCase.checkout(_cart.value.lines, payment, cashReceivedMinor)
                salesRepository.record(sale)
                sale.lines.forEach { line ->
                    catalogRepository.decrementStock(line.productId, line.quantity)
                }
                _lastSale.value = sale
                clear()
            } catch (failure: CheckoutException) {
                _error.value = failure.message
            }
        }
    }

    private fun update(transform: (CartSession) -> CartSession) {
        _cart.value = transform(_cart.value)
        _totals.value = checkoutUseCase.totals(_cart.value.lines)
    }
}
