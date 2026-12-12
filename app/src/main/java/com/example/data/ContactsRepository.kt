package com.example.data

import android.content.Context
import android.database.Cursor
import android.provider.ContactsContract
import com.example.model.ContactItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ContactsRepository(private val context: Context) {

    suspend fun loadContacts(): List<ContactItem> = withContext(Dispatchers.IO) {
        val contactsList = mutableListOf<ContactItem>()
        val seenNumbers = mutableSetOf<String>()

        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone._ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.PHOTO_URI,
            ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY
        )

        try {
            val cursor: Cursor? = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )

            cursor?.use {
                val idIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone._ID)
                val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val photoIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI)

                while (it.moveToNext()) {
                    val id = if (idIndex != -1) it.getString(idIndex) else ""
                    val name = if (nameIndex != -1) it.getString(nameIndex) ?: "بدون اسم" else "بدون اسم"
                    val rawNumber = if (numberIndex != -1) it.getString(numberIndex) ?: "" else ""
                    val photoUri = if (photoIndex != -1) it.getString(photoIndex) else null

                    val cleanNumber = sanitizePhoneNumber(rawNumber)
                    if (cleanNumber.isNotBlank() && !seenNumbers.contains(cleanNumber)) {
                        seenNumbers.add(cleanNumber)
                        contactsList.add(
                            ContactItem(
                                id = id.ifBlank { "contact_${contactsList.size + 1}" },
                                name = name.trim(),
                                phoneNumber = rawNumber.trim(),
                                formattedNumber = cleanNumber,
                                photoUri = photoUri,
                                isSelected = false,
                                isManual = false
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // If contact list is empty (e.g., in emulator with no pre-loaded contacts), provide helpful default sample entries
        if (contactsList.isEmpty()) {
            contactsList.addAll(getSampleContacts())
        }

        contactsList
    }

    fun parseBulkNumbers(rawText: String, defaultCountryCode: String): List<ContactItem> {
        val lines = rawText.lines()
        val result = mutableListOf<ContactItem>()
        var counter = 1

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isBlank()) continue

            // Support formats like "Ahmed, +966501234567" or "0501234567" or "Sarah - 966511111111"
            val parts = if (trimmed.contains(",")) {
                trimmed.split(",")
            } else if (trimmed.contains("-")) {
                trimmed.split("-")
            } else if (trimmed.contains("\t")) {
                trimmed.split("\t")
            } else {
                listOf("", trimmed)
            }

            val name = if (parts.size >= 2 && parts[0].trim().isNotBlank()) {
                parts[0].trim()
            } else {
                "مستلم $counter"
            }

            val phonePart = if (parts.size >= 2) parts[1].trim() else parts[0].trim()
            val formatted = formatInternationalNumber(phonePart, defaultCountryCode)

            if (formatted.isNotBlank()) {
                result.add(
                    ContactItem(
                        id = "manual_${System.currentTimeMillis()}_$counter",
                        name = name,
                        phoneNumber = phonePart,
                        formattedNumber = formatted,
                        isSelected = true,
                        isManual = true
                    )
                )
                counter++
            }
        }
        return result
    }

    companion object {
        fun sanitizePhoneNumber(rawNumber: String): String {
            return rawNumber.replace(Regex("[^0-9+]"), "")
        }

        fun formatInternationalNumber(rawNumber: String, defaultCountryCode: String): String {
            var cleaned = sanitizePhoneNumber(rawNumber)
            if (cleaned.isBlank()) return ""

            val cleanCountryCode = sanitizePhoneNumber(defaultCountryCode).removePrefix("+")

            if (cleaned.startsWith("00")) {
                cleaned = cleaned.substring(2)
            } else if (cleaned.startsWith("+")) {
                cleaned = cleaned.substring(1)
            } else if (cleaned.startsWith("0")) {
                // Remove local leading 0 and attach country code
                cleaned = cleanCountryCode + cleaned.substring(1)
            } else if (!cleaned.startsWith(cleanCountryCode) && cleaned.length <= 10) {
                // Prepend country code if missing
                cleaned = cleanCountryCode + cleaned
            }

            return cleaned
        }

        fun getSampleContacts(): List<ContactItem> {
            return listOf(
                ContactItem(
                    id = "sample_1",
                    name = "أحمد المنصور",
                    phoneNumber = "+966 50 123 4567",
                    formattedNumber = "966501234567",
                    isSelected = true
                ),
                ContactItem(
                    id = "sample_2",
                    name = "سارة العتيبي",
                    phoneNumber = "+966 55 987 6543",
                    formattedNumber = "966559876543",
                    isSelected = true
                ),
                ContactItem(
                    id = "sample_3",
                    name = "محمد خالد",
                    phoneNumber = "+966 54 321 0987",
                    formattedNumber = "966543210987",
                    isSelected = false
                ),
                ContactItem(
                    id = "sample_4",
                    name = "فاطمة الزهراء",
                    phoneNumber = "+966 56 456 7890",
                    formattedNumber = "966564567890",
                    isSelected = false
                ),
                ContactItem(
                    id = "sample_5",
                    name = "عبدالله الشهري",
                    phoneNumber = "+966 59 112 2334",
                    formattedNumber = "966591122334",
                    isSelected = false
                )
            )
        }
    }
}
