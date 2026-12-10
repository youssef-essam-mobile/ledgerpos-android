package com.youssef.ledgerpos.ui.receipt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.youssef.ledgerpos.core.Money
import com.youssef.ledgerpos.domain.model.PaymentMethod
import com.youssef.ledgerpos.domain.model.Sale
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val receiptTimeFormat = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm")

@Composable
fun ReceiptScreen(sale: Sale, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val time = Instant.ofEpochMilli(sale.createdAtEpochMillis)
        .atZone(ZoneId.systemDefault())
        .format(receiptTimeFormat)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Sale complete", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "${sale.payment.label} · $time",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp),
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Receipt ${sale.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                sale.lines.forEach { line ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${line.quantity} × ${line.name}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Text(Money.format(line.lineTotalMinor), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                ReceiptRow("Subtotal", Money.format(sale.subtotalMinor))
                ReceiptRow("VAT", Money.format(sale.taxMinor))
                ReceiptRow("Total", Money.format(sale.totalMinor), bold = true)
                if (sale.payment == PaymentMethod.CASH) {
                    ReceiptRow("Cash received", Money.format(sale.cashReceivedMinor))
                    ReceiptRow("Change", Money.format(sale.changeMinor))
                }
            }
        }

        Text(
            text = "Saved in the local ledger, so it shows up in the sales history straight away.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 16.dp),
        )

        Button(onClick = onDone, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("New sale")
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.SemiBold else null,
        )
    }
}
