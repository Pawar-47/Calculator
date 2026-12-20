package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Update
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
import com.example.ui.components.BadgePageHeader
import com.example.ui.components.BottomChromeSpace
import com.example.ui.components.HairlineDivider
import com.example.ui.components.IconWell
import com.example.ui.components.InsetCard
import com.example.ui.components.InsetRow
import com.example.ui.components.PageMargin
import com.example.ui.components.SearchField
import com.example.ui.components.SectionGap
import com.example.ui.components.SectionLabel
import com.example.ui.components.TextAction
import com.example.ui.theme.LocalAgeMasterPalette

private data class Tool(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val containerColor: Color,
    val tint: Color,
)

private data class ToolGroup(
    val title: String,
    val tools: List<Tool>,
)

@Composable
fun ToolsScreen(onSelectTool: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current

    val groups = listOf(
        ToolGroup(
            title = "Date & Duration",
            tools = listOf(
                Tool(
                    "date_diff",
                    "Date Difference",
                    "Exact years, months, weeks, and days between dates",
                    Icons.Default.CompareArrows,
                    palette.roseTint,
                    palette.onRoseTint,
                ),
                Tool(
                    "date_add_sub",
                    "Add / Subtract Date",
                    "Offset any date by days, weeks, months, or years",
                    Icons.Default.Update,
                    palette.primaryTint,
                    scheme.primary,
                ),
                Tool(
                    "working_days",
                    "Working Days Calculator",
                    "Count business days excluding weekends and holidays",
                    Icons.Default.Work,
                    palette.skyTint,
                    palette.onSkyTint,
                ),
                Tool(
                    "leap_year",
                    "Leap Year Finder",
                    "Check any year, and the days in its February",
                    Icons.Default.Event,
                    palette.mintTint,
                    palette.onMintTint,
                ),
                Tool(
                    "day_of_week",
                    "Day of the Week",
                    "The weekday and day number of any date",
                    Icons.Default.Today,
                    palette.amberTint,
                    palette.onAmberTint,
                ),
            ),
        ),
        ToolGroup(
            title = "Comparison & Eligibility",
            tools = listOf(
                Tool(
                    "age_comparison",
                    "Advanced Age Comparison",
                    "Compare two people's ages and exact gap",
                    Icons.Default.People,
                    palette.violetTint,
                    palette.onVioletTint,
                ),
                Tool(
                    "eligibility",
                    "Official Age Eligibility",
                    "Check requirements for education, jobs, or exams",
                    Icons.Default.Verified,
                    scheme.secondaryContainer,
                    scheme.onSecondaryContainer,
                ),
            ),
        ),
        ToolGroup(
            title = "Milestones & Cosmic",
            tools = listOf(
                Tool(
                    "milestones",
                    "Personal Milestones",
                    "Upcoming 10,000th day, billion seconds, and decades",
                    Icons.Default.EmojiEvents,
                    palette.amberTint,
                    palette.onAmberTint,
                ),
                Tool(
                    "planetary",
                    "Planetary Age Calculator",
                    "Your age on Mercury, Venus, Mars, and beyond",
                    Icons.Default.Public,
                    palette.mintTint,
                    palette.onMintTint,
                ),
            ),
        ),
        ToolGroup(
            title = "Special Calculators",
            tools = listOf(
                Tool(
                    "fun_facts",
                    "Fun Facts",
                    "Your life in numbers, from heartbeats to orbits",
                    Icons.Default.Star,
                    palette.amberTint,
                    palette.onAmberTint,
                ),
                Tool(
                    "life_stats",
                    "Life Statistics",
                    "Estimated heartbeats, breaths, sleep, and distance",
                    Icons.Default.Favorite,
                    palette.roseTint,
                    palette.onRoseTint,
                ),
                Tool(
                    "baby_mode",
                    "Baby Age Mode",
                    "Months, weeks, and days for the very first year",
                    Icons.Default.ChildCare,
                    palette.skyTint,
                    palette.onSkyTint,
                ),
                Tool(
                    "zodiac",
                    "Zodiac & Intelligence",
                    "Signs, birthstone, birth flower, and generation",
                    Icons.Default.AutoAwesome,
                    palette.violetTint,
                    palette.onVioletTint,
                ),
            ),
        ),
    )

    val trimmed = query.trim()
    val totalTools = groups.sumOf { it.tools.size }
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
    val shownTools = visibleGroups.sumOf { it.tools.size }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = PageMargin,
            end = PageMargin,
            top = 20.dp,
            bottom = BottomChromeSpace,
        ),
        verticalArrangement = Arrangement.spacedBy(SectionGap),
    ) {
        item {
            BadgePageHeader(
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

        if (trimmed.isNotEmpty()) {
            item {
                Text(
                    text = "$shownTools of $totalTools tools match \"$trimmed\"",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
            }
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
                                    containerColor = scheme.surfaceContainerLow,
                                    tint = scheme.primary,
                                    shape = CircleShape,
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
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "No tools match \"$trimmed\". " +
                                "All $totalTools tools are still here across ${groups.size} groups.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                        TextAction(text = "Clear search") { query = "" }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
