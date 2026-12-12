package com.example.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.TextUtils
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WhatsAppAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "WhatsAppAccService"

        private val _isServiceConnected = MutableStateFlow(false)
        val isServiceConnected: StateFlow<Boolean> = _isServiceConnected.asStateFlow()

        private var instance: WhatsAppAccessibilityService? = null

        // Automation trigger state
        @Volatile
        var isAutomationActive: Boolean = false
        @Volatile
        var expectingSendClick: Boolean = false
        @Volatile
        var autoReturnToApp: Boolean = true

        private var onSendClickedListener: (() -> Unit)? = null

        fun setOnSendClickedListener(listener: (() -> Unit)?) {
            onSendClickedListener = listener
        }

        fun isAccessibilityEnabled(context: Context): Boolean {
            val expectedServiceName = "${context.packageName}/${WhatsAppAccessibilityService::class.java.canonicalName}"
            val enabledServicesSetting = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false

            val colonSplitter = TextUtils.SimpleStringSplitter(':')
            colonSplitter.setString(enabledServicesSetting)
            while (colonSplitter.hasNext()) {
                val componentName = colonSplitter.next()
                if (componentName.equals(expectedServiceName, ignoreCase = true) ||
                    componentName.contains(WhatsAppAccessibilityService::class.java.simpleName)
                ) {
                    return true
                }
            }
            return false
        }

        fun openAccessibilitySettings(context: Context) {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            context.startActivity(intent)
        }

        fun performBack() {
            instance?.performGlobalAction(GLOBAL_ACTION_BACK)
        }
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private var lastClickTime = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        _isServiceConnected.value = true
        Log.d(TAG, "WhatsApp Accessibility Service Connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (!isAutomationActive || !expectingSendClick) return

        val pkgName = event.packageName?.toString() ?: ""
        if (!pkgName.startsWith("com.whatsapp")) return

        val currentTime = System.currentTimeMillis()
        if (currentTime - lastClickTime < 1000) {
            // Avoid duplicate clicks within 1s
            return
        }

        val rootNode = rootInActiveWindow ?: return
        try {
            findAndClickSendButton(rootNode)
        } finally {
            rootNode.recycle()
        }
    }

    private fun findAndClickSendButton(rootNode: AccessibilityNodeInfo) {
        // Priority 1: Search by standard WhatsApp send view IDs (including media composer)
        val sendViewIds = listOf(
            "com.whatsapp:id/send",
            "com.whatsapp.w4b:id/send",
            "com.whatsapp:id/send_media",
            "com.whatsapp.w4b:id/send_media",
            "com.whatsapp:id/ok",
            "com.whatsapp:id/done",
            "com.whatsapp:id/button_send",
            "send",
            "send_media",
            "entry_action_icon"
        )

        for (viewId in sendViewIds) {
            val nodes = rootNode.findAccessibilityNodeInfosByViewId(viewId)
            if (!nodes.isNullOrEmpty()) {
                for (node in nodes) {
                    if (attemptClick(node)) {
                        onSendButtonClicked()
                        return
                    }
                }
            }
        }

        // Priority 2: Search by multilingual send text or contentDescription
        val sendKeywords = listOf(
            "send", "إرسال", "ارسال", "envoyer", "enviar", "invia", "senden",
            "kirim", "enviar mensaje", "send message", "envoyer le message"
        )

        for (keyword in sendKeywords) {
            val nodesByText = rootNode.findAccessibilityNodeInfosByText(keyword)
            if (!nodesByText.isNullOrEmpty()) {
                for (node in nodesByText) {
                    if (attemptClick(node)) {
                        onSendButtonClicked()
                        return
                    }
                }
            }
        }

        // Priority 3: Deep traversal for ImageButton or ImageView with Send content description
        if (searchNodeRecursively(rootNode)) {
            onSendButtonClicked()
        }
    }

    private fun searchNodeRecursively(node: AccessibilityNodeInfo?): Boolean {
        if (node == null) return false

        val desc = node.contentDescription?.toString()?.lowercase() ?: ""
        val text = node.text?.toString()?.lowercase() ?: ""
        val resId = node.viewIdResourceName?.lowercase() ?: ""

        val isSendMatch = desc.contains("send") || desc.contains("إرسال") || desc.contains("ارسال") ||
                desc.contains("enviar") || desc.contains("envoyer") ||
                resId.contains("send") || text.equals("send", ignoreCase = true)

        if (isSendMatch && node.isClickable) {
            return attemptClick(node)
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                val found = searchNodeRecursively(child)
                child.recycle()
                if (found) return true
            }
        }
        return false
    }

    private fun attemptClick(node: AccessibilityNodeInfo): Boolean {
        if (node.isClickable) {
            val clicked = node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            if (clicked) {
                lastClickTime = System.currentTimeMillis()
                return true
            }
        }

        // Try parent if child is an image inside a clickable button
        var parent = node.parent
        while (parent != null) {
            if (parent.isClickable) {
                val clicked = parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                if (clicked) {
                    lastClickTime = System.currentTimeMillis()
                    return true
                }
            }
            val nextParent = parent.parent
            parent.recycle()
            parent = nextParent
        }
        return false
    }

    private fun onSendButtonClicked() {
        Log.d(TAG, "Successfully clicked Send button via Accessibility Service")
        expectingSendClick = false
        onSendClickedListener?.invoke()

        if (autoReturnToApp) {
            // Give WhatsApp brief moment to push message over websocket before returning
            mainHandler.postDelayed({
                performGlobalAction(GLOBAL_ACTION_BACK)
            }, 800)
        }
    }

    override fun onInterrupt() {
        Log.d(TAG, "WhatsApp Accessibility Service Interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        _isServiceConnected.value = false
    }
}
