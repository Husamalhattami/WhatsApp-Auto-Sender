package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ContactGroup
import com.example.model.ContactItem
import com.example.ui.theme.HighDensityBorderLight
import com.example.ui.theme.HighDensityBorderMedium
import com.example.ui.theme.HighDensityBorderStrong
import com.example.ui.theme.HighDensityPillBg
import com.example.ui.theme.WhatsAppGreen

val DEFAULT_GROUP_EMOJIS = listOf("🕌", "💼", "🛍️", "👥", "🏆", "📢", "🌟", "🏠", "🎓", "🎉")

@Composable
fun CreateEditGroupDialog(
    groupToEdit: ContactGroup? = null,
    allContacts: List<ContactItem>,
    onDismiss: () -> Unit,
    onSave: (name: String, description: String, iconEmoji: String, memberNumbers: Set<String>) -> Unit
) {
    var groupName by remember { mutableStateOf(groupToEdit?.name ?: "") }
    var groupDesc by remember { mutableStateOf(groupToEdit?.description ?: "") }
    var selectedEmoji by remember { mutableStateOf(groupToEdit?.iconEmoji ?: "🕌") }
    var selectedNumbers by remember {
        mutableStateOf(groupToEdit?.memberPhoneNumbers ?: emptySet())
    }
    var memberSearchQuery by remember { mutableStateOf("") }
    var isNameError by remember { mutableStateOf(false) }

    val filteredContacts = remember(allContacts, memberSearchQuery) {
        if (memberSearchQuery.isBlank()) allContacts
        else allContacts.filter {
            it.name.contains(memberSearchQuery, ignoreCase = true) ||
                    it.phoneNumber.contains(memberSearchQuery)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = selectedEmoji,
                    fontSize = 24.sp
                )
                Text(
                    text = if (groupToEdit == null) "إضافة مجموعة جديدة" else "تعديل المجموعة",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
            ) {
                // Name Field
                OutlinedTextField(
                    value = groupName,
                    onValueChange = {
                        groupName = it
                        if (it.isNotBlank()) isNameError = false
                    },
                    label = { Text("اسم المجموعة (مثال: حق جمعه، حق الشغل)") },
                    placeholder = { Text("أدخل اسم المجموعة...") },
                    singleLine = true,
                    isError = isNameError,
                    supportingText = if (isNameError) {
                        { Text("يرجى إدخال اسم للمجموعة", color = MaterialTheme.colorScheme.error) }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WhatsAppGreen,
                        cursorColor = WhatsAppGreen
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Description Field
                OutlinedTextField(
                    value = groupDesc,
                    onValueChange = { groupDesc = it },
                    label = { Text("وصف المجموعة (نوع المحتوى المنشور فيها)") },
                    placeholder = { Text("مثال: لنشر أدعية وتبريكات الجمعة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Emoji Selection
                Text(
                    text = "رمز المجموعة:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(DEFAULT_GROUP_EMOJIS) { emoji ->
                        val isSelected = selectedEmoji == emoji
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) WhatsAppGreen.copy(alpha = 0.2f) else HighDensityPillBg)
                                .border(
                                    BorderStroke(
                                        if (isSelected) 1.5.dp else 1.dp,
                                        if (isSelected) WhatsAppGreen else HighDensityBorderMedium
                                    ),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedEmoji = emoji },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 18.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Members header & search
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الأشخاص في المجموعة (${selectedNumbers.size}):",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = WhatsAppGreen
                    )
                    TextButton(
                        onClick = {
                            selectedNumbers = if (selectedNumbers.size == allContacts.size) {
                                emptySet()
                            } else {
                                allContacts.map { it.phoneNumber }.toSet()
                            }
                        }
                    ) {
                        Text(
                            text = if (selectedNumbers.size == allContacts.size) "إلغاء تحديد الكل" else "تحديد الكل",
                            fontSize = 11.sp,
                            color = WhatsAppGreen
                        )
                    }
                }

                OutlinedTextField(
                    value = memberSearchQuery,
                    onValueChange = { memberSearchQuery = it },
                    placeholder = { Text("بحث في الأسماء...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Contacts checklist
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, HighDensityBorderMedium),
                    color = HighDensityPillBg.copy(alpha = 0.3f)
                ) {
                    if (filteredContacts.isEmpty()) {
                        Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                            Text("لا توجد جهات اتصال مطابقة", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.padding(4.dp)) {
                            items(filteredContacts, key = { it.id }) { contact ->
                                val isChecked = selectedNumbers.contains(contact.phoneNumber)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            selectedNumbers = if (isChecked) {
                                                selectedNumbers - contact.phoneNumber
                                            } else {
                                                selectedNumbers + contact.phoneNumber
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            selectedNumbers = if (checked) {
                                                selectedNumbers + contact.phoneNumber
                                            } else {
                                                selectedNumbers - contact.phoneNumber
                                            }
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = WhatsAppGreen),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = contact.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = contact.phoneNumber,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (groupName.isBlank()) {
                        isNameError = true
                        return@Button
                    }
                    onSave(groupName.trim(), groupDesc.trim(), selectedEmoji, selectedNumbers)
                },
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("حفظ المجموعة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}
