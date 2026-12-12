package com.example.model

data class ContactGroup(
    val id: String,
    val name: String,
    val description: String = "",
    val iconEmoji: String = "👥",
    val memberPhoneNumbers: Set<String> = emptySet(), // matching by phone/id for rock solid retention
    val createdAt: Long = System.currentTimeMillis()
)
