package id.ac.umy.umyfind.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.max

/**
 * Saves report photos in the app's own storage (FILE-1, Guideline D.9).
 * Every photo is resized to at most 1280 px on its longest side and saved as
 * JPEG quality 80 in filesDir/report_images/. The form previews and uploads
 * that local file, so the server never receives a huge camera photo (PERF-3).
 */
class PhotoStorage(private val context: Context) {

    private val dir: File
        get() = File(context.filesDir, "report_images").apply { mkdirs() }

    /** An empty file plus a content:// Uri the camera app can write into. */
    fun newCameraTarget(): Pair<File, Uri> {
        val file = File(dir, "camera_${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return file to uri
    }

    /** Copies a picked or captured image into a compressed local JPEG and returns it. */
    suspend fun saveCompressed(source: Uri): File = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver

        // 1. Read only the size, then pick a sample size so we never load a huge bitmap.
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val longest = max(bounds.outWidth, bounds.outHeight)
        require(longest > 0) { "This file is not an image" }
        var sample = 1
        while (longest / (sample * 2) >= MAX_SIZE) sample *= 2

        val decoded = resolver.openInputStream(source)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: error("Cannot read this image")

        // 2. Scale to at most MAX_SIZE and turn it upright (camera photos store rotation in EXIF).
        val scale = MAX_SIZE.toFloat() / max(decoded.width, decoded.height)
        val matrix = Matrix().apply {
            if (scale < 1f) postScale(scale, scale)
            postRotate(readRotation(source).toFloat())
        }
        val finalBitmap = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)

        // 3. Save as JPEG quality 80.
        val out = File(dir, "photo_${UUID.randomUUID()}.jpg")
        out.outputStream().use { finalBitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, it) }
        if (finalBitmap !== decoded) decoded.recycle()
        finalBitmap.recycle()
        out
    }

    /** FILE-4: remove a local photo after it was uploaded or the draft was discarded. */
    fun delete(path: String?) {
        if (path.isNullOrBlank()) return
        val file = File(path)
        if (file.parentFile == dir) file.delete()
    }

    private fun readRotation(source: Uri): Int = runCatching {
        context.contentResolver.openInputStream(source)?.use { stream ->
            when (ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } ?: 0
    }.getOrDefault(0)

    private companion object {
        const val MAX_SIZE = 1280
        const val QUALITY = 80
    }
}
