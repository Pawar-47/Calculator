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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProfileEntity
import com.example.engine.AgeCalculatorEngine
import com.example.engine.AgeResult
import com.example.engine.BirthdayMath
import com.example.ui.components.AgeMasterDatePickerDialog
import com.example.ui.components.AppBadge
import com.example.ui.components.CircleAction
import com.example.ui.components.CompactStatCard
import com.example.ui.components.HairlineDivider
import com.example.ui.components.HeroSurfaceCard
import com.example.ui.components.InsetCard
import com.example.ui.components.PageMargin
import com.example.ui.components.PastelToolTile
import com.example.ui.components.SectionGap
import com.example.ui.components.SectionHeading
import com.example.ui.components.TagPill
import com.example.ui.theme.Caption
import com.example.ui.theme.LocalAgeMasterPalette
import com.example.ui.theme.Micro
import com.example.ui.theme.MonoSm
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
    onOpenTools: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val context = LocalContext.current
    val shareFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val upcoming = remember(profiles) {
        profiles.sortedBy { BirthdayMath.daysUntil(Date(it.dateOfBirthMillis)) }
    }
    // The birthday facts follow the date of birth itself, never the reference date, so the strip
    // cannot lag behind the picker.
    val birthFacts = remember(dob) { AgeCalculatorEngine.calculateAge(dob, dob) }
    val shownDate = remember(dob) { dateFormatter.format(dob) }
    val referenceShown = remember(referenceDate) { dateFormatter.format(referenceDate) }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = PageMargin,
            end = PageMargin,
            top = 12.dp,
            bottom = 6.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Header: the app mark, the name, and the two round actions.
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AppBadge(
                        icon = Icons.Default.HourglassTop,
                        size = 36.dp,
                        iconSize = 20.dp,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        Text(
                            text = "AgeMaster",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.onHeroSurface,
                        )
                        Text(
                            text = "Your Age, Precisely Calculated",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircleAction(
                        icon = Icons.Default.Share,
                        contentDescription = "Share summary",
                        containerColor = scheme.surfaceContainerLowest,
                        tint = scheme.onSurface,
                        size = 36.dp,
                        iconSize = 18.dp,
                        borderColor = palette.hairline,
                    ) {
                        val summary = buildString {
                            append("Exact age: ")
                            append("${ageResult.years} yrs, ${ageResult.months} mos, ${ageResult.days} days\n")
                            append("Born on: ${ageResult.birthWeekday} (${shareFormatter.format(dob)})\n")
                            append("Total days lived: %,d\n".format(ageResult.totalDays))
                            append("Next birthday in ${ageResult.nextBirthdayDays} days")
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
                        size = 36.dp,
                        iconSize = 18.dp,
                        borderColor = palette.hairline,
                    ) { onReferenceDateChanged(Date()) }
                }
            }
        }

        // The two dates, side by side in one compact card.
        item {
            InsetCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DateHalf(
                        icon = Icons.Default.CalendarMonth,
                        wellColor = palette.primaryTint,
                        iconTint = scheme.primary,
                        label = "Date of Birth",
                        date = dob,
                        value = shownDate,
                        modifier = Modifier.weight(1f),
                        onDateSelected = onDobChanged,
                    )
                    Box(
                        Modifier
                            .size(width = 1.dp, height = 44.dp)
                            .background(palette.hairline),
                    )
                    DateHalf(
                        icon = Icons.Default.EventAvailable,
                        wellColor = scheme.secondaryContainer,
                        iconTint = scheme.onSecondaryContainer,
                        label = "Reference Date",
                        date = referenceDate,
                        value = referenceShown,
                        modifier = Modifier.weight(1f),
                        onDateSelected = onReferenceDateChanged,
                    )
                }
            }
        }

        // The hero exact-age card: a luminous gradient, the numbers centered.
        item {
            HeroSurfaceCard {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HeroPill(
                            text = "Your Exact Age",
                            icon = Icons.Default.Star,
                            iconTint = palette.onAmberTint,
                        )
                        HeroPill(text = "${ordinal(ageResult.years + 1)} Year")
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        AgeColumn(
                            value = ageResult.years.toString(),
                            unit = "Years",
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            Modifier
                                .size(width = 1.dp, height = 56.dp)
                                .background(palette.hairline),
                        )
                        AgeColumn(
                            value = ageResult.months.toString(),
                            unit = "Months",
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            Modifier
                                .size(width = 1.dp, height = 56.dp)
                                .background(palette.hairline),
                        )
                        AgeColumn(
                            value = ageResult.days.toString(),
                            unit = "Days",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    HorizontalDivider(color = palette.hairline)

                    Row(modifier = Modifier.fillMaxWidth()) {
                        HeroFact(
                            icon = Icons.Default.CalendarMonth,
                            wellColor = palette.primaryTint,
                            iconTint = scheme.primary,
                            label = "Born On",
                            value = ageResult.birthWeekday,
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            Modifier
                                .size(width = 1.dp, height = 36.dp)
                                .background(palette.hairline),
                        )
                        HeroFact(
                            icon = Icons.Default.Celebration,
                            wellColor = palette.violetTint,
                            iconTint = palette.onVioletTint,
                            label = "Next Birthday",
                            value = "${ageResult.nextBirthdayDays} Days",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        item {
            SectionHeading(icon = Icons.Default.BarChart, title = "Lifetime Statistics")
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CompactStatCard(
                        icon = Icons.Default.CalendarMonth,
                        label = "Total Days",
                        value = "%,d".format(ageResult.totalDays),
                        containerColor = palette.primaryTint,
                        tint = scheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    CompactStatCard(
                        icon = Icons.Default.DateRange,
                        label = "Total Weeks",
                        value = "%,d".format(ageResult.totalWeeks),
                        containerColor = palette.roseTint,
                        tint = palette.onRoseTint,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CompactStatCard(
                        icon = Icons.Default.EventNote,
                        label = "Total Months",
                        value = "%,d".format(ageResult.totalMonths),
                        containerColor = palette.mintTint,
                        tint = palette.onMintTint,
                        modifier = Modifier.weight(1f),
                    )
                    CompactStatCard(
                        icon = Icons.Default.Schedule,
                        label = "Total Hours",
                        value = "%,d".format(ageResult.totalHours),
                        containerColor = palette.amberTint,
                        tint = palette.onAmberTint,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // "More About You": every birthday fact on one glazed strip, always on the screen.
        item {
            HeroSurfaceCard {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "More About You",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.onHeroSurface,
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        AboutYouFact(
                            icon = Icons.Default.AutoAwesome,
                            label = "Zodiac",
                            value = birthFacts.zodiacSign,
                            containerColor = palette.violetTint,
                            tint = palette.onVioletTint,
                            modifier = Modifier.weight(1f),
                        )
                        AboutRule(palette.hairline)
                        AboutYouFact(
                            icon = Icons.Default.Diamond,
                            label = "Stone",
                            value = shortFact(birthFacts.birthstone),
                            containerColor = palette.skyTint,
                            tint = palette.onSkyTint,
                            modifier = Modifier.weight(1f),
                        )
                        AboutRule(palette.hairline)
                        AboutYouFact(
                            icon = Icons.Default.Pets,
                            label = "Chinese",
                            value = birthFacts.chineseZodiac,
                            containerColor = palette.amberTint,
                            tint = palette.onAmberTint,
                            modifier = Modifier.weight(1f),
                        )
                        AboutRule(palette.hairline)
                        AboutYouFact(
                            icon = Icons.Default.LocalFlorist,
                            label = "Flower",
                            value = shortFact(birthFacts.birthFlower),
                            containerColor = palette.mintTint,
                            tint = palette.onMintTint,
                            modifier = Modifier.weight(1f),
                        )
                        AboutRule(palette.hairline)
                        AboutYouFact(
                            icon = Icons.Default.Groups,
                            label = "Gen",
                            value = shortGeneration(birthFacts.generation),
                            containerColor = palette.roseTint,
                            tint = palette.onRoseTint,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        if (upcoming.isNotEmpty()) {
            item {
                SectionHeading(icon = Icons.Default.Celebration, title = "Upcoming Birthdays")
            }
            item {
                InsetCard {
                    upcoming.take(5).forEachIndexed { index, profile ->
                        if (index > 0) HairlineDivider()
                        UpcomingRow(profile = profile) { onSelectProfile(profile) }
                    }
                }
            }
        }

        item {
            SectionHeading(
                icon = Icons.Default.Build,
                title = "Quick Tools",
                actionText = "Explore All",
                actionIcon = Icons.Default.ArrowForward,
                onAction = onOpenTools,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PastelToolTile(
                    icon = Icons.Default.CompareArrows,
                    label = "Date Diff",
                    background = palette.roseTint,
                    tint = palette.onRoseTint,
                    modifier = Modifier.weight(1f),
                ) { onNavigateToTool("date_diff") }
                PastelToolTile(
                    icon = Icons.Default.Public,
                    label = "Planetary",
                    background = palette.mintTint,
                    tint = palette.onMintTint,
                    modifier = Modifier.weight(1f),
                ) { onNavigateToTool("planetary") }
                PastelToolTile(
                    icon = Icons.Default.EmojiEvents,
                    label = "Milestones",
                    background = palette.amberTint,
                    tint = palette.onAmberTint,
                    modifier = Modifier.weight(1f),
                ) { onNavigateToTool("milestones") }
                PastelToolTile(
                    icon = Icons.Default.Star,
                    label = "Fun Facts",
                    background = palette.skyTint,
                    tint = palette.onSkyTint,
                    modifier = Modifier.weight(1f),
                ) { onNavigateToTool("fun_facts") }
            }
        }
    }
}

/** One half of the date card: a tinted circle, its label and the date under it. */
@Composable
private fun DateHalf(
    icon: ImageVector,
    wellColor: Color,
    iconTint: Color,
    label: String,
    date: Date,
    value: String,
    modifier: Modifier = Modifier,
    onDateSelected: (Date) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    var pickerOpen by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .height(60.dp)
            .clickable(role = Role.Button) { pickerOpen = true }
            .padding(start = 12.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(wellColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MonoSm,
                color = scheme.onSurface,
                maxLines = 1,
                softWrap = false,
            )
        }
    }

    if (pickerOpen) {
        AgeMasterDatePickerDialog(
            initialDate = date,
            onDismiss = { pickerOpen = false },
            onConfirm = {
                onDateSelected(it)
                pickerOpen = false
            },
        )
    }
}

/** The pill the hero card carries: "Your Exact Age", "43rd Year". */
@Composable
private fun HeroPill(
    text: String,
    icon: ImageVector? = null,
    iconTint: Color = Color.Unspecified,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    Row(
        modifier = Modifier
            .height(24.dp)
            .clip(CircleShape)
            .background(scheme.surfaceContainerLowest)
            .border(1.dp, palette.hairline, CircleShape)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = palette.onHeroSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AgeColumn(value: String, unit: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.displayMedium,
            color = palette.onHeroSurface,
        )
        Text(
            text = unit,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HeroFact(
    icon: ImageVector,
    wellColor: Color,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    Row(
        modifier = modifier.padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(wellColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text(
                text = label,
                style = Micro,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = palette.onHeroSurface,
                maxLines = 1,
            )
        }
    }
}

/** One fact of the "More About You" strip: a tinted mark, its label, its value. */
@Composable
private fun AboutYouFact(
    icon: ImageVector,
    label: String,
    value: String,
    containerColor: Color,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(15.dp),
            )
        }
        Text(
            text = label,
            style = Micro,
            color = scheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            text = value,
            style = Caption,
            color = palette.onHeroSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The hairline between two facts of the strip. */
@Composable
private fun AboutRule(color: Color) {
    Box(
        Modifier
            .size(width = 1.dp, height = 56.dp)
            .background(color),
    )
}

/** The first of the design's alternatives, so a stone or a flower fits one line. */
private fun shortFact(value: String): String = value.substringBefore(" / ").trim()

/** A generation in a few characters: "Millennial", "Gen Z", "Boomer". */
private fun shortGeneration(value: String): String = when {
    value.startsWith("Generation Alpha") -> "Gen Alpha"
    value.startsWith("Generation Z") -> "Gen Z"
    value.startsWith("Millennial") -> "Millennial"
    value.startsWith("Generation X") -> "Gen X"
    value.startsWith("Baby Boomer") -> "Boomer"
    else -> "Silent"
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
                    modifier = Modifier.weight(1f, fill = false),
                    maxLines = 1,
                )
                if (profile.isFavorite) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Favourite",
                        tint = scheme.primary,
                        modifier = Modifier.size(13.dp),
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
