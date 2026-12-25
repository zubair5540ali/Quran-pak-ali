package com.example.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import java.io.File

private const val TAG = "ImageAttachmentHelper"
private const val MAX_IMAGE_DIMENSION_PX = 1600

/**
 * Safe local image loader & downscaler for "Ask from Image".
 * Keeps inline bitmaps crisp for Arabic/Urdu/English book text while well below Gemini's 20MB limit.
 * Temporary camera captures live strictly inside cacheDir/ai_captures and are deleted after reading.
 */
object ImageAttachmentHelper {

    fun createCameraCaptureUri(context: Context): Pair<Uri, File> {
        val dir = File(context.cacheDir, "ai_captures").apply { mkdirs() }
        // Clean stale temp captures older than 1 hour.
        val cutoff = System.currentTimeMillis() - 3_600_000L
        dir.listFiles()?.forEach { file ->
            if (file.lastModified() < cutoff) file.delete()
        }
        val imageFile = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
        return uri to imageFile
    }

    fun decodeScaledBitmapFromUri(context: Context, uri: Uri): Bitmap? = try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) {
            null
        } else {
            val sampleSize = computeInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, MAX_IMAGE_DIMENSION_PX)
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
            decoded?.let { scaleDownIfNeeded(it, MAX_IMAGE_DIMENSION_PX) }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to decode attached image", e)
        null
    }

    private fun computeInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var sample = 1
        var w = width
        var h = height
        while (w / 2 >= maxDim || h / 2 >= maxDim) {
            w /= 2
            h /= 2
            sample *= 2
        }
        return sample.coerceAtLeast(1)
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val maxSide = maxOf(bitmap.width, bitmap.height)
        if (maxSide <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / maxSide.toFloat()
        val targetW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
        if (scaled !== bitmap) {
            bitmap.recycle()
        }
        return scaled
    }

    fun deleteTempFileSafely(file: File?) {
        if (file == null) return
        runCatching {
            if (file.exists()) file.delete()
        }
    }
}
