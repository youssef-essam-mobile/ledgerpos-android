package com.youssef.ledgerpos.ui.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.youssef.ledgerpos.core.Money
import com.youssef.ledgerpos.domain.CartTotals
import com.youssef.ledgerpos.domain.model.CartLine

@Composable
fun CartScreen(
    lines: List<CartLine>,
    totals: CartTotals,
    errorMessage: String?,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onClear: () -> Unit,
    onDismissError: () -> Unit,
    onCheckout: (cashReceivedMinor: Long) -> Unit,
    onPayByCard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var cashDialogVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Column(modifier = Modifier.padding(top = 8.dp)) {
            Text("Current sale", style = MaterialTheme.typography.headlineMedium)
            Text(
                "${totals.itemCount} items",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        errorMessage?.let { message ->
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onDismissError) { Text("OK") }
                }
            }
        }

        if (lines.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    "The cart is empty. Add products from the catalogue.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(lines, key = { it.productId }) { line ->
                    CartLineRow(
                        line = line,
                        onIncrement = { onIncrement(line.productId) },
                        onDecrement = { onDecrement(line.productId) },
                    )
                }
            }
        }

        TotalsCard(totals = totals)

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = { cashDialogVisible = true },
                enabled = lines.isNotEmpty(),
                modifier = Modifier.weight(1f).height(52.dp),
            ) { Text("Cash") }
            Button(
                onClick = onPayByCard,
                enabled = lines.isNotEmpty(),
                modifier = Modifier.weight(1f).height(52.dp),
            ) { Text("Card") }
        }

        TextButton(
            onClick = onClear,
            enabled = lines.isNotEmpty(),
            modifier = Modifier.padding(bottom = 8.dp),
        ) { Text("Void this sale") }
    }

    if (cashDialogVisible) {
        CashDialog(
            totalMinor = totals.totalMinor,
            onDismiss = { cashDialogVisible = false },
            onConfirm = { received ->
                cashDialogVisible = false
                onCheckout(received)
            },
        )
    }
}

@Composable
private fun CartLineRow(line: CartLine, onIncrement: () -> Unit, onDecrement: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = line.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${Money.format(line.unitPriceMinor)} each",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onDecrement) { Text("−") }
            Text(
                text = line.quantity.toString(),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            TextButton(onClick = onIncrement) { Text("+") }
            Spacer(Modifier.padding(horizontal = 4.dp))
            Text(
                text = Money.format(line.lineTotalMinor),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun TotalsCard(totals: CartTotals) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            TotalRow("Subtotal", Money.format(totals.subtotalMinor))
            TotalRow("VAT 14%", Money.format(totals.taxMinor))
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = Money.format(totals.totalMinor),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    }
}

@Composable
private fun TotalRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun CashDialog(
    totalMinor: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    var text by remember { mutableStateOf("") }
    val received = Money.parse(text)
    val change = received?.let { it - totalMinor }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cash payment") },
        text = {
            Column {
                Text("Total due ${Money.format(totalMinor)}", style = MaterialTheme.typography.bodyLarge)
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Cash received") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.padding(top = 12.dp),
                )
                if (change != null && change >= 0) {
                    Text(
                        text = "Change ${Money.format(change)}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { received?.let(onConfirm) },
                enabled = change != null && change >= 0,
            ) { Text("Complete sale") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
