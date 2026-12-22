package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.PestControl
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ProfileEntity
import com.example.engine.AgeCalculatorEngine
import com.example.engine.AgeResult
import com.example.engine.BirthdayMath
import com.example.ui.components.LocalAppMessenger
import com.example.ui.components.NoticeCard
import com.example.ui.components.pressFeedback
import com.example.ui.theme.AppTitle
import com.example.ui.theme.AxisLabel
import com.example.ui.theme.HeroSub
import com.example.ui.theme.HeroUnit
import com.example.ui.theme.HeroYears
import com.example.ui.theme.LocalAgeMasterMetrics
import com.example.ui.theme.LocalAgeMasterPalette
import com.example.ui.theme.MetricValue
import com.example.ui.theme.Micro
import com.example.ui.theme.OrbitPill
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.SignatureLabel
import com.example.ui.theme.SignatureValue
import com.example.ui.theme.TimelineValue
import java.util.Locale

/** Whether two dates fall on the same calendar day. */
private fun sameDay(a: java.util.Date, b: java.util.Date): Boolean {
    val calA = java.util.Calendar.getInstance().apply { time = a }
    val calB = java.util.Calendar.getInstance().apply { time = b }
    return calA.get(java.util.Calendar.YEAR) == calB.get(java.util.Calendar.YEAR) &&
        calA.get(java.util.Calendar.DAY_OF_YEAR) == calB.get(java.util.Calendar.DAY_OF_YEAR)
}

/** A generation in a few characters: "Gen Z", "Millennial", "Boomer". */
private fun shortGeneration(value: String): String = when {
    value.startsWith("Generation Alpha") -> "Gen Alpha"
    value.startsWith("Generation Z") -> "Gen Z"
    value.startsWith("Millennial") -> "Millennial"
    value.startsWith("Generation X") -> "Gen X"
    value.startsWith("Baby Boomer") -> "Boomer"
    else -> "Silent"
}

/** The age as a decimal year, the way the life-progress ruler reads it: 25.97. */
private fun decimalAge(age: AgeResult): Float =
    age.years + age.months / 12f + age.days / 365.25f

/**
 * The Alabaster Editorial home: a hairline top bar, the semicircular orbit dial with the serif
 * age readout, the next-orbit pill, the 0–50 life-progress ruler, open hairline-divided metric
 * and signature grids, and the quick tools row — one scrollable editorial column.
 */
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
    val birthFacts = remember(dob) { AgeCalculatorEngine.calculateAge(dob, dob) }
    val dobAfterReference = !sameDay(dob, referenceDate) && dob.after(referenceDate)

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = metrics.contentMaxWidth)
                .verticalScroll(rememberScrollState()),
        ) {
            TopBar(
                dob = dob,
                referenceDate = referenceDate,
                profiles = profiles,
                onDobChanged = onDobChanged,
                onReferenceDateChanged = onReferenceDateChanged,
                onSelectProfile = onSelectProfile,
                ageResult = ageResult,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                if (dobAfterReference) {
                    Spacer(Modifier.height(16.dp))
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
                OrbitDial(
                    years = ageResult.years,
                    months = ageResult.months,
                    days = ageResult.days,
                    modifier = Modifier.padding(top = 24.dp),
                )
                OrbitPillRow(
                    dob = dob,
                    daysToGo = ageResult.nextBirthdayDays,
                    modifier = Modifier.padding(top = 20.dp),
                )
                LifeProgressRuler(
                    age = decimalAge(ageResult),
                    modifier = Modifier.padding(top = 28.dp),
                )
                LifetimeMetrics(
                    ageResult = ageResult,
                    modifier = Modifier.padding(top = 28.dp),
                )
                SignatureCharacteristics(
                    facts = birthFacts,
                    modifier = Modifier.padding(top = 28.dp),
                )
                QuickTools(
                    onNavigateToTool = onNavigateToTool,
                    modifier = Modifier.padding(top = 28.dp),
                )
                Spacer(Modifier.height(104.dp))
            }
        }
    }
}

// ---------------------------------------------------------------- A. Top app bar

@Composable
private fun TopBar(
    dob: java.util.Date,
    referenceDate: java.util.Date,
    profiles: List<ProfileEntity>,
    onDobChanged: (java.util.Date) -> Unit,
    onReferenceDateChanged: (java.util.Date) -> Unit,
    onSelectProfile: (ProfileEntity) -> Unit,
    ageResult: AgeResult,
) {
    val palette = LocalAgeMasterPalette.current
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val messenger = LocalAppMessenger.current
    val formatter = remember { java.text.SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    var menuOpen by remember { mutableStateOf(false) }
    var dobPickerOpen by remember { mutableStateOf(false) }
    var refPickerOpen by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.HourglassTop,
                    contentDescription = null,
                    tint = palette.inkPrimary,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = "AgeMaster",
                    style = AppTitle,
                    color = palette.inkPrimary,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // The profile selector chip: avatar, name and year, the relation under it.
                Box {
                    Row(
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .clip(CircleShape)
                            .border(1.dp, palette.hairline, CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Button,
                            ) { menuOpen = true }
                            .padding(start = 6.dp, end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(palette.pillTint),
                            contentAlignment = Alignment.Center,
                        ) {
                            val active = profiles.firstOrNull()
                            Text(
                                text = (active?.name ?: "S").take(1).uppercase(),
                                style = SignatureValue,
                                color = palette.inkPrimary,
                            )
                        }
                        Column {
                            val active = profiles.firstOrNull()
                            val year = remember(profiles) {
                                active?.let {
                                    java.text.SimpleDateFormat("yyyy", Locale.getDefault())
                                        .format(java.util.Date(it.dateOfBirthMillis))
                                } ?: formatter.format(dob).takeLast(4)
                            }
                            Text(
                                text = "${active?.name ?: "Self"} · $year",
                                style = SignatureValue,
                                color = palette.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Self",
                                style = Micro,
                                color = palette.inkMuted,
                                maxLines = 1,
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false },
                    ) {
                        profiles.forEach { profile ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = profile.name,
                                        style = SignatureValue,
                                        color = palette.inkPrimary,
                                    )
                                },
                                onClick = {
                                    menuOpen = false
                                    onSelectProfile(profile)
                                },
                            )
                        }
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "My date of birth…",
                                    style = SignatureValue,
                                    color = scheme.primary,
                                )
                            },
                            onClick = {
                                menuOpen = false
                                dobPickerOpen = true
                            },
                        )
                    }
                }
                // Share: the same summary the header always offered.
                CircleOutlineButton(icon = Icons.Default.Share, description = "Share summary") {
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
                // Reference date: opens the picker; choosing Today is the reset.
                CircleOutlineButton(
                    icon = Icons.Default.CalendarMonth,
                    description = "Reference date",
                ) { refPickerOpen = true }
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.hairline),
        )
    }

    if (dobPickerOpen) {
        com.example.ui.components.AgeMasterDatePickerDialog(
            initialDate = dob,
            onDismiss = { dobPickerOpen = false },
            onConfirm = {
                onDobChanged(it)
                dobPickerOpen = false
            },
        )
    }
    if (refPickerOpen) {
        com.example.ui.components.AgeMasterDatePickerDialog(
            initialDate = referenceDate,
            onDismiss = { refPickerOpen = false },
            onConfirm = { picked ->
                val previous = referenceDate
                refPickerOpen = false
                if (sameDay(previous, picked)) {
                    messenger.tell("Reference date is already ${formatter.format(picked)}")
                } else {
                    onReferenceDateChanged(picked)
                    messenger.tell(
                        message = "Reference date set to ${formatter.format(picked)}",
                        actionLabel = "Undo",
                        onAction = { onReferenceDateChanged(previous) },
                    )
                }
            },
        )
    }
}

/** The 34dp circular outline button of the top bar. */
@Composable
private fun CircleOutlineButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    val palette = LocalAgeMasterPalette.current
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .pressFeedback(source)
            .size(34.dp)
            .clip(CircleShape)
            .border(1.dp, palette.hairline, CircleShape)
            .clickable(
                interactionSource = source,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = palette.inkPrimary,
            modifier = Modifier.size(16.dp),
        )
    }
}

// ------------------------------------------------- B. Hero semicircular orbit dial

@Composable
private fun OrbitDial(
    years: Int,
    months: Int,
    days: Int,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAgeMasterPalette.current
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
        Canvas(modifier = Modifier.fillMaxWidth().height(210.dp)) {
            val centerX = size.width / 2f
            val baseY = size.height - 14f
            val radius = minOf(size.width / 2f - 44f, size.height - 44f).coerceAtLeast(80f)

            // Outer arc: 1.5dp copper at 65%.
            drawArc(
                color = palette.accentCopper.copy(alpha = 0.65f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(centerX - radius, baseY - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
            )
            // Inner arc: 10dp inset, 1dp copper at 90%.
            val inner = radius - 10.dp.toPx()
            drawArc(
                color = palette.accentCopper.copy(alpha = 0.9f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(centerX - inner, baseY - inner),
                size = androidx.compose.ui.geometry.Size(inner * 2, inner * 2),
                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round),
            )
            // 61 radial ticks along the inner circumference, every 5th longer; the ends and
            // the crown are the cardinal ticks.
            val stroke = 0.8.dp.toPx()
            for (i in 0..60) {
                val angleDeg = 180f + i * 3f
                val rad = Math.toRadians(angleDeg.toDouble())
                val cos = Math.cos(rad).toFloat()
                val sin = Math.sin(rad).toFloat()
                val cardinal = i == 0 || i == 30 || i == 60
                val length = when {
                    cardinal -> 14.dp.toPx()
                    i % 5 == 0 -> 10.dp.toPx()
                    else -> 6.dp.toPx()
                }
                val tickStroke = if (cardinal) 1.2.dp.toPx() else stroke
                val from = Offset(centerX + cos * inner, baseY + sin * inner)
                val to = Offset(centerX + cos * (inner - length), baseY + sin * (inner - length))
                drawLine(
                    color = if (cardinal) palette.accentCopper else palette.inkMuted,
                    start = from,
                    end = to,
                    strokeWidth = tickStroke,
                    cap = StrokeCap.Round,
                )
            }
            // The horizontal base wings at both ends of the dial.
            drawLine(
                color = palette.accentCopper,
                start = Offset(centerX - radius - 2.dp.toPx(), baseY),
                end = Offset(centerX - radius + 12.dp.toPx(), baseY),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = palette.accentCopper,
                start = Offset(centerX + radius - 12.dp.toPx(), baseY),
                end = Offset(centerX + radius + 2.dp.toPx(), baseY),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        // The serif age readout, sitting slightly below the arc's centre.
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 34.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = years.toString(), style = HeroYears, color = palette.inkPrimary)
                Text(
                    text = "YEARS",
                    style = HeroUnit,
                    color = palette.inkSecondary,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Spacer(Modifier.width(28.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(text = months.toString(), style = HeroSub, color = palette.inkPrimary)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "MO",
                        style = HeroUnit,
                        color = palette.inkSecondary,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(text = days.toString(), style = HeroSub, color = palette.inkPrimary)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "DAYS",
                        style = HeroUnit,
                        color = palette.inkSecondary,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
            }
        }
    }
}

// ------------------------------------------------------- C. Next orbit countdown pill

@Composable
private fun OrbitPillRow(
    dob: java.util.Date,
    daysToGo: Long,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAgeMasterPalette.current
    val dateFormat = remember { java.text.SimpleDateFormat("MMM d, yyyy", Locale.US) }
    val next = remember(dob) { BirthdayMath.nextBirthday(dob, 0, 0) }
    val label = when (daysToGo) {
        0L -> "NEXT ORBIT TODAY · ${dateFormat.format(next).uppercase()}"
        1L -> "NEXT ORBIT IN 1 DAY · ${dateFormat.format(next).uppercase()}"
        else -> "NEXT ORBIT IN $daysToGo DAYS · ${dateFormat.format(next).uppercase()}"
    }
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(palette.pillTint)
                .border(1.dp, palette.navBorder, CircleShape)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
            Text(
                text = label,
                style = OrbitPill,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// ------------------------------------------------------- D. Life progress timeline ruler

@Composable
private fun LifeProgressRuler(
    age: Float,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAgeMasterPalette.current
    val accent = MaterialTheme.colorScheme.primary
    val caption = "Life Progress · %.2f Years Elapsed".format(age)
    val measurer = rememberTextMeasurer()
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.fillMaxWidth().height(78.dp)) {
            val left = 2.dp.toPx()
            val right = size.width - 2.dp.toPx()
            val span = right - left
            val trackY = 44.dp.toPx()
            val fraction = (age / 50f).coerceIn(0f, 1f)
            val todayX = left + span * fraction

            // The 0–50 track.
            drawLine(
                color = palette.hairline,
                start = Offset(left, trackY),
                end = Offset(right, trackY),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            // The elapsed fill in the accent.
            drawLine(
                color = accent,
                start = Offset(left, trackY),
                end = Offset(todayX, trackY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
            // Major ticks at the decades, minor ticks at every year.
            for (year in 0..50) {
                val x = left + span * (year / 50f)
                val major = year % 10 == 0
                drawLine(
                    color = if (major) palette.inkMuted else palette.minorTick,
                    start = Offset(x, trackY),
                    end = Offset(x, trackY + (if (major) 18.dp.toPx() else 10.dp.toPx())),
                    strokeWidth = if (major) 1.dp.toPx() else 0.8.dp.toPx(),
                )
            }
            // The Today marker: ringed dot on the track, a stem and pin above, value on top.
            drawLine(
                color = accent,
                start = Offset(todayX, trackY),
                end = Offset(todayX, trackY - 14.dp.toPx()),
                strokeWidth = 1.5.dp.toPx(),
            )
            drawCircle(
                color = accent,
                radius = 6.dp.toPx() / 2f,
                center = Offset(todayX, trackY - 16.dp.toPx()),
            )
            drawCircle(
                color = palette.canvas,
                radius = 6.dp.toPx() / 2f + 2.dp.toPx(),
                center = Offset(todayX, trackY - 16.dp.toPx()),
                style = Stroke(width = 2.dp.toPx()),
            )
            val valueLayout = measurer.measure(
                "%.2f".format(age),
                TimelineValue.copy(color = accent),
            )
            drawText(
                valueLayout,
                topLeft = Offset(
                    todayX - valueLayout.size.width / 2f,
                    trackY - 16.dp.toPx() - valueLayout.size.height - 2.dp.toPx(),
                ),
            )
            // Axis labels: decades in muted ink, Today in the accent beneath its pin.
            for (year in listOf(0, 10, 20, 30, 40, 50)) {
                val x = left + span * (year / 50f)
                val layout = measurer.measure(
                    year.toString(),
                    AxisLabel.copy(color = palette.inkMuted),
                )
                drawText(
                    layout,
                    topLeft = Offset(
                        (x - layout.size.width / 2f).coerceIn(0f, size.width - layout.size.width),
                        trackY + 22.dp.toPx(),
                    ),
                )
            }
            val todayLayout = measurer.measure(
                "Today",
                AxisLabel.copy(color = accent),
            )
            val todayTop = trackY + 22.dp.toPx()
            drawRect(
                color = palette.canvas,
                topLeft = Offset(
                    (todayX - todayLayout.size.width / 2f - 3.dp.toPx()).coerceAtLeast(0f),
                    todayTop - 1.dp.toPx(),
                ),
                size = androidx.compose.ui.geometry.Size(
                    todayLayout.size.width + 6.dp.toPx(),
                    todayLayout.size.height + 2.dp.toPx(),
                ),
            )
            drawText(
                todayLayout,
                topLeft = Offset(
                    (todayX - todayLayout.size.width / 2f).coerceIn(0f, size.width - todayLayout.size.width),
                    todayTop,
                ),
            )
        }
        Text(
            text = caption,
            style = SignatureLabel,
            color = palette.inkSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

// ------------------------------------------------------- E. Lifetime metrics open grid

@Composable
private fun LifetimeMetrics(
    ageResult: AgeResult,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAgeMasterPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        SectionRule(title = "Lifetime Metrics")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MetricColumn(
                value = "%,d".format(ageResult.totalDays),
                unit = "DAYS",
                caption = "Total Days",
                modifier = Modifier.weight(1f),
            )
            GridDivider(palette, 48.dp)
            MetricColumn(
                value = "%,d".format(ageResult.totalWeeks),
                unit = "WEEKS",
                caption = "Total Weeks",
                modifier = Modifier.weight(1f),
            )
            GridDivider(palette, 48.dp)
            MetricColumn(
                value = "%,d".format(ageResult.totalMonths),
                unit = "MONTHS",
                caption = "Total Months",
                modifier = Modifier.weight(1f),
            )
            GridDivider(palette, 48.dp)
            MetricColumn(
                value = "%,d".format(ageResult.totalHours),
                unit = "HOURS",
                caption = "Total Hours",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MetricColumn(
    value: String,
    unit: String,
    caption: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAgeMasterPalette.current
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MetricValue,
            color = palette.inkPrimary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
        Text(text = unit, style = HeroUnit, color = palette.inkSecondary)
        Text(text = caption, style = Micro, color = palette.inkMuted)
    }
}

// ------------------------------------------- F. Signature characteristics open grid

@Composable
private fun SignatureCharacteristics(
    facts: AgeResult,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAgeMasterPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        SectionRule(title = "Signature Characteristics")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SignatureColumn(
                glyph = zodiacGlyph(facts.zodiacSign),
                title = facts.zodiacSign,
                label = "Zodiac",
                modifier = Modifier.weight(1f),
            )
            GridDivider(palette, 56.dp)
            SignatureColumn(
                icon = Icons.Default.Diamond,
                title = shortStone(facts.birthstone),
                label = "Birthstone",
                modifier = Modifier.weight(1f),
            )
            GridDivider(palette, 56.dp)
            SignatureColumn(
                icon = Icons.Default.LocalFlorist,
                title = shortStone(facts.birthFlower),
                label = "Flower",
                modifier = Modifier.weight(1f),
            )
            GridDivider(palette, 56.dp)
            SignatureColumn(
                icon = Icons.Default.PestControl,
                title = facts.chineseZodiac,
                label = "Lunar",
                modifier = Modifier.weight(1f),
            )
            GridDivider(palette, 56.dp)
            SignatureColumn(
                icon = Icons.Default.Groups,
                title = shortGeneration(facts.generation),
                label = "Generation",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** The short form of a fact, so a stone or a flower stays on one line. */
private fun shortStone(value: String): String = value.substringBefore(" / ").trim()

@Composable
private fun SignatureColumn(
    title: String,
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    glyph: String? = null,
) {
    val palette = LocalAgeMasterPalette.current
    Column(
        modifier = modifier.padding(horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.inkPrimary,
                modifier = Modifier.size(22.dp),
            )
        } else if (glyph != null) {
            Text(
                text = glyph,
                style = SignatureValue,
                color = palette.inkPrimary,
            )
        }
        Text(
            text = title,
            style = SignatureValue,
            color = palette.inkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = SignatureLabel,
            color = palette.inkMuted,
            maxLines = 1,
        )
    }
}

// ------------------------------------------------------------- G. Quick tools row

@Composable
private fun QuickTools(
    onNavigateToTool: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAgeMasterPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        SectionRule(title = "Quick Tools")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QuickToolItem(
                icon = Icons.Default.CalendarMonth,
                label = "Date Diff",
                modifier = Modifier.weight(1f),
            ) { onNavigateToTool("date_diff") }
            GridDivider(palette, 28.dp)
            QuickToolItem(
                icon = Icons.Default.Public,
                label = "Planetary",
                modifier = Modifier.weight(1f),
            ) { onNavigateToTool("planetary") }
            GridDivider(palette, 28.dp)
            QuickToolItem(
                icon = Icons.Default.Flag,
                label = "Milestones",
                modifier = Modifier.weight(1f),
            ) { onNavigateToTool("milestones") }
            GridDivider(palette, 28.dp)
            QuickToolItem(
                icon = Icons.Default.EmojiEmotions,
                label = "Fun Facts",
                modifier = Modifier.weight(1f),
            ) { onNavigateToTool("fun_facts") }
        }
    }
}

@Composable
private fun QuickToolItem(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalAgeMasterPalette.current
    val source = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .pressFeedback(source)
            .heightIn(min = 44.dp)
            .clickable(
                interactionSource = source,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.inkPrimary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = SignatureValue,
            color = palette.inkPrimary,
            maxLines = 1,
        )
    }
}

// ------------------------------------------------------------------- shared bits

/** The editorial section header: uppercase micro-title, then an expanding hairline rule. */
@Composable
private fun SectionRule(title: String, modifier: Modifier = Modifier) {
    val palette = LocalAgeMasterPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title.uppercase(),
            style = SectionHeader,
            color = palette.inkSecondary,
        )
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(palette.hairline),
        )
    }
}

/** A vertical hairline divider between the columns of an open grid. */
@Composable
private fun GridDivider(palette: com.example.ui.theme.AgeMasterPalette, height: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier
            .width(1.dp)
            .height(height)
            .background(palette.hairline),
    )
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
