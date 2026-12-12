package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.example.model.AttachmentItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.DecimalFormat

object AttachmentHelper {

    suspend fun processPickedUri(context: Context, sourceUri: Uri): AttachmentItem? = withContext(Dispatchers.IO) {
        try {
            var displayName = "file_${System.currentTimeMillis()}"
            var sizeBytes = 0L

            val cursor = context.contentResolver.query(sourceUri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIdx = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = it.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx != -1) {
                        displayName = it.getString(nameIdx) ?: displayName
                    }
                    if (sizeIdx != -1) {
                        sizeBytes = it.getLong(sizeIdx)
                    }
                }
            }

            val mimeType = context.contentResolver.getType(sourceUri)
                ?: getMimeTypeFromExtension(displayName)

            // Save to app cache dir under attachments/
            val attachmentsDir = File(context.cacheDir, "attachments").apply {
                if (!exists()) mkdirs()
            }

            // Sanitize file name
            val safeFileName = displayName.replace(Regex("[^a-zA-Z0-9._\\-\\u0600-\\u06FF]"), "_")
            val targetFile = File(attachmentsDir, safeFileName)

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }

            if (sizeBytes <= 0L && targetFile.exists()) {
                sizeBytes = targetFile.length()
            }

            // Generate content URI through FileProvider
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                targetFile
            )

            AttachmentItem(
                uri = contentUri,
                fileName = displayName,
                mimeType = mimeType,
                sizeBytes = sizeBytes,
                formattedSize = formatFileSize(sizeBytes),
                isImage = mimeType.startsWith("image/"),
                isPdf = mimeType == "application/pdf" || displayName.endsWith(".pdf", ignoreCase = true)
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun getMimeTypeFromExtension(fileName: String): String {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "gif" -> "image/gif"
            "pdf" -> "application/pdf"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "txt" -> "text/plain"
            "zip" -> "application/zip"
            else -> "*/*"
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB")
        val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt().coerceIn(0, units.size - 1)
        return DecimalFormat("#,##0.#").format(bytes / Math.pow(1024.0, digitGroups.toDouble())) + " " + units[digitGroups]
    }
}
