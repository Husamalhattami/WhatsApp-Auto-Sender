package com.example.model

import android.net.Uri

data class AttachmentItem(
    val id: String = System.currentTimeMillis().toString(),
    val uri: Uri,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long = 0L,
    val formattedSize: String = "",
    val isImage: Boolean = mimeType.startsWith("image/"),
    val isPdf: Boolean = mimeType == "application/pdf" || fileName.endsWith(".pdf", ignoreCase = true)
)
