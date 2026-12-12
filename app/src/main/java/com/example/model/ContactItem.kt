package com.example.model

data class ContactItem(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val formattedNumber: String = phoneNumber,
    val photoUri: String? = null,
    val isSelected: Boolean = false,
    val isManual: Boolean = false
) {
    val initial: String
        get() = if (name.isNotBlank()) name.trim().first().uppercase() else "#"
}
