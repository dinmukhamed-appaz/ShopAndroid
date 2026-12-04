package com.example.shopapp.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.shopapp.model.Receipt
import com.example.shopapp.model.ReceiptItem

@Dao
abstract class OrderDao {

    @Insert
    abstract suspend fun insertOrder(order: OrderEntity): Long

    @Insert
    abstract suspend fun insertItems(items: List<OrderItemEntity>)

    @Query("SELECT * FROM orders WHERE orderId = :orderId")
    protected abstract suspend fun findOrder(orderId: Long): OrderEntity?

    @Query("SELECT * FROM order_items WHERE orderId = :orderId ORDER BY productId")
    protected abstract suspend fun findItems(orderId: Long): List<OrderItemEntity>

    suspend fun getReceipt(orderId: Long): Receipt? {
        val order = findOrder(orderId) ?: return null

        val items = findItems(orderId).map { item ->
            ReceiptItem(
                productId = item.productId,
                name = item.name,
                unitPriceCents = item.unitPriceCents,
                quantity = item.quantity
            )
        }

        return Receipt(
            orderId = order.orderId,
            createdAtMillis = order.createdAtMillis,
            items = items
        )
    }
}