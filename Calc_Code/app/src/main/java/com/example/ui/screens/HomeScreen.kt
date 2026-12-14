package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProfileEntity
import com.example.engine.AgeResult
import com.example.engine.BirthdayMath
import com.example.ui.components.CircleAction
import com.example.ui.components.DateFieldRow
import com.example.ui.components.HairlineDivider
import com.example.ui.components.HeroShape
import com.example.ui.components.InsetCard
import com.example.ui.components.MonoReadout
import com.example.ui.components.PageHeader
import com.example.ui.components.PageMargin
import com.example.ui.components.SectionGap
import com.example.ui.components.TagPill
import com.example.ui.components.WellShape
import com.example.ui.theme.LocalAgeMasterPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun ordinal(value: Int): String {
    val suffix = when (value % 100) {
        11, 12, 13 -> "th"
        else -> when (value % 10) {
            1 -> "st"
            2 -> "nd"
            3 -> "rd"
            else -> "th"
        }
    }
    return "$value$suffix"
}

@Composable
fun HomeScreen(
    dob: Date,
    referenceDate: Date,
    ageResult: AgeResult,
    profiles: List<ProfileEntity>,
    onDobChanged: (Date) -> Unit,
    onReferenceDateChanged: (Date) -> Unit,
    onNavigateToTool: (String) -> Unit,
    onSelectProfile: (ProfileEntity) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val context = LocalContext.current
    val shareFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    // The hero card is a tint of the theme's own surface, not a block of colour: it reads as the
    // same card in light and in dark.
    val heroContainer = lerp(scheme.surface, scheme.primary, 0.10f)
    val upcoming = remember(profiles) {
        profiles.sortedBy { BirthdayMath.daysUntil(Date(it.dateOfBirthMillis)) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = PageMargin,
            end = PageMargin,
            top = 24.dp,
            bottom = 32.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(SectionGap),
    ) {
        item {
            PageHeader(
                title = "AgeMaster",
                subtitle = "Age & Date Calculator",
            ) {
                CircleAction(
                    icon = Icons.Default.Share,
                    contentDescription = "Share summary",
                    containerColor = scheme.surfaceContainerLowest,
                    tint = scheme.onSurface,
                    borderColor = palette.hairline,
                ) {
                    val summary = buildString {
                        append("Exact age: ")
                        append("${ageResult.years} yrs, ${ageResult.months} mos, ${ageResult.days} days\n")
                        append("Born on: ${ageResult.birthWeekday} (${shareFormatter.format(dob)})\n")
                        append("Total days lived: %,d\n".format(ageResult.totalDays))
                        append("Next birthday in ${ageResult.nextBirthdayDays} days (${ageResult.nextBirthdayWeekday})")
                    }
                    val send = Intent(Intent.ACTION_SEND).apply {
                        putExtra(Intent.EXTRA_TEXT, summary)
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(send, "Share age summary"))
                }
                CircleAction(
                    icon = Icons.Default.Refresh,
                    contentDescription = "Reset reference date to today",
                    containerColor = scheme.surfaceContainerLowest,
                    tint = scheme.onSurface,
                    borderColor = palette.hairline,
                ) { onReferenceDateChanged(Date()) }
            }
        }

        item {
            InsetCard {
                DateFieldRow(
                    label = "Date of Birth",
                    date = dob,
                    icon = Icons.Default.Cake,
                    wellColor = palette.primaryTint,
                    iconTint = scheme.primary,
                    onDateSelected = onDobChanged,
                )
                HairlineDivider()
                DateFieldRow(
                    label = "Age at Date (Reference)",
                    date = referenceDate,
                    icon = Icons.Default.Event,
                    wellColor = scheme.secondaryContainer,
                    iconTint = scheme.onSecondaryContainer,
                    onDateSelected = onReferenceDateChanged,
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 8.dp,
                        shape = HeroShape,
                        clip = false,
                        ambientColor = scheme.primary.copy(alpha = 0.05f),
                        spotColor = scheme.primary.copy(alpha = 0.05f),
                    )
                    .clip(HeroShape)
                    .background(heroContainer)
                    .border(1.dp, palette.hairline, HeroShape)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "EXACT AGE",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                        letterSpacing = 1.5.sp,
                    )
                    TagPill(
                        text = "${ordinal(ageResult.years + 1)} Year",
                        containerColor = scheme.primary,
                        contentColor = scheme.onPrimary,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AgeColumn(
                        value = ageResult.years.toString(),
                        unit = "Years",
                        modifier = Modifier.weight(1f),
                    )
                    ColumnRule(palette.hairline)
                    AgeColumn(
                        value = ageResult.months.toString(),
                        unit = "Months",
                        modifier = Modifier.weight(1f),
                    )
                    ColumnRule(palette.hairline)
                    AgeColumn(
                        value = ageResult.days.toString(),
                        unit = "Days",
                        modifier = Modifier.weight(1f),
                    )
                }

                HorizontalDivider(color = palette.hairline)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    HeroFact(
                        icon = Icons.Default.Today,
                        label = "Born On",
                        value = ageResult.birthWeekday,
                    )
                    HeroFact(
                        icon = Icons.Default.EmojiEvents,
                        label = "Next Birthday",
                        value = "${ageResult.nextBirthdayDays} days",
                    )
                }
            }
        }

        item {
            Text(
                text = "Lifetime Statistics",
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CompactStat(
                        icon = Icons.Default.CalendarMonth,
                        label = "Months",
                        value = "%,d".format(ageResult.totalMonths),
                        modifier = Modifier.weight(1f),
                    )
                    CompactStat(
                        icon = Icons.Default.DateRange,
                        label = "Weeks",
                        value = "%,d".format(ageResult.totalWeeks),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CompactStat(
                        icon = Icons.Default.Today,
                        label = "Days",
                        value = "%,d".format(ageResult.totalDays),
                        modifier = Modifier.weight(1f),
                    )
                    CompactStat(
                        icon = Icons.Default.Schedule,
                        label = "Hours",
                        value = "%,d".format(ageResult.totalHours),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Birthday intelligence is always on the screen, not behind a "View All".
        item {
            InsetCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Birthday Intelligence & Astrology",
                            style = MaterialTheme.typography.titleSmall,
                            color = scheme.onSurface,
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        MonoReadout("Zodiac Sign", ageResult.zodiacSign, Modifier.weight(1f))
                        MonoReadout("Chinese Zodiac", ageResult.chineseZodiac, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        MonoReadout("Birthstone", ageResult.birthstone, Modifier.weight(1f))
                        MonoReadout("Birth Flower", ageResult.birthFlower, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        MonoReadout("Season", ageResult.birthSeason, Modifier.weight(1f))
                        MonoReadout("Generation", ageResult.generation, Modifier.weight(1f))
                    }
                }
            }
        }

        if (upcoming.isNotEmpty()) {
            item {
                Text(
                    text = "Upcoming Birthdays",
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface,
                )
            }
            item {
                InsetCard {
                    upcoming.take(5).forEachIndexed { index, profile ->
                        if (index > 0) HairlineDivider()
                        UpcomingRow(
                            profile = profile,
                            onClick = { onSelectProfile(profile) },
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Quick Tools",
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickToolCard(
                    title = "Date Diff",
                    icon = Icons.Default.CompareArrows,
                    wellColor = palette.primaryTint,
                    iconTint = scheme.primary,
                    modifier = Modifier.weight(1f),
                ) { onNavigateToTool("date_diff") }
                QuickToolCard(
                    title = "Planetary Age",
                    icon = Icons.Default.Public,
                    wellColor = scheme.secondaryContainer,
                    iconTint = scheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f),
                ) { onNavigateToTool("planetary") }
                QuickToolCard(
                    title = "Milestones",
                    icon = Icons.Default.EmojiEvents,
                    wellColor = scheme.tertiaryContainer,
                    iconTint = scheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f),
                ) { onNavigateToTool("milestones") }
            }
        }
    }
}

@Composable
private fun ColumnRule(color: Color) {
    Box(
        modifier = Modifier
            .size(width = 1.dp, height = 44.dp)
            .background(color),
    )
}

@Composable
private fun AgeColumn(value: String, unit: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.displayMedium,
            color = scheme.primary,
        )
        Text(
            text = unit,
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HeroFact(icon: ImageVector, label: String, value: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = scheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface,
            )
        }
    }
}

/** A compact statistic: a small label and a number, in a quarter of the screen. */
@Composable
private fun CompactStat(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .clip(WellShape)
            .background(scheme.surfaceContainerLowest)
            .border(1.dp, LocalAgeMasterPalette.current.hairline, WellShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = scheme.primary,
            modifier = Modifier.size(16.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = scheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun UpcomingRow(profile: ProfileEntity, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val dob = remember(profile.dateOfBirthMillis) { Date(profile.dateOfBirthMillis) }
    val days = remember(profile.dateOfBirthMillis) { BirthdayMath.daysUntil(dob) }
    val turning = remember(profile.dateOfBirthMillis) { BirthdayMath.ageTurning(dob) }
    val dateFormat = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(scheme.surfaceContainerLow),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = profile.name.take(1).uppercase(),
                style = MaterialTheme.typography.titleSmall,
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
                    maxLines = 1,
                )
                if (profile.isFavorite) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Favourite",
                        tint = scheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
            Text(
                text = "Turns $turning on ${dateFormat.format(BirthdayMath.nextBirthday(dob, 0, 0))}",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }
        TagPill(
            text = when (days) {
                0L -> "Today"
                1L -> "1 day"
                else -> "$days days"
            },
            containerColor = if (days <= 7) scheme.primaryContainer else scheme.surfaceContainerLow,
            contentColor = if (days <= 7) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    icon: ImageVector,
    wellColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    Column(
        modifier = modifier
            .clip(WellShape)
            .background(scheme.surfaceContainerLowest)
            .border(1.dp, palette.hairline, WellShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(WellShape)
                .background(wellColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}
