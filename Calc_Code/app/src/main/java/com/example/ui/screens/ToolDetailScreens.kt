package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.AgeCalculatorEngine
import com.example.engine.BirthdayMath
import com.example.ui.components.AgeMasterSwitch
import com.example.ui.components.CircleAction
import com.example.ui.components.DateFieldRow
import com.example.ui.components.HairlineDivider
import com.example.ui.components.onColorFor
import com.example.ui.components.HeroShape
import com.example.ui.components.IconWell
import com.example.ui.components.InsetCard
import com.example.ui.components.InsetRow
import com.example.ui.components.MonoReadout
import com.example.ui.components.NumberStepper
import com.example.ui.components.PageMargin
import com.example.ui.components.SectionGap
import com.example.ui.components.TagPill
import com.example.ui.components.TextAction
import com.example.ui.theme.LocalAgeMasterPalette
import com.example.ui.theme.MonoBold
import com.example.ui.theme.MonoMd
import com.example.ui.theme.MonoSm
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ToolDetailScreen(
    toolId: String,
    activeDob: Date = Date(),
    onBack: () -> Unit,
) {
    when (toolId) {
        "date_diff" -> DateDifferenceView(onBack)
        "date_add_sub" -> DateAddSubtractView(onBack)
        "working_days" -> WorkingDaysView(onBack)
        "leap_year" -> LeapYearView(onBack)
        "day_of_week" -> DayOfWeekView(onBack)
        "planetary" -> PlanetaryAgeView(activeDob, onBack)
        "milestones" -> MilestonesView(activeDob, onBack)
        "age_comparison" -> AgeComparisonView(activeDob, onBack)
        "eligibility" -> EligibilityView(activeDob, onBack)
        "life_stats" -> LifeStatsView(activeDob, onBack)
        "fun_facts" -> FunFactsView(activeDob, onBack)
        "baby_mode" -> BabyModeView(activeDob, onBack)
        "zodiac" -> ZodiacIntelligenceView(activeDob, onBack)
        else -> DateDifferenceView(onBack)
    }
}

private fun toolTitle(id: String): String = when (id) {
    "date_diff" -> "Date Difference"
    "date_add_sub" -> "Add / Subtract Date"
    "working_days" -> "Working Days"
    "leap_year" -> "Leap Year Finder"
    "day_of_week" -> "Day of the Week"
    "planetary" -> "Planetary Age"
    "milestones" -> "Personal Milestones"
    "age_comparison" -> "Age Comparison"
    "eligibility" -> "Age Eligibility"
    "life_stats" -> "Life Statistics"
    "fun_facts" -> "Fun Facts"
    "baby_mode" -> "Baby Age Mode"
    "zodiac" -> "Zodiac & Intelligence"
    else -> "Tool"
}

private fun formatter(pattern: String) = SimpleDateFormat(pattern, Locale.getDefault())

/** The shell of every tool screen: back action, title, and a scrolling body. */
@Composable
private fun ToolPage(
    id: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = PageMargin),
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CircleAction(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                containerColor = palette.primaryTint,
                tint = scheme.primary,
                onClick = onBack,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = toolTitle(id),
                    style = MaterialTheme.typography.headlineSmall,
                    color = scheme.onSurface,
                )
                Text(
                    text = "AgeMaster calculator",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.height(SectionGap))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(SectionGap),
        ) {
            content()
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/** The filled result panel: one headline value and any supporting readouts under it. */
@Composable
private fun ResultCard(
    label: String,
    value: String,
    rows: List<Pair<String, String>> = emptyList(),
) {
    val scheme = MaterialTheme.colorScheme
    // Every word on a filled panel takes the colour that measures as readable on it, so the panel
    // holds up in light, dark and every accent rather than assuming one pair.
    val contentColor = onColorFor(scheme.primaryContainer, scheme)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(HeroShape)
            .background(scheme.primaryContainer)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = contentColor.copy(alpha = 0.85f),
            letterSpacing = 1.2.sp,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = contentColor,
        )
        if (rows.isNotEmpty()) {
            HorizontalDivider(color = contentColor.copy(alpha = 0.3f))
            rows.forEach { (key, readout) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = key,
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.85f),
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = readout,
                        style = MonoMd,
                        color = contentColor,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}

/** The midnight of a date, so two days can be compared without the time of day getting in. */
private fun dayOf(date: Date): Long = Calendar.getInstance().apply {
    time = date
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

/** A plain-language note when the inputs need attention, with a one-tap way out. */
@Composable
private fun NoticeCard(
    text: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    InsetCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (actionText != null && onAction != null) {
                TextAction(text = actionText, onClick = onAction)
            }
        }
    }
}

/** A labelled number with a stepper, the input of the date-arithmetic tools. */
@Composable
private fun StepperField(
    label: String,
    value: Int,
    minimum: Int = 0,
    onValueChange: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        NumberStepper(
            value = value,
            onDecrease = { if (value > minimum) onValueChange(value - 1) },
            onIncrease = { onValueChange(value + 1) },
        )
    }
}

/** Two pills on one trough, the design system's segmented control. */
@Composable
private fun PillToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(scheme.surfaceContainerLow)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(CircleShape)
                    .background(if (selected) scheme.surfaceContainerLowest else Color.Transparent)
                    .clickable(role = Role.Button) { onSelected(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) scheme.primary else scheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DateDifferenceView(onBack: () -> Unit) {
    var startDate by remember { mutableStateOf(Date()) }
    var endDate by remember {
        mutableStateOf(Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 30) }.time)
    }
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val diff = remember(startDate, endDate) {
        AgeCalculatorEngine.calculateDateDifference(startDate, endDate)
    }
    val reversed = remember(startDate, endDate) { dayOf(endDate) < dayOf(startDate) }

    ToolPage("date_diff", onBack) {
        InsetCard {
            DateFieldRow(
                label = "Start date",
                date = startDate,
                icon = Icons.Default.Event,
                wellColor = palette.primaryTint,
                iconTint = scheme.primary,
                onDateSelected = { startDate = it },
            )
            HairlineDivider()
            DateFieldRow(
                label = "End date",
                date = endDate,
                icon = Icons.Default.Event,
                wellColor = scheme.secondaryContainer,
                iconTint = scheme.onSecondaryContainer,
                onDateSelected = { endDate = it },
            )
        }
        if (reversed) {
            NoticeCard(
                text = "The end date comes before the start date, so every figure reads zero.",
                actionText = "Swap dates",
                onAction = {
                    val earlier = startDate
                    startDate = endDate
                    endDate = earlier
                },
            )
        }
        ResultCard(
            label = "Exact difference",
            value = "${diff.years} Y, ${diff.months} M, ${diff.days} D",
            rows = listOf(
                "Total days" to "%,d".format(diff.totalDays),
                "Total weeks" to "%,d".format(diff.weeks),
                "Total hours" to "%,d".format(diff.totalHours),
                "Total minutes" to "%,d".format(diff.totalMinutes),
            ),
        )
    }
}

@Composable
private fun DateAddSubtractView(onBack: () -> Unit) {
    var baseDate by remember { mutableStateOf(Date()) }
    var isAdd by remember { mutableStateOf(true) }
    var years by remember { mutableIntStateOf(0) }
    var months by remember { mutableIntStateOf(0) }
    var weeks by remember { mutableIntStateOf(0) }
    var days by remember { mutableIntStateOf(30) }
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current

    val resultDate = remember(baseDate, years, months, weeks, days, isAdd) {
        AgeCalculatorEngine.addSubtractDate(baseDate, years, months, weeks, days, isAdd)
    }

    ToolPage("date_add_sub", onBack) {
        InsetCard {
            DateFieldRow(
                label = "Base date",
                date = baseDate,
                icon = Icons.Default.Today,
                wellColor = palette.primaryTint,
                iconTint = scheme.primary,
                onDateSelected = { baseDate = it },
            )
            HairlineDivider()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PillToggle(
                    options = listOf("Add (+)", "Subtract (−)"),
                    selectedIndex = if (isAdd) 0 else 1,
                    onSelected = { isAdd = it == 0 },
                )
                StepperField("Years", years) { years = it }
                StepperField("Months", months) { months = it }
                StepperField("Weeks", weeks) { weeks = it }
                StepperField("Days", days) { days = it }
            }
        }
        if (years == 0 && months == 0 && weeks == 0 && days == 0) {
            NoticeCard(
                text = "No offset yet, so the result is the base date. " +
                    "Add a day, week, month, or year to move it.",
            )
        }
        ResultCard(
            label = if (isAdd) "Date after adding" else "Date after subtracting",
            value = formatter("EEE, dd MMM yyyy").format(resultDate),
        )
    }
}

@Composable
private fun WorkingDaysView(onBack: () -> Unit) {
    var startDate by remember { mutableStateOf(Date()) }
    var endDate by remember {
        mutableStateOf(Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 30) }.time)
    }
    var includeWeekends by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current

    val workingDays = remember(startDate, endDate, includeWeekends) {
        AgeCalculatorEngine.calculateWorkingDays(startDate, endDate, includeWeekends)
    }
    val reversed = remember(startDate, endDate) { dayOf(endDate) < dayOf(startDate) }

    ToolPage("working_days", onBack) {
        InsetCard {
            DateFieldRow(
                label = "Start date",
                date = startDate,
                icon = Icons.Default.Event,
                wellColor = palette.primaryTint,
                iconTint = scheme.primary,
                onDateSelected = { startDate = it },
            )
            HairlineDivider()
            DateFieldRow(
                label = "End date",
                date = endDate,
                icon = Icons.Default.Event,
                wellColor = scheme.secondaryContainer,
                iconTint = scheme.onSecondaryContainer,
                onDateSelected = { endDate = it },
            )
            HairlineDivider()
            InsetRow(
                leading = {
                    IconWell(
                        icon = Icons.Default.DateRange,
                        containerColor = scheme.tertiaryContainer,
                        tint = scheme.onTertiaryContainer,
                    )
                },
                title = "Include weekends",
                subtitle = "Count Saturday and Sunday too",
                trailing = {
                    AgeMasterSwitch(
                        checked = includeWeekends,
                        onCheckedChange = { includeWeekends = it },
                    )
                },
            )
        }
        if (reversed) {
            NoticeCard(
                text = "The end date comes before the start date, so the count reads 0.",
                actionText = "Swap dates",
                onAction = {
                    val earlier = startDate
                    startDate = endDate
                    endDate = earlier
                },
            )
        }
        ResultCard(
            label = if (includeWeekends) "Total days" else "Total working days",
            value = "$workingDays days",
        )
    }
}

@Composable
private fun PlanetaryAgeView(activeDob: Date, onBack: () -> Unit) {
    val planetaryAges = remember(activeDob) {
        AgeCalculatorEngine.calculatePlanetaryAges(activeDob)
    }

    ToolPage("planetary", onBack) {
        Text(
            text = "Astronomical comparison based on each planet's orbital period.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        InsetCard {
            planetaryAges.forEachIndexed { index, planet ->
                if (index > 0) HairlineDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = planet.planet,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Orbital period ${planet.orbitalPeriodDays} Earth days",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "${planet.age} yrs",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun MilestonesView(activeDob: Date, onBack: () -> Unit) {
    val milestones = remember(activeDob) {
        AgeCalculatorEngine.calculateMilestones(activeDob)
    }
    val dateFormatter = remember { formatter("dd MMM yyyy") }
    val scheme = MaterialTheme.colorScheme

    ToolPage("milestones", onBack) {
        InsetCard {
            milestones.forEachIndexed { index, milestone ->
                if (index > 0) HairlineDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconWell(
                        icon = Icons.Default.EmojiEvents,
                        containerColor = if (milestone.isAchieved) {
                            scheme.surfaceContainerLow
                        } else {
                            scheme.tertiaryContainer
                        },
                        tint = if (milestone.isAchieved) {
                            scheme.onSurfaceVariant
                        } else {
                            scheme.onTertiaryContainer
                        },
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = milestone.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = scheme.onSurface,
                        )
                        Text(
                            text = milestone.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                        Text(
                            text = dateFormatter.format(milestone.targetDate),
                            style = MonoSm,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    if (milestone.isAchieved) {
                        TagPill(
                            text = "Achieved",
                            containerColor = scheme.surfaceContainerLow,
                            contentColor = scheme.onSurfaceVariant,
                        )
                    } else {
                        Text(
                            text = "${milestone.daysRemaining} d",
                            style = MaterialTheme.typography.labelLarge,
                            color = scheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AgeComparisonView(activeDob: Date, onBack: () -> Unit) {
    var firstDob by remember(activeDob) { mutableStateOf(activeDob) }
    var secondDob by remember {
        mutableStateOf(Calendar.getInstance().apply { add(Calendar.YEAR, -22) }.time)
    }
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current

    val diff = remember(firstDob, secondDob) {
        val earlier = if (firstDob.before(secondDob)) firstDob else secondDob
        val later = if (firstDob.before(secondDob)) secondDob else firstDob
        AgeCalculatorEngine.calculateDateDifference(earlier, later)
    }
    val olderName = when {
        firstDob.before(secondDob) -> "Person 1"
        secondDob.before(firstDob) -> "Person 2"
        else -> "Neither"
    }

    ToolPage("age_comparison", onBack) {
        InsetCard {
            DateFieldRow(
                label = "Person 1 date of birth",
                date = firstDob,
                icon = Icons.Default.Event,
                wellColor = palette.primaryTint,
                iconTint = scheme.primary,
                onDateSelected = { firstDob = it },
            )
            HairlineDivider()
            DateFieldRow(
                label = "Person 2 date of birth",
                date = secondDob,
                icon = Icons.Default.Event,
                wellColor = scheme.secondaryContainer,
                iconTint = scheme.onSecondaryContainer,
                onDateSelected = { secondDob = it },
            )
        }
        ResultCard(
            label = "Comparison result",
            value = if (olderName == "Neither") "Same age" else "$olderName is older by",
            rows = listOf(
                "Gap" to "${diff.years} Y, ${diff.months} M, ${diff.days} D",
                "Total days" to "%,d".format(diff.totalDays),
            ),
        )
    }
}

@Composable
private fun EligibilityView(activeDob: Date, onBack: () -> Unit) {
    var dob by remember(activeDob) { mutableStateOf(activeDob) }
    var targetDate by remember { mutableStateOf(Date()) }
    var minYears by remember { mutableIntStateOf(18) }
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current

    val age = remember(dob, targetDate) { AgeCalculatorEngine.calculateAge(dob, targetDate) }
    val isEligible = age.years >= minYears
    val cutoffBeforeBirth = remember(dob, targetDate) { dayOf(targetDate) < dayOf(dob) }
    val eligibleOn = remember(dob, minYears) {
        AgeCalculatorEngine.addSubtractDate(dob, minYears, 0, 0, 0, true)
    }

    ToolPage("eligibility", onBack) {
        InsetCard {
            DateFieldRow(
                label = "Date of birth",
                date = dob,
                icon = Icons.Default.Event,
                wellColor = palette.primaryTint,
                iconTint = scheme.primary,
                onDateSelected = { dob = it },
            )
            HairlineDivider()
            DateFieldRow(
                label = "Eligibility cutoff date",
                date = targetDate,
                icon = Icons.Default.Event,
                wellColor = scheme.secondaryContainer,
                iconTint = scheme.onSecondaryContainer,
                onDateSelected = { targetDate = it },
            )
            HairlineDivider()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                StepperField("Minimum age (years)", minYears, minimum = 1) { minYears = it }
            }
        }
        if (cutoffBeforeBirth) {
            NoticeCard(
                text = "The cutoff date is before the date of birth, so the age reads zero.",
                actionText = "Use today",
                onAction = { targetDate = Date() },
            )
        }
        ResultCard(
            label = "Eligibility",
            value = if (isEligible) "Eligible" else "Not eligible yet",
            rows = if (isEligible) {
                listOf(
                    "Age at cutoff" to "${age.years} Y, ${age.months} M, ${age.days} D",
                    "Required" to "$minYears+ years",
                )
            } else {
                listOf(
                    "Age at cutoff" to "${age.years} Y, ${age.months} M, ${age.days} D",
                    "Required" to "$minYears+ years",
                    "Eligible on" to formatter("dd MMM yyyy").format(eligibleOn),
                )
            },
        )
    }
}

@Composable
private fun LifeStatsView(activeDob: Date, onBack: () -> Unit) {
    val stats = remember(activeDob) { AgeCalculatorEngine.calculateLifeStats(activeDob) }
    val rows = listOf(
        "Estimated heartbeats" to "%,d".format(stats.heartbeats),
        "Estimated breaths" to "%,d".format(stats.breaths),
        "Estimated sleep" to "%,d hours".format(stats.sleepHours),
        "Weekends experienced" to "%,d".format(stats.weekends),
        "Full moons seen" to "%,d".format(stats.fullMoons),
        "Solar orbit traveled" to "%,d km".format(stats.distanceKm),
    )
    val scheme = MaterialTheme.colorScheme

    ToolPage("life_stats", onBack) {
        Text(
            text = "Lifetime totals from standard physiological and astronomical averages.",
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
        )
        InsetCard {
            rows.forEachIndexed { index, (label, value) ->
                if (index > 0) HairlineDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurface,
                    )
                    Text(
                        text = value,
                        style = MonoBold.copy(color = scheme.primary),
                    )
                }
            }
        }
    }
}

@Composable
private fun BabyModeView(activeDob: Date, onBack: () -> Unit) {
    var dob by remember(activeDob) { mutableStateOf(activeDob) }
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val age = remember(dob) { AgeCalculatorEngine.calculateAge(dob) }
    val daysAfterWeeks = age.totalDays % 7L

    ToolPage("baby_mode", onBack) {
        InsetCard {
            DateFieldRow(
                label = "Baby date of birth",
                date = dob,
                icon = Icons.Default.Favorite,
                wellColor = palette.primaryTint,
                iconTint = scheme.primary,
                onDateSelected = { dob = it },
            )
        }
        ResultCard(
            label = "Baby age summary",
            value = "${age.totalMonths} months, ${age.days} days",
            rows = listOf(
                "Weeks" to "${age.totalWeeks} w, $daysAfterWeeks d",
                "Total days" to "%,d".format(age.totalDays),
            ),
        )
    }
}

@Composable
private fun ZodiacIntelligenceView(activeDob: Date, onBack: () -> Unit) {
    val result = remember(activeDob) { AgeCalculatorEngine.calculateAge(activeDob) }
    val rows = listOf(
        "Western zodiac" to result.zodiacSign,
        "Chinese zodiac" to result.chineseZodiac,
        "Birthstone" to result.birthstone,
        "Birth flower" to result.birthFlower,
        "Birth weekday" to result.birthWeekday,
        "Birth season" to result.birthSeason,
        "Generation" to result.generation,
    )
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current

    ToolPage("zodiac", onBack) {
        InsetCard {
            rows.forEachIndexed { index, (label, value) ->
                if (index > 0) HairlineDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                    Text(
                        text = value,
                        style = MonoBold.copy(color = scheme.primary),
                    )
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconWell(
                icon = Icons.Default.Public,
                containerColor = palette.primaryTint,
                tint = scheme.primary,
            )
            MonoReadout(
                label = "Birthday",
                value = formatter("dd MMM yyyy").format(activeDob),
            )
        }
    }
}


@Composable
private fun LeapYearView(onBack: () -> Unit) {
    var year by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    val leap = BirthdayMath.isLeapYear(year)

    ToolPage("leap_year", onBack) {
        InsetCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StepperField("Year", year) { if (it in 1..9999) year = it }
            }
        }
        ResultCard(
            label = if (leap) "Leap year" else "Common year",
            value = year.toString(),
            rows = listOf(
                "Days in February" to BirthdayMath.daysInFebruary(year).toString(),
                "Days in the year" to BirthdayMath.daysInYear(year).toString(),
                "Rule" to if (leap) "4, or 400 for a century" else "Not a multiple of 4",
            ),
        )
    }
}

@Composable
private fun DayOfWeekView(onBack: () -> Unit) {
    var date by remember { mutableStateOf(Date()) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val weekday = BirthdayMath.weekdayName(date)
    val dayOfYear = BirthdayMath.dayOfYear(date) + 1

    ToolPage("day_of_week", onBack) {
        InsetCard {
            DateFieldRow(
                label = "Date",
                date = date,
                icon = Icons.Default.Event,
                wellColor = LocalAgeMasterPalette.current.primaryTint,
                iconTint = MaterialTheme.colorScheme.primary,
                onDateSelected = { date = it },
            )
        }
        ResultCard(
            label = "Day of the week",
            value = weekday,
            rows = listOf(
                "Date" to dateFormat.format(date),
                "Day of the year" to dayOfYear.toString(),
                "Week of the year" to (((dayOfYear - 1) / 7) + 1).toString(),
            ),
        )
    }
}


/** How many leap years a life has lived through. */
private fun leapYearsBetween(dob: Date, now: Date = Date()): Int {
    val start = Calendar.getInstance().apply { time = dob }.get(Calendar.YEAR)
    val end = Calendar.getInstance().apply { time = now }.get(Calendar.YEAR)
    return (start..end).count { BirthdayMath.isLeapYear(it) }
}

@Composable
private fun FunFactRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    tint: Color,
    title: String,
    value: String,
    note: String,
) {
    InsetRow(
        leading = {
            IconWell(
                icon = icon,
                containerColor = containerColor,
                tint = tint,
                shape = CircleShape,
            )
        },
        title = title,
        subtitle = note,
        trailing = {
            Text(
                text = value,
                style = MonoMd,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
    )
}

@Composable
private fun FunFactsView(activeDob: Date, onBack: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val age = remember(activeDob) { AgeCalculatorEngine.calculateAge(activeDob) }
    val stats = remember(activeDob) { AgeCalculatorEngine.calculateLifeStats(activeDob) }
    val leapYears = remember(activeDob) { leapYearsBetween(activeDob) }
    val days = age.totalDays

    ToolPage("fun_facts", onBack) {
        ResultCard(
            label = "Your life so far",
            value = "%,d days".format(days),
            rows = listOf(
                "Years" to age.years.toString(),
                "Months" to age.totalMonths.toString(),
                "Weeks" to age.totalWeeks.toString(),
            ),
        )

        InsetCard {
            FunFactRow(
                icon = Icons.Default.Today,
                containerColor = palette.primaryTint,
                tint = scheme.primary,
                title = "Days alive",
                value = "%,d".format(days),
                note = "every one of them counted",
            )
            HairlineDivider()
            FunFactRow(
                icon = Icons.Default.Schedule,
                containerColor = palette.skyTint,
                tint = palette.onSkyTint,
                title = "Minutes alive",
                value = "%,d".format(age.totalMinutes),
                note = "and %,d hours".format(age.totalHours),
            )
            HairlineDivider()
            FunFactRow(
                icon = Icons.Default.Favorite,
                containerColor = palette.roseTint,
                tint = palette.onRoseTint,
                title = "Heartbeats",
                value = "%,d".format(stats.heartbeats),
                note = "at 72 beats a minute",
            )
            HairlineDivider()
            FunFactRow(
                icon = Icons.Default.Air,
                containerColor = palette.mintTint,
                tint = palette.onMintTint,
                title = "Breaths taken",
                value = "%,d".format(stats.breaths),
                note = "at 16 breaths a minute",
            )
            HairlineDivider()
            FunFactRow(
                icon = Icons.Default.Bedtime,
                containerColor = palette.violetTint,
                tint = palette.onVioletTint,
                title = "Hours slept",
                value = "%,d".format(stats.sleepHours),
                note = "at 8 hours a night",
            )
            HairlineDivider()
            FunFactRow(
                icon = Icons.Default.Weekend,
                containerColor = palette.amberTint,
                tint = palette.onAmberTint,
                title = "Weekends lived",
                value = "%,d".format(stats.weekends),
                note = "every Saturday and Sunday",
            )
            HairlineDivider()
            FunFactRow(
                icon = Icons.Default.Nightlight,
                containerColor = palette.violetTint,
                tint = palette.onVioletTint,
                title = "Full moons seen",
                value = "%,d".format(stats.fullMoons),
                note = "one every 29.53 days",
            )
            HairlineDivider()
            FunFactRow(
                icon = Icons.Default.Public,
                containerColor = palette.skyTint,
                tint = palette.onSkyTint,
                title = "Distance round the Sun",
                value = "%,d km".format(stats.distanceKm),
                note = "at 940 million km a year",
            )
            HairlineDivider()
            FunFactRow(
                icon = Icons.Default.BlurOn,
                containerColor = palette.mintTint,
                tint = palette.onMintTint,
                title = "Blinks",
                value = "%,d".format(days * 14_400L),
                note = "at 15 a minute while awake",
            )
            HairlineDivider()
            FunFactRow(
                icon = Icons.Default.RecordVoiceOver,
                containerColor = palette.roseTint,
                tint = palette.onRoseTint,
                title = "Words spoken",
                value = "%,d".format(days * 16_000L),
                note = "at 16,000 words a day",
            )
            HairlineDivider()
            FunFactRow(
                icon = Icons.Default.EmojiEvents,
                containerColor = palette.amberTint,
                tint = palette.onAmberTint,
                title = "Leap years lived",
                value = "%,d".format(leapYears),
                note = "one every four years",
            )
        }
    }
}
