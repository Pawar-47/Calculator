package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditCalendar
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.LocalAgeMasterPalette
import com.example.ui.theme.MonoBold
import com.example.ui.theme.MonoMd
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val WEEKDAY_LABELS = listOf("M", "T", "W", "T", "F", "S", "S")
private val MONTH_NAMES = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

private fun dateFormat(pattern: String) = SimpleDateFormat(pattern, Locale.getDefault())

private fun daysInMonth(year: Int, month: Int): Int =
    Calendar.getInstance().apply {
        clear()
        set(year, month, 1)
    }.getActualMaximum(Calendar.DAY_OF_MONTH)

/** Monday-based index of the first day of the month, 0 for Monday. */
private fun firstWeekdayOfMonth(year: Int, month: Int): Int {
    val dayOfWeek = Calendar.getInstance().apply {
        clear()
        set(year, month, 1)
    }.get(Calendar.DAY_OF_WEEK)
    return (dayOfWeek + 5) % 7
}

private fun dateOf(year: Int, month: Int, day: Int): Date =
    Calendar.getInstance().apply {
        clear()
        set(year, month, day, 12, 0, 0)
    }.time

/**
 * The date rows every screen opens with: the label and the date in tabular mono, and a chip that
 * opens [AgeMasterDatePickerDialog] for that date.
 */
@Composable
fun DateFieldRow(
    label: String,
    date: Date,
    icon: ImageVector,
    wellColor: Color,
    iconTint: Color,
    onDateSelected: (Date) -> Unit,
) {
    var pickerOpen by remember { mutableStateOf(false) }
    val formatter = remember { dateFormat("dd MMM yyyy") }
    val scheme = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) { pickerOpen = true }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        IconWell(
            icon = icon,
            containerColor = scheme.surfaceContainerLow,
            tint = scheme.primary,
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
            )
            Text(
                text = formatter.format(date),
                style = MonoMd.copy(color = scheme.onSurface),
            )
        }
        CircleAction(
            icon = Icons.Default.EditCalendar,
            contentDescription = "Edit $label",
            containerColor = scheme.surfaceContainerLow,
            tint = scheme.primary,
            size = 44.dp,
            iconSize = 18.dp,
        ) { pickerOpen = true }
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

/**
 * The date picker the app uses instead of the platform dialog: the month, the year and the day are
 * all one tap away — the year steps by one, and "Choose year" opens a grid to jump decades.
 */
@Composable
fun AgeMasterDatePickerDialog(
    initialDate: Date,
    onDismiss: () -> Unit,
    onConfirm: (Date) -> Unit,
    minYear: Int = 1900,
    maxYear: Int = 2100,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val startCal = remember(initialDate) { Calendar.getInstance().apply { time = initialDate } }

    var year by remember(initialDate) { mutableIntStateOf(startCal.get(Calendar.YEAR)) }
    var month by remember(initialDate) { mutableIntStateOf(startCal.get(Calendar.MONTH)) }
    var day by remember(initialDate) { mutableIntStateOf(startCal.get(Calendar.DAY_OF_MONTH)) }
    var showYears by remember { mutableStateOf(false) }

    val today = remember { Calendar.getInstance() }
    val todayYear = today.get(Calendar.YEAR)
    val todayMonth = today.get(Calendar.MONTH)
    val todayDay = today.get(Calendar.DAY_OF_MONTH)

    val selectedText = remember(year, month, day) {
        dateFormat("EEE, dd MMM yyyy").format(dateOf(year, month, day))
    }

    fun clampDay(targetYear: Int, targetMonth: Int) {
        val max = daysInMonth(targetYear, targetMonth)
        if (day > max) day = max
    }

    fun shiftMonth(by: Int) {
        val zeroBased = month + by
        val newYear = year + Math.floorDiv(zeroBased, 12)
        val newMonth = Math.floorMod(zeroBased, 12)
        if (newYear in minYear..maxYear) {
            year = newYear
            month = newMonth
            clampDay(newYear, newMonth)
        }
    }

    fun shiftYear(by: Int) {
        val newYear = year + by
        if (newYear in minYear..maxYear) {
            year = newYear
            clampDay(newYear, month)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f),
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
                verticalArrangement = Arrangement.spacedBy(10.dp),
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
                            text = "Select date",
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface,
                        )
                        Text(
                            text = selectedText,
                            style = MonoMd.copy(color = scheme.primary),
                        )
                    }
                    CircleAction(
                        icon = Icons.Default.Close,
                        contentDescription = if (showYears) "Back to days" else "Close",
                        containerColor = scheme.surfaceContainerLow,
                        tint = scheme.onSurfaceVariant,
                        size = 44.dp,
                        iconSize = 18.dp,
                    ) {
                        if (showYears) showYears = false else onDismiss()
                    }
                }

                // The month and the grid scroll between the header and the footer, so the
                // Select button stays on screen on a short display.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StepperGroup(
                        label = MONTH_NAMES[month],
                        modifier = Modifier.weight(1.2f),
                        onPrevious = { shiftMonth(-1) },
                        onNext = { shiftMonth(1) },
                    )
                    StepperGroup(
                        label = year.toString(),
                        mono = true,
                        modifier = Modifier.weight(1f),
                        onPrevious = { shiftYear(-1) },
                        onNext = { shiftYear(1) },
                        onLabelClick = { showYears = true },
                    )
                }

                if (showYears) {
                    YearGrid(
                        selectedYear = year,
                        minYear = minYear,
                        maxYear = maxYear,
                        onYearSelected = {
                            year = it
                            clampDay(it, month)
                            showYears = false
                        },
                    )
                } else {
                    MonthGrid(
                        year = year,
                        month = month,
                        selectedDay = day,
                        today = if (year == todayYear && month == todayMonth) todayDay else -1,
                        onDaySelected = { day = it },
                    )
                }
                }

                HorizontalDivider(color = palette.hairline)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextAction(
                        text = if (showYears) "Show days" else "Choose year",
                        onClick = { showYears = !showYears },
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextAction(
                            text = "Today",
                            onClick = {
                                year = todayYear
                                month = todayMonth
                                day = todayDay
                                showYears = false
                            },
                        )
                        PrimaryButton(text = "Select") { onConfirm(dateOf(year, month, day)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepperGroup(
    label: String,
    modifier: Modifier = Modifier,
    mono: Boolean = false,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onLabelClick: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(scheme.surfaceContainerLow)
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        StepArrow(Icons.Default.ChevronLeft, "Previous ${label.lowercase()}", onPrevious)
        Text(
            text = label,
            modifier = if (onLabelClick == null) {
                Modifier
            } else {
                Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onLabelClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            },
            style = if (mono) MonoBold else MaterialTheme.typography.titleSmall,
            color = scheme.onSurface,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
        StepArrow(Icons.Default.ChevronRight, "Next ${label.lowercase()}", onNext)
    }
}

@Composable
private fun StepArrow(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun MonthGrid(
    year: Int,
    month: Int,
    selectedDay: Int,
    today: Int,
    onDaySelected: (Int) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val leading = firstWeekdayOfMonth(year, month)
    val total = daysInMonth(year, month)

    val cells = buildList<Int?> {
        repeat(leading) { add(null) }
        for (d in 1..total) add(d)
        while (size % 7 != 0) add(null)
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                week.forEach { dayNumber ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (dayNumber != null) {
                            val isSelected = dayNumber == selectedDay
                            val isToday = dayNumber == today
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) scheme.primary else Color.Transparent,
                                    )
                                    .then(
                                        if (isToday && !isSelected) {
                                            Modifier.border(1.dp, scheme.primary, CircleShape)
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .clickable(role = Role.Button) { onDaySelected(dayNumber) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = dayNumber.toString(),
                                    style = MonoMd.copy(
                                        color = if (isSelected) scheme.onPrimary else scheme.onSurface,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YearGrid(
    selectedYear: Int,
    minYear: Int,
    maxYear: Int,
    onYearSelected: (Int) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val years = (minYear..maxYear).toList()
    val chunks = years.chunked(4)
    val state = rememberLazyListState(
        initialFirstVisibleItemIndex = ((selectedYear - minYear) / 4).coerceIn(0, chunks.lastIndex),
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .height(248.dp),
        state = state,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
    ) {
        items(chunks) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                row.forEach { candidate ->
                    val isSelected = candidate == selectedYear
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) scheme.primary else scheme.surfaceContainerLow)
                            .clickable(role = Role.Button) { onYearSelected(candidate) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = candidate.toString(),
                            style = MonoMd.copy(
                                color = if (isSelected) scheme.onPrimary else scheme.onSurface,
                            ),
                        )
                    }
                }
                repeat(4 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}
