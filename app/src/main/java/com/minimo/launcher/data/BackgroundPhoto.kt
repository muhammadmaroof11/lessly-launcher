package com.minimo.launcher.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.AtomicFile
import java.io.File
import java.io.IOException

/** Keep only a bounded, metadata-free rendition. No persistent access to the original. */
internal object BackgroundPhoto {
    private const val MAX_EDGE = 2400

    private fun file(context: Context) =
        AtomicFile(File(context.noBackupFilesDir, "focus-background.jpg"))

    fun load(context: Context): Bitmap? = try {
        file(context).openRead().use { BitmapFactory.decodeStream(it) }
    } catch (_: IOException) {
        null
    }

    fun remove(context: Context) = file(context).delete()

    fun save(context: Context, uri: Uri) {
        require(uri.scheme == "content")
        val bitmap = if (Build.VERSION.SDK_INT >= 28) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val size = info.size
                val edge = maxOf(size.width, size.height)
                if (edge > MAX_EDGE) {
                    val scale = MAX_EDGE.toDouble() / edge
                    decoder.setTargetSize(
                        (size.width * scale).toInt().coerceAtLeast(1),
                        (size.height * scale).toInt().coerceAtLeast(1)
                    )
                }
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            legacyDecode(context, uri)
        }
        val target = file(context)
        val stream = target.startWrite()
        try {
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 92, stream)) {
                throw IOException("Cannot encode photo")
            }
            target.finishWrite(stream)
        } catch (error: Exception) {
            target.failWrite(stream)
            throw error
        } finally {
            bitmap.recycle()
        }
    }

    private fun legacyDecode(context: Context, uri: Uri): Bitmap {
        fun open() = context.contentResolver.openInputStream(uri) ?: throw IOException()
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open().use { BitmapFactory.decodeStream(it, null, options) }
        require(options.outWidth > 0 && options.outHeight > 0)
        options.inJustDecodeBounds = false
        while (maxOf(options.outWidth, options.outHeight) / options.inSampleSize > MAX_EDGE) {
            options.inSampleSize *= 2
        }
        val orientation = try {
            open().use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1) }
        } catch (_: IOException) {
            1
        }
        val bitmap = open().use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IOException()
        val matrix = Matrix().apply {
            when (orientation) {
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
                ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> setValues(floatArrayOf(0f,1f,0f,1f,0f,0f,0f,0f,1f))
                ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
                ExifInterface.ORIENTATION_TRANSVERSE -> setValues(floatArrayOf(0f,-1f,0f,-1f,0f,0f,0f,0f,1f))
                ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(270f)
            }
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
