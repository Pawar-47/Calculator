package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ui.components.HairlineDivider
import com.example.ui.components.IconWell
import com.example.ui.components.InsetCard
import com.example.ui.components.InsetRow
import com.example.ui.components.PageHeader
import com.example.ui.components.PageMargin
import com.example.ui.components.SearchField
import com.example.ui.components.SectionGap
import com.example.ui.components.SectionLabel
import com.example.ui.theme.LocalAgeMasterPalette

private data class Tool(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
)

private data class ToolGroup(
    val title: String,
    val tools: List<Tool>,
    val wellColor: Color,
    val iconTint: Color,
)

@Composable
fun ToolsScreen(onSelectTool: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current

    val groups = listOf(
        ToolGroup(
            title = "Date & Duration",
            wellColor = palette.primaryTint,
            iconTint = scheme.primary,
            tools = listOf(
                Tool(
                    "date_diff",
                    "Date Difference",
                    "Exact years, months, weeks, and days between dates",
                    Icons.Default.CompareArrows,
                ),
                Tool(
                    "date_add_sub",
                    "Add / Subtract Date",
                    "Offset any date by days, weeks, months, or years",
                    Icons.Default.Update,
                ),
                Tool(
                    "working_days",
                    "Working Days Calculator",
                    "Count business days excluding weekends and holidays",
                    Icons.Default.Work,
                ),
                Tool(
                    "leap_year",
                    "Leap Year Finder",
                    "Check any year, and the days in its February",
                    Icons.Default.Event,
                ),
                Tool(
                    "day_of_week",
                    "Day of the Week",
                    "The weekday and day number of any date",
                    Icons.Default.Today,
                ),
            ),
        ),
        ToolGroup(
            title = "Comparison & Eligibility",
            wellColor = scheme.secondaryContainer,
            iconTint = scheme.onSecondaryContainer,
            tools = listOf(
                Tool(
                    "age_comparison",
                    "Advanced Age Comparison",
                    "Compare two people's ages and exact gap",
                    Icons.Default.People,
                ),
                Tool(
                    "eligibility",
                    "Official Age Eligibility",
                    "Check requirements for education, jobs, or exams",
                    Icons.Default.Verified,
                ),
            ),
        ),
        ToolGroup(
            title = "Milestones & Cosmic",
            wellColor = scheme.tertiaryContainer,
            iconTint = scheme.onTertiaryContainer,
            tools = listOf(
                Tool(
                    "milestones",
                    "Personal Milestones",
                    "Upcoming 10,000th day, billion seconds, and decades",
                    Icons.Default.EmojiEvents,
                ),
                Tool(
                    "planetary",
                    "Planetary Age Calculator",
                    "Your age on Mercury, Venus, Mars, and beyond",
                    Icons.Default.Public,
                ),
            ),
        ),
        ToolGroup(
            title = "Special Calculators",
            wellColor = palette.primaryTint,
            iconTint = scheme.primary,
            tools = listOf(
                Tool(
                    "life_stats",
                    "Life Statistics",
                    "Estimated heartbeats, breaths, sleep, and distance",
                    Icons.Default.Favorite,
                ),
                Tool(
                    "baby_mode",
                    "Baby Age Mode",
                    "Months, weeks, and days for the very first year",
                    Icons.Default.ChildCare,
                ),
                Tool(
                    "zodiac",
                    "Zodiac & Intelligence",
                    "Signs, birthstone, birth flower, and generation",
                    Icons.Default.AutoAwesome,
                ),
            ),
        ),
    )

    val trimmed = query.trim()
    val visibleGroups = groups
        .map { group ->
            group.copy(
                tools = group.tools.filter { tool ->
                    trimmed.isEmpty() ||
                        tool.title.contains(trimmed, ignoreCase = true) ||
                        tool.description.contains(trimmed, ignoreCase = true)
                },
            )
        }
        .filter { it.tools.isNotEmpty() }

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
                title = "Tools",
                subtitle = "Advanced Calculators & Utilities",
            )
        }

        item {
            SearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search tools...",
            )
        }

        visibleGroups.forEach { group ->
            item {
                SectionLabel(text = group.title)
            }
            item {
                InsetCard {
                    group.tools.forEachIndexed { index, tool ->
                        if (index > 0) HairlineDivider()
                        InsetRow(
                            leading = {
                                IconWell(
                                    icon = tool.icon,
                                    containerColor = group.wellColor,
                                    tint = group.iconTint,
                                )
                            },
                            title = tool.title,
                            subtitle = tool.description,
                            onClick = { onSelectTool(tool.id) },
                            trailing = {
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = scheme.onSurfaceVariant,
                                )
                            },
                        )
                    }
                }
            }
        }

        if (visibleGroups.isEmpty()) {
            item {
                InsetCard {
                    Text(
                        text = "No tools match \"$trimmed\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
