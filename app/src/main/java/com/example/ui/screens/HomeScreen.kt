package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MessageTemplate
import com.example.service.WhatsAppAccessibilityService
import com.example.ui.MainViewModel
import com.example.ui.components.AttachmentSectionCard
import com.example.ui.components.ContactAvatar
import com.example.ui.components.CreateEditGroupDialog
import com.example.ui.components.GroupSelectionBar
import com.example.ui.theme.HighDensityBorderLight
import com.example.ui.theme.HighDensityBorderMedium
import com.example.ui.theme.HighDensityBorderStrong
import com.example.ui.theme.HighDensityPillBg
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppLightGreen
import com.example.ui.theme.WhatsAppTeal
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToContacts: () -> Unit,
    onNavigateToMonitor: () -> Unit,
    onOpenGuide: () -> Unit
) {
    val context = LocalContext.current
    val messageText by viewModel.messageText.collectAsState()
    val allContacts by viewModel.allContacts.collectAsState()
    val selectedCount by viewModel.selectedCount.collectAsState()
    val broadcastConfig by viewModel.broadcastConfig.collectAsState()
    val isAccessibilityEnabled by viewModel.isAccessibilityEnabled.collectAsState()
    val isServiceConnected by viewModel.isServiceConnected.collectAsState()
    val isWhatsAppInstalled by viewModel.isWhatsAppInstalled.collectAsState()
    val broadcastState by viewModel.broadcastState.collectAsState()
    val templates by viewModel.templates.collectAsState()
    val allGroups by viewModel.allGroups.collectAsState()
    val selectedGroupId by viewModel.selectedGroupId.collectAsState()
    val selectedAttachment by viewModel.selectedAttachment.collectAsState()
    val isProcessingAttachment by viewModel.isProcessingAttachment.collectAsState()

    var showStartConfirmationDialog by remember { mutableStateOf(false) }
    var showTemplatesDialog by remember { mutableStateOf(false) }
    var showCreateGroupDialog by remember { mutableStateOf(false) }

    val selectedContacts = remember(allContacts) {
        allContacts.filter { it.isSelected }
    }

    val accessibilityActive = isAccessibilityEnabled || isServiceConnected

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // High Density Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, HighDensityBorderMedium)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(WhatsAppGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "مُرسل واتساب",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "نظام الأتمتة الذكي",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(HighDensityPillBg)
                        .clickable { onOpenGuide() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "دليل الاستخدام",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // High Density Status Banner
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { if (!accessibilityActive) onOpenGuide() }
                .testTag("accessibility_status_banner"),
            shape = RoundedCornerShape(14.dp),
            color = HighDensityPillBg,
            border = BorderStroke(1.dp, HighDensityBorderStrong)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (accessibilityActive) StatusSuccess else StatusPending)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = if (accessibilityActive)
                            "خدمة الوصول: نشطة وجاهزة"
                        else
                            "خدمة الوصول: بحاجة إلى تفعيل",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(BorderStroke(1.dp, HighDensityBorderStrong), RoundedCornerShape(6.dp))
                        .clickable { onOpenGuide() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (accessibilityActive) "إعدادات الخدمة" else "تفعيل الآن",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (accessibilityActive) MaterialTheme.colorScheme.onSurfaceVariant else WhatsAppGreen,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // High Density Message Composer Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, HighDensityBorderStrong)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "نص الرسالة المراد إرسالها",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(HighDensityPillBg)
                            .clickable { showTemplatesDialog = true }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("templates_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = WhatsAppGreen
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "نماذج جاهزة",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = WhatsAppGreen
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = messageText,
                    onValueChange = { viewModel.updateMessageText(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .testTag("message_input_field"),
                    placeholder = {
                        Text(
                            "اكتب نص الرسالة هنا...\nاستخدم {name} لإدراج اسم المشترك تلقائياً.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WhatsAppGreen,
                        unfocusedBorderColor = HighDensityBorderMedium,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Placeholders Helper Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(HighDensityPillBg)
                            .border(BorderStroke(1.dp, HighDensityBorderStrong), RoundedCornerShape(8.dp))
                            .clickable { viewModel.insertPlaceholder("{name}") }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "+ اسم المشترك {name}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = WhatsAppGreen,
                            fontSize = 11.sp
                        )
                    }

                    Text(
                        text = "${messageText.length} حرف",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Message Preview Banner
                if (messageText.contains("{name}") || messageText.contains("{الاسم}")) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = HighDensityPillBg.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, HighDensityBorderMedium)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "معاينة الرسالة لمشترك (محمد):",
                                style = MaterialTheme.typography.labelSmall,
                                color = WhatsAppGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = messageText.replace("{name}", "محمد").replace("{الاسم}", "محمد"),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // High Density Attachment Section (Images, PDF, Documents)
        AttachmentSectionCard(
            attachment = selectedAttachment,
            isProcessing = isProcessingAttachment,
            onUriPicked = { viewModel.processAttachmentUri(it) },
            onRemoveAttachment = { viewModel.clearAttachment() }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // High Density Recipients Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, HighDensityBorderStrong)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "جهات الاتصال المستهدفة",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(HighDensityPillBg)
                                .border(BorderStroke(1.dp, HighDensityBorderStrong), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$selectedCount",
                                color = WhatsAppGreen,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    TextButton(
                        onClick = onNavigateToContacts,
                        modifier = Modifier.testTag("select_recipients_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = WhatsAppGreen)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تعديل القائمة", color = WhatsAppGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // High Density Group Selector Bar
                GroupSelectionBar(
                    groups = allGroups,
                    selectedGroupId = selectedGroupId,
                    totalContactsCount = allContacts.size,
                    onSelectGroup = { viewModel.selectGroup(it) },
                    onAddNewGroup = { showCreateGroupDialog = true }
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (selectedContacts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(HighDensityPillBg.copy(alpha = 0.4f))
                            .border(BorderStroke(1.dp, HighDensityBorderMedium), RoundedCornerShape(12.dp))
                            .clickable { onNavigateToContacts() }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.PersonAdd,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "لم يتم تحديد أي مشتركين بعد",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "اضغط هنا لاختيار جهات الاتصال من الهاتف",
                                style = MaterialTheme.typography.labelSmall,
                                color = WhatsAppGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    // Preview High Density contact cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        selectedContacts.take(4).forEach { contact ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp)),
                                color = HighDensityPillBg.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, HighDensityBorderMedium)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    ContactAvatar(name = contact.name, size = 32.dp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = contact.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = contact.phoneNumber.takeLast(7),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }

                        if (selectedContacts.size > 4) {
                            Surface(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                color = WhatsAppGreen.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.4f))
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+${selectedContacts.size - 4}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = WhatsAppGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // High Density Broadcast Config & Interval
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, WhatsAppGreen)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(WhatsAppGreen.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Timer,
                                contentDescription = null,
                                tint = WhatsAppGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "الفاصل الزمني والأمان",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(WhatsAppGreen.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${broadcastConfig.delaySeconds} ثوانٍ (موصى به)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = WhatsAppGreen
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Slider(
                    value = broadcastConfig.delaySeconds.toFloat(),
                    onValueChange = {
                        viewModel.updateConfig(broadcastConfig.copy(delaySeconds = it.roundToInt()))
                    },
                    valueRange = 3f..10f,
                    steps = 6,
                    colors = SliderDefaults.colors(
                        thumbColor = WhatsAppGreen,
                        activeTrackColor = WhatsAppGreen,
                        inactiveTrackColor = HighDensityBorderMedium
                    ),
                    modifier = Modifier.testTag("delay_slider")
                )

                // International Code & Auto Return
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "رمز الدولة التلقائي",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "للأرقام المحلية بدون مفتاح",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedTextField(
                        value = broadcastConfig.defaultCountryCode,
                        onValueChange = {
                            viewModel.updateConfig(broadcastConfig.copy(defaultCountryCode = it))
                        },
                        modifier = Modifier.width(90.dp).height(50.dp),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WhatsAppGreen,
                            unfocusedBorderColor = HighDensityBorderMedium
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "الرجوع التلقائي للتطبيق",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "محاكاة زر الرجوع بعد الإرسال للانتقال للرقم التالي",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = broadcastConfig.autoReturnToApp,
                        onCheckedChange = {
                            viewModel.updateConfig(broadcastConfig.copy(autoReturnToApp = it))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = WhatsAppGreen
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // High Density Big Action Button
        Button(
            onClick = {
                if (!accessibilityActive) {
                    onOpenGuide()
                } else {
                    showStartConfirmationDialog = true
                }
            },
            enabled = messageText.isNotBlank() && selectedCount > 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("start_broadcast_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WhatsAppGreen,
                disabledContainerColor = HighDensityBorderMedium
            )
        ) {
            Icon(Icons.Default.RocketLaunch, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (selectedCount > 0) "بدء الإرسال التتابعي ($selectedCount مشترك)" else "حدد المشتركين لبدء الإرسال",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Confirmation Dialog
    if (showStartConfirmationDialog) {
        AlertDialog(
            onDismissRequest = { showStartConfirmationDialog = false },
            title = {
                Text("تأكيد بدء الإرسال التتابعي", fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        text = "سيتم إرسال الرسالة إلى $selectedCount مشترك تتابعياً مع فاصل زمني ${broadcastConfig.delaySeconds} ثوانٍ بين كل رسالة عبر خدمة الوصول.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (selectedGroupId != null) {
                        val activeGrp = allGroups.find { it.id == selectedGroupId }
                        if (activeGrp != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "🎯 المجموعة المستهدفة: ${activeGrp.iconEmoji} ${activeGrp.name}",
                                style = MaterialTheme.typography.labelMedium,
                                color = WhatsAppGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (selectedAttachment != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "📎 سيتم إرفاق: ${selectedAttachment!!.fileName} (${selectedAttachment!!.formattedSize})",
                            style = MaterialTheme.typography.labelMedium,
                            color = WhatsAppGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "يرجى ترك الشاشة قيد التشغيل أثناء عملية الإرسال.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WhatsAppGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showStartConfirmationDialog = false
                        viewModel.startBroadcast()
                        onNavigateToMonitor()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    modifier = Modifier.testTag("confirm_start_broadcast")
                ) {
                    Text("ابدأ الآن")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartConfirmationDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Ready Templates Dialog
    if (showTemplatesDialog) {
        AlertDialog(
            onDismissRequest = { showTemplatesDialog = false },
            title = {
                Text("اختر نموذج رسالة جاهز", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    templates.forEach { template ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.applyTemplate(template)
                                    showTemplatesDialog = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, HighDensityBorderMedium)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = template.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = WhatsAppGreen
                                    )
                                    Text(
                                        text = template.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = template.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showTemplatesDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    if (showCreateGroupDialog) {
        CreateEditGroupDialog(
            groupToEdit = null,
            allContacts = allContacts,
            onDismiss = { showCreateGroupDialog = false },
            onSave = { name, desc, emoji, members ->
                viewModel.createGroup(name, desc, emoji, members)
                showCreateGroupDialog = false
            }
        )
    }
}

