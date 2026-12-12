package com.example.model

enum class SendStatus {
    PENDING,
    SENDING,
    SENT,
    SKIPPED,
    FAILED
}

data class RecipientLog(
    val id: String,
    val contactName: String,
    val phoneNumber: String,
    val formattedNumber: String,
    val status: SendStatus = SendStatus.PENDING,
    val statusMessage: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class BroadcastConfig(
    val delaySeconds: Int = 4, // 3-10 seconds safe interval
    val defaultCountryCode: String = "+966", // Default country prefix helper
    val targetWhatsAppPackage: String = "auto", // "auto", "com.whatsapp", "com.whatsapp.w4b"
    val autoReturnToApp: Boolean = true, // Auto back gesture after send
    val retryFailed: Boolean = false
)

data class MessageTemplate(
    val id: String,
    val title: String,
    val content: String,
    val category: String
)

data class BroadcastProgressState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val currentIndex: Int = 0,
    val totalCount: Int = 0,
    val currentContact: ContactItem? = null,
    val attachment: AttachmentItem? = null,
    val currentStepText: String = "",
    val countdownRemainingSeconds: Int = 0,
    val logs: List<RecipientLog> = emptyList(),
    val successCount: Int = 0,
    val failedCount: Int = 0,
    val startTime: Long = 0L,
    val endTime: Long = 0L
) {
    val progressFraction: Float
        get() = if (totalCount > 0) currentIndex.toFloat() / totalCount.toFloat() else 0f
}
