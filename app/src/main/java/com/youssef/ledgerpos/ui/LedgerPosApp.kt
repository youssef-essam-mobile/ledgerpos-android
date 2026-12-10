package com.youssef.ledgerpos.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.youssef.ledgerpos.domain.model.PaymentMethod
import com.youssef.ledgerpos.ui.cart.CartScreen
import com.youssef.ledgerpos.ui.cart.CartViewModel
import com.youssef.ledgerpos.ui.catalog.CatalogScreen
import com.youssef.ledgerpos.ui.catalog.CatalogViewModel
import com.youssef.ledgerpos.ui.history.HistoryScreen
import com.youssef.ledgerpos.ui.history.HistoryViewModel
import com.youssef.ledgerpos.ui.receipt.ReceiptScreen

private enum class Tab(val label: String) {
    Catalog("Catalogue"),
    Sale("Sale"),
    History("History"),
}

@Composable
fun LedgerPosApp(
    catalogViewModel: CatalogViewModel = hiltViewModel(),
    cartViewModel: CartViewModel = hiltViewModel(),
    historyViewModel: HistoryViewModel = hiltViewModel(),
) {
    val catalogState by catalogViewModel.state.collectAsStateWithLifecycle()
    val lines by cartViewModel.lines.collectAsStateWithLifecycle()
    val totals by cartViewModel.totals.collectAsStateWithLifecycle()
    val lastSale by cartViewModel.lastSale.collectAsStateWithLifecycle()
    val cartError by cartViewModel.error.collectAsStateWithLifecycle()
    val historyState by historyViewModel.state.collectAsStateWithLifecycle()

    var tab by remember { mutableStateOf(Tab.Catalog) }

    val sale = lastSale
    if (sale != null) {
        ReceiptScreen(
            sale = sale,
            onDone = {
                cartViewModel.dismissReceipt()
                tab = Tab.Catalog
            },
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { entry ->
                    NavigationBarItem(
                        selected = tab == entry,
                        onClick = { tab = entry },
                        icon = {
                            Text(
                                text = when (entry) {
                                    Tab.Catalog -> "≡"
                                    Tab.Sale -> "∑"
                                    Tab.History -> "◷"
                                },
                                style = MaterialTheme.typography.titleLarge,
                            )
                        },
                        label = { Text(entry.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        when (tab) {
            Tab.Catalog -> CatalogScreen(
                state = catalogState,
                onQueryChange = catalogViewModel::onQueryChange,
                onSync = catalogViewModel::sync,
                onAdd = { product ->
                    cartViewModel.add(product)
                    tab = Tab.Sale
                },
                onDismissMessage = catalogViewModel::dismissMessage,
                modifier = Modifier.padding(innerPadding),
            )

            Tab.Sale -> CartScreen(
                lines = lines,
                totals = totals,
                errorMessage = cartError,
                onIncrement = cartViewModel::increment,
                onDecrement = cartViewModel::decrement,
                onClear = cartViewModel::clear,
                onDismissError = cartViewModel::dismissError,
                onCheckout = { cash -> cartViewModel.checkout(PaymentMethod.CASH, cash) },
                onPayByCard = { cartViewModel.checkout(PaymentMethod.CARD) },
                modifier = Modifier.padding(innerPadding),
            )

            Tab.History -> HistoryScreen(
                state = historyState,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
