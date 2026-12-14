package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class ToolItem(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val category: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(
    onSelectTool: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val tools = listOf(
        ToolItem("date_diff", "Date Difference", "Calculate exact years, months, weeks, and days between any two dates", Icons.Default.CompareArrows, "Date Calculators"),
        ToolItem("date_add_sub", "Add / Subtract Date", "Add or subtract days, weeks, months, or years from any date", Icons.Default.Update, "Date Calculators"),
        ToolItem("working_days", "Working Days Calculator", "Calculate business days excluding weekends and custom days", Icons.Default.Work, "Date Calculators"),
        ToolItem("age_comparison", "Advanced Age Comparison", "Compare two people's ages and find exact difference", Icons.Default.People, "Age Calculators"),
        ToolItem("eligibility", "Official Age Eligibility", "Check age requirements for education, employment, or exams", Icons.Default.Verified, "Age Calculators"),
        ToolItem("milestones", "Personal Milestones", "Discover upcoming 10,000th days, billion seconds, and decade birthdays", Icons.Default.EmojiEvents, "Birthdays & Milestones"),
        ToolItem("planetary", "Planetary Age Calculator", "Calculate your age on Mercury, Venus, Mars, Jupiter, Saturn, and more", Icons.Default.Public, "Special Calculators"),
        ToolItem("life_stats", "Life Statistics", "Estimate total heartbeats, breaths, sleep hours, and distance traveled", Icons.Default.Favorite, "Special Calculators"),
        ToolItem("baby_mode", "Baby Age Mode", "Specialized age tracking in months, weeks, and daily milestones", Icons.Default.ChildCare, "Special Calculators"),
        ToolItem("zodiac", "Zodiac & Intelligence", "Discover zodiac signs, Chinese zodiac, birthstone, and generation", Icons.Default.AutoAwesome, "Birthdays & Milestones")
    )

    val filteredTools = tools.filter {
        it.title.contains(searchQuery, ignoreCase = true) || it.description.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Advanced Tools & Calculators",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search tools...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        items(filteredTools) { tool ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectTool(tool.id) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(imageVector = tool.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = tool.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = tool.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
