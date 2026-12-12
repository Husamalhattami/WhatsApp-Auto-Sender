package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.automation.WhatsAppAutomationManager
import com.example.data.AttachmentHelper
import com.example.data.ContactsRepository
import com.example.data.GroupsRepository
import com.example.data.TemplateRepository
import com.example.model.AttachmentItem
import com.example.model.BroadcastConfig
import com.example.model.BroadcastProgressState
import com.example.model.ContactGroup
import com.example.model.ContactItem
import com.example.model.MessageTemplate
import com.example.service.WhatsAppAccessibilityService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val contactsRepo = ContactsRepository(application)
    private val groupsRepo = GroupsRepository(application)
    private val automationManager = WhatsAppAutomationManager(application, viewModelScope)

    // Groups state
    val allGroups: StateFlow<List<ContactGroup>> = groupsRepo.groups
    private val _selectedGroupId = MutableStateFlow<String?>(null)
    val selectedGroupId: StateFlow<String?> = _selectedGroupId.asStateFlow()

    // Attachment state (Images, PDF, Documents)
    private val _selectedAttachment = MutableStateFlow<AttachmentItem?>(null)
    val selectedAttachment: StateFlow<AttachmentItem?> = _selectedAttachment.asStateFlow()
    private val _isProcessingAttachment = MutableStateFlow(false)
    val isProcessingAttachment: StateFlow<Boolean> = _isProcessingAttachment.asStateFlow()

    // Contacts state
    private val _allContacts = MutableStateFlow<List<ContactItem>>(emptyList())
    val allContacts: StateFlow<List<ContactItem>> = _allContacts.asStateFlow()

    private val _isLoadingContacts = MutableStateFlow(false)
    val isLoadingContacts: StateFlow<Boolean> = _isLoadingContacts.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilterOnly = MutableStateFlow(false)
    val selectedFilterOnly: StateFlow<Boolean> = _selectedFilterOnly.asStateFlow()

    // Filtered contacts list
    val filteredContacts: StateFlow<List<ContactItem>> = combine(
        _allContacts,
        _searchQuery,
        _selectedFilterOnly
    ) { contacts, query, onlySelected ->
        contacts.filter { contact ->
            val matchesQuery = query.isBlank() ||
                    contact.name.contains(query, ignoreCase = true) ||
                    contact.phoneNumber.contains(query) ||
                    contact.formattedNumber.contains(query)
            val matchesSelection = !onlySelected || contact.isSelected
            matchesQuery && matchesSelection
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedCount: StateFlow<Int> = _allContacts.combine(_allContacts) { contacts, _ ->
        contacts.count { it.isSelected }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Message text state
    private val _messageText = MutableStateFlow(
        "مرحباً {name}، يسعدنا التواصل معك ونأمل أن تكون بأفضل حال!"
    )
    val messageText: StateFlow<String> = _messageText.asStateFlow()

    // Config state
    private val _broadcastConfig = MutableStateFlow(BroadcastConfig())
    val broadcastConfig: StateFlow<BroadcastConfig> = _broadcastConfig.asStateFlow()

    // Accessibility & WhatsApp state
    private val _isAccessibilityEnabled = MutableStateFlow(false)
    val isAccessibilityEnabled: StateFlow<Boolean> = _isAccessibilityEnabled.asStateFlow()

    val isServiceConnected: StateFlow<Boolean> = WhatsAppAccessibilityService.isServiceConnected

    private val _isWhatsAppInstalled = MutableStateFlow(true)
    val isWhatsAppInstalled: StateFlow<Boolean> = _isWhatsAppInstalled.asStateFlow()

    // Broadcast state from automation manager
    val broadcastState: StateFlow<BroadcastProgressState> = automationManager.progressState

    // Templates
    private val _templates = MutableStateFlow(TemplateRepository.getDefaultTemplates())
    val templates: StateFlow<List<MessageTemplate>> = _templates.asStateFlow()

    // Active bottom navigation destination: 0 = Home, 1 = Contacts, 2 = Monitor, 3 = Settings
    private val _currentNavIndex = MutableStateFlow(0)
    val currentNavIndex: StateFlow<Int> = _currentNavIndex.asStateFlow()

    private val _showAccessibilityGuide = MutableStateFlow(false)
    val showAccessibilityGuide: StateFlow<Boolean> = _showAccessibilityGuide.asStateFlow()

    init {
        refreshStatus()
        loadContacts()
    }

    fun setNavIndex(index: Int) {
        _currentNavIndex.value = index
    }

    fun setShowAccessibilityGuide(show: Boolean) {
        _showAccessibilityGuide.value = show
    }

    fun refreshStatus() {
        _isAccessibilityEnabled.value = WhatsAppAccessibilityService.isAccessibilityEnabled(getApplication())
        _isWhatsAppInstalled.value = automationManager.isWhatsAppInstalled()
    }

    fun loadContacts() {
        viewModelScope.launch {
            _isLoadingContacts.value = true
            val loaded = contactsRepo.loadContacts()
            _allContacts.value = loaded
            _isLoadingContacts.value = false
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedFilterOnly(onlySelected: Boolean) {
        _selectedFilterOnly.value = onlySelected
    }

    fun toggleContactSelection(contactId: String) {
        _allContacts.value = _allContacts.value.map {
            if (it.id == contactId) it.copy(isSelected = !it.isSelected) else it
        }
    }

    fun selectAllContacts(selectAll: Boolean) {
        _allContacts.value = _allContacts.value.map {
            it.copy(isSelected = selectAll)
        }
    }

    fun addManualContacts(rawText: String) {
        val parsed = contactsRepo.parseBulkNumbers(rawText, _broadcastConfig.value.defaultCountryCode)
        if (parsed.isNotEmpty()) {
            _allContacts.value = parsed + _allContacts.value
        }
    }

    fun removeContact(contactId: String) {
        _allContacts.value = _allContacts.value.filterNot { it.id == contactId }
    }

    fun updateMessageText(newText: String) {
        _messageText.value = newText
    }

    fun applyTemplate(template: MessageTemplate) {
        _messageText.value = template.content
    }

    fun insertPlaceholder(placeholder: String) {
        _messageText.value = _messageText.value + " $placeholder"
    }

    fun updateConfig(newConfig: BroadcastConfig) {
        _broadcastConfig.value = newConfig
    }

    fun selectGroup(groupId: String?) {
        _selectedGroupId.value = groupId
        if (groupId == null) {
            // Select all
            _allContacts.value = _allContacts.value.map { it.copy(isSelected = true) }
        } else {
            val group = allGroups.value.find { it.id == groupId }
            if (group != null) {
                _allContacts.value = _allContacts.value.map { contact ->
                    val isInGroup = group.memberPhoneNumbers.contains(contact.phoneNumber) ||
                            group.memberPhoneNumbers.contains(contact.formattedNumber)
                    contact.copy(isSelected = isInGroup)
                }
            }
        }
    }

    fun createGroup(name: String, description: String, iconEmoji: String, memberNumbers: Set<String>) {
        groupsRepo.addGroup(name, description, iconEmoji, memberNumbers)
    }

    fun updateGroup(group: ContactGroup) {
        groupsRepo.updateGroup(group)
    }

    fun deleteGroup(groupId: String) {
        if (_selectedGroupId.value == groupId) {
            _selectedGroupId.value = null
        }
        groupsRepo.deleteGroup(groupId)
    }

    fun toggleContactInGroup(groupId: String, phoneNumber: String) {
        groupsRepo.toggleContactInGroup(groupId, phoneNumber)
    }

    fun setGroupMembers(groupId: String, members: Set<String>) {
        groupsRepo.setGroupMembers(groupId, members)
    }

    fun getContactGroups(phoneNumber: String): List<ContactGroup> {
        return allGroups.value.filter { it.memberPhoneNumbers.contains(phoneNumber) }
    }

    fun processAttachmentUri(uri: Uri) {
        viewModelScope.launch {
            _isProcessingAttachment.value = true
            val item = AttachmentHelper.processPickedUri(getApplication(), uri)
            _selectedAttachment.value = item
            _isProcessingAttachment.value = false
        }
    }

    fun setAttachment(item: AttachmentItem?) {
        _selectedAttachment.value = item
    }

    fun clearAttachment() {
        _selectedAttachment.value = null
    }

    fun startBroadcast() {
        val selected = _allContacts.value.filter { it.isSelected }
        if (selected.isEmpty()) return

        automationManager.startBroadcast(
            recipients = selected,
            messageTemplate = _messageText.value,
            config = _broadcastConfig.value,
            attachment = _selectedAttachment.value
        )
        // Switch to monitor screen
        _currentNavIndex.value = 2
    }

    fun pauseBroadcast() {
        automationManager.pauseBroadcast()
    }

    fun resumeBroadcast() {
        automationManager.resumeBroadcast()
    }

    fun stopBroadcast() {
        automationManager.stopBroadcast()
    }

    fun resetBroadcast() {
        automationManager.resetState()
    }
}
