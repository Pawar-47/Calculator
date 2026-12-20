package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BirthdayBackup
import com.example.data.ProfileEntity
import com.example.engine.AgeCalculatorEngine
import com.example.engine.BirthdayMath
import com.example.ui.components.AgeMasterSwitch
import com.example.ui.components.BadgePageHeader
import com.example.ui.components.BottomChromeSpace
import com.example.ui.components.CircleAction
import com.example.ui.components.DateFieldRow
import com.example.ui.components.HairlineDivider
import com.example.ui.components.HeroSurfaceCard
import com.example.ui.components.IconWell
import com.example.ui.components.InsetCard
import com.example.ui.components.InsetRow
import com.example.ui.components.LocalAppMessenger
import com.example.ui.components.PageMargin
import com.example.ui.components.PillButton
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SearchField
import com.example.ui.components.SectionGap
import com.example.ui.components.SectionHeading
import com.example.ui.components.SectionLabel
import com.example.ui.components.SheetGrabber
import com.example.ui.components.SheetShape
import com.example.ui.components.TagPill
import com.example.ui.components.TextAction
import com.example.ui.components.WellShape
import com.example.ui.components.pressFeedback
import com.example.ui.theme.LocalAgeMasterPalette
import com.example.ui.theme.MonoSm
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private val WEEKDAY_LABELS = listOf("M", "T", "W", "T", "F", "S", "S")
private val MONTH_NAMES = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)
private val LEAD_DAY_CHOICES = listOf(0, 1, 3, 7)

private fun firstWeekdayOfMonth(year: Int, month: Int): Int {
    val dayOfWeek = Calendar.getInstance().apply {
        clear()
        set(year, month, 1)
    }.get(Calendar.DAY_OF_WEEK)
    return (dayOfWeek + 5) % 7
}

private fun daysInMonth(year: Int, month: Int): Int = Calendar.getInstance().apply {
    clear()
    set(year, month, 1)
}.getActualMaximum(Calendar.DAY_OF_MONTH)

@Composable
fun PeopleScreen(
    profiles: List<ProfileEntity>,
    onAddProfile: (ProfileEntity) -> Unit,
    onUpdateProfile: (ProfileEntity) -> Unit,
    onAddProfiles: (List<ProfileEntity>) -> Unit,
    onDeleteProfile: (ProfileEntity) -> Unit,
    onSelectProfile: (ProfileEntity) -> Unit,
    defaultReminderHour: Int = 9,
    defaultReminderMinute: Int = 0,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messenger = LocalAppMessenger.current

    var query by remember { mutableStateOf("") }
    var showTools by remember { mutableStateOf(false) }
    var addDialogOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ProfileEntity?>(null) }

    var pendingExport by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pendingImportIcs by remember { mutableStateOf(false) }

    fun writeExport(uri: Uri?, name: String, content: String?) {
        if (uri == null || content == null) return
        val saved = runCatching {
            val stream = context.contentResolver.openOutputStream(uri)
                ?: error("No stream for $uri")
            stream.bufferedWriter().use { it.write(content) }
        }.isSuccess
        messenger.tell(
            if (saved) {
                "Exported ${birthdayCount(profiles.size)} to $name"
            } else {
                "Couldn't save $name · your ${birthdayCount(profiles.size)} are unchanged"
            },
        )
    }

    val createCsv = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        val export = pendingExport
        pendingExport = null
        writeExport(uri, export?.first ?: "birthdays.csv", export?.second)
    }
    val createIcs = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/calendar"),
    ) { uri ->
        val export = pendingExport
        pendingExport = null
        writeExport(uri, export?.first ?: "birthdays.ics", export?.second)
    }
    val openFile = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        val asIcs = pendingImportIcs
        pendingImportIcs = false
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val text = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (text == null) {
                messenger.tell(
                    "Couldn't open that file · nothing was imported, " +
                        "your ${birthdayCount(profiles.size)} are unchanged",
                )
                return@launch
            }
            val imported = runCatching {
                if (asIcs) BirthdayBackup.fromIcs(text) else BirthdayBackup.fromCsv(text)
            }.getOrNull().orEmpty()
            if (imported.isEmpty()) {
                messenger.tell(
                    if (asIcs) {
                        "No dated birthdays in that calendar file · nothing was added"
                    } else {
                        "No birthdays in that CSV · expected name, date of birth and relation on each line"
                    },
                )
            } else {
                onAddProfiles(imported)
            }
        }
    }

    fun importContactsNow() {
        val contacts = BirthdayBackup.fromContacts(context)
        if (contacts.isEmpty()) {
            messenger.tell("No birthdays found in Contacts · add a birthday to a contact, then try again")
        } else {
            onAddProfiles(contacts)
        }
    }

    val requestContacts = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted) {
            messenger.tell(
                message = "Contacts permission denied · no birthdays were imported",
                actionLabel = "Open settings",
            ) { openAppSettings(context) }
            return@rememberLauncherForActivityResult
        }
        importContactsNow()
    }

    fun importContacts() {
        val granted = context.checkSelfPermission(Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            importContactsNow()
        } else {
            requestContacts.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    val trimmed = query.trim()
    val filtered = profiles
        .filter {
            trimmed.isEmpty() ||
                it.name.contains(trimmed, ignoreCase = true) ||
                it.relation.contains(trimmed, ignoreCase = true)
        }
        .sortedWith(
            compareByDescending<ProfileEntity> { it.isFavorite }
                .thenBy { BirthdayMath.daysUntil(Date(it.dateOfBirthMillis)) },
        )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = PageMargin),
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        BadgePageHeader(
            title = "People",
            subtitle = "Saved Profiles & Birthdays",
        ) {
            CircleAction(
                icon = Icons.Default.MoreVert,
                contentDescription = "Birthday tools",
                containerColor = scheme.surfaceContainerLowest,
                tint = scheme.onSurface,
                borderColor = palette.hairline,
            ) { showTools = true }
            CircleAction(
                icon = Icons.Default.PersonAdd,
                contentDescription = "Add profile",
                containerColor = scheme.surfaceContainerLowest,
                tint = scheme.onSurface,
                borderColor = palette.hairline,
            ) { addDialogOpen = true }
        }
        Spacer(modifier = Modifier.height(SectionGap))
        SearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Search by name or relation...",
        )
        if (trimmed.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${filtered.size} of ${profiles.size} profiles match \"$trimmed\"",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(SectionGap))

        if (profiles.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 96.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                EmptyProfilesCard(onAdd = { addDialogOpen = true })
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = BottomChromeSpace),
                verticalArrangement = Arrangement.spacedBy(SectionGap),
            ) {
                item {
                    SectionHeading(
                        title = "Upcoming Birthdays",
                        pillText = "${profiles.size} Saved",
                    )
                }

                item {
                    BirthdayCalendarCard(
                        dates = profiles.map { Date(it.dateOfBirthMillis) },
                    )
                }

                if (filtered.isEmpty()) {
                    item {
                        InsetCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "No profile matches \"$trimmed\". " +
                                        "Your other ${profiles.size - filtered.size} profiles are still saved.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = scheme.onSurfaceVariant,
                                )
                                TextAction(text = "Clear search") { query = "" }
                            }
                        }
                    }
                }

                item {
                    InsetCard {
                        filtered.forEachIndexed { index, profile ->
                            if (index > 0) HairlineDivider()
                            ProfileRow(
                                profile = profile,
                                onClick = { onSelectProfile(profile) },
                                onEdit = { editing = profile },
                                onDelete = { onDeleteProfile(profile) },
                                onToggleFavorite = {
                                    onUpdateProfile(profile.copy(isFavorite = !profile.isFavorite))
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (addDialogOpen) {
        ProfileDialog(
            initial = null,
            defaultHour = defaultReminderHour,
            defaultMinute = defaultReminderMinute,
            onDismiss = { addDialogOpen = false },
            onSave = { profile ->
                onAddProfile(profile)
                addDialogOpen = false
            },
        )
    }

    editing?.let { profile ->
        ProfileDialog(
            initial = profile,
            onDismiss = { editing = null },
            onSave = { updated ->
                onUpdateProfile(updated)
                editing = null
            },
        )
    }

    if (showTools) {
        BirthdayToolsDialog(
            onDismiss = { showTools = false },
            onImportContacts = {
                showTools = false
                importContacts()
            },
            onImportCsv = {
                showTools = false
                pendingImportIcs = false
                openFile.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain"))
            },
            onImportIcs = {
                showTools = false
                pendingImportIcs = true
                openFile.launch(arrayOf("text/calendar", "text/plain"))
            },
            onExportCsv = {
                showTools = false
                if (profiles.isEmpty()) {
                    messenger.tell("Nothing to export yet · save a profile first")
                } else {
                    pendingExport = "birthdays.csv" to BirthdayBackup.toCsv(profiles)
                    createCsv.launch("birthdays.csv")
                }
            },
            onExportIcs = {
                showTools = false
                if (profiles.isEmpty()) {
                    messenger.tell("Nothing to export yet · save a profile first")
                } else {
                    pendingExport = "birthdays.ics" to BirthdayBackup.toIcs(profiles)
                    createIcs.launch("birthdays.ics")
                }
            },
        )
    }
}

@Composable
private fun EmptyProfilesCard(onAdd: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    HeroSurfaceCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SectionGap),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(scheme.surfaceContainerLowest)
                    .border(1.dp, palette.hairline, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.GroupAdd,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(32.dp),
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Track family & friends",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.onHeroSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Save birthdays and anniversaries to get instant countdowns and milestone reminders.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            PrimaryButton(
                text = "Add New Profile",
                icon = Icons.Default.PersonAdd,
                onClick = onAdd,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Family", "Friends", "Anniversaries").forEach { hint ->
                    PillButton(text = hint, onClick = onAdd)
                }
            }
        }
    }
}

/** The month at a glance: every saved birthday shows as a dot in its day. */
@Composable
private fun BirthdayCalendarCard(dates: List<Date>) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val today = remember { Calendar.getInstance() }
    var month by remember { mutableIntStateOf(today.get(Calendar.MONTH)) }
    val year = today.get(Calendar.YEAR)
    val birthdays = remember(dates, month) { BirthdayMath.birthdayDaysInMonth(month, dates) }
    val leading = remember(month) { firstWeekdayOfMonth(year, month) }
    val total = remember(month) { daysInMonth(year, month) }

    val cells = remember(leading, total) {
        buildList<Int?> {
            repeat(leading) { add(null) }
            for (day in 1..total) add(day)
            while (size % 7 != 0) add(null)
        }
    }

    InsetCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Birthday Calendar",
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircleAction(
                        icon = Icons.Default.ChevronLeft,
                        contentDescription = "Previous month",
                        containerColor = scheme.surfaceContainerLow,
                        tint = scheme.primary,
                        size = 44.dp,
                        iconSize = 20.dp,
                    ) {
                        month = if (month == 0) 11 else month - 1
                    }
                    Text(
                        text = MONTH_NAMES[month],
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                    CircleAction(
                        icon = Icons.Default.ChevronRight,
                        contentDescription = "Next month",
                        containerColor = scheme.surfaceContainerLow,
                        tint = scheme.primary,
                        size = 44.dp,
                        iconSize = 20.dp,
                    ) {
                        month = if (month == 11) 0 else month + 1
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                WEEKDAY_LABELS.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            cells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (day != null) {
                                val hasBirthday = birthdays.contains(day)
                                val isToday =
                                    day == today.get(Calendar.DAY_OF_MONTH) && month == today.get(Calendar.MONTH)
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isToday -> scheme.primary
                                                hasBirthday -> scheme.primaryContainer
                                                else -> Color.Transparent
                                            },
                                        )
                                        .then(
                                            if (hasBirthday && !isToday) {
                                                Modifier.border(1.dp, palette.hairline, CircleShape)
                                            } else {
                                                Modifier
                                            },
                                        )
                                        .then(
                                            if (hasBirthday || isToday) {
                                                Modifier.clearAndSetSemantics {
                                                    contentDescription = buildString {
                                                        append("$day ${MONTH_NAMES[month]}")
                                                        if (isToday) append(", today")
                                                        if (hasBirthday) append(", birthday")
                                                    }
                                                }
                                            } else {
                                                Modifier
                                            },
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = day.toString(),
                                        style = MonoSm.copy(
                                            color = when {
                                                isToday -> scheme.onPrimary
                                                hasBirthday -> scheme.onPrimaryContainer
                                                else -> scheme.onSurfaceVariant
                                            },
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = if (birthdays.isEmpty()) {
                    "No birthdays this month"
                } else {
                    val days = birthdays.sorted().joinToString(", ")
                    "${birthdays.size} birthday${if (birthdays.size == 1) "" else "s"} this month: $days"
                },
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ProfileRow(
    profile: ProfileEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val ageResult = remember(profile.dateOfBirthMillis) {
        AgeCalculatorEngine.calculateAge(Date(profile.dateOfBirthMillis))
    }
    val days = remember(profile.dateOfBirthMillis) {
        BirthdayMath.daysUntil(Date(profile.dateOfBirthMillis))
    }

    val source = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressFeedback(source)
            .clickable(
                interactionSource = source,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(palette.primaryTint),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = profile.name.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = scheme.primary,
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f, fill = false),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                TagPill(
                    text = profile.relation,
                    containerColor = scheme.surfaceContainerLow,
                    contentColor = scheme.onSurfaceVariant,
                )
                if (profile.reminderEnabled) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = "Birthday alarm on",
                        tint = scheme.primary,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
            Text(
                text = dateFormatter.format(Date(profile.dateOfBirthMillis)),
                style = MonoSm,
                color = scheme.onSurfaceVariant,
            )
            Text(
                text = if (days == 0L) {
                    "${ageResult.years} yrs old • birthday today"
                } else {
                    "${ageResult.years} yrs old • ${days}d to birthday"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = scheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleAction(
                icon = Icons.Default.EmojiEvents,
                contentDescription = if (profile.isFavorite) "Remove favourite" else "Make favourite",
                containerColor = if (profile.isFavorite) palette.primaryTint else scheme.surfaceContainerLow,
                tint = if (profile.isFavorite) scheme.primary else scheme.onSurfaceVariant,
                size = 44.dp,
                iconSize = 19.dp,
                onClick = onToggleFavorite,
            )
            CircleAction(
                icon = Icons.Default.Edit,
                contentDescription = "Edit ${profile.name}",
                containerColor = scheme.surfaceContainerLow,
                tint = scheme.primary,
                size = 44.dp,
                iconSize = 19.dp,
                onClick = onEdit,
            )
            CircleAction(
                icon = Icons.Default.DeleteOutline,
                contentDescription = "Delete ${profile.name}",
                containerColor = scheme.surfaceContainerLow,
                tint = scheme.error,
                size = 44.dp,
                iconSize = 19.dp,
                onClick = onDelete,
            )
        }
    }
}

/** Add or edit one profile, with its birthday alarm. */
@Composable
private fun ProfileDialog(
    initial: ProfileEntity?,
    onDismiss: () -> Unit,
    onSave: (ProfileEntity) -> Unit,
    defaultHour: Int = 9,
    defaultMinute: Int = 0,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    // Keyed on the profile being edited, so reopening a different person never shows the last
    // one's fields.
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var relation by remember(initial) { mutableStateOf(initial?.relation ?: "Family") }
    var birthDate by remember(initial) {
        mutableStateOf(initial?.let { Date(it.dateOfBirthMillis) } ?: Date())
    }
    var reminderEnabled by remember(initial) { mutableStateOf(initial?.reminderEnabled ?: true) }
    var reminderHour by remember(initial) { mutableIntStateOf(initial?.reminderHour ?: defaultHour) }
    var reminderMinute by remember(initial) {
        mutableIntStateOf(initial?.reminderMinute ?: defaultMinute)
    }
    var leadDays by remember(initial) { mutableIntStateOf(initial?.reminderLeadDays ?: 0) }
    var showNameError by remember(initial) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize(0.92f),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(SheetShape)
                    .background(scheme.surfaceContainerLowest)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SheetGrabber()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (initial == null) "Add Birthday Profile" else "Edit ${initial.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface,
                        )
                        Text(
                            text = "Birthday, reminder time and lead days",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    CircleAction(
                        icon = Icons.Default.Close,
                        contentDescription = "Close",
                        containerColor = scheme.surfaceContainerLow,
                        tint = scheme.onSurfaceVariant,
                        size = 32.dp,
                        iconSize = 16.dp,
                        onClick = onDismiss,
                    )
                }

                // The fields scroll between the header and the action row, so a short screen or
                // an open keyboard can never push the Save button out of reach.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {

                FormField(
                    label = "Name",
                    value = name,
                    placeholder = "e.g. Aai",
                    isError = showNameError && name.isBlank(),
                    onValueChange = {
                        name = it
                        if (showNameError && it.isNotBlank()) showNameError = false
                    },
                )

                InsetCard {
                    DateFieldRow(
                        label = "Date of Birth",
                        date = birthDate,
                        icon = Icons.Default.Cake,
                        wellColor = palette.primaryTint,
                        iconTint = scheme.primary,
                        onDateSelected = { birthDate = it },
                    )
                }

                FormField(
                    label = "Relation",
                    value = relation,
                    placeholder = "Family, Friend, Colleague",
                    onValueChange = { relation = it },
                )

                InsetCard {
                    InsetRow(
                        leading = {
                            IconWell(
                                icon = Icons.Default.NotificationsActive,
                                containerColor = scheme.surfaceContainerLow,
                                tint = scheme.primary,
                            )
                        },
                        title = "Birthday alarm",
                        subtitle = "A notification on the day, or some days before",
                        trailing = {
                            AgeMasterSwitch(
                                checked = reminderEnabled,
                                onCheckedChange = { reminderEnabled = it },
                            )
                        },
                    )
                    if (reminderEnabled) {
                        HairlineDivider()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Reminder time",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MiniStepper(
                                    label = "%02d h".format(reminderHour),
                                    modifier = Modifier.weight(1f),
                                    description = "reminder hour",
                                    onPrevious = { reminderHour = if (reminderHour == 0) 23 else reminderHour - 1 },
                                    onNext = { reminderHour = if (reminderHour == 23) 0 else reminderHour + 1 },
                                )
                                MiniStepper(
                                    label = "%02d m".format(reminderMinute),
                                    modifier = Modifier.weight(1f),
                                    description = "reminder minute",
                                    onPrevious = {
                                        reminderMinute = if (reminderMinute < 5) 55 else reminderMinute - 5
                                    },
                                    onNext = {
                                        reminderMinute = if (reminderMinute > 54) 0 else reminderMinute + 5
                                    },
                                )
                            }
                            Text(
                                text = "Remind me",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                            )
                            // Two rows of two equal chips. A single row could not hold four
                            // labels: the last one was clipped at the card's edge.
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                LEAD_DAY_CHOICES.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        pair.forEach { choice ->
                                            val selected = leadDays == choice
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(44.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (selected) {
                                                            scheme.primary
                                                        } else {
                                                            scheme.surfaceContainerLow
                                                        },
                                                    )
                                                    .clickable(role = Role.RadioButton) { leadDays = choice },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = leadDayLabel(choice),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selected) {
                                                        scheme.onPrimary
                                                    } else {
                                                        scheme.onSurfaceVariant
                                                    },
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.primary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onDismiss)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                    PrimaryButton(
                        text = if (initial == null) "Save profile" else "Save changes",
                        icon = if (initial == null) Icons.Default.PersonAdd else Icons.Default.Edit,
                    ) {
                        if (name.isBlank()) {
                            showNameError = true
                        } else {
                            onSave(
                                ProfileEntity(
                                    id = initial?.id ?: 0L,
                                    name = name.trim(),
                                    dateOfBirthMillis = birthDate.time,
                                    relation = relation.trim().ifBlank { "Family" },
                                    timeOfBirth = initial?.timeOfBirth ?: "",
                                    groupName = initial?.groupName ?: "General",
                                    notes = initial?.notes ?: "",
                                    isFavorite = initial?.isFavorite ?: false,
                                    reminderEnabled = reminderEnabled,
                                    reminderHour = reminderHour,
                                    reminderMinute = reminderMinute,
                                    reminderLeadDays = leadDays,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStepper(
    label: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val subject = description ?: "value"
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(scheme.surfaceContainerLow)
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onPrevious),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.ChevronLeft,
                contentDescription = "Decrease $subject",
                tint = scheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = label,
            style = MonoSm.copy(color = scheme.onSurface),
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onNext),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Increase $subject",
                tint = scheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** Import and export, in one sheet. */
@Composable
private fun BirthdayToolsDialog(
    onDismiss: () -> Unit,
    onImportContacts: () -> Unit,
    onImportCsv: () -> Unit,
    onImportIcs: () -> Unit,
    onExportCsv: () -> Unit,
    onExportIcs: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize(0.92f),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(SheetShape)
                    .background(scheme.surfaceContainerLowest)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SheetGrabber()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Birthday tools",
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface,
                    )
                    CircleAction(
                        icon = Icons.Default.Close,
                        contentDescription = "Close",
                        containerColor = scheme.surfaceContainerLow,
                        tint = scheme.onSurfaceVariant,
                        size = 32.dp,
                        iconSize = 16.dp,
                        onClick = onDismiss,
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                SectionLabel(text = "Bring them in")
                InsetCard {
                    InsetRow(
                        leading = {
                            IconWell(
                                icon = Icons.Default.Today,
                                containerColor = palette.primaryTint,
                                tint = scheme.primary,
                            )
                        },
                        title = "From contacts",
                        subtitle = "The birthdays already in your phone",
                        onClick = onImportContacts,
                        trailing = { Icon(Icons.Default.Add, null, tint = scheme.primary) },
                    )
                    HairlineDivider()
                    InsetRow(
                        leading = {
                            IconWell(
                                icon = Icons.Default.FileUpload,
                                containerColor = scheme.surfaceContainerLow,
                                tint = scheme.primary,
                            )
                        },
                        title = "From a CSV file",
                        subtitle = "name, date of birth, relation",
                        onClick = onImportCsv,
                        trailing = { Icon(Icons.Default.Add, null, tint = scheme.primary) },
                    )
                    HairlineDivider()
                    InsetRow(
                        leading = {
                            IconWell(
                                icon = Icons.Default.FileUpload,
                                containerColor = scheme.surfaceContainerLow,
                                tint = scheme.primary,
                            )
                        },
                        title = "From a calendar (.ics)",
                        subtitle = "The events of any calendar file",
                        onClick = onImportIcs,
                        trailing = { Icon(Icons.Default.Add, null, tint = scheme.primary) },
                    )
                }

                SectionLabel(text = "Take them out")
                InsetCard {
                    InsetRow(
                        leading = {
                            IconWell(
                                icon = Icons.Default.FileDownload,
                                containerColor = scheme.surfaceContainerLow,
                                tint = scheme.primary,
                            )
                        },
                        title = "Export as CSV",
                        subtitle = "For a spreadsheet or a printout",
                        onClick = onExportCsv,
                    )
                    HairlineDivider()
                    InsetRow(
                        leading = {
                            IconWell(
                                icon = Icons.Default.FileDownload,
                                containerColor = scheme.surfaceContainerLow,
                                tint = scheme.primary,
                            )
                        },
                        title = "Export as .ics",
                        subtitle = "Recurring events for any calendar app",
                        onClick = onExportIcs,
                    )
                }
                }
            }
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    isError: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isError) scheme.error else scheme.onSurfaceVariant,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(WellShape)
                .background(scheme.surfaceContainerLow)
                .then(
                    if (isError) {
                        Modifier.border(1.dp, scheme.error, WellShape)
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = scheme.onSurface),
                cursorBrush = SolidColor(scheme.primary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (isError) {
            Text(
                text = "Enter a name to save this profile",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.error,
            )
        }
    }
}

/** The lead-time label of a reminder choice: on the day, or so many days before. */
private fun leadDayLabel(days: Int): String = when (days) {
    0 -> "On the day"
    1 -> "1 day before"
    else -> "$days days before"
}

private fun birthdayCount(count: Int): String =
    "$count ${if (count == 1) "profile" else "profiles"}"

private fun openAppSettings(context: android.content.Context) {
    runCatching {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
