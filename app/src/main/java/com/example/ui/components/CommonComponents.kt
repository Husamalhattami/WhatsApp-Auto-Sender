package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SendStatus
import com.example.ui.theme.HighDensityBorderStrong
import com.example.ui.theme.HighDensityPillBg
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusSkipped
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.WhatsAppGreen

@Composable
fun ContactAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    backgroundColor: Color = WhatsAppGreen
) {
    val initial = if (name.isNotBlank()) name.trim().first().uppercase() else "#"

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size / 3))
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.44f).sp
        )
    }
}

@Composable
fun StatusBadge(
    status: SendStatus,
    modifier: Modifier = Modifier
) {
    val (bgColor, borderColor, textColor, label) = when (status) {
        SendStatus.PENDING -> Quadruple(HighDensityPillBg, HighDensityBorderStrong, StatusPending, "في الانتظار")
        SendStatus.SENDING -> Quadruple(WhatsAppGreen.copy(alpha = 0.15f), WhatsAppGreen, WhatsAppGreen, "جاري الإرسال...")
        SendStatus.SENT -> Quadruple(StatusSuccess.copy(alpha = 0.12f), StatusSuccess, StatusSuccess, "تم الإرسال ✓")
        SendStatus.SKIPPED -> Quadruple(HighDensityPillBg, HighDensityBorderStrong, StatusSkipped, "تم التخطي")
        SendStatus.FAILED -> Quadruple(StatusFailed.copy(alpha = 0.12f), StatusFailed, StatusFailed, "فشل ✕")
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(BorderStroke(1.dp, borderColor.copy(alpha = 0.6f)), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

