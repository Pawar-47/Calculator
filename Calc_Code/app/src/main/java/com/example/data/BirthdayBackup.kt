package com.example.data

import android.content.Context
import android.provider.ContactsContract
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Moving profiles in and out of the app: CSV for a spreadsheet, ICS for a calendar, and the phone's
 * own contacts for the birthdays already saved there.
 */
object BirthdayBackup {

    private const val CSV_HEADER = "name,dateOfBirth,relation"

    private fun dayFormat() = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private fun isoFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun parseDate(text: String): Date? {
        val trimmed = text.trim().trim('"')
        if (trimmed.isEmpty()) return null
        listOf("dd MMM yyyy", "yyyy-MM-dd", "dd/MM/yyyy", "MM/dd/yyyy").forEach { pattern ->
            val format = SimpleDateFormat(pattern, Locale.US).apply { isLenient = true }
            val parsed = runCatching { format.parse(trimmed) }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    fun toCsv(profiles: List<ProfileEntity>): String = buildString {
        appendLine(CSV_HEADER)
        profiles.forEach { profile ->
            val date = isoFormat().format(Date(profile.dateOfBirthMillis))
            appendLine("${profile.name.replace(",", " ")},$date,${profile.relation}")
        }
    }

    fun fromCsv(text: String): List<ProfileEntity> = text.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("name,", ignoreCase = true) }
        .mapNotNull { line ->
            val parts = line.split(",")
            if (parts.size < 2) return@mapNotNull null
            val name = parts[0].trim().trim('"')
            val date = parseDate(parts[1])
            if (name.isEmpty() || date == null) return@mapNotNull null
            ProfileEntity(
                name = name,
                dateOfBirthMillis = date.time,
                relation = parts.getOrNull(2)?.trim()?.trim('"')?.ifBlank { "Family" } ?: "Family",
            )
        }
        .toList()

    fun toIcs(profiles: List<ProfileEntity>): String = buildString {
        appendLine("BEGIN:VCALENDAR")
        appendLine("VERSION:2.0")
        appendLine("PRODID:-//AgeMaster//Birthdays//EN")
        profiles.forEach { profile ->
            val day = Calendar.getInstance().apply { time = Date(profile.dateOfBirthMillis) }
            val stamp = String.format(
                Locale.US,
                "%04d%02d%02d",
                day.get(Calendar.YEAR),
                day.get(Calendar.MONTH) + 1,
                day.get(Calendar.DAY_OF_MONTH),
            )
            appendLine("BEGIN:VEVENT")
            appendLine("SUMMARY:${profile.name}'s birthday")
            appendLine("DTSTART;VALUE=DATE:$stamp")
            appendLine("RRULE:FREQ=YEARLY")
            appendLine("END:VEVENT")
        }
        appendLine("END:VCALENDAR")
    }

    fun fromIcs(text: String): List<ProfileEntity> {
        val profiles = mutableListOf<ProfileEntity>()
        var name: String? = null
        var date: Date? = null

        text.lineSequence().forEach { raw ->
            val line = raw.trim()
            when {
                line.startsWith("SUMMARY:") -> {
                    name = line.removePrefix("SUMMARY:").trim()
                        .removeSuffix("'s birthday")
                        .ifBlank { null }
                }
                line.startsWith("DTSTART") -> {
                    val value = line.substringAfter(':').trim()
                    val digits = value.take(8)
                    date = runCatching {
                        isoFormat().parse(
                            "${digits.substring(0, 4)}-${digits.substring(4, 6)}-${digits.substring(6, 8)}",
                        )
                    }.getOrNull()
                }
                line == "END:VEVENT" -> {
                    val title = name
                    val birthDate = date
                    if (title != null && birthDate != null) {
                        profiles.add(
                            ProfileEntity(name = title, dateOfBirthMillis = birthDate.time),
                        )
                    }
                    name = null
                    date = null
                }
            }
        }
        return profiles
    }

    /** The birthdays already in the phone's contacts, as profiles. */
    fun fromContacts(context: Context): List<ProfileEntity> {
        val profiles = mutableListOf<ProfileEntity>()
        val query = ContactsContract.CommonDataKinds.Event.CONTENT_URI
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Event.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Event.START_DATE,
        )
        val selection = "${ContactsContract.CommonDataKinds.Event.MIMETYPE} = ? " +
            "AND ${ContactsContract.CommonDataKinds.Event.TYPE} = ?"
        val arguments = arrayOf(
            ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE,
            ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY.toString(),
        )

        val cursor = context.contentResolver.query(query, projection, selection, arguments, null)
        cursor?.use {
            val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Event.DISPLAY_NAME)
            val dateIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Event.START_DATE)
            while (it.moveToNext()) {
                val name = if (nameIndex >= 0) it.getString(nameIndex) else null
                val raw = if (dateIndex >= 0) it.getString(dateIndex) else null
                if (name.isNullOrBlank() || raw.isNullOrBlank()) continue
                val date = contactDate(raw) ?: continue
                profiles.add(
                    ProfileEntity(name = name, dateOfBirthMillis = date.time, relation = "Family"),
                )
            }
        }
        return profiles
    }

    /** A contact birthday is either "1979-12-31" or "--12-31", when the year was never entered. */
    private fun contactDate(raw: String): Date? {
        val value = raw.trim()
        return runCatching {
            if (value.startsWith("--")) {
                val month = value.substring(2, 4).toInt()
                val day = value.substring(5, 7).toInt()
                Calendar.getInstance().apply {
                    clear()
                    set(2000, month - 1, day, 12, 0, 0)
                }.time
            } else {
                val parts = value.split("-")
                if (parts.size < 3) null else Calendar.getInstance().apply {
                    clear()
                    set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt(), 12, 0, 0)
                }.time
            }
        }.getOrNull()
    }
}
