package com.example.shopapp.model

data class Receipt(
    val orderId: Long,
    val createdAtMillis: Long,
    val items: List<ReceiptItem>
) {
    val totalCents: Long
        get() = items.sumOf { it.lineTotalCents }
}

data class ReceiptItem(
    val productId: Int,
    val name: String,
    val unitPriceCents: Long,
    val quantity: Int
) {
    val lineTotalCents: Long
        get() = unitPriceCents * quantity
}