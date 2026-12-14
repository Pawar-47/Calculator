package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.PersonAdd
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ProfileEntity
import com.example.engine.AgeCalculatorEngine
import com.example.ui.components.CircleAction
import com.example.ui.components.DateFieldRow
import com.example.ui.components.HairlineDivider
import com.example.ui.components.InsetCard
import com.example.ui.components.PageHeader
import com.example.ui.components.PageMargin
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SearchField
import com.example.ui.components.SectionGap
import com.example.ui.components.TagPill
import com.example.ui.components.WellShape
import com.example.ui.theme.LocalAgeMasterPalette
import com.example.ui.theme.MonoMd
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PeopleScreen(
    profiles: List<ProfileEntity>,
    onAddProfile: (ProfileEntity) -> Unit,
    onDeleteProfile: (ProfileEntity) -> Unit,
    onSelectProfile: (ProfileEntity) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    var query by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val trimmed = query.trim()
    val filtered = profiles.filter {
        trimmed.isEmpty() ||
            it.name.contains(trimmed, ignoreCase = true) ||
            it.relation.contains(trimmed, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = PageMargin),
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        PageHeader(
            title = "People",
            subtitle = "Saved Profiles & Birthdays",
        ) {
            CircleAction(
                icon = Icons.Default.PersonAdd,
                contentDescription = "Add profile",
                containerColor = scheme.surfaceContainerLowest,
                tint = scheme.onSurface,
                borderColor = palette.hairline,
            ) { showAddDialog = true }
        }
        Spacer(modifier = Modifier.height(SectionGap))
        SearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Search by name or relation...",
        )
        Spacer(modifier = Modifier.height(SectionGap))

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                EmptyProfilesCard(onAdd = { showAddDialog = true })
                Spacer(modifier = Modifier.height(SectionGap))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Family", "Friends", "Anniversaries").forEach { hint ->
                        TagPill(
                            text = hint,
                            containerColor = scheme.surfaceContainerLow,
                            contentColor = scheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(SectionGap),
            ) {
                item {
                    InsetCard {
                        filtered.forEachIndexed { index, profile ->
                            if (index > 0) HairlineDivider()
                            ProfileRow(
                                profile = profile,
                                onClick = { onSelectProfile(profile) },
                                onDelete = { onDeleteProfile(profile) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddProfileDialog(
            onDismiss = { showAddDialog = false },
            onSave = { profile ->
                onAddProfile(profile)
                showAddDialog = false
            },
        )
    }
}

@Composable
private fun EmptyProfilesCard(onAdd: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    InsetCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SectionGap),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(palette.primaryTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.GroupAdd,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(32.dp),
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "No profiles saved yet",
                    style = MaterialTheme.typography.headlineMedium,
                    color = scheme.onSurface,
                )
                Text(
                    text = "Save birthdays and anniversaries for family and friends to track upcoming milestones.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            PrimaryButton(
                text = "Add First Profile",
                icon = Icons.Default.PersonAdd,
                onClick = onAdd,
            )
        }
    }
}

@Composable
private fun ProfileRow(
    profile: ProfileEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val ageResult = remember(profile.dateOfBirthMillis) {
        AgeCalculatorEngine.calculateAge(Date(profile.dateOfBirthMillis))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(scheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = profile.name.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onPrimaryContainer,
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onSurface,
                )
                TagPill(
                    text = profile.relation,
                    containerColor = scheme.surfaceContainerLow,
                    contentColor = scheme.onSurfaceVariant,
                )
            }
            Text(
                text = dateFormatter.format(Date(profile.dateOfBirthMillis)),
                style = MonoMd.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = scheme.onSurfaceVariant,
            )
            Text(
                text = "${ageResult.years} yrs old • Next b'day in ${ageResult.nextBirthdayDays} days",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.primary,
            )
        }
        CircleAction(
            icon = Icons.Default.DeleteOutline,
            contentDescription = "Delete ${profile.name}",
            containerColor = scheme.surfaceContainerLow,
            tint = scheme.error,
            size = 36.dp,
            iconSize = 18.dp,
            onClick = onDelete,
        )
    }
}

@Composable
private fun AddProfileDialog(
    onDismiss: () -> Unit,
    onSave: (ProfileEntity) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("Family") }
    var birthDate by remember { mutableStateOf(Date()) }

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
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(scheme.surface)
                    .navigationBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Add Birthday Profile",
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface,
                        )
                        Text(
                            text = "Name, date of birth, and how you know them",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    CircleAction(
                        icon = Icons.Default.Close,
                        contentDescription = "Close",
                        containerColor = scheme.surfaceContainerLow,
                        tint = scheme.onSurfaceVariant,
                        size = 32.dp,
                        iconSize = 16.dp,
                        onClick = onDismiss,
                    )
                }

                FormField(
                    label = "Name",
                    value = name,
                    placeholder = "e.g. Aai",
                    onValueChange = { name = it },
                )

                InsetCard {
                    DateFieldRow(
                        label = "Date of Birth",
                        date = birthDate,
                        icon = Icons.Default.Cake,
                        wellColor = palette.primaryTint,
                        iconTint = scheme.primary,
                        onDateSelected = { birthDate = it },
                    )
                }

                FormField(
                    label = "Relation",
                    value = relation,
                    placeholder = "Family, Friend, Colleague",
                    onValueChange = { relation = it },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.TextButton(onClick = onDismiss) {
                        Text("Cancel", style = MaterialTheme.typography.labelLarge)
                    }
                    PrimaryButton(
                        text = "Save profile",
                        icon = Icons.Default.PersonAdd,
                    ) {
                        if (name.isNotBlank()) {
                            onSave(
                                ProfileEntity(
                                    name = name.trim(),
                                    dateOfBirthMillis = birthDate.time,
                                    relation = relation.trim().ifBlank { "Family" },
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(WellShape)
                .background(scheme.surfaceContainerLow)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = scheme.onSurface),
                cursorBrush = SolidColor(scheme.primary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
