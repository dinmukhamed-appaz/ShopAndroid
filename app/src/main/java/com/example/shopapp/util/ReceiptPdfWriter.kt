package com.example.shopapp.util

import android.content.ContentResolver
import android.net.Uri
import com.example.shopapp.model.Receipt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

object ReceiptPdfWriter {

    suspend fun save(resolver: ContentResolver, uri: Uri, receipt: Receipt) {
        withContext(Dispatchers.IO) {
            val stream = resolver.openOutputStream(uri)
                ?: throw IOException("Cannot open the selected file")
            stream.use { ReceiptPdfGenerator.write(receipt, it) }
        }
    }
}