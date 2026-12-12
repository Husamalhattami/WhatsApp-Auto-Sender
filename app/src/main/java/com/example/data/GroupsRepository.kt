package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.ContactGroup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class GroupsRepository(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("whatsapp_groups_prefs", Context.MODE_PRIVATE)

    private val _groups = MutableStateFlow<List<ContactGroup>>(emptyList())
    val groups: StateFlow<List<ContactGroup>> = _groups.asStateFlow()

    init {
        loadGroups()
    }

    private fun loadGroups() {
        val savedJson = prefs.getString(KEY_GROUPS, null)
        if (savedJson.isNullOrBlank()) {
            // Seed initial helpful groups as requested by user
            val defaultGroups = listOf(
                ContactGroup(
                    id = "group_friday",
                    name = "حق جمعه والأهل",
                    description = "مخصصة لإرسال أدعية وتبريكات يوم الجمعة وصلة الرحم",
                    iconEmoji = "🕌",
                    memberPhoneNumbers = setOf("+966 50 123 4567", "+966 55 987 6543")
                ),
                ContactGroup(
                    id = "group_work",
                    name = "حق الشغل والمشاريع",
                    description = "مخصصة لمهام العمل والتحديثات اليومية والمشاريع",
                    iconEmoji = "💼",
                    memberPhoneNumbers = setOf("+966 54 321 0987", "+966 56 456 7890")
                ),
                ContactGroup(
                    id = "group_clients",
                    name = "العملاء والمبيعات",
                    description = "مخصصة لنشر العروض والمنتجات والتواصل التجاري",
                    iconEmoji = "🛍️",
                    memberPhoneNumbers = setOf("+966 59 112 2334")
                )
            )
            _groups.value = defaultGroups
            saveGroups(defaultGroups)
        } else {
            try {
                val list = mutableListOf<ContactGroup>()
                val array = JSONArray(savedJson)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val memberArray = obj.optJSONArray("memberPhoneNumbers")
                    val members = mutableSetOf<String>()
                    if (memberArray != null) {
                        for (j in 0 until memberArray.length()) {
                            members.add(memberArray.getString(j))
                        }
                    }
                    list.add(
                        ContactGroup(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            description = obj.optString("description", ""),
                            iconEmoji = obj.optString("iconEmoji", "👥"),
                            memberPhoneNumbers = members,
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
                _groups.value = list
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun saveGroups(list: List<ContactGroup>) {
        try {
            val array = JSONArray()
            for (group in list) {
                val obj = JSONObject().apply {
                    put("id", group.id)
                    put("name", group.name)
                    put("description", group.description)
                    put("iconEmoji", group.iconEmoji)
                    put("createdAt", group.createdAt)
                    val memberArray = JSONArray()
                    group.memberPhoneNumbers.forEach { memberArray.put(it) }
                    put("memberPhoneNumbers", memberArray)
                }
                array.put(obj)
            }
            prefs.edit().putString(KEY_GROUPS, array.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun addGroup(
        name: String,
        description: String = "",
        iconEmoji: String = "👥",
        initialMembers: Set<String> = emptySet()
    ): ContactGroup {
        val newGroup = ContactGroup(
            id = "group_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            description = description.trim(),
            iconEmoji = iconEmoji.ifBlank { "👥" },
            memberPhoneNumbers = initialMembers
        )
        val updated = _groups.value + newGroup
        _groups.value = updated
        saveGroups(updated)
        return newGroup
    }

    fun updateGroup(group: ContactGroup) {
        val updated = _groups.value.map {
            if (it.id == group.id) group else it
        }
        _groups.value = updated
        saveGroups(updated)
    }

    fun deleteGroup(groupId: String) {
        val updated = _groups.value.filterNot { it.id == groupId }
        _groups.value = updated
        saveGroups(updated)
    }

    fun toggleContactInGroup(groupId: String, phoneNumber: String) {
        val updated = _groups.value.map { group ->
            if (group.id == groupId) {
                val newMembers = if (group.memberPhoneNumbers.contains(phoneNumber)) {
                    group.memberPhoneNumbers - phoneNumber
                } else {
                    group.memberPhoneNumbers + phoneNumber
                }
                group.copy(memberPhoneNumbers = newMembers)
            } else {
                group
            }
        }
        _groups.value = updated
        saveGroups(updated)
    }

    fun setGroupMembers(groupId: String, members: Set<String>) {
        val updated = _groups.value.map { group ->
            if (group.id == groupId) {
                group.copy(memberPhoneNumbers = members)
            } else {
                group
            }
        }
        _groups.value = updated
        saveGroups(updated)
    }

    companion object {
        private const val KEY_GROUPS = "saved_contact_groups"
    }
}
