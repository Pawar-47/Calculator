package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.components.AccentPicker
import com.example.ui.components.AgeMasterSwitch
import com.example.ui.components.HairlineDivider
import com.example.ui.components.IconWell
import com.example.ui.components.InsetCard
import com.example.ui.components.InsetRow
import com.example.ui.components.PageHeader
import com.example.ui.components.PageMargin
import com.example.ui.components.SectionGap
import com.example.ui.components.SectionLabel
import com.example.ui.components.TagPill
import com.example.ui.theme.LocalAgeMasterPalette

@Composable
fun SettingsScreen(
    darkMode: Boolean,
    accentTheme: String,
    timeFormat24: Boolean,
    onDarkModeChanged: (Boolean) -> Unit,
    onAccentThemeChanged: (String) -> Unit,
    onTimeFormatChanged: (Boolean) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current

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
                title = "Settings",
                subtitle = "Appearance & Preferences",
            )
        }

        item {
            SectionLabel(text = "Appearance")
        }

        item {
            InsetCard {
                InsetRow(
                    leading = {
                        IconWell(
                            icon = Icons.Default.DarkMode,
                            containerColor = palette.primaryTint,
                            tint = scheme.primary,
                        )
                    },
                    title = "Dark Theme",
                    subtitle = "Use dark color palette across application",
                    trailing = {
                        AgeMasterSwitch(checked = darkMode, onCheckedChange = onDarkModeChanged)
                    },
                )
                HairlineDivider()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        IconWell(
                            icon = Icons.Default.Palette,
                            containerColor = scheme.secondaryContainer,
                            tint = scheme.onSecondaryContainer,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Accent Theme",
                                style = MaterialTheme.typography.titleSmall,
                                color = scheme.onSurface,
                            )
                            Text(
                                text = "Choose your preferred color accent",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }
                    AccentPicker(selected = accentTheme, onSelected = onAccentThemeChanged)
                }
            }
        }

        item {
            SectionLabel(text = "Preferences & Formatting")
        }

        item {
            InsetCard {
                InsetRow(
                    leading = {
                        IconWell(
                            icon = Icons.Default.Schedule,
                            containerColor = palette.primaryTint,
                            tint = scheme.primary,
                        )
                    },
                    title = "24-Hour Time Format",
                    subtitle = "Display hours in 24h format instead of 12h",
                    trailing = {
                        AgeMasterSwitch(checked = timeFormat24, onCheckedChange = onTimeFormatChanged)
                    },
                )
            }
        }

        item {
            SectionLabel(text = "About AgeMaster")
        }

        item {
            InsetCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    IconWell(
                        icon = Icons.Default.Cake,
                        containerColor = scheme.primaryContainer,
                        tint = scheme.onPrimaryContainer,
                        size = 48.dp,
                        iconSize = 24.dp,
                        shape = RoundedCornerShape(16.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "AgeMaster",
                                style = MaterialTheme.typography.titleMedium,
                                color = scheme.onSurface,
                            )
                            TagPill(
                                text = "v1.0",
                                containerColor = scheme.surfaceContainer,
                                contentColor = scheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "Precision age calculator, planetary timekeeper, and birthday management suite.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
