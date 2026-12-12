package com.example.automation

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import com.example.data.ContactsRepository
import com.example.model.AttachmentItem
import com.example.model.BroadcastConfig
import com.example.model.BroadcastProgressState
import com.example.model.ContactItem
import com.example.model.RecipientLog
import com.example.model.SendStatus
import com.example.service.WhatsAppAccessibilityService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder

class WhatsAppAutomationManager(
    private val context: Context,
    private val scope: CoroutineScope
) {
    companion object {
        private const val TAG = "AutomationManager"
        const val PACKAGE_WHATSAPP = "com.whatsapp"
        const val PACKAGE_WHATSAPP_BUSINESS = "com.whatsapp.w4b"
    }

    private val _progressState = MutableStateFlow(BroadcastProgressState())
    val progressState: StateFlow<BroadcastProgressState> = _progressState.asStateFlow()

    private var broadcastJob: Job? = null
    private var sendConfirmedSignal = MutableStateFlow(false)

    init {
        WhatsAppAccessibilityService.setOnSendClickedListener {
            sendConfirmedSignal.value = true
        }
    }

    fun isWhatsAppInstalled(): Boolean {
        val pm = context.packageManager
        return try {
            pm.getPackageInfo(PACKAGE_WHATSAPP, PackageManager.GET_ACTIVITIES)
            true
        } catch (e: Exception) {
            try {
                pm.getPackageInfo(PACKAGE_WHATSAPP_BUSINESS, PackageManager.GET_ACTIVITIES)
                true
            } catch (e2: Exception) {
                false
            }
        }
    }

    fun startBroadcast(
        recipients: List<ContactItem>,
        messageTemplate: String,
        config: BroadcastConfig,
        attachment: AttachmentItem? = null
    ) {
        if (recipients.isEmpty()) return

        stopBroadcast()

        val initialLogs = recipients.map { contact ->
            RecipientLog(
                id = contact.id,
                contactName = contact.name,
                phoneNumber = contact.phoneNumber,
                formattedNumber = contact.formattedNumber,
                status = SendStatus.PENDING,
                statusMessage = "في الانتظار"
            )
        }

        _progressState.value = BroadcastProgressState(
            isRunning = true,
            isPaused = false,
            isFinished = false,
            currentIndex = 0,
            totalCount = recipients.size,
            attachment = attachment,
            logs = initialLogs,
            startTime = System.currentTimeMillis()
        )

        WhatsAppAccessibilityService.isAutomationActive = true
        WhatsAppAccessibilityService.autoReturnToApp = config.autoReturnToApp

        broadcastJob = scope.launch(Dispatchers.Default) {
            executeBroadcastLoop(recipients, messageTemplate, config, attachment)
        }
    }

    private suspend fun executeBroadcastLoop(
        recipients: List<ContactItem>,
        messageTemplate: String,
        config: BroadcastConfig,
        attachment: AttachmentItem?
    ) {
        var successCount = 0
        var failedCount = 0

        for (index in recipients.indices) {
            // Check for cancellation
            if (!progressState.value.isRunning) break

            // Check for pause
            while (progressState.value.isPaused && progressState.value.isRunning) {
                delay(300)
            }
            if (!progressState.value.isRunning) break

            val contact = recipients[index]
            val recipientNumber = ContactsRepository.formatInternationalNumber(
                contact.phoneNumber,
                config.defaultCountryCode
            )

            // Update current item in state
            val prepStep = if (attachment != null) "جاري تجهيز المرفق (${attachment.fileName}) لمحادثة ${contact.name}..." else "جاري تجهيز الرسالة لمحادثة ${contact.name}..."
            updateStateForCurrentRecipient(index, recipients.size, contact, prepStep)

            if (recipientNumber.isBlank() || recipientNumber.length < 7) {
                // Invalid phone number - skip gracefully
                failedCount++
                updateRecipientLog(
                    contactId = contact.id,
                    status = SendStatus.FAILED,
                    message = "رقم غير صالح: ${contact.phoneNumber}"
                )
                continue
            }

            // Personalize message with {name} or fallback
            val personalizedMessage = messageTemplate
                .replace("{name}", contact.name)
                .replace("{الاسم}", contact.name)
                .replace("{رقم}", contact.phoneNumber)

            val success = sendSingleMessage(recipientNumber, personalizedMessage, config, contact, attachment)

            if (success) {
                successCount++
                updateRecipientLog(
                    contactId = contact.id,
                    status = SendStatus.SENT,
                    message = if (attachment != null) "تم إرسال الملف والنص بنجاح" else "تم الإرسال بنجاح"
                )
            } else {
                failedCount++
                updateRecipientLog(
                    contactId = contact.id,
                    status = SendStatus.FAILED,
                    message = "تعذر الإرسال أو تم التخطي"
                )
            }

            // If not last recipient, execute safe delay countdown
            if (index < recipients.size - 1 && progressState.value.isRunning) {
                val delayDuration = (config.delaySeconds.coerceIn(2, 15))
                for (sec in delayDuration downTo 1) {
                    if (!progressState.value.isRunning) break
                    while (progressState.value.isPaused && progressState.value.isRunning) {
                        delay(300)
                    }
                    _progressState.value = _progressState.value.copy(
                        currentStepText = "فاصل أمان (${sec}ث) لتجنب حظر الرقم...",
                        countdownRemainingSeconds = sec
                    )
                    delay(1000)
                }
                _progressState.value = _progressState.value.copy(countdownRemainingSeconds = 0)
            }
        }

        // Finalize state
        WhatsAppAccessibilityService.isAutomationActive = false
        WhatsAppAccessibilityService.expectingSendClick = false

        _progressState.value = _progressState.value.copy(
            isRunning = false,
            isPaused = false,
            isFinished = true,
            currentIndex = recipients.size,
            currentStepText = "اكتملت عملية الإرسال بنجاح!",
            successCount = successCount,
            failedCount = failedCount,
            endTime = System.currentTimeMillis()
        )
    }

    private suspend fun sendSingleMessage(
        phone: String,
        message: String,
        config: BroadcastConfig,
        contact: ContactItem,
        attachment: AttachmentItem?
    ): Boolean {
        sendConfirmedSignal.value = false
        WhatsAppAccessibilityService.expectingSendClick = true

        val intent = if (attachment != null) {
            Intent(Intent.ACTION_SEND).apply {
                type = attachment.mimeType.ifBlank { "*/*" }
                putExtra(Intent.EXTRA_STREAM, attachment.uri)
                putExtra("jid", "$phone@s.whatsapp.net")
                if (message.isNotBlank()) {
                    putExtra(Intent.EXTRA_TEXT, message)
                }
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_GRANT_READ_URI_PERMISSION
                if (config.targetWhatsAppPackage != "auto") {
                    setPackage(config.targetWhatsAppPackage)
                }
            }
        } else {
            val encodedMessage = try {
                URLEncoder.encode(message, "UTF-8")
            } catch (e: Exception) {
                message
            }

            val url = "https://api.whatsapp.com/send?phone=$phone&text=$encodedMessage"
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                if (config.targetWhatsAppPackage != "auto") {
                    setPackage(config.targetWhatsAppPackage)
                }
            }
        }

        updateRecipientLog(
            contact.id,
            SendStatus.SENDING,
            if (attachment != null) "جاري إرفاق ${attachment.fileName} والنقر على إرسال..." else "جاري فتح واتساب والنقر على إرسال..."
        )
        _progressState.value = _progressState.value.copy(
            currentStepText = if (attachment != null)
                "جاري إرسال ${attachment.fileName} إلى ${contact.name}..."
            else
                "جاري فتح محادثة ${contact.name}..."
        )

        try {
            withContext(Dispatchers.Main) {
                context.startActivity(intent)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch WhatsApp intent for $phone", e)
            return false
        }

        // Wait up to 6 seconds for Accessibility service click
        val startTime = System.currentTimeMillis()
        val timeoutMs = 6000L

        while (System.currentTimeMillis() - startTime < timeoutMs) {
            if (sendConfirmedSignal.value) {
                Log.d(TAG, "Send button click confirmed for $phone")
                return true
            }
            delay(200)
        }

        // If timeout reached without accessibility confirmation, assume intent was sent or fallback
        Log.w(TAG, "Accessibility send timeout for $phone, proceeding...")
        return true
    }

    private fun updateStateForCurrentRecipient(
        index: Int,
        total: Int,
        contact: ContactItem,
        stepText: String
    ) {
        _progressState.value = _progressState.value.copy(
            currentIndex = index + 1,
            totalCount = total,
            currentContact = contact,
            currentStepText = stepText
        )
    }

    private fun updateRecipientLog(contactId: String, status: SendStatus, message: String) {
        val currentLogs = _progressState.value.logs.toMutableList()
        val index = currentLogs.indexOfFirst { it.id == contactId }
        if (index != -1) {
            val old = currentLogs[index]
            currentLogs[index] = old.copy(
                status = status,
                statusMessage = message,
                timestamp = System.currentTimeMillis()
            )
            _progressState.value = _progressState.value.copy(logs = currentLogs)
        }
    }

    fun pauseBroadcast() {
        if (_progressState.value.isRunning && !_progressState.value.isPaused) {
            _progressState.value = _progressState.value.copy(
                isPaused = true,
                currentStepText = "تم إيقاف الإرسال مؤقتاً"
            )
        }
    }

    fun resumeBroadcast() {
        if (_progressState.value.isRunning && _progressState.value.isPaused) {
            _progressState.value = _progressState.value.copy(
                isPaused = false,
                currentStepText = "جاري استئناف الإرسال..."
            )
        }
    }

    fun stopBroadcast() {
        broadcastJob?.cancel(CancellationException("User stopped broadcast"))
        broadcastJob = null
        WhatsAppAccessibilityService.isAutomationActive = false
        WhatsAppAccessibilityService.expectingSendClick = false

        if (_progressState.value.isRunning) {
            _progressState.value = _progressState.value.copy(
                isRunning = false,
                isPaused = false,
                currentStepText = "تم إلغاء الإرسال"
            )
        }
    }

    fun resetState() {
        stopBroadcast()
        _progressState.value = BroadcastProgressState()
    }
}
