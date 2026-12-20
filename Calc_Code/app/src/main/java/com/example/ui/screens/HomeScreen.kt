package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ProfileEntity
import com.example.engine.AgeCalculatorEngine
import com.example.engine.AgeResult
import com.example.engine.BirthdayMath
import com.example.ui.components.AppMark
import com.example.ui.components.BottomChromeSpace
import com.example.ui.components.CardShape
import com.example.ui.components.CircleAction
import com.example.ui.components.CompactStatCard
import com.example.ui.components.HairlineDivider
import com.example.ui.components.HeroSurfaceCard
import com.example.ui.components.InsetCard
import com.example.ui.components.LiveCapsule
import com.example.ui.components.PageMargin
import com.example.ui.components.SectionGap
import com.example.ui.components.SectionHeading
import com.example.ui.components.TagPill
import com.example.ui.components.LocalAppMessenger
import com.example.ui.components.NoticeCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.pressFeedback
import com.example.ui.theme.LocalAgeMasterMetrics
import com.example.ui.theme.LocalAgeMasterPalette
import com.example.ui.theme.MonoBold
import com.example.ui.theme.MonoSm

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

/** The short form of a fact, so a stone or a flower stays on one line. */
private fun shortFact(value: String): String = value.substringBefore(" / ").trim()

/** Whether two dates fall on the same calendar day, so a reset can say "already today". */
private fun sameDay(a: java.util.Date, b: java.util.Date): Boolean {
    val calA = java.util.Calendar.getInstance().apply { time = a }
    val calB = java.util.Calendar.getInstance().apply { time = b }
    return calA.get(java.util.Calendar.YEAR) == calB.get(java.util.Calendar.YEAR) &&
        calA.get(java.util.Calendar.DAY_OF_YEAR) == calB.get(java.util.Calendar.DAY_OF_YEAR)
}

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
fun HomeScreen(
    dob: java.util.Date,
    referenceDate: java.util.Date,
    ageResult: AgeResult,
    profiles: List<ProfileEntity>,
    onDobChanged: (java.util.Date) -> Unit,
    onReferenceDateChanged: (java.util.Date) -> Unit,
    onNavigateToTool: (String) -> Unit,
    onSelectProfile: (ProfileEntity) -> Unit,
    onOpenTools: () -> Unit,
) {
    val metrics = LocalAgeMasterMetrics.current
    val wide = metrics.wide
    val birthFacts = remember(dob) { AgeCalculatorEngine.calculateAge(dob, dob) }
    val upcoming = remember(profiles) {
        profiles.sortedBy { BirthdayMath.daysUntil(java.util.Date(it.dateOfBirthMillis)) }
    }
    val nextBirthdayLabel = remember(dob) {
        java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault())
            .format(BirthdayMath.nextBirthday(dob, 0, 0))
    }
    val countdownValue = when (ageResult.nextBirthdayDays) {
        0L -> "Today"
        1L -> "Tomorrow"
        else -> "${ageResult.nextBirthdayDays} days"
    }

    if (wide) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = metrics.contentMaxWidth)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = metrics.pageMargin)
                .padding(top = metrics.gridGap * 2, bottom = BottomChromeSpace),
            verticalArrangement = Arrangement.spacedBy(SectionGap),
        ) {
            HomeHeader(
                dob = dob,
                referenceDate = referenceDate,
                ageResult = ageResult,
                onReferenceDateChanged = onReferenceDateChanged,
            )
            LiveCapsule(
                text = "Next birthday · $nextBirthdayLabel",
                value = countdownValue,
                onClick = { onNavigateToTool("milestones") },
            )
            DateInputs(
                dob = dob,
                referenceDate = referenceDate,
                onDobChanged = onDobChanged,
                onReferenceDateChanged = onReferenceDateChanged,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Column(
                    modifier = Modifier.weight(7f),
                    verticalArrangement = Arrangement.spacedBy(SectionGap),
                ) {
                    ExactAgeCard(ageResult = ageResult)
                    LifetimeStats(ageResult = ageResult)
                }
                Column(
                    modifier = Modifier.weight(5f),
                    verticalArrangement = Arrangement.spacedBy(SectionGap),
                ) {
                    PersonalProfile(facts = birthFacts, ageResult = ageResult)
                    UpcomingBirthdays(upcoming = upcoming, onSelectProfile = onSelectProfile)
                    QuickTools(
                        onNavigateToTool = onNavigateToTool,
                        onOpenTools = onOpenTools,
                    )
                }
            }
        }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = metrics.pageMargin,
                end = metrics.pageMargin,
                top = metrics.gridGap * 2,
                bottom = BottomChromeSpace,
            ),
            verticalArrangement = Arrangement.spacedBy(SectionGap),
        ) {
            item {
                HomeHeader(
                    dob = dob,
                    referenceDate = referenceDate,
                    ageResult = ageResult,
                    onReferenceDateChanged = onReferenceDateChanged,
                )
            }
            item {
                LiveCapsule(
                    text = "Next birthday · $nextBirthdayLabel",
                    value = countdownValue,
                    onClick = { onNavigateToTool("milestones") },
                )
            }
            item {
                DateInputs(
                    dob = dob,
                    referenceDate = referenceDate,
                    onDobChanged = onDobChanged,
                    onReferenceDateChanged = onReferenceDateChanged,
                )
            }
            item { ExactAgeCard(ageResult = ageResult) }
            item { LifetimeStats(ageResult = ageResult) }
            item { PersonalProfile(facts = birthFacts, ageResult = ageResult) }
            item {
                UpcomingBirthdays(upcoming = upcoming, onSelectProfile = onSelectProfile)
            }
            item {
                QuickTools(
                    onNavigateToTool = onNavigateToTool,
                    onOpenTools = onOpenTools,
                )
            }
        }
    }
}

/** The app mark, its name, and the share and reset actions. */
@Composable
private fun HomeHeader(
    dob: java.util.Date,
    referenceDate: java.util.Date,
    ageResult: AgeResult,
    onReferenceDateChanged: (java.util.Date) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val context = LocalContext.current
    val messenger = LocalAppMessenger.current
    val formatter = remember {
        java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AppMark(size = 40.dp)
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Text(
                    text = "AgeMaster",
                    style = MaterialTheme.typography.headlineMedium,
                    color = scheme.onSurface,
                )
                Text(
                    text = "Your Age, Precisely Calculated",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleAction(
                icon = Icons.Default.Share,
                contentDescription = "Share summary",
                containerColor = scheme.surfaceContainerLow,
                tint = scheme.onSurface,
                size = 44.dp,
                iconSize = 19.dp,
            ) {
                val summary = buildString {
                    append("Exact age: ")
                    append("${ageResult.years} yrs, ${ageResult.months} mos, ${ageResult.days} days\n")
                    append("Born on: ${ageResult.birthWeekday} (${formatter.format(dob)})\n")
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
                containerColor = scheme.surfaceContainerLow,
                tint = scheme.onSurface,
                size = 44.dp,
                iconSize = 20.dp,
            ) {
                val today = java.util.Date()
                val previous = referenceDate
                if (sameDay(previous, today)) {
                    messenger.tell("Reference date is already today, ${formatter.format(today)}")
                } else {
                    onReferenceDateChanged(today)
                    messenger.tell(
                        message = "Reference date set to ${formatter.format(today)}",
                        actionLabel = "Undo",
                        onAction = { onReferenceDateChanged(previous) },
                    )
                }
            }
        }
    }
}

/** The two dates, side by side, each with its own picker. */
@Composable
private fun DateInputs(
    dob: java.util.Date,
    referenceDate: java.util.Date,
    onDobChanged: (java.util.Date) -> Unit,
    onReferenceDateChanged: (java.util.Date) -> Unit,
) {
    val palette = LocalAgeMasterPalette.current
    val dobAfterReference = !sameDay(dob, referenceDate) && dob.after(referenceDate)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DateCard(
                icon = Icons.Default.CalendarMonth,
                label = "Date of Birth",
                date = dob,
                onDateSelected = onDobChanged,
                modifier = Modifier.weight(1f),
            )
            DateCard(
                icon = Icons.Default.CalendarMonth,
                label = "Reference Date",
                date = referenceDate,
                onDateSelected = onReferenceDateChanged,
                modifier = Modifier.weight(1f),
            )
        }
        if (dobAfterReference) {
            NoticeCard(
                text = "Date of Birth is after the Reference Date, so the age reads zero.",
                actionText = "Swap dates",
                onAction = {
                    val previousDob = dob
                    val previousReference = referenceDate
                    onDobChanged(previousReference)
                    onReferenceDateChanged(previousDob)
                },
            )
        }
    }
}

@Composable
private fun DateCard(
    icon: ImageVector,
    label: String,
    date: java.util.Date,
    onDateSelected: (java.util.Date) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val metrics = LocalAgeMasterMetrics.current
    var pickerOpen by remember { mutableStateOf(false) }
    val source = remember { MutableInteractionSource() }
    val formatter = remember { java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()) }

    Row(
        modifier = modifier
            .pressFeedback(source)
            .fillMaxWidth()
            .heightIn(min = metrics.dateCardHeight)
            .shadow(
                elevation = 3.dp,
                shape = CardShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.05f),
                spotColor = Color.Black.copy(alpha = 0.06f),
            )
            .clip(CardShape)
            .background(scheme.surfaceContainerLowest)
            .clickable(
                interactionSource = source,
                indication = LocalIndication.current,
                role = Role.Button,
            ) { pickerOpen = true }
            .padding(horizontal = metrics.cardPaddingH, vertical = metrics.cardPaddingV * 0.85f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = scheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatter.format(date),
                style = MaterialTheme.typography.labelLarge,
                color = scheme.onSurface,
                maxLines = 1,
                softWrap = false,
            )
        }
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = "Choose date",
            tint = scheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
    }

    if (pickerOpen) {
        com.example.ui.components.AgeMasterDatePickerDialog(
            initialDate = date,
            onDismiss = { pickerOpen = false },
            onConfirm = {
                onDateSelected(it)
                pickerOpen = false
            },
        )
    }
}

/** The exact age: the three numbers, then the countdown, the weekday and the next birthday. */
@Composable
private fun ExactAgeCard(ageResult: AgeResult) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    HeroSurfaceCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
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
                    Box(
                        Modifier
                            .size(width = 3.dp, height = 16.dp)
                            .clip(CircleShape)
                            .background(scheme.primary),
                    )
                    Text(
                        text = "Your Exact Age",
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface,
                    )
                }
                TagPill(
                    text = "${ordinal(ageResult.years + 1)} Year",
                    containerColor = palette.primaryTint,
                    contentColor = scheme.primary,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AgeColumn(ageResult.years.toString(), "Years", Modifier.weight(1f))
                VerticalRule(palette.hairline, 56.dp)
                AgeColumn(ageResult.months.toString(), "Months", Modifier.weight(1f))
                VerticalRule(palette.hairline, 56.dp)
                AgeColumn(ageResult.days.toString(), "Days", Modifier.weight(1f))
            }

            NextBirthdayBar(ageResult = ageResult)

            HairlineDivider()

            Row(modifier = Modifier.fillMaxWidth()) {
                FactHalf(
                    icon = Icons.Default.Cake,
                    label = "Born on",
                    value = ageResult.birthWeekday,
                    modifier = Modifier.weight(1f),
                )
                VerticalRule(palette.hairline, 36.dp)
                FactHalf(
                    icon = Icons.Default.Celebration,
                    label = "Next Birthday",
                    value = "${ageResult.nextBirthdayDays} Days",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** How much of the year has passed towards the next birthday, as a filled bar. */
@Composable
private fun NextBirthdayBar(ageResult: AgeResult) {
    val scheme = MaterialTheme.colorScheme
    val daysToGo = ageResult.nextBirthdayDays.coerceIn(0L, 366L)
    val spent = ((366f - daysToGo.toFloat()) / 366f).coerceIn(0.03f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Countdown to ${ordinal(ageResult.years + 1)} birthday",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = when (daysToGo) {
                    0L -> "Today"
                    1L -> "1 day"
                    else -> "$daysToGo days"
                },
                style = MonoBold.copy(color = scheme.primary),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(scheme.surfaceContainerLow),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(spent)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(scheme.primary, scheme.secondary),
                        ),
                    ),
            )
        }
    }
}

@Composable
private fun AgeColumn(value: String, unit: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.displayLarge,
            color = scheme.onSurface,
        )
        Text(
            text = unit,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FactHalf(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = scheme.primary,
            modifier = Modifier.size(19.dp),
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
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun VerticalRule(color: Color, height: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier
            .size(width = 1.dp, height = height)
            .background(color),
    )
}

/** The lifetime totals as four compact tiles. */
@Composable
private fun LifetimeStats(ageResult: AgeResult) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeading(title = "Lifetime Statistics")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CompactStatCard(
                icon = Icons.Default.CalendarMonth,
                label = "Total Days",
                value = "%,d".format(ageResult.totalDays),
                modifier = Modifier.weight(1f),
            )
            CompactStatCard(
                icon = Icons.Default.DateRange,
                label = "Total Weeks",
                value = "%,d".format(ageResult.totalWeeks),
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CompactStatCard(
                icon = Icons.Default.Schedule,
                label = "Total Months",
                value = "%,d".format(ageResult.totalMonths),
                modifier = Modifier.weight(1f),
            )
            CompactStatCard(
                icon = Icons.Default.HourglassTop,
                label = "Total Hours",
                value = "%,d".format(ageResult.totalHours),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** The zodiac card and the four birth facts beside it. */
@Composable
private fun PersonalProfile(facts: AgeResult, ageResult: AgeResult) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeading(title = "Your Personal Profile")
        InsetCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(androidx.compose.foundation.layout.IntrinsicSize.Min),
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxHeight()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(palette.primaryTint),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = zodiacGlyph(facts.zodiacSign),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = scheme.primary,
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            Text(
                                text = facts.zodiacSign,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Zodiac Sign",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
                VerticalRule(palette.hairline, 96.dp)
                Column(
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxHeight()
                        .padding(vertical = 6.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        ProfileFact(
                            icon = Icons.Default.Diamond,
                            label = "Birthstone",
                            value = shortFact(facts.birthstone),
                            modifier = Modifier.weight(1f),
                        )
                        VerticalRule(palette.hairline, 40.dp)
                        ProfileFactGlyph(
                            glyph = chineseAnimal(facts.chineseZodiac),
                            label = "Chinese Zodiac",
                            value = facts.chineseZodiac,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    HairlineDivider()
                    Row(modifier = Modifier.fillMaxWidth()) {
                        ProfileFact(
                            icon = Icons.Default.LocalFlorist,
                            label = "Birth Flower",
                            value = shortFact(facts.birthFlower),
                            modifier = Modifier.weight(1f),
                        )
                        VerticalRule(palette.hairline, 40.dp)
                        ProfileFact(
                            icon = Icons.Default.Groups,
                            label = "Generation",
                            value = shortGeneration(facts.generation),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileFact(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = scheme.primary,
            modifier = Modifier.size(15.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** The next birthdays at a glance. */
@Composable
private fun UpcomingBirthdays(
    upcoming: List<ProfileEntity>,
    onSelectProfile: (ProfileEntity) -> Unit,
) {
    if (upcoming.isEmpty()) return
    val scheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeading(title = "Upcoming Birthdays", pillText = "${upcoming.size} Saved")
        InsetCard {
            upcoming.take(3).forEachIndexed { index, profile ->
                if (index > 0) HairlineDivider()
                UpcomingRow(profile = profile) { onSelectProfile(profile) }
            }
        }
    }
}

@Composable
private fun UpcomingRow(profile: ProfileEntity, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val dob = remember(profile.dateOfBirthMillis) { java.util.Date(profile.dateOfBirthMillis) }
    val days = remember(profile.dateOfBirthMillis) { BirthdayMath.daysUntil(dob) }
    val turning = remember(profile.dateOfBirthMillis) { BirthdayMath.ageTurning(dob) }
    val dateFormat = remember { java.text.SimpleDateFormat("dd MMMM", java.util.Locale.getDefault()) }
    val next = remember(profile.dateOfBirthMillis) { BirthdayMath.nextBirthday(dob, 0, 0) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(scheme.surfaceContainerLow),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = profile.name.take(1).uppercase(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            Text(
                text = profile.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Turns $turning · ${dateFormat.format(next)}",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        TagPill(
            text = when (days) {
                0L -> "Today"
                1L -> "1 day"
                else -> "$days days"
            },
            containerColor = palette.primaryTint,
            contentColor = scheme.primary,
        )
    }
}

/** Four shortcuts, each on its own white tile. */
@Composable
private fun QuickTools(
    onNavigateToTool: (String) -> Unit,
    onOpenTools: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeading(
            title = "Quick Tools",
            actionText = "Explore All",
            actionIcon = Icons.Default.ArrowForward,
            onAction = onOpenTools,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuickTool(
                icon = Icons.Default.CompareArrows,
                label = "Date Diff",
                modifier = Modifier.weight(1f),
            ) { onNavigateToTool("date_diff") }
            QuickTool(
                icon = Icons.Default.Public,
                label = "Planetary",
                modifier = Modifier.weight(1f),
            ) { onNavigateToTool("planetary") }
            QuickTool(
                icon = Icons.Default.EmojiEvents,
                label = "Milestones",
                modifier = Modifier.weight(1f),
            ) { onNavigateToTool("milestones") }
            QuickTool(
                icon = Icons.Default.Star,
                label = "Fun Facts",
                modifier = Modifier.weight(1f),
            ) { onNavigateToTool("fun_facts") }
        }
    }
}

@Composable
private fun QuickTool(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .pressFeedback(source)
            .heightIn(min = 76.dp)
            .shadow(
                elevation = 3.dp,
                shape = CardShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.05f),
                spotColor = Color.Black.copy(alpha = 0.06f),
            )
            .clip(CardShape)
            .background(scheme.surfaceContainerLowest)
            .clickable(
                interactionSource = source,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 4.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = scheme.primary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}




/** A fact whose mark is a glyph rather than an icon. */
@Composable
private fun ProfileFactGlyph(
    glyph: String,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = glyph,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(18.dp),
            textAlign = TextAlign.Center,
        )
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** The sign's own symbol, as the zodiac draws it. */
private fun zodiacGlyph(sign: String): String = when (sign) {
    "Aries" -> "♈"
    "Taurus" -> "♉"
    "Gemini" -> "♊"
    "Cancer" -> "♋"
    "Leo" -> "♌"
    "Virgo" -> "♍"
    "Libra" -> "♎"
    "Scorpio" -> "♏"
    "Sagittarius" -> "♐"
    "Capricorn" -> "♑"
    "Aquarius" -> "♒"
    else -> "♓"
}

/** The animal the Chinese zodiac names, as its own mark. */
private fun chineseAnimal(animal: String): String = when (animal) {
    "Rat" -> "🐀"
    "Ox" -> "🐂"
    "Tiger" -> "🐅"
    "Rabbit" -> "🐇"
    "Dragon" -> "🐉"
    "Snake" -> "🐍"
    "Horse" -> "🐎"
    "Goat" -> "🐐"
    "Monkey" -> "🐒"
    "Rooster" -> "🐓"
    "Dog" -> "🐕"
    else -> "🐖"
}
