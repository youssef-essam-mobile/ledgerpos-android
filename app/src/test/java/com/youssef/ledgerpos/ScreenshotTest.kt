package com.youssef.ledgerpos

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.youssef.ledgerpos.domain.CartTotals
import com.youssef.ledgerpos.domain.model.CartLine
import com.youssef.ledgerpos.domain.model.Product
import com.youssef.ledgerpos.ui.cart.CartScreen
import com.youssef.ledgerpos.ui.catalog.CatalogScreen
import com.youssef.ledgerpos.ui.catalog.CatalogUiState
import com.youssef.ledgerpos.ui.theme.LedgerPosTheme
import org.junit.Rule
import org.junit.Test

/**
 * Renders the real Compose screens on the JVM with layoutlib, so the repository has honest
 * screenshots without an emulator. Run with `./gradlew :app:recordPaparazziDebug`.
 */
class ScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        theme = "android:Theme.Material.Light.NoActionBar",
    )

    private val products = listOf(
        Product("p-1", "Koshari bowl", 8_500, "Mains", 14),
        Product("p-2", "Grilled chicken plate", 18_500, "Mains", 9),
        Product("p-3", "Mixed grill", 32_000, "Mains", 5),
        Product("p-4", "Fattoush salad", 6_500, "Starters", 20),
        Product("p-5", "Mint lemonade", 3_500, "Drinks", 30),
    )

    private val cart = listOf(
        CartLine("p-2", "Grilled chicken plate", 18_500, 2),
        CartLine("p-5", "Mint lemonade", 3_500, 1),
    )

    @Test
    fun catalog() {
        paparazzi.snapshot {
            LedgerPosTheme {
                CatalogScreen(
                    state = CatalogUiState(
                        products = products,
                        statusMessage = "Catalogue updated: 5 products",
                    ),
                    onQueryChange = {},
                    onSync = {},
                    onAdd = {},
                    onDismissMessage = {},
                )
            }
        }
    }

    @Test
    fun till() {
        paparazzi.snapshot {
            LedgerPosTheme {
                CartScreen(
                    lines = cart,
                    totals = CartTotals(
                        subtotalMinor = 40_500,
                        taxMinor = 5_670,
                        totalMinor = 46_170,
                        itemCount = 3,
                    ),
                    errorMessage = null,
                    onIncrement = {},
                    onDecrement = {},
                    onClear = {},
                    onDismissError = {},
                    onCheckout = {},
                    onPayByCard = {},
                )
            }
        }
    }
}
