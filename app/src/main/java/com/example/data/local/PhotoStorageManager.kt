package com.example.data.local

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
import java.io.FileOutputStream
import java.util.UUID

class PhotoStorageManager(private val context: Context) {

    private val photosDir: File
        get() = File(context.filesDir, "card_photos").apply { if (!exists()) mkdirs() }

    private val cameraCacheDir: File
        get() = File(context.cacheDir, "camera_captures").apply { if (!exists()) mkdirs() }

    fun createCameraCaptureUri(): Pair<Uri, File> {
        // Best-effort cleanup of stale temporary camera captures older than 12 hours
        runCatching {
            val cutoff = System.currentTimeMillis() - 12L * 60L * 60L * 1000L
            cameraCacheDir.listFiles()?.forEach { file ->
                if (file.isFile && file.lastModified() < cutoff) {
                    file.delete()
                }
            }
        }
        val tempFile = File(cameraCacheDir, "capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        return uri to tempFile
    }

    suspend fun persistImageFromUri(sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val orientation: Int = runCatching {
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    ExifInterface(input).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                }
            }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, boundsOpts)
            }
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) {
                return@withContext null
            }

            val maxDim = 1080
            var sampleSize = 1
            while (
                boundsOpts.outWidth / sampleSize > maxDim ||
                boundsOpts.outHeight / sampleSize > maxDim
            ) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, decodeOpts)
            } ?: return@withContext null

            var orientedBitmap: Bitmap = decoded
            try {
                orientedBitmap = applyExifOrientation(decoded, orientation)
                val destFile = File(photosDir, "card_${UUID.randomUUID()}.jpg")
                FileOutputStream(destFile).use { out ->
                    orientedBitmap.compress(Bitmap.CompressFormat.JPEG, 86, out)
                }
                cleanupTempCaptureIfOwned(sourceUri)
                destFile.absolutePath
            } finally {
                if (orientedBitmap !== decoded && !orientedBitmap.isRecycled) {
                    orientedBitmap.recycle()
                }
                if (!decoded.isRecycled) {
                    decoded.recycle()
                }
            }
        }.getOrNull()
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.preScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.preScale(-1f, 1f)
            }
            else -> return bitmap
        }
        return runCatching {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }.getOrDefault(bitmap)
    }

    private fun cleanupTempCaptureIfOwned(sourceUri: Uri) {
        if (sourceUri.authority != "${context.packageName}.fileprovider") return
        val fileName = sourceUri.lastPathSegment?.substringAfterLast('/') ?: return
        if (!fileName.startsWith("capture_")) return
        runCatching {
            val candidate = File(cameraCacheDir, fileName).canonicalFile
            if (candidate.parentFile?.canonicalFile == cameraCacheDir.canonicalFile && candidate.exists()) {
                candidate.delete()
            }
        }
    }

    suspend fun persistImageFromBytes(bytes: ByteArray, preferredExt: String = "jpg"): String? =
        withContext(Dispatchers.IO) {
            if (bytes.isEmpty()) return@withContext null
            runCatching {
                // Validate that bytes represent an actual decodable image before writing to disk
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                    return@withContext null
                }
                val safeExt = preferredExt.lowercase().filter { it.isLetterOrDigit() }
                    .takeIf { it in setOf("jpg", "jpeg", "png", "webp") }
                    ?: "jpg"
                val destFile = File(photosDir, "card_${UUID.randomUUID()}.$safeExt")
                FileOutputStream(destFile).use { out ->
                    out.write(bytes)
                }
                destFile.absolutePath
            }.getOrNull()
        }

    suspend fun deletePhotoFile(path: String?) = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext
        runCatching {
            val file = File(path).canonicalFile
            val expectedDir = photosDir.canonicalFile
            if (file.exists() && file.parentFile?.canonicalFile == expectedDir) {
                file.delete()
            }
        }
    }
}
