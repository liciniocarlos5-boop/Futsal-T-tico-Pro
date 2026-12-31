package com.example.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

object QrCodeGenerator {

    fun sanitizePhoneNumber(raw: String): String =
        raw.trim().filter { it.isDigit() || it == '+' }

    fun buildTelUri(rawNumber: String): String {
        val clean = sanitizePhoneNumber(rawNumber)
        return if (clean.isEmpty()) "" else "tel:$clean"
    }

    fun generateMatrix(content: String, sizePx: Int = 512): BitMatrix? {
        if (content.isBlank() || sizePx <= 0) return null
        return try {
            val hints = mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to 2,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        } catch (_: Exception) {
            null
        }
    }

    fun generateTelQrBitmap(rawNumber: String, sizePx: Int = 512): Bitmap? {
        val uri = buildTelUri(rawNumber)
        if (uri.isEmpty()) return null
        val matrix = generateMatrix(uri, sizePx) ?: return null
        val w = matrix.width
        val h = matrix.height
        val pixels = IntArray(w * h)
        for (y in 0 until h) {
            val offset = y * w
            for (x in 0 until w) {
                pixels[offset + x] = if (matrix[x, y]) Color.BLACK else Color.WHITE
            }
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }
}
