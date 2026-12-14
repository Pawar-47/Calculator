package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.AgeCalculatorEngine
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolDetailScreen(
    toolId: String,
    activeDob: Date = Date(),
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(getToolTitle(toolId), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (toolId) {
                "date_diff" -> DateDifferenceView()
                "date_add_sub" -> DateAddSubtractView()
                "working_days" -> WorkingDaysView()
                "planetary" -> PlanetaryAgeView(activeDob)
                "milestones" -> MilestonesView(activeDob)
                "age_comparison" -> AgeComparisonView(activeDob)
                "eligibility" -> EligibilityView(activeDob)
                "life_stats" -> LifeStatsView(activeDob)
                "baby_mode" -> BabyModeView(activeDob)
                "zodiac" -> ZodiacIntelligenceView(activeDob)
                else -> DateDifferenceView()
            }
        }
    }
}

private fun getToolTitle(id: String): String = when (id) {
    "date_diff" -> "Date Difference Calculator"
    "date_add_sub" -> "Add / Subtract Date"
    "working_days" -> "Working Days Calculator"
    "planetary" -> "Planetary Age Calculator"
    "milestones" -> "Personal Milestones"
    "age_comparison" -> "Advanced Age Comparison"
    "eligibility" -> "Official Age Eligibility"
    "life_stats" -> "Life Statistics"
    "baby_mode" -> "Baby Age Mode"
    "zodiac" -> "Zodiac & Intelligence"
    else -> "Tool Details"
}

@Composable
private fun DateSelectorRow(
    label: String,
    date: Date,
    dateFormat: SimpleDateFormat,
    onDateSelected: (Date) -> Unit
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .clickable {
                val cal = Calendar.getInstance().apply { time = date }
                DatePickerDialog(
                    context,
                    { _, y, m, d ->
                        val c = Calendar.getInstance().apply { set(y, m, d) }
                        onDateSelected(c.time)
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
                ).show()
            }
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(dateFormat.format(date), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun DateDifferenceView() {
    var startDate by remember { mutableStateOf(Date()) }
    var endDate by remember { mutableStateOf(Date()) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val diffResult = remember(startDate, endDate) {
        AgeCalculatorEngine.calculateDateDifference(startDate, endDate)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DateSelectorRow("Start Date", startDate, dateFormat) { startDate = it }
                DateSelectorRow("End Date", endDate, dateFormat) { endDate = it }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Exact Difference",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "${diffResult.years} Years, ${diffResult.months} Months, ${diffResult.days} Days",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                Text("Total Days: %,d".format(diffResult.totalDays))
                Text("Total Weeks: %,d".format(diffResult.weeks))
                Text("Total Hours: %,d".format(diffResult.totalHours))
                Text("Total Minutes: %,d".format(diffResult.totalMinutes))
            }
        }
    }
}

@Composable
fun DateAddSubtractView() {
    var baseDate by remember { mutableStateOf(Date()) }
    var isAdd by remember { mutableStateOf(true) }
    var years by remember { mutableIntStateOf(0) }
    var months by remember { mutableIntStateOf(0) }
    var weeks by remember { mutableIntStateOf(0) }
    var days by remember { mutableIntStateOf(30) }
    val dateFormat = remember { SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault()) }

    val resultDate = remember(baseDate, years, months, weeks, days, isAdd) {
        AgeCalculatorEngine.addSubtractDate(baseDate, years, months, weeks, days, isAdd)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DateSelectorRow("Base Date", baseDate, SimpleDateFormat("dd MMM yyyy", Locale.getDefault())) {
                        baseDate = it
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = isAdd, onClick = { isAdd = true }, label = { Text("Add (+)") })
                        FilterChip(selected = !isAdd, onClick = { isAdd = false }, label = { Text("Subtract (-)") })
                    }
                    StepperRow("Years", years) { years = it }
                    StepperRow("Months", months) { months = it }
                    StepperRow("Weeks", weeks) { weeks = it }
                    StepperRow("Days", days) { days = it }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Resulting Date", style = MaterialTheme.typography.labelLarge)
                    Text(dateFormat.format(resultDate), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StepperRow(label: String, value: Int, onValueChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("$label: $value", style = MaterialTheme.typography.bodyLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { if (value > 0) onValueChange(value - 1) }) { Text("-") }
            OutlinedButton(onClick = { onValueChange(value + 1) }) { Text("+") }
        }
    }
}

@Composable
fun WorkingDaysView() {
    var startDate by remember { mutableStateOf(Date()) }
    var endDate by remember {
        mutableStateOf(Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 30) }.time)
    }
    var includeWeekends by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    val workingDays = remember(startDate, endDate, includeWeekends) {
        AgeCalculatorEngine.calculateWorkingDays(startDate, endDate, includeWeekends)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DateSelectorRow("Start Date", startDate, dateFormat) { startDate = it }
                DateSelectorRow("End Date", endDate, dateFormat) { endDate = it }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Include Weekends (Sat/Sun)")
                    Switch(checked = includeWeekends, onCheckedChange = { includeWeekends = it })
                }
            }
        }
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Total Working Days", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("$workingDays days", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PlanetaryAgeView(activeDob: Date) {
    val planetaryAges = remember(activeDob) {
        AgeCalculatorEngine.calculatePlanetaryAges(activeDob)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Astronomical comparison based on planetary orbital periods:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(planetaryAges) { planet ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = planet.planet, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Orbital Period: ${planet.orbitalPeriodDays} Earth days",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${planet.age} yrs",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun MilestonesView(activeDob: Date) {
    val milestones = remember(activeDob) {
        AgeCalculatorEngine.calculateMilestones(activeDob)
    }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(milestones) { m ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (m.isAchieved)
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    else
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = m.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(text = m.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "Date: ${dateFormat.format(m.targetDate)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        if (m.isAchieved) {
                            Badge(containerColor = MaterialTheme.colorScheme.secondary) { Text("Achieved") }
                        } else {
                            Text(
                                "${m.daysRemaining} days left",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgeComparisonView(activeDob: Date) {
    var dob1 by remember(activeDob) { mutableStateOf(activeDob) }
    var dob2 by remember {
        mutableStateOf(Calendar.getInstance().apply { add(Calendar.YEAR, -22) }.time)
    }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    val diff = remember(dob1, dob2) {
        val earlier = if (dob1.before(dob2)) dob1 else dob2
        val later = if (dob1.before(dob2)) dob2 else dob1
        AgeCalculatorEngine.calculateDateDifference(earlier, later)
    }
    val olderName = if (dob1.before(dob2)) "Person 1" else if (dob2.before(dob1)) "Person 2" else "Same age"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DateSelectorRow("Person 1 DOB", dob1, dateFormat) { dob1 = it }
                DateSelectorRow("Person 2 DOB", dob2, dateFormat) { dob2 = it }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Comparison Result", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    if (olderName == "Same age") "Both people share the same birthday." else "$olderName is older by:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "${diff.years} Years, ${diff.months} Months, ${diff.days} Days",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text("Total difference: %,d days".format(diff.totalDays))
            }
        }
    }
}

@Composable
fun EligibilityView(activeDob: Date) {
    var dob by remember(activeDob) { mutableStateOf(activeDob) }
    var targetDate by remember { mutableStateOf(Date()) }
    var minYears by remember { mutableIntStateOf(18) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    val age = remember(dob, targetDate) { AgeCalculatorEngine.calculateAge(dob, targetDate) }
    val isEligible = age.years >= minYears

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DateSelectorRow("Date of Birth", dob, dateFormat) { dob = it }
                DateSelectorRow("Eligibility Cutoff Date", targetDate, dateFormat) { targetDate = it }
                StepperRow("Minimum Age (Years)", minYears) { if (it >= 1) minYears = it }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isEligible) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isEligible) "ELIGIBLE" else "NOT ELIGIBLE",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Age on ${dateFormat.format(targetDate)}: ${age.years} yrs, ${age.months} mos, ${age.days} days (Required: $minYears+ years).",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun LifeStatsView(activeDob: Date) {
    val stats = remember(activeDob) { AgeCalculatorEngine.calculateLifeStats(activeDob) }
    val rows = listOf(
        "Estimated Heartbeats" to "%,d beats".format(stats.heartbeats),
        "Estimated Breaths" to "%,d breaths".format(stats.breaths),
        "Estimated Sleep" to "%,d hours".format(stats.sleepHours),
        "Weekends Experienced" to "%,d weekends".format(stats.weekends),
        "Full Moons Seen" to "%,d full moons".format(stats.fullMoons),
        "Solar Orbit Traveled" to "%,d km".format(stats.distanceKm)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Estimated lifetime totals based on standard physiological and astronomical averages:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(rows) { (label, value) ->
            Card(shape = RoundedCornerShape(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, style = MaterialTheme.typography.bodyLarge)
                    Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun BabyModeView(activeDob: Date) {
    var dob by remember(activeDob) { mutableStateOf(activeDob) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val age = remember(dob) { AgeCalculatorEngine.calculateAge(dob) }
    val remainingDaysAfterWeeks = age.totalDays % 7L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                DateSelectorRow("Baby Date of Birth", dob, dateFormat) { dob = it }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Baby Age Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${age.totalMonths} Months, ${age.days} Days", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${age.totalWeeks} Weeks and $remainingDaysAfterWeeks Days", style = MaterialTheme.typography.bodyLarge)
                Text("Total Days: %,d days".format(age.totalDays), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun ZodiacIntelligenceView(activeDob: Date) {
    val res = remember(activeDob) { AgeCalculatorEngine.calculateAge(activeDob) }
    val items = listOf(
        "Western Zodiac" to res.zodiacSign,
        "Chinese Zodiac" to res.chineseZodiac,
        "Birthstone" to res.birthstone,
        "Birth Flower" to res.birthFlower,
        "Birth Weekday" to res.birthWeekday,
        "Birth Season" to res.birthSeason,
        "Generation" to res.generation
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items) { (label, value) ->
            Card(shape = RoundedCornerShape(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, style = MaterialTheme.typography.bodyLarge)
                    Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
