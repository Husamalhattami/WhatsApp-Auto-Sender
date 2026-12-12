package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.ContactGroup
import com.example.model.ContactItem
import com.example.ui.MainViewModel
import com.example.ui.components.ContactAvatar
import com.example.ui.components.CreateEditGroupDialog
import com.example.ui.components.GroupSelectionBar
import com.example.ui.components.ManageContactGroupsDialog
import com.example.ui.theme.HighDensityBorderLight
import com.example.ui.theme.HighDensityBorderMedium
import com.example.ui.theme.HighDensityBorderStrong
import com.example.ui.theme.HighDensityPillBg
import com.example.ui.theme.WhatsAppGreen

@Composable
fun ContactsScreen(
    viewModel: MainViewModel,
    onConfirmSelection: () -> Unit
) {
    val context = LocalContext.current
    val contacts by viewModel.filteredContacts.collectAsState()
    val allContacts by viewModel.allContacts.collectAsState()
    val selectedCount by viewModel.selectedCount.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isLoading by viewModel.isLoadingContacts.collectAsState()
    val selectedFilterOnly by viewModel.selectedFilterOnly.collectAsState()

    val allGroups by viewModel.allGroups.collectAsState()
    val selectedGroupId by viewModel.selectedGroupId.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Contacts, 1: Groups
    var showManualAddDialog by remember { mutableStateOf(false) }
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var groupToEdit by remember { mutableStateOf<ContactGroup?>(null) }
    var groupToDelete by remember { mutableStateOf<ContactGroup?>(null) }
    var contactForGroupAssignment by remember { mutableStateOf<ContactItem?>(null) }

    var hasContactsPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasContactsPermission = isGranted
        if (isGranted) {
            viewModel.loadContacts()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasContactsPermission) {
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    val allSelected = allContacts.isNotEmpty() && allContacts.all { it.isSelected }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Screen Header & Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (selectedTab == 0) "إدارة جهات الاتصال" else "المجموعات والتصنيفات",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "تم تحديد $selectedCount من أصل ${allContacts.size} مشترك",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selectedTab == 0) {
                        IconButton(
                            onClick = { viewModel.loadContacts() },
                            modifier = Modifier.testTag("refresh_contacts_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "تحديث جهات الاتصال")
                        }

                        IconButton(
                            onClick = { showManualAddDialog = true },
                            modifier = Modifier.testTag("add_manual_button")
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = "إضافة أرقام يدوياً")
                        }
                    } else {
                        Button(
                            onClick = {
                                groupToEdit = null
                                showCreateGroupDialog = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("مجموعة جديدة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Navigation Tabs (Contacts vs Groups)
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = WhatsAppGreen,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = WhatsAppGreen
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("جهات الاتصال (${allContacts.size})", fontWeight = FontWeight.Bold)
                        }
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("المجموعات والتصنيفات (${allGroups.size})", fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTab == 0) {
                // TAB 0: Contacts List View

                // Permission Warning Banner if not granted
                if (!hasContactsPermission) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "إذن قراءة جهات الاتصال غير مفعل",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = "اضغط للموافقة على قراءة الأسماء من هاتفك",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                                )
                            }
                            Button(
                                onClick = { permissionLauncher.launch(Manifest.permission.READ_CONTACTS) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("سماح")
                            }
                        }
                    }
                }

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contacts_search_input"),
                    placeholder = { Text("بحث بالاسم أو رقم الهاتف...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = WhatsAppGreen)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "مسح")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Group filter pills row
                GroupSelectionBar(
                    groups = allGroups,
                    selectedGroupId = selectedGroupId,
                    totalContactsCount = allContacts.size,
                    onSelectGroup = { viewModel.selectGroup(it) },
                    onAddNewGroup = {
                        groupToEdit = null
                        showCreateGroupDialog = true
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Action Filter Chips (Select All, Filter Selected)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = allSelected,
                        onClick = { viewModel.selectAllContacts(!allSelected) },
                        label = { Text(if (allSelected) "إلغاء تحديد الكل" else "تحديد الكل") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (allSelected) Icons.Default.Clear else Icons.Default.SelectAll,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WhatsAppGreen.copy(alpha = 0.2f),
                            selectedLabelColor = WhatsAppGreen
                        ),
                        modifier = Modifier.testTag("select_all_chip")
                    )

                    FilterChip(
                        selected = selectedFilterOnly,
                        onClick = { viewModel.setSelectedFilterOnly(!selectedFilterOnly) },
                        label = { Text("المحددة فقط ($selectedCount)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WhatsAppGreen.copy(alpha = 0.2f),
                            selectedLabelColor = WhatsAppGreen
                        ),
                        modifier = Modifier.testTag("filter_selected_chip")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Contacts List
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = WhatsAppGreen)
                    }
                } else if (contacts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                Icons.Default.Contacts,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (searchQuery.isNotBlank()) "لا توجد نتائج مطابقة للبحث" else "لا توجد جهات اتصال مضافة",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "يمكنك إضافة أرقام يدوياً أو اختيار مجموعة أخرى",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { showManualAddDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إضافة أرقام يدوياً")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(
                            items = contacts,
                            key = { it.id }
                        ) { contact ->
                            // Find groups this contact belongs to
                            val contactGroups = allGroups.filter {
                                it.memberPhoneNumbers.contains(contact.phoneNumber) ||
                                        it.memberPhoneNumbers.contains(contact.formattedNumber)
                            }
                            ContactRowItemWithGroups(
                                contact = contact,
                                groups = contactGroups,
                                onToggleSelect = { viewModel.toggleContactSelection(contact.id) },
                                onManageGroups = { contactForGroupAssignment = contact }
                            )
                        }
                    }
                }
            } else {
                // TAB 1: Groups Management Tab (الجمعة، الشغل، العملاء، الخ)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = WhatsAppGreen.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "💡", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "أنشئ مجموعات مخصصة (مثل: حق جمعه، حق الشغل، العملاء) لتحديد المشتركين بضغطة واحدة قبل بدء الإرسال التتابعي!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (allGroups.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "👥", fontSize = 48.sp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "لا توجد مجموعات حتى الآن",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "اضغط على زر '+ مجموعة جديدة' لإنشاء أول مجموعة تصنيف",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(allGroups, key = { it.id }) { group ->
                            GroupManagementCard(
                                group = group,
                                allContacts = allContacts,
                                isCurrentlySelected = selectedGroupId == group.id,
                                onSelectForBroadcast = {
                                    viewModel.selectGroup(group.id)
                                    onConfirmSelection()
                                },
                                onEdit = {
                                    groupToEdit = group
                                    showCreateGroupDialog = true
                                },
                                onDelete = {
                                    groupToDelete = group
                                }
                            )
                        }
                    }
                }
            }
        }

        // Floating Sticky Bottom Bar for Confirmation
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            tonalElevation = 8.dp,
            shadowElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$selectedCount مشترك محدد",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (selectedGroupId != null) {
                            val activeG = allGroups.find { it.id == selectedGroupId }
                            "المجموعة: ${activeG?.name ?: ""}"
                        } else {
                            "جاهز للإرسال التتابعي"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = WhatsAppGreen
                    )
                }

                Button(
                    onClick = onConfirmSelection,
                    enabled = selectedCount > 0,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    modifier = Modifier.testTag("confirm_selection_button")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "تأكيد والعودة", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Manual / Bulk Add Dialog
    if (showManualAddDialog) {
        ManualAddContactsDialog(
            onDismiss = { showManualAddDialog = false },
            onAddNumbers = { text ->
                viewModel.addManualContacts(text)
                showManualAddDialog = false
            }
        )
    }

    // Create / Edit Group Dialog
    if (showCreateGroupDialog) {
        CreateEditGroupDialog(
            groupToEdit = groupToEdit,
            allContacts = allContacts,
            onDismiss = { showCreateGroupDialog = false },
            onSave = { name, desc, emoji, members ->
                if (groupToEdit != null) {
                    viewModel.updateGroup(groupToEdit!!.copy(
                        name = name,
                        description = desc,
                        iconEmoji = emoji,
                        memberPhoneNumbers = members
                    ))
                } else {
                    viewModel.createGroup(name, desc, emoji, members)
                }
                showCreateGroupDialog = false
            }
        )
    }

    // Delete Group Confirmation
    if (groupToDelete != null) {
        AlertDialog(
            onDismissRequest = { groupToDelete = null },
            title = { Text("حذف المجموعة", fontWeight = FontWeight.Bold) },
            text = {
                Text("هل أنت متأكد من حذف مجموعة '${groupToDelete!!.name}'؟ لن يتم حذف جهات الاتصال نفسها من هاتفك.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteGroup(groupToDelete!!.id)
                        groupToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { groupToDelete = null }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Manage Groups for Single Contact Dialog
    if (contactForGroupAssignment != null) {
        ManageContactGroupsDialog(
            contact = contactForGroupAssignment!!,
            allGroups = allGroups,
            onToggleGroup = { groupId ->
                viewModel.toggleContactInGroup(contactForGroupAssignment!!.phoneNumber, groupId)
            },
            onDismiss = { contactForGroupAssignment = null }
        )
    }
}

@Composable
private fun ContactRowItemWithGroups(
    contact: ContactItem,
    groups: List<ContactGroup>,
    onToggleSelect: () -> Unit,
    onManageGroups: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleSelect() }
            .testTag("contact_item_${contact.id}"),
        shape = RoundedCornerShape(12.dp),
        color = if (contact.isSelected)
            WhatsAppGreen.copy(alpha = 0.08f)
        else
            MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (contact.isSelected) WhatsAppGreen else HighDensityBorderMedium
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = contact.isSelected,
                onCheckedChange = { onToggleSelect() },
                colors = CheckboxDefaults.colors(
                    checkedColor = WhatsAppGreen,
                    checkmarkColor = Color.White,
                    uncheckedColor = HighDensityBorderStrong
                )
            )

            ContactAvatar(
                name = contact.name,
                size = 38.dp,
                backgroundColor = if (contact.isSelected) WhatsAppGreen else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = contact.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (contact.isManual) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(HighDensityPillBg)
                                .border(BorderStroke(1.dp, HighDensityBorderStrong), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "يدوي",
                                style = MaterialTheme.typography.labelSmall,
                                color = WhatsAppGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = contact.phoneNumber,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Group Tags for this contact
                if (groups.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(groups) { grp ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(WhatsAppGreen.copy(alpha = 0.12f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${grp.iconEmoji} ${grp.name}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WhatsAppGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Quick button to assign groups to this contact
            IconButton(
                onClick = onManageGroups,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BookmarkBorder,
                    contentDescription = "تعيين المجموعات",
                    tint = if (groups.isNotEmpty()) WhatsAppGreen else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun GroupManagementCard(
    group: ContactGroup,
    allContacts: List<ContactItem>,
    isCurrentlySelected: Boolean,
    onSelectForBroadcast: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    // Member names preview
    val memberNames = remember(group.memberPhoneNumbers, allContacts) {
        group.memberPhoneNumbers.mapNotNull { num ->
            allContacts.find { it.phoneNumber == num || it.formattedNumber == num }?.name
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (isCurrentlySelected) WhatsAppGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.5.dp,
            if (isCurrentlySelected) WhatsAppGreen else HighDensityBorderMedium
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header Row: Emoji, Name, Member Count Badge, Edit & Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = group.iconEmoji, fontSize = 24.sp)
                    Column {
                        Text(
                            text = group.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (group.description.isNotBlank()) {
                            Text(
                                text = group.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "تعديل",
                            tint = WhatsAppGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "حذف",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Member names preview
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = HighDensityPillBg.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, HighDensityBorderLight)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "المشتركون (${group.memberPhoneNumbers.size}):",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isCurrentlySelected) {
                            Text(
                                text = "✓ محددة حالياً",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = WhatsAppGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    if (memberNames.isEmpty()) {
                        Text(
                            text = "لا يوجد مشتركون في هذه المجموعة بعد. اضغط تعديل لإضافتهم.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    } else {
                        val previewText = memberNames.take(4).joinToString("، ") +
                                if (memberNames.size > 4) " و ${memberNames.size - 4} آخرين" else ""
                        Text(
                            text = previewText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action: Select this group for broadcast
            Button(
                onClick = onSelectForBroadcast,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCurrentlySelected) WhatsAppGreen else HighDensityPillBg,
                    contentColor = if (isCurrentlySelected) Color.White else MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, WhatsAppGreen)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = if (isCurrentlySelected) Color.White else WhatsAppGreen
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isCurrentlySelected) "محددة للإرسال (اضغط للتأكيد والعودة)" else "تحديد مجموعة '${group.name}' للإرسال الآن",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ManualAddContactsDialog(
    onDismiss: () -> Unit,
    onAddNumbers: (String) -> Unit
) {
    var rawText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "إضافة أرقام ومشتركين يدوياً",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "أدخل رقم هاتف في كل سطر. يمكنك كتابة الاسم مفصولاً بفاصلة (مثال: أحمد, 0501234567):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .testTag("manual_numbers_input"),
                    placeholder = {
                        Text("محمد, 0501112233\nسارة, +966554443322\n0567890123")
                    },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAddNumbers(rawText) },
                enabled = rawText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                modifier = Modifier.testTag("confirm_add_numbers_button")
            ) {
                Text("إضافة للقائمة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
