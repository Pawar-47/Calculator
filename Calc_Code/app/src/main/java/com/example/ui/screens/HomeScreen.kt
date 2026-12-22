package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.PestControl
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProfileEntity
import com.example.engine.AgeCalculatorEngine
import com.example.engine.AgeResult
import com.example.engine.BirthdayMath
import com.example.ui.components.LocalAppMessenger
import com.example.ui.components.NoticeCard
import com.example.ui.components.pressFeedback
import com.example.ui.theme.AppTitle
import com.example.ui.theme.AxisLabel
import com.example.ui.theme.Caption
import com.example.ui.theme.LocalAgeMasterMetrics
import com.example.ui.theme.LocalAgeMasterPalette
import com.example.ui.theme.Lora
import com.example.ui.theme.MetricValue
import com.example.ui.theme.Micro
import com.example.ui.theme.OrbitPill
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.SignatureLabel
import com.example.ui.theme.SignatureValue
import com.example.ui.theme.TimelineValue
import java.util.Calendar
import java.util.Locale

// ---------------------------------------------------------------------------
// Chronology conventions (documented, shared with the engine):
// - Total months/hours come from AgeCalculatorEngine, the app's single source of truth.
// - Birthday-year progress = time from the last birthday to the reference date, divided by
//   the exact span to the next birthday, so leap years and leap-day birthdays keep their
//   true length.
// - Decimal age = completed years + months/12 + days/365.25, the same method everywhere
//   on this screen (orbit, timeline, pills).
// - The annual orbit runs clockwise from 135° (the lower-left) — JAN sits there, the months
//   advance clockwise over the top, and the marker at the birthday-year fraction follows.
// ---------------------------------------------------------------------------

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

/** A generation in a few characters: "Gen Z", "Millennial", "Boomer". */
private fun shortGeneration(value: String): String = when {
    value.startsWith("Generation Alpha") -> "Gen Alpha"
    value.startsWith("Generation Z") -> "Gen Z"
    value.startsWith("Millennial") -> "Millennial"
    value.startsWith("Generation X") -> "Gen X"
    value.startsWith("Baby Boomer") -> "Boomer"
    else -> "Silent"
}

/** The short form of a fact, so a stone or a flower stays on one line. */
private fun shortFact(value: String): String = value.substringBefore(" / ").trim()

/** Decimal age: completed years + months/12 + days/365.25. */
private fun decimalAge(age: AgeResult): Float =
    age.years + age.months / 12f + age.days / 365.25f

/** The last birthday, the next, and the elapsed fraction of the birthday year in between. */
private fun birthdayYearProgress(
    dob: java.util.Date,
    reference: java.util.Date,
): Triple<Float, java.util.Date, java.util.Date> {
    val next = BirthdayMath.nextBirthday(dob, 0, 0)
    val last = Calendar.getInstance().apply {
        time = next
        add(Calendar.YEAR, -1)
    }.time
    val span = (next.time - last.time).coerceAtLeast(1L)
    val elapsed = (reference.time - last.time).toFloat().coerceIn(0f, span.toFloat())
    return Triple(elapsed / span, last, next)
}

private val AgeYearsStyle = TextStyle(
    fontFamily = Lora,
    fontWeight = FontWeight.Normal,
    fontSize = 52.sp,
    letterSpacing = (-1.2).sp,
    fontFeatureSettings = "tnum",
)

private val AgeMidStyle = TextStyle(
    fontFamily = Lora,
    fontWeight = FontWeight.Normal,
    fontSize = 28.sp,
    letterSpacing = (-0.6).sp,
    fontFeatureSettings = "tnum",
)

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
    val palette = LocalAgeMasterPalette.current
    val birthFacts = remember(dob) { AgeCalculatorEngine.calculateAge(dob, dob) }
    val (yearProgress, _, _) = remember(dob, referenceDate) {
        birthdayYearProgress(dob, referenceDate)
    }
    val pct = "%.1f".format(yearProgress * 100f)
    val decimal = decimalAge(ageResult)
    val dobAfterReference =
        dob.time != referenceDate.time && dob.after(referenceDate)

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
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
                .padding(horizontal = metrics.pageMargin),
        ) {
            if (dobAfterReference) {
                Spacer(Modifier.height(14.dp))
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
            OrbitHeading(
                pct = pct,
                ordinalYear = ordinal(ageResult.years + 1),
                modifier = Modifier.padding(top = 20.dp),
            )
            AnnualOrbit(
                progress = yearProgress,
                years = ageResult.years,
                months = ageResult.months,
                days = ageResult.days,
                referenceDate = referenceDate,
                pct = pct,
                daysToGo = ageResult.nextBirthdayDays,
                nextBirthday = BirthdayMath.nextBirthday(dob, 0, 0),
                zodiacSign = birthFacts.zodiacSign,
                ordinalYear = ordinal(ageResult.years + 1),
                modifier = Modifier.padding(top = 14.dp),
            )
            TodayAgePill(
                decimal = decimal,
                modifier = Modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth(),
            )
            LifeTimeline(
                age = decimal,
                modifier = Modifier.padding(top = 26.dp),
            )
            LifetimeMetrics(
                ageResult = ageResult,
                modifier = Modifier.padding(top = 26.dp),
            )
            SignatureCharacteristics(
                facts = birthFacts,
                modifier = Modifier.padding(top = 26.dp),
            )
            QuickTools(
                onNavigateToTool = onNavigateToTool,
                modifier = Modifier.padding(top = 26.dp),
            )
            Spacer(Modifier.height(120.dp))
        }
        }
    }
}

// ----------------------------------------------------------------------- Header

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
                .heightIn(min = 64.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Brand lockup: copper hourglass emblem, serif wordmark, sans subtitle.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.HourglassTop,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Column {
                    Text(
                        text = "AgeMaster",
                        style = AppTitle,
                        color = palette.inkPrimary,
                        maxLines = 1,
                    )
                    Text(
                        text = "Precision Chronology",
                        style = Micro,
                        color = palette.inkMuted,
                        maxLines = 1,
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Profile selector capsule, bound to the selected profile.
                Box {
                    Row(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(CircleShape)
                            .background(palette.heroSurface)
                            .border(1.dp, palette.hairline, CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = LocalIndication.current,
                                role = Role.Button,
                            ) { menuOpen = true }
                            .padding(start = 5.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val active = profiles.firstOrNull()
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(palette.iconWell)
                                .border(1.5.dp, palette.accentCopper.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = (active?.name ?: "S").take(1).uppercase(),
                                style = SignatureValue,
                                color = scheme.primary,
                            )
                        }
                        Column {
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
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Choose profile",
                            tint = palette.inkSecondary,
                            modifier = Modifier.size(15.dp),
                        )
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
                HeaderActionButton(icon = Icons.Default.Share, description = "Share summary") {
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
                HeaderActionButton(
                    icon = Icons.Default.CalendarMonth,
                    description = "Reference date",
                ) { refPickerOpen = true }
            }
        }
        // Thin horizontal divider under the header.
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
                if (picked.time == previous.time) {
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

/** The circular header action button: warm-white surface, thin warm border, copper icon. */
@Composable
private fun HeaderActionButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    val palette = LocalAgeMasterPalette.current
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .pressFeedback(source)
            .size(44.dp)
            .shadow(
                elevation = 3.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = palette.inkPrimary.copy(alpha = 0.06f),
                spotColor = palette.inkPrimary.copy(alpha = 0.08f),
            )
            .clip(CircleShape)
            .background(palette.heroSurface)
            .border(1.dp, palette.hairline, CircleShape)
            .clickable(
                interactionSource = source,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = scheme.primary,
            modifier = Modifier.size(17.dp),
        )
    }
}

// ------------------------------------------------------------ Annual orbit section

@Composable
private fun OrbitHeading(
    pct: String,
    ordinalYear: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAgeMasterPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .width(26.dp)
                .height(1.dp)
                .background(palette.accentCopper.copy(alpha = 0.5f)),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = "$pct% of $ordinalYear year · Annual Orbit",
            style = SignatureValue,
            color = palette.inkSecondary,
        )
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier
                .width(26.dp)
                .height(1.dp)
                .background(palette.accentCopper.copy(alpha = 0.5f)),
        )
    }
}

/**
 * The signature component: a full circular annual orbit drawn in Canvas — the copper progress
 * arc over a fine measurement ring, alternating radial ticks, the twelve tangential month
 * labels, and the glowing current-month marker with its capsule label. The serif age
 * breakdown sits centred inside the ring. One square, responsive drawing area.
 */
@Composable
private fun AnnualOrbit(
    progress: Float,
    years: Int,
    months: Int,
    days: Int,
    referenceDate: java.util.Date,
    pct: String,
    daysToGo: Long,
    nextBirthday: java.util.Date,
    zodiacSign: String,
    ordinalYear: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAgeMasterPalette.current
    val scheme = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val description = remember(years, months, days, pct, daysToGo, ordinalYear) {
        "Annual orbit: $pct percent of the $ordinalYear year elapsed. " +
            "$years years, $months months, $days days old. " +
            when (daysToGo) {
                0L -> "Birthday is today."
                1L -> "1 day to the birthday."
                else -> "$daysToGo days to the birthday."
            }
    }
    val monthLabels = remember { listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC") }
    val markerMonth = remember(referenceDate) {
        java.text.SimpleDateFormat("MMM", Locale.US).format(referenceDate).uppercase()
    }
    val capsuleText = "$markerMonth · $pct% ORBIT"

    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .semantics { contentDescription = description },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val R = minOf(cx, cy) - 44.dp.toPx()
                val progressFraction = progress.coerceIn(0f, 1f)
                val startAngle = 135f

                // The uncompleted remainder: one fine, pale measurement ring.
                drawCircle(
                    color = palette.hairline,
                    radius = R,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.2.dp.toPx()),
                )
                // Fine radial tick marks of alternating lengths, just outside the ring.
                for (i in 0 until 72) {
                    val angle = i * 5f
                    val len = if (i % 2 == 0) 7.dp.toPx() else 3.dp.toPx()
                    drawRadialTick(cx, cy, R + 3.dp.toPx(), angle, len, palette.minorTick, 1.dp.toPx())
                }
                // Fine inner measurement ring with small tick details.
                val innerR = R - 20.dp.toPx()
                drawCircle(
                    color = palette.minorTick.copy(alpha = 0.8f),
                    radius = innerR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx()),
                )
                for (i in 0 until 12) {
                    drawRadialTick(cx, cy, innerR, i * 30f, 4.dp.toPx(), palette.minorTick, 1.dp.toPx())
                }
                // The elapsed copper arc: from the last birthday, clockwise over the top.
                drawArc(
                    color = scheme.primary,
                    startAngle = startAngle,
                    sweepAngle = 360f * progressFraction,
                    useCenter = false,
                    topLeft = Offset(cx - R, cy - R),
                    size = androidx.compose.ui.geometry.Size(R * 2, R * 2),
                    style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round),
                )
                // A subtle tonal highlight riding the inner edge of the arc.
                if (progressFraction > 0.02f) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.28f),
                        startAngle = startAngle,
                        sweepAngle = 360f * progressFraction,
                        useCenter = false,
                        topLeft = Offset(cx - R + 2.5f.dp.toPx(), cy - R + 2.5f.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size((R - 5f.dp.toPx()) * 2, (R - 5f.dp.toPx()) * 2),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
                // The twelve month labels, tangential and always upright.
                monthLabels.forEachIndexed { index, label ->
                    val angle = startAngle + index * 30f
                    val isCurrent = label == markerMonth
                    val pos = pointAt(cx, cy, R + 15.dp.toPx(), angle)
                    val style = if (isCurrent) {
                        SectionHeader.copy(color = scheme.primary)
                    } else {
                        SectionHeader.copy(color = palette.inkMuted)
                    }
                    drawTangentialLabel(measurer, label, pos, angle, style)
                }
                // The current-month marker: glow, bright rim, light centre, pointer inward.
                val markerAngle = startAngle + 360f * progressFraction
                val markerPos = pointAt(cx, cy, R, markerAngle)
                drawCircle(
                    color = scheme.primary.copy(alpha = 0.18f),
                    radius = 11.dp.toPx(),
                    center = markerPos,
                )
                drawCircle(
                    color = scheme.primary,
                    radius = 6.dp.toPx(),
                    center = markerPos,
                )
                drawCircle(
                    color = palette.canvas,
                    radius = 2.5.dp.toPx(),
                    center = markerPos,
                )
                drawCircle(
                    color = scheme.primary,
                    radius = 6.dp.toPx() + 1.25f.dp.toPx(),
                    center = markerPos,
                    style = Stroke(width = 1.dp.toPx()),
                )
                drawLine(
                    color = scheme.primary,
                    start = pointAt(cx, cy, R - 4.dp.toPx(), markerAngle),
                    end = pointAt(cx, cy, R - 15.dp.toPx(), markerAngle),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                // The small capsule label adjacent to the marker, clamped inside the canvas.
                drawCapsuleLabel(
                    measurer = measurer,
                    text = capsuleText,
                    anchor = pointAt(cx, cy, R + 26.dp.toPx(), markerAngle),
                    angleDeg = markerAngle,
                    bounds = size,
                    background = palette.heroSurface,
                    border = palette.accentCopper.copy(alpha = 0.45f),
                    textColor = scheme.primary,
                )
            }
            // The serif age breakdown, centred inside the ring.
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 34.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = years.toString(),
                        style = AgeYearsStyle,
                        color = palette.inkPrimary,
                    )
                    Text(
                        text = "YEARS",
                        style = SignatureLabel,
                        color = palette.inkSecondary,
                        modifier = Modifier.padding(top = 1.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier
                        .width(1.dp)
                        .height(64.dp)
                        .background(palette.accentCopper.copy(alpha = 0.55f)),
                )
                Spacer(Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(text = months.toString(), style = AgeMidStyle, color = palette.inkPrimary)
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "MONTHS",
                            style = SignatureLabel,
                            color = palette.inkSecondary,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                    Box(
                        Modifier
                            .padding(vertical = 3.dp)
                            .width(76.dp)
                            .height(1.dp)
                            .background(palette.hairline),
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(text = days.toString(), style = AgeMidStyle, color = palette.inkPrimary)
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "DAYS",
                            style = SignatureLabel,
                            color = palette.inkSecondary,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }
            }
        }
        // Birthday countdown capsule beneath the central figures.
        CountdownCapsule(
            daysToGo = daysToGo,
            nextBirthday = nextBirthday,
            zodiacSign = zodiacSign,
            ordinalYear = ordinalYear,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}

/** A capsule with the copper countdown message and the orbit-cycle subtitle under it. */
@Composable
private fun CountdownCapsule(
    daysToGo: Long,
    nextBirthday: java.util.Date,
    zodiacSign: String,
    ordinalYear: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAgeMasterPalette.current
    val scheme = MaterialTheme.colorScheme
    val dateFormat = remember { java.text.SimpleDateFormat("MMM dd, yyyy", Locale.US) }
    val message = when (daysToGo) {
        0L -> "Birthday today · ${dateFormat.format(nextBirthday)}"
        1L -> "1 day to $ordinalYear birthday · ${dateFormat.format(nextBirthday)}"
        else -> "$daysToGo days to $ordinalYear birthday · ${dateFormat.format(nextBirthday)}"
    }
    Column(
        modifier = modifier
            .clip(CircleShape)
            .background(palette.pillTint)
            .border(1.dp, palette.hairline, CircleShape)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(scheme.primary),
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = message,
                style = OrbitPill,
                color = scheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = "$zodiacSign Orbit Cycle",
            style = Micro,
            color = palette.inkMuted,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/** The warm-white "Today · 25.97y" capsule, centred. */
@Composable
private fun TodayAgePill(decimal: Float, modifier: Modifier = Modifier) {
    val palette = LocalAgeMasterPalette.current
    val scheme = MaterialTheme.colorScheme
    Row(modifier = modifier, horizontalArrangement = Arrangement.Center) {
        Row(
            modifier = Modifier
                .shadow(
                    elevation = 3.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = palette.inkPrimary.copy(alpha = 0.05f),
                    spotColor = palette.inkPrimary.copy(alpha = 0.06f),
                )
                .clip(CircleShape)
                .background(palette.heroSurface)
                .border(1.dp, palette.hairline, CircleShape)
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Today · %.2fy".format(decimal),
                style = TimelineValue,
                color = scheme.primary,
            )
        }
    }
}

// ------------------------------------------------------------- Life timeline

/**
 * The 0–50 lifetime scale (it stretches a decade at a time past 50 so the marker never leaves
 * the screen): pale copper track, copper elapsed segment, yearly ticks, the ringed marker at
 * the decimal age with its floating "Today · NN.NNy" pill, and the caption with the tuner icon.
 */
@Composable
private fun LifeTimeline(
    age: Float,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAgeMasterPalette.current
    val scheme = MaterialTheme.colorScheme
    val caption = "Life Timeline · %.2f years elapsed".format(age)
    val measurer = rememberTextMeasurer()
    val scaleMax = remember(age) {
        if (age <= 50f) 50f else (kotlin.math.ceil(age / 10.0) * 10).toFloat()
    }
    val description = remember(age, scaleMax) {
        "Life timeline: %.2f of %.0f years elapsed".format(age, scaleMax)
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .semantics { contentDescription = description },
        ) {
            val fraction = (age / scaleMax).coerceIn(0f, 1f)
            val left = 4.dp.toPx()
            val right = size.width - 4.dp.toPx()
            val span = right - left
            val trackY = 58.dp.toPx()
            val markerX = left + span * fraction

            drawLine(
                color = palette.minorTick,
                start = Offset(left, trackY),
                end = Offset(right, trackY),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = scheme.primary,
                start = Offset(left, trackY),
                end = Offset(markerX, trackY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
            val yearStep = if (scaleMax <= 50f) 1 else 2
            for (year in 0..scaleMax.toInt()) {
                if (year % yearStep != 0) continue
                val x = left + span * (year / scaleMax)
                val major = year % 10 == 0
                drawLine(
                    color = if (major) palette.inkMuted else palette.minorTick,
                    start = Offset(x, trackY),
                    end = Offset(x, trackY + (if (major) 16.dp.toPx() else 9.dp.toPx())),
                    strokeWidth = if (major) 1.dp.toPx() else 0.8.dp.toPx(),
                )
            }
            // The ringed copper marker on the track.
            drawLine(
                color = scheme.primary,
                start = Offset(markerX, trackY),
                end = Offset(markerX, trackY - 10.dp.toPx()),
                strokeWidth = 1.4.dp.toPx(),
            )
            drawCircle(
                color = scheme.primary,
                radius = 5.dp.toPx(),
                center = Offset(markerX, trackY),
            )
            drawCircle(
                color = palette.canvas,
                radius = 2.dp.toPx(),
                center = Offset(markerX, trackY),
            )
            // The floating pill above the marker: "Today · 25.97y".
            val pillLayout = measurer.measure(
                "Today · %.2fy".format(age),
                TimelineValue.copy(color = scheme.primary),
            )
            val pillW = pillLayout.size.width + 16.dp.toPx()
            val pillH = pillLayout.size.height + 8.dp.toPx()
            val pillX = (markerX - pillW / 2f).coerceIn(left, right - pillW)
            val pillY = trackY - 14.dp.toPx() - pillH
            drawRoundRect(
                color = palette.heroSurface,
                topLeft = Offset(pillX, pillY),
                size = androidx.compose.ui.geometry.Size(pillW, pillH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(pillH / 2f, pillH / 2f),
            )
            drawRoundRect(
                color = palette.hairline,
                topLeft = Offset(pillX, pillY),
                size = androidx.compose.ui.geometry.Size(pillW, pillH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(pillH / 2f, pillH / 2f),
                style = Stroke(width = 1.dp.toPx()),
            )
            drawText(
                pillLayout,
                topLeft = Offset(pillX + 8.dp.toPx(), pillY + 4.dp.toPx()),
            )
            // Axis labels: decades muted, "Today" in copper beneath the marker.
            var decade = 0
            while (decade <= scaleMax.toInt()) {
                val x = left + span * (decade / scaleMax)
                val layout = measurer.measure(
                    decade.toString(),
                    AxisLabel.copy(color = palette.inkMuted),
                )
                drawText(
                    layout,
                    topLeft = Offset(
                        (x - layout.size.width / 2f).coerceIn(0f, size.width - layout.size.width),
                        trackY + 20.dp.toPx(),
                    ),
                )
                decade += 10
            }
            val todayLayout = measurer.measure(
                "Today",
                AxisLabel.copy(color = scheme.primary),
            )
            val todayY = trackY + 20.dp.toPx()
            drawRect(
                color = palette.canvas,
                topLeft = Offset(
                    (markerX - todayLayout.size.width / 2f - 3.dp.toPx()).coerceAtLeast(0f),
                    todayY - 1.dp.toPx(),
                ),
                size = androidx.compose.ui.geometry.Size(
                    todayLayout.size.width + 6.dp.toPx(),
                    todayLayout.size.height + 2.dp.toPx(),
                ),
            )
            drawText(
                todayLayout,
                topLeft = Offset(
                    (markerX - todayLayout.size.width / 2f).coerceIn(0f, size.width - todayLayout.size.width),
                    todayY,
                ),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = null,
                tint = palette.inkMuted,
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = caption,
                style = SignatureLabel,
                color = palette.inkSecondary,
            )
        }
    }
}

// --------------------------------------------------------- Card sections

/** The section heading used by every card section: dark title, copper dot, expanding divider. */
@Composable
private fun SectionHeadingSpec(title: String, modifier: Modifier = Modifier) {
    val palette = LocalAgeMasterPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = Caption,
            color = palette.inkPrimary,
        )
        Box(
            Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
        )
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(palette.hairline),
        )
    }
}

@Composable
private fun LifetimeMetrics(
    ageResult: AgeResult,
    modifier: Modifier = Modifier,
) {
    val width = LocalConfiguration.current.screenWidthDp
    val cards = listOf(
        Triple(Icons.Default.CalendarMonth, "%,d".format(ageResult.totalDays), "Total Days"),
        Triple(Icons.Default.CalendarMonth, "%,d".format(ageResult.totalWeeks), "Total Weeks"),
        Triple(Icons.Default.Schedule, "%,d".format(ageResult.totalMonths), "Total Months"),
        Triple(Icons.Default.HourglassTop, "%,d".format(ageResult.totalHours), "Total Hours"),
    )
    CardGrid(
        title = "Lifetime Metrics",
        cards = cards.map { (icon, value, label) ->
            { MetricCardContent(icon, value, label) }
        },
        perRow = if (width >= 420) 4 else 2,
        modifier = modifier,
    )
}

@Composable
private fun MetricCardContent(
    icon: ImageVector,
    value: String,
    label: String,
) {
    val palette = LocalAgeMasterPalette.current
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(palette.iconWell),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(
            text = value,
            style = MetricValue,
            color = palette.inkPrimary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = Micro,
            color = palette.inkSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun SignatureCharacteristics(
    facts: AgeResult,
    modifier: Modifier = Modifier,
) {
    val width = LocalConfiguration.current.screenWidthDp
    val cards = listOf(
        CharacteristicData(glyph = zodiacGlyph(facts.zodiacSign), name = facts.zodiacSign, category = "Zodiac"),
        CharacteristicData(icon = Icons.Default.Diamond, name = shortFact(facts.birthstone), category = "Birthstone"),
        CharacteristicData(icon = Icons.Default.LocalFlorist, name = shortFact(facts.birthFlower), category = "Flower"),
        CharacteristicData(icon = Icons.Default.PestControl, name = facts.chineseZodiac, category = "Lunar Zodiac"),
        CharacteristicData(icon = Icons.Default.Groups, name = shortGeneration(facts.generation), category = "Generation"),
    )
    CardGrid(
        title = "Signature Characteristics",
        cards = cards.map { data ->
            { CharacteristicCardContent(data) }
        },
        perRow = if (width >= 460) 5 else 3,
        modifier = modifier,
    )
}

private data class CharacteristicData(
    val icon: ImageVector? = null,
    val glyph: String? = null,
    val name: String,
    val category: String,
)

@Composable
private fun CharacteristicCardContent(data: CharacteristicData) {
    val palette = LocalAgeMasterPalette.current
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(palette.iconWell),
            contentAlignment = Alignment.Center,
        ) {
            if (data.icon != null) {
                Icon(
                    imageVector = data.icon,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(15.dp),
                )
            } else if (data.glyph != null) {
                Text(
                    text = data.glyph,
                    style = SignatureValue,
                    color = scheme.primary,
                )
            }
        }
        Text(
            text = data.name,
            style = SignatureValue,
            color = palette.inkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = data.category,
            style = Micro,
            color = palette.inkMuted,
            maxLines = 1,
        )
    }
}

/**
 * A section's equal cards, chunked across rows so narrow phones reflow deliberately instead
 * of clipping: every card is a warm-white rounded surface with a fine border and soft shadow.
 */
@Composable
private fun CardGrid(
    title: String,
    cards: List<@Composable () -> Unit>,
    perRow: Int,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAgeMasterPalette.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeadingSpec(title)
        cards.chunked(perRow).forEachIndexed { _, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { content ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(
                                elevation = 3.dp,
                                shape = RoundedCornerShape(18.dp),
                                clip = false,
                                ambientColor = palette.inkPrimary.copy(alpha = 0.05f),
                                spotColor = palette.inkPrimary.copy(alpha = 0.06f),
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .background(palette.heroSurface)
                            .border(1.dp, palette.hairline, RoundedCornerShape(18.dp))
                            .padding(horizontal = 6.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        content()
                    }
                }
                if (row.size < perRow) {
                    repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

// --------------------------------------------------------------- Quick tools

@Composable
private fun QuickTools(
    onNavigateToTool: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val width = LocalConfiguration.current.screenWidthDp
    val palette = LocalAgeMasterPalette.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeadingSpec("Quick Tools")
        val tools = listOf(
            Triple(Icons.Default.CalendarMonth, "Date Diff", "date_diff"),
            Triple(Icons.Default.Public, "Planetary", "planetary"),
            Triple(Icons.Default.Flag, "Milestones", "milestones"),
            Triple(Icons.Default.EmojiEmotions, "Fun Facts", "fun_facts"),
        )
        val perRow = if (width >= 420) 4 else 2
        tools.chunked(perRow).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { (icon, label, toolId) ->
                    val source = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .pressFeedback(source)
                            .heightIn(min = 44.dp)
                            .shadow(
                                elevation = 3.dp,
                                shape = RoundedCornerShape(16.dp),
                                clip = false,
                                ambientColor = palette.inkPrimary.copy(alpha = 0.05f),
                                spotColor = palette.inkPrimary.copy(alpha = 0.06f),
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.heroSurface)
                            .border(1.dp, palette.hairline, RoundedCornerShape(16.dp))
                            .clickable(
                                interactionSource = source,
                                indication = LocalIndication.current,
                                role = Role.Button,
                            ) { onNavigateToTool(toolId) }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = label,
                            style = SignatureValue,
                            color = palette.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (row.size < perRow) {
                    repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

// ------------------------------------------------------------------- helpers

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

/** A point on a circle at [angle] degrees, clockwise from east in screen coordinates. */
private fun pointAt(cx: Float, cy: Float, radius: Float, angleDeg: Float): Offset {
    val rad = Math.toRadians(angleDeg.toDouble())
    return Offset(cx + Math.cos(rad).toFloat() * radius, cy + Math.sin(rad).toFloat() * radius)
}

private fun DrawScope.drawRadialTick(
    cx: Float,
    cy: Float,
    radius: Float,
    angleDeg: Float,
    length: Float,
    color: Color,
    strokeWidth: Float,
) {
    val rad = Math.toRadians(angleDeg.toDouble())
    val cos = Math.cos(rad).toFloat()
    val sin = Math.sin(rad).toFloat()
    drawLine(
        color = color,
        start = Offset(cx + cos * radius, cy + sin * radius),
        end = Offset(cx + cos * (radius + length), cy + sin * (radius + length)),
        strokeWidth = strokeWidth,
    )
}

/**
 * A month label tangential to the circle at [pos], rotated so it never reads upside-down:
 * the rotation flips to the opposite tangent on the lower half of the ring.
 */
private fun DrawScope.drawTangentialLabel(
    measurer: androidx.compose.ui.text.TextMeasurer,
    text: String,
    pos: Offset,
    angleDeg: Float,
    style: TextStyle,
) {
    val layout = measurer.measure(text, style)
    // Upright rule: of the two tangent rotations, keep whichever points the text's top into
    // the upper half of the screen, so a label never reads upside-down.
    val a1 = ((angleDeg + 90f) % 360f + 360f) % 360f
    val a2 = ((angleDeg - 90f) % 360f + 360f) % 360f
    val rotation = if (a1 <= 90f || a1 >= 270f) a1 else a2
    rotate(degrees = rotation, pivot = pos) {
        drawText(
            layout,
            topLeft = Offset(
                pos.x - layout.size.width / 2f,
                pos.y - layout.size.height / 2f,
            ),
        )
    }
}

/** A small rounded capsule with centred text, clamped so it never clips against the edge. */
private fun DrawScope.drawCapsuleLabel(
    measurer: androidx.compose.ui.text.TextMeasurer,
    text: String,
    anchor: Offset,
    angleDeg: Float,
    bounds: androidx.compose.ui.geometry.Size,
    background: Color,
    border: Color,
    textColor: Color,
) {
    val layout = measurer.measure(
        text,
        SectionHeader.copy(color = textColor),
    )
    val padH = 8.dp.toPx()
    val padV = 4.dp.toPx()
    val w = layout.size.width + padH * 2
    val h = layout.size.height + padV * 2
    val rad = Math.toRadians(angleDeg.toDouble())
    val dirX = Math.cos(rad).toFloat()
    val dirY = Math.sin(rad).toFloat()
    var x = anchor.x + dirX * 12.dp.toPx() - w / 2f
    var y = anchor.y + dirY * 12.dp.toPx() - h / 2f
    x = x.coerceIn(4.dp.toPx(), bounds.width - w - 4.dp.toPx())
    y = y.coerceIn(4.dp.toPx(), bounds.height - h - 4.dp.toPx())
    drawRoundRect(
        color = background,
        topLeft = Offset(x, y),
        size = androidx.compose.ui.geometry.Size(w, h),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(h / 2f, h / 2f),
    )
    drawRoundRect(
        color = border,
        topLeft = Offset(x, y),
        size = androidx.compose.ui.geometry.Size(w, h),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(h / 2f, h / 2f),
        style = Stroke(width = 1.dp.toPx()),
    )
    drawText(
        layout,
        topLeft = Offset(x + padH, y + padV),
    )
}
