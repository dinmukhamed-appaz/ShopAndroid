package com.example.shopapp.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [CartEntity::class, OrderEntity::class, OrderItemEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao

    suspend fun checkout(): Long? {
        val cart = cartDao()
        val cartItems = cart.getItemsForCheckout()

        if (cartItems.isEmpty()) {
            return null
        }

        val orders = orderDao()
        val orderId = orders.insertOrder(
            OrderEntity(createdAtMillis = System.currentTimeMillis())
        )

        val orderItems = cartItems.map { item ->
            val priceCents = item.price
                .removePrefix("\$")
                .toBigDecimal()
                .movePointRight(2)
                .longValueExact()

            OrderItemEntity(
                orderId = orderId,
                productId = item.productId,
                name = item.name,
                unitPriceCents = priceCents,
                quantity = item.quantity
            )
        }

        orders.insertItems(orderItems)
        cart.clear()
        return orderId
    }
    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE orders (
                        orderId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE order_items (
                        orderId INTEGER NOT NULL,
                        productId INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        unitPriceCents INTEGER NOT NULL,
                        quantity INTEGER NOT NULL,
                        PRIMARY KEY (orderId, productId),
                        FOREIGN KEY (orderId) REFERENCES orders (orderId)
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shop_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
    }
}