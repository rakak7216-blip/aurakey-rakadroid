package com.example.ui.picker

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

private const val TAG = "WallpaperHelper"
private const val WALLPAPER_FILENAME = "keyboard_wallpaper.jpg"
private const val MAX_DIM_PX = 1440

object WallpaperHelper {

    suspend fun savePickedImageToInternalStorage(
        context: Context,
        uri: Uri
    ): String? = withContext(Dispatchers.IO) {
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }

            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

            var sampleSize = 1
            while (
                bounds.outWidth / sampleSize > MAX_DIM_PX ||
                bounds.outHeight / sampleSize > MAX_DIM_PX
            ) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            val outFile = File(context.filesDir, WALLPAPER_FILENAME)
            FileOutputStream(outFile).use { fos ->
                decoded.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            }
            decoded.recycle()
            outFile.absolutePath
        } catch (e: Exception) {
            Log.e(TAG, "Failed to import wallpaper image", e)
            null
        }
    }

    suspend fun clearWallpaper(context: Context) = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(context.filesDir, WALLPAPER_FILENAME)
            if (file.exists()) file.delete()
        }
    }

    suspend fun loadWallpaperImageBitmap(
        context: Context,
        path: String,
        blurDp: Float
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        if (path.isBlank()) return@withContext null

        runCatching {
            val bitmap = if (path.startsWith("content://")) {
                context.contentResolver.openInputStream(Uri.parse(path))?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            } else {
                val file = File(path)
                if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
            } ?: return@withContext null

            // API 31+ uses GPU Modifier.blur; pre-API 31 uses fast downscaled box blur
            val processed = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S && blurDp > 0.8f) {
                fastCompatBlur(bitmap, blurDp)
            } else {
                bitmap
            }
            processed.asImageBitmap()
        }.getOrNull()
    }

    private fun fastCompatBlur(source: Bitmap, blurDp: Float): Bitmap {
        val factor = (1f / (1f + blurDp * 0.45f)).coerceIn(0.08f, 0.75f)
        val w = max(12, (source.width * factor).roundToInt())
        val h = max(12, (source.height * factor).roundToInt())
        val downscaled = Bitmap.createScaledBitmap(source, w, h, true)
        val upscaled = Bitmap.createScaledBitmap(downscaled, source.width, source.height, true)
        if (downscaled != source && downscaled != upscaled) downscaled.recycle()
        if (upscaled != source) source.recycle()
        return upscaled
    }
}
