package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.example.data.TacticalCategory
import com.example.data.TacticalScheme
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Imports tactical scheme images and documents (PDFs) from zero-permission Android pickers.
 * - Images are downscaled safely, compressed as both WebP lossy and JPEG, and saved in whichever
 *   format occupies the fewest bytes on disk.
 * - PDFs are copied to app-private storage and rendered natively with Android's PdfRenderer.
 */
object TacticsStorageManager {

    private const val TACTICS_DIR = "tactics"
    private const val MAX_LONG_EDGE_PX = 1280
    private const val WEBP_QUALITY = 72
    private const val JPEG_QUALITY = 72

    fun importAndOptimize(
        context: Context,
        uri: Uri,
        fallbackIndex: Int,
        category: TacticalCategory = TacticalCategory.CANTOS
    ): Result<TacticalScheme> = runCatching {
        val resolver = context.contentResolver
        val displayName = queryDisplayName(context, uri)
        val originalName = displayName
            ?.substringBeforeLast(".")
            ?.trim()
            ?.take(36)
            .orEmpty()
        val title = originalName.ifBlank { "Esquema #$fallbackIndex" }

        val mime = resolver.getType(uri)?.lowercase().orEmpty()
        val isPdf = mime == "application/pdf" ||
            displayName?.endsWith(".pdf", ignoreCase = true) == true

        val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("Não foi possível ler o ficheiro selecionado.")
        val originalSize = rawBytes.size.toLong()

        val dir = File(context.filesDir, TACTICS_DIR).apply { if (!exists()) mkdirs() }

        if (isPdf) {
            val outFile = File(dir, "tactic_${UUID.randomUUID()}.pdf")
            FileOutputStream(outFile).use { stream ->
                stream.write(rawBytes)
                stream.flush()
            }
            return@runCatching TacticalScheme(
                title = title,
                category = category,
                notes = "",
                filePath = outFile.absolutePath,
                format = "PDF",
                originalBytes = originalSize,
                compressedBytes = outFile.length(),
                createdAt = System.currentTimeMillis()
            )
        }

        val decoded = decodeSampledBitmap(rawBytes, MAX_LONG_EDGE_PX)
            ?: error("Formato de imagem ou documento não suportado.")
        val resized = scaleDownIfNeeded(decoded, MAX_LONG_EDGE_PX)
        if (resized !== decoded) decoded.recycle()

        // Try WebP lossy and JPEG, pick whichever produces the fewest bytes!
        val webpBytes = compressWebp(resized, WEBP_QUALITY)
        val jpgBytes = compressJpeg(resized, JPEG_QUALITY)
        resized.recycle()

        val useWebp = webpBytes.isNotEmpty() && (jpgBytes.isEmpty() || webpBytes.size <= jpgBytes.size)
        val winnerBytes = if (useWebp) webpBytes else jpgBytes
        val ext = if (useWebp) "webp" else "jpg"
        val formatLabel = if (useWebp) "WEBP" else "JPG"

        val outFile = File(dir, "tactic_${UUID.randomUUID()}.$ext")
        FileOutputStream(outFile).use { stream ->
            stream.write(winnerBytes)
            stream.flush()
        }

        TacticalScheme(
            title = title,
            category = category,
            notes = "",
            filePath = outFile.absolutePath,
            format = formatLabel,
            originalBytes = originalSize,
            compressedBytes = winnerBytes.size.toLong(),
            createdAt = System.currentTimeMillis()
        )
    }

    fun getPdfPageCount(filePath: String): Int = runCatching {
        val file = File(filePath)
        if (!file.exists()) return 0
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer -> renderer.pageCount }
        }
    }.getOrDefault(0)

    fun renderPdfPage(filePath: String, pageIndex: Int = 0, targetWidthPx: Int = 900): Bitmap? =
        runCatching {
            val file = File(filePath)
            if (!file.exists()) return null
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    if (renderer.pageCount <= 0) return null
                    val safeIdx = pageIndex.coerceIn(0, renderer.pageCount - 1)
                    renderer.openPage(safeIdx).use { page ->
                        val scale = targetWidthPx.toFloat() / page.width.coerceAtLeast(1).toFloat()
                        val outW = targetWidthPx.coerceAtLeast(1)
                        val outH = (page.height * scale).roundToInt().coerceAtLeast(1)
                        val bmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(bmp)
                        canvas.drawColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp
                    }
                }
            }
        }.getOrNull()

    fun deleteFile(filePath: String) {
        runCatching {
            val file = File(filePath)
            if (file.exists()) file.delete()
        }
    }

    fun formatSize(bytes: Long): String {
        val safe = bytes.coerceAtLeast(0L)
        return when {
            safe < 1024L -> "$safe B"
            safe < 1024L * 1024L -> "${(safe / 1024.0).roundToInt()} KB"
            else -> "%.2f MB".format(safe / (1024.0 * 1024.0))
        }
    }

    private fun decodeSampledBitmap(bytes: ByteArray, maxEdge: Int): Bitmap? {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOpts)
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

        var sample = 1
        val longEdge = max(boundsOpts.outWidth, boundsOpts.outHeight)
        while ((longEdge / sample) > maxEdge * 2) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxEdge: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val longEdge = max(w, h)
        if (longEdge <= maxEdge) return bitmap
        val scale = maxEdge.toFloat() / longEdge.toFloat()
        val matrix = Matrix().apply { postScale(scale, scale) }
        return Bitmap.createBitmap(bitmap, 0, 0, w, h, matrix, true)
    }

    @Suppress("DEPRECATION")
    private fun compressWebp(bitmap: Bitmap, quality: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            Bitmap.CompressFormat.WEBP
        }
        val ok = bitmap.compress(format, quality, out)
        return if (ok) out.toByteArray() else ByteArray(0)
    }

    private fun compressJpeg(bitmap: Bitmap, quality: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val ok = bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        return if (ok) out.toByteArray() else ByteArray(0)
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
    }.getOrNull()
}
