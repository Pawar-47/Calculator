package com.example.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.components.AccentPicker
import com.example.ui.components.AgeMasterSwitch
import com.example.ui.components.AppBadge
import com.example.ui.components.BadgePageHeader
import com.example.ui.components.BottomChromeSpace
import com.example.ui.components.HairlineDivider
import com.example.ui.components.HeroSurfaceCard
import com.example.ui.components.IconWell
import com.example.ui.components.InsetCard
import com.example.ui.components.InsetRow
import com.example.ui.components.LocalAppMessenger
import com.example.ui.components.PageMargin
import com.example.ui.components.SectionGap
import com.example.ui.components.SectionHeading
import com.example.ui.components.TagPill
import com.example.ui.theme.LocalAgeMasterPalette
import com.example.ui.theme.MonoMd

@Composable
fun SettingsScreen(
    darkMode: Boolean,
    accentTheme: String,
    timeFormat24: Boolean,
    notificationsEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    onDarkModeChanged: (Boolean) -> Unit,
    onAccentThemeChanged: (String) -> Unit,
    onTimeFormatChanged: (Boolean) -> Unit,
    onNotificationsChanged: (Boolean) -> Unit,
    onReminderTimeChanged: (Int, Int) -> Unit,
    profileCount: Int = 0,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val context = LocalContext.current
    val messenger = LocalAppMessenger.current

    // Coming back from Android's settings should show what changed there, not the state from before.
    var refreshKey by remember { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshKey++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun notificationsAllowed(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    fun exactAlarmsAllowed(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() ?: false
        } else {
            true
        }

    val notificationsGranted = remember(refreshKey, notificationsEnabled) { notificationsAllowed() }
    val exactAlarms = remember(refreshKey) { exactAlarmsAllowed() }
    val batteryExempt = remember(refreshKey) {
        context.getSystemService(PowerManager::class.java)
            ?.isIgnoringBatteryOptimizations(context.packageName) ?: false
    }

    val requestNotifications = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onNotificationsChanged(granted)
        if (granted) {
            messenger.tell("Birthday reminders are on")
        } else {
            messenger.tell(
                message = "Notifications are blocked for AgeMaster, so no reminder can show",
                actionLabel = "Open settings",
            ) { openAppSettings(context) }
        }
    }

    fun setNotifications(enabled: Boolean) {
        if (!enabled) {
            onNotificationsChanged(false)
            messenger.tell("Birthday reminders are off · each profile keeps its time and lead days")
            return
        }
        onNotificationsChanged(true)
        if (notificationsGranted) {
            messenger.tell("Birthday reminders are on")
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val alarmsReady = notificationsEnabled && notificationsGranted && exactAlarms
    val alarmStatus = when {
        !notificationsEnabled -> "Off"
        !notificationsGranted -> "Permission blocked"
        !exactAlarms -> "Exact alarms off"
        else -> if (profileCount == 0) "Ready · no profiles" else "Ready"
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = PageMargin,
            end = PageMargin,
            top = 24.dp,
            bottom = BottomChromeSpace,
        ),
        verticalArrangement = Arrangement.spacedBy(SectionGap),
    ) {
        item {
            BadgePageHeader(
                title = "Settings",
                subtitle = "Appearance & Preferences",
            )
        }

        item {
            SectionHeading(title = "Appearance")
        }

        item {
            InsetCard {
                InsetRow(
                    leading = {
                        IconWell(
                            icon = Icons.Default.DarkMode,
                            containerColor = scheme.surfaceContainerLow,
                            tint = scheme.primary,
                            shape = CircleShape,
                        )
                    },
                    title = "Dark Theme",
                    subtitle = "Use dark color palette across application",
                    trailing = {
                        AgeMasterSwitch(checked = darkMode, onCheckedChange = onDarkModeChanged)
                    },
                )
                HairlineDivider()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        IconWell(
                            icon = Icons.Default.Palette,
                            containerColor = scheme.surfaceContainerLow,
                            tint = scheme.primary,
                            shape = CircleShape,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Accent Theme",
                                style = MaterialTheme.typography.titleSmall,
                                color = scheme.onSurface,
                            )
                            Text(
                                text = "Choose your preferred color accent",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }
                    AccentPicker(selected = accentTheme, onSelected = onAccentThemeChanged)
                }
            }
        }

        item {
            SectionHeading(
                title = "Birthday Alarms",
                pillText = alarmStatus,
                pillContainerColor = if (alarmsReady) palette.primaryTint else palette.amberTint,
                pillContentColor = if (alarmsReady) scheme.primary else palette.onAmberTint,
            )
        }

        item {
            InsetCard {
                InsetRow(
                    leading = {
                        IconWell(
                            icon = Icons.Default.NotificationsActive,
                            containerColor = scheme.surfaceContainerLow,
                            tint = scheme.primary,
                            shape = CircleShape,
                        )
                    },
                    title = "Birthday Notifications",
                    subtitle = when {
                        !notificationsEnabled ->
                            "Off · turn on for a reminder on each of the $profileCount saved birthdays"
                        notificationsGranted ->
                            if (profileCount == 0) {
                                "On · reminders start once you save a profile"
                            } else {
                                "On · a reminder for each of the $profileCount saved birthdays"
                            }
                        else -> "Blocked in Android settings · tap to allow"
                    },
                    onClick = {
                        when {
                            !notificationsEnabled -> setNotifications(true)
                            !notificationsGranted -> openAppSettings(context)
                            else -> setNotifications(false)
                        }
                    },
                    trailing = {
                        AgeMasterSwitch(
                            checked = notificationsEnabled,
                            onCheckedChange = { enabled -> setNotifications(enabled) },
                        )
                    },
                )
                HairlineDivider()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Default reminder time",
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface,
                    )
                    Text(
                        text = "New profiles start at this time; each one can still differ.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TimeStepper(
                            label = "%02d".format(reminderHour),
                            caption = "Hour",
                            modifier = Modifier.weight(1f),
                            onPrevious = {
                                onReminderTimeChanged(if (reminderHour == 0) 23 else reminderHour - 1, reminderMinute)
                            },
                            onNext = {
                                onReminderTimeChanged(if (reminderHour == 23) 0 else reminderHour + 1, reminderMinute)
                            },
                        )
                        TimeStepper(
                            label = "%02d".format(reminderMinute),
                            caption = "Minute",
                            modifier = Modifier.weight(1f),
                            onPrevious = {
                                onReminderTimeChanged(reminderHour, if (reminderMinute < 5) 55 else reminderMinute - 5)
                            },
                            onNext = {
                                onReminderTimeChanged(reminderHour, if (reminderMinute > 54) 0 else reminderMinute + 5)
                            },
                        )
                    }
                }

                if (!exactAlarms) {
                    HairlineDivider()
                    InsetRow(
                        leading = {
                            IconWell(
                                icon = Icons.Default.Warning,
                                containerColor = scheme.errorContainer,
                                tint = scheme.onErrorContainer,
                                shape = CircleShape,
                            )
                        },
                        title = "Allow exact alarms",
                        subtitle = "Android may delay reminders by a few minutes without it · tap to allow",
                        onClick = { openExactAlarmSettings(context) },
                        trailing = {
                            TagPill(
                                text = "Off",
                                containerColor = scheme.errorContainer,
                                contentColor = scheme.onErrorContainer,
                            )
                        },
                    )
                }

                HairlineDivider()
                InsetRow(
                    leading = {
                        IconWell(
                            icon = Icons.Default.BatterySaver,
                            containerColor = scheme.surfaceContainerLow,
                            tint = scheme.primary,
                            shape = CircleShape,
                        )
                    },
                    title = if (batteryExempt) "Reminders allowed in background" else "Keep reminders on time",
                    subtitle = if (batteryExempt) {
                        "AgeMaster is exempt from battery optimization"
                    } else {
                        "Exempt AgeMaster so Android does not delay reminders · tap to open settings"
                    },
                    onClick = { openBatterySettings(context) },
                    trailing = {
                        TagPill(
                            text = if (batteryExempt) "Exempt" else "Optimized",
                            containerColor = if (batteryExempt) palette.primaryTint else palette.amberTint,
                            contentColor = if (batteryExempt) scheme.primary else palette.onAmberTint,
                        )
                    },
                )
            }
        }

        item {
            SectionHeading(title = "Preferences & Formatting")
        }

        item {
            InsetCard {
                InsetRow(
                    leading = {
                        IconWell(
                            icon = Icons.Default.Schedule,
                            containerColor = scheme.surfaceContainerLow,
                            tint = scheme.primary,
                            shape = CircleShape,
                        )
                    },
                    title = "24-Hour Time Format",
                    subtitle = "Display hours in 24h format instead of 12h",
                    trailing = {
                        AgeMasterSwitch(checked = timeFormat24, onCheckedChange = onTimeFormatChanged)
                    },
                )
            }
        }

        item {
            SectionHeading(title = "About AgeMaster")
        }

        item {
            HeroSurfaceCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    AppBadge(
                        icon = Icons.Default.HourglassTop,
                        size = 48.dp,
                        iconSize = 24.dp,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "AgeMaster",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.onHeroSurface,
                            )
                            TagPill(
                                text = "v1.1",
                                containerColor = scheme.surfaceContainerLowest,
                                contentColor = scheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "Precision age calculator, planetary timekeeper, and birthday management suite.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeStepper(
    label: String,
    caption: String,
    modifier: Modifier = Modifier,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(CircleShape)
                .background(scheme.surfaceContainerLow)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            StepButton(Icons.Default.ChevronLeft, "Previous ${caption.lowercase()}", onPrevious)
            Text(
                text = label,
                style = MonoMd.copy(color = scheme.onSurface),
                maxLines = 1,
            )
            StepButton(Icons.Default.ChevronRight, "Next ${caption.lowercase()}", onNext)
        }
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StepButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
    }
}

private fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                    .setData(Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}

private fun openBatterySettings(context: Context) {
    runCatching {
        context.startActivity(
            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }.onFailure {
        openAppSettings(context)
    }
}

private fun openAppSettings(context: Context) {
    runCatching {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
