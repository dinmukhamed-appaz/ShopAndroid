package com.example.shopapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.shopapp.model.Receipt
import com.example.shopapp.ui.viewmodel.ReceiptUiState
import java.math.BigDecimal
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReceiptScreen(
    state: ReceiptUiState,
    onBackToShop: () -> Unit,
    onDownloadPdf: (Receipt) -> Unit
) {
    Scaffold { innerPadding ->
        when (state) {
            ReceiptUiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                }
            }

            is ReceiptUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(state.message)
                    OutlinedButton(onClick = onBackToShop) {
                        Text("Back to shop")
                    }
                }
            }

            is ReceiptUiState.Success -> {
                ReceiptContent(
                    receipt = state.receipt,
                    modifier = Modifier.padding(innerPadding),
                    onBackToShop = onBackToShop,
                    onDownloadPdf = onDownloadPdf
                )
            }
        }
    }
}

@Composable
private fun ReceiptContent(
    receipt: Receipt,
    modifier: Modifier,
    onBackToShop: () -> Unit,
    onDownloadPdf: (Receipt) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Receipt", style = MaterialTheme.typography.headlineLarge)
                Text("Order #${receipt.orderId}")
                Text(
                    DateFormat.getDateTimeInstance(
                        DateFormat.MEDIUM,
                        DateFormat.SHORT
                    ).format(Date(receipt.createdAtMillis))
                )
            }
        }

        items(receipt.items, key = { it.productId }) { item ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${item.quantity} × ${formatReceiptPrice(item.unitPriceCents)}")
                    Text(formatReceiptPrice(item.lineTotalCents))
                }

                HorizontalDivider()
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total", style = MaterialTheme.typography.titleLarge)
                Text(
                    formatReceiptPrice(receipt.totalCents),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onDownloadPdf(receipt) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Download PDF")
                }

                OutlinedButton(
                    onClick = onBackToShop,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back to shop")
                }
            }
        }
    }
}

private fun formatReceiptPrice(cents: Long): String {
    val dollars = BigDecimal.valueOf(cents, 2)
    return NumberFormat.getCurrencyInstance(Locale.US).format(dollars)
}