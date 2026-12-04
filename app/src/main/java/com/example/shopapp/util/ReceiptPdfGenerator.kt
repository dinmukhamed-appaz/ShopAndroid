package com.example.shopapp.util

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.shopapp.model.Receipt
import com.example.shopapp.model.ReceiptItem
import java.io.OutputStream
import java.math.BigDecimal
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

object ReceiptPdfGenerator {

    private const val PAGE_WIDTH = 595   // A4 в пунктах
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f
    private const val ROW_HEIGHT = 24f

    private const val QTY_X = 340f
    private const val PRICE_X = 440f
    private const val TOTAL_X = PAGE_WIDTH - MARGIN

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 22f
        typeface = Typeface.DEFAULT_BOLD
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 12f }
    private val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 12f
        typeface = Typeface.DEFAULT_BOLD
    }
    private val rightPaint = Paint(textPaint).apply { textAlign = Paint.Align.RIGHT }
    private val rightBoldPaint = Paint(boldPaint).apply { textAlign = Paint.Align.RIGHT }

    fun write(receipt: Receipt, out: OutputStream) {
        val document = PdfDocument()
        try {
            var pageNumber = 1
            var page = document.startPage(pageInfo(pageNumber))
            var canvas = page.canvas
            var y = drawHeader(canvas, receipt)
            y = drawTableHeader(canvas, y)

            for (item in receipt.items) {
                if (y + ROW_HEIGHT > PAGE_HEIGHT - MARGIN) {
                    document.finishPage(page)
                    pageNumber++
                    page = document.startPage(pageInfo(pageNumber))
                    canvas = page.canvas
                    y = drawTableHeader(canvas, MARGIN + 20f)
                }
                y = drawRow(canvas, item, y)
            }

            if (y + 40f > PAGE_HEIGHT - MARGIN) {
                document.finishPage(page)
                pageNumber++
                page = document.startPage(pageInfo(pageNumber))
                canvas = page.canvas
                y = MARGIN + 20f
            }
            drawTotal(canvas, receipt, y)
            document.finishPage(page)

            document.writeTo(out)
        } finally {
            document.close()
        }
    }

    private fun pageInfo(number: Int) =
        PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, number).create()

    private fun drawHeader(canvas: Canvas, receipt: Receipt): Float {
        val date = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
            .format(Date(receipt.createdAtMillis))
        canvas.drawText("Wearify", MARGIN, MARGIN + 22f, titlePaint)
        canvas.drawText("Order #${receipt.orderId}", MARGIN, MARGIN + 50f, textPaint)
        canvas.drawText("Date: $date", MARGIN, MARGIN + 68f, textPaint)
        return MARGIN + 100f
    }

    private fun drawTableHeader(canvas: Canvas, y: Float): Float {
        canvas.drawText("Item", MARGIN, y, boldPaint)
        canvas.drawText("Qty", QTY_X, y, rightBoldPaint)
        canvas.drawText("Price", PRICE_X, y, rightBoldPaint)
        canvas.drawText("Total", TOTAL_X, y, rightBoldPaint)
        canvas.drawLine(MARGIN, y + 6f, TOTAL_X, y + 6f, textPaint)
        return y + ROW_HEIGHT
    }

    private fun drawRow(canvas: Canvas, item: ReceiptItem, y: Float): Float {
        val name = if (item.name.length > 32) item.name.take(31) + "…" else item.name
        canvas.drawText(name, MARGIN, y, textPaint)
        canvas.drawText(item.quantity.toString(), QTY_X, y, rightPaint)
        canvas.drawText(formatPrice(item.unitPriceCents), PRICE_X, y, rightPaint)
        canvas.drawText(formatPrice(item.lineTotalCents), TOTAL_X, y, rightPaint)
        return y + ROW_HEIGHT
    }

    private fun drawTotal(canvas: Canvas, receipt: Receipt, y: Float) {
        canvas.drawLine(MARGIN, y - 10f, TOTAL_X, y - 10f, textPaint)
        canvas.drawText("TOTAL", MARGIN, y + 10f, boldPaint)
        canvas.drawText(formatPrice(receipt.totalCents), TOTAL_X, y + 10f, rightBoldPaint)
    }

    // тот же формат, что и на экране чека
    private fun formatPrice(cents: Long): String =
        NumberFormat.getCurrencyInstance(Locale.US).format(BigDecimal.valueOf(cents, 2))
}