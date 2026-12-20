package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ACCENT_THEMES
import com.example.ui.theme.Caption
import com.example.ui.theme.CobaltSwatch
import com.example.ui.theme.EmeraldSwatch
import com.example.ui.theme.FigValue
import com.example.ui.theme.IndigoSwatch
import com.example.ui.theme.LocalAgeMasterMetrics
import com.example.ui.theme.LocalAgeMasterPalette
import com.example.ui.theme.Micro
import com.example.ui.theme.MonoBold
import com.example.ui.theme.MonoMd
import com.example.ui.theme.SunsetSwatch

/** The design system's page margin, card radii and row padding, in one place. */
val SectionGap = 16.dp
val CardShape = RoundedCornerShape(16.dp)
val HeroShape = RoundedCornerShape(24.dp)
val WellShape = RoundedCornerShape(12.dp)
val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/**
 * Scroll clearance under every screen so its last row scrolls cleanly past the floating glass
 * tab bar instead of being cut off behind it.
 */
val BottomChromeSpace = 120.dp

/**
 * Tactile press feedback: the element dips to 0.97 while held and springs back on release,
 * paired with the platform ripple.
 */
@Composable
fun Modifier.pressFeedback(interactionSource: MutableInteractionSource): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 900f),
        label = "pressScale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** The grab handle at the top of every inset half-sheet. */
@Composable
fun SheetGrabber(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(top = 10.dp, bottom = 6.dp)
            .size(width = 36.dp, height = 4.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)),
    )
}

/**
 * A live view capsule: one ongoing fact in a compact pill that sits above the content without
 * covering it, as an OEM's live activity card does.
 */
@Composable
fun LiveCapsule(
    text: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val source = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .then(if (onClick != null) Modifier.pressFeedback(source) else Modifier)
            .heightIn(min = 44.dp)
            .clip(CircleShape)
            .background(scheme.surfaceContainerLowest)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = source,
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(scheme.primary),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MonoBold.copy(color = scheme.primary),
            maxLines = 1,
        )
    }
}

/** The margin on either side of a screen, which follows the width of the window. */
val PageMargin: Dp
    @Composable get() = LocalAgeMasterMetrics.current.pageMargin

/** Screen title, with the subtitle under it and any round actions on the right. */
@Composable
fun PageHeader(
    title: String,
    subtitle: String,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
    }
}

/** The round header actions: share, reset, add, back. 44dp, the OEM touch minimum. */
@Composable
fun CircleAction(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    tint: Color,
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
    borderColor: Color? = null,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .pressFeedback(source)
            .size(size)
            .clip(CircleShape)
            .background(containerColor)
            .then(
                if (borderColor != null) {
                    Modifier.border(1.dp, borderColor, CircleShape)
                } else {
                    Modifier
                },
            )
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
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** A squircle icon well, the leading element of every inset row. */
@Composable
fun IconWell(
    icon: ImageVector,
    containerColor: Color,
    tint: Color,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    shape: Shape = WellShape,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** The uppercase section heading above a grouped card. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 0.8.sp,
        modifier = modifier.padding(start = 4.dp),
    )
}

/** White elevated focus block: the canvas tone separates it from the page, not a border. */
@Composable
fun InsetCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = HeroShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.05f),
                spotColor = Color.Black.copy(alpha = 0.06f),
            )
            .clip(HeroShape)
            .background(scheme.surfaceContainerLowest),
        content = content,
    )
}

/** The 1dp tonal divider between rows of an inset card. */
@Composable
fun HairlineDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(LocalAgeMasterPalette.current.hairline),
    )
}

/** One row of an inset card: icon well, title and subtitle, and a trailing action. */
@Composable
fun InsetRow(
    leading: @Composable () -> Unit,
    title: String,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    val source = remember { MutableInteractionSource() }
    val rowModifier = Modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.pressFeedback(source) else Modifier)
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = source,
                    indication = LocalIndication.current,
                    role = Role.Button,
                    onClick = onClick,
                )
            } else {
                Modifier
            },
        )
        .padding(horizontal = 16.dp, vertical = 14.dp)

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        leading()
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        trailing?.invoke()
    }
}

/** The filled pill button the design uses for "Add First Profile" and "Select". */
@Composable
fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    // Light accents carry white text, so the gradient runs between the two dark containers;
    // dark accents carry dark text, so it lightens instead and keeps the contrast.
    val end = if (scheme.primary.luminance() > 0.5f) {
        lerp(scheme.primary, Color.White, 0.16f)
    } else {
        scheme.primaryContainer
    }
    Row(
        modifier = modifier
            .pressFeedback(source)
            .heightIn(min = 52.dp)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = scheme.primary.copy(alpha = 0.30f),
                spotColor = scheme.primary.copy(alpha = 0.30f),
            )
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(scheme.primary, end)))
            .clickable(
                interactionSource = source,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = scheme.onPrimary,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = scheme.onPrimary,
        )
    }
}

/** A quiet text action, as "View All" and "Cancel". */
@Composable
fun TextAction(
    text: String,
    modifier: Modifier = Modifier,
    trailingIcon: ImageVector? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** Small rounded label such as "26th Year", "v1.0" or a relation. */
@Composable
fun TagPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val metrics = LocalAgeMasterMetrics.current
    // heightIn, not height: the pill must be able to grow with the phone's font size, or a
    // larger system font clips the label. The vertical padding keeps it balanced either way.
    Box(
        modifier = modifier
            .heightIn(min = 24.dp)
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = metrics.pillPaddingH, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The design system's custom switch: a 48×28 pill with a 24dp thumb that springs across. */
@Composable
fun AgeMasterSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "switchThumb",
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) scheme.primary else scheme.surfaceContainerHigh,
        label = "switchTrack",
    )
    Box(
        modifier = modifier
            .size(48.dp, 44.dp)
            .clickable(role = Role.Switch) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp, 28.dp)
                .clip(CircleShape)
                .background(trackColor)
                .padding(2.dp),
        ) {
            Box(
                Modifier
                    .offset(x = thumbOffset)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(scheme.surfaceContainerLowest),
            )
        }
    }
}

/** The search field every list screen opens with: a floating pill, 48dp tall. */
@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .shadow(
                elevation = 3.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.05f),
                spotColor = Color.Black.copy(alpha = 0.06f),
            )
            .clip(CircleShape)
            .background(scheme.surfaceContainerLowest)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = scheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 12.dp),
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
        if (value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { onValueChange("") },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear search",
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            Spacer(Modifier.size(12.dp))
        }
    }
}

/** A bordered white tile: icon and label on top, the number underneath. */
@Composable
fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(CardShape)
            .background(scheme.surfaceContainerLowest)
            .border(1.dp, LocalAgeMasterPalette.current.hairline, CardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = scheme.onSurface,
        )
    }
}

/** The accent picker: four colour cards in two rows, the chosen one ringed and ticked. */
@Composable
fun AccentPicker(
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ACCENT_THEMES.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pair.forEach { accent ->
                    val isSelected = accent == selected
                    val ring by animateColorAsState(
                        targetValue = if (isSelected) scheme.primary else Color.Transparent,
                        label = "accentRing",
                    )
                    val source = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .pressFeedback(source)
                            .clip(CardShape)
                            .background(
                                if (isSelected) palette.primaryTint else scheme.surfaceContainerLow,
                            )
                            .border(2.dp, ring, CardShape)
                            .clickable(
                                interactionSource = source,
                                indication = LocalIndication.current,
                                role = Role.RadioButton,
                            ) { onSelected(accent) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(swatchOf(accent)),
                        )
                        Text(
                            text = accent,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) scheme.onSurface else scheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = scheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun swatchOf(accent: String): Color = when (accent) {
    "Indigo" -> IndigoSwatch
    "Emerald" -> EmeraldSwatch
    "Sunset" -> SunsetSwatch
    else -> CobaltSwatch
}

/** One tab of the bottom bar. */
data class BottomTab(val route: String, val label: String, val icon: ImageVector)

/** The bottom tab bar: a floating glass pill above the content, the active tab on the accent. */
@Composable
fun AgeMasterBottomBar(
    tabs: List<BottomTab>,
    currentRoute: String?,
    onSelect: (String) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp)
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 768.dp)
                .heightIn(min = LocalAgeMasterMetrics.current.bottomBarHeight)
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(28.dp),
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.14f),
                    spotColor = Color.Black.copy(alpha = 0.18f),
                )
                .clip(RoundedCornerShape(28.dp))
                .background(palette.glass)
                .border(1.dp, palette.specular, RoundedCornerShape(28.dp))
                .padding(vertical = 6.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                val isSelected = tab.route == currentRoute
                val itemTint by animateColorAsState(
                    targetValue = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant,
                    label = "tabTint",
                )
                val pillColor by animateColorAsState(
                    targetValue = if (isSelected) scheme.primary else Color.Transparent,
                    label = "tabPill",
                )
                val source = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        // Wrap the tab's own content instead of filling: the bar sits in the
                        // Scaffold's bottom slot, whose max height is the whole screen, so
                        // fillMaxHeight here stretched the bar over the entire display.
                        .pressFeedback(source)
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 3.dp)
                        .clickable(
                            interactionSource = source,
                            indication = LocalIndication.current,
                            role = Role.Button,
                        ) { onSelect(tab.route) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    // Concentric with the 28dp bar: 6dp of padding leaves a 20dp inner pill.
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(pillColor),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = itemTint,
                            modifier = Modifier.size(21.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = itemTint,
                        )
                    }
                }
            }
        }
    }
}

/** A label/value readout inside a result card, the value in tabular mono. */
@Composable
fun MonoReadout(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MonoMd,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * A plain-language note when the inputs or the state need attention, with a one-tap way out.
 * One pattern for every such condition: the reversed dates, the zero offset, the birth date
 * after the reference date all look and read the same way.
 */
@Composable
fun NoticeCard(
    text: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    InsetCard(modifier = modifier) {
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

/** A numeric stepper: a circle to take one off, the count, a circle to add one. */
@Composable
fun NumberStepper(
    value: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val suffix = if (label != null) " $label" else ""
        CircleAction(
            icon = Icons.Default.Remove,
            contentDescription = "Decrease$suffix",
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            size = 44.dp,
            iconSize = 18.dp,
            onClick = onDecrease,
        )
        Text(
            text = value.toString(),
            style = MonoMd,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(36.dp),
            textAlign = TextAlign.Center,
        )
        CircleAction(
            icon = Icons.Default.Add,
            contentDescription = "Increase$suffix",
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            tint = MaterialTheme.colorScheme.primary,
            size = 44.dp,
            iconSize = 18.dp,
            onClick = onIncrease,
        )
    }
}


/** The gradient app mark the updated design puts at the left of every screen header. */
@Composable
fun AppBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 24.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CardShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        // A short step towards the accent keeps the mark purple in both schemes;
                        // in dark mode the accent itself is pale and would wash the glyph out.
                        lerp(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.primary,
                            0.4f,
                        ),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** The age ring and hourglass mark, as the reference shows it in every header. */
@Composable
fun AppMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    shape: Shape = RoundedCornerShape(12.dp),
) {
    Image(
        painter = painterResource(R.drawable.agemaster_mark),
        contentDescription = "AgeMaster",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(shape),
    )
}

/** A screen header with the app mark: the mark, title and subtitle, any round actions on the right. */
@Composable
fun BadgePageHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    badgeSize: Dp = 40.dp,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val palette = LocalAgeMasterPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AppMark(size = badgeSize)
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
    }
}

/** The luminous gradient panel: the hero exact-age card, the empty state, the about card. */
@Composable
fun HeroSurfaceCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = CardShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.06f),
                spotColor = Color.Black.copy(alpha = 0.08f),
            )
            .clip(CardShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        scheme.surfaceContainerLowest,
                        palette.heroSurface,
                        palette.heroSurfaceEnd,
                    ),
                ),
            ),
        content = content,
    )
}

/** A section's heading: a short primary bar, the title, and any pill or action on the right. */
@Composable
fun SectionHeading(
    title: String,
    modifier: Modifier = Modifier,
    pillText: String? = null,
    pillContainerColor: Color? = null,
    pillContentColor: Color? = null,
    actionText: String? = null,
    actionIcon: ImageVector? = null,
    onAction: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier
                    .size(width = 4.dp, height = 16.dp)
                    .clip(CircleShape)
                    .background(scheme.primary),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            pillText?.let {
                TagPill(
                    text = it,
                    containerColor = pillContainerColor ?: palette.primaryTint,
                    contentColor = pillContentColor ?: scheme.primary,
                )
            }
            if (actionText != null && onAction != null) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onAction)
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = actionText,
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.primary,
                    )
                    if (actionIcon != null) {
                        Icon(
                            imageVector = actionIcon,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

/** One statistic: its mark in the accent, the label, and the value in the design's figure face. */
@Composable
fun CompactStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAgeMasterPalette.current
    val metrics = LocalAgeMasterMetrics.current
    Row(
        modifier = modifier
            .heightIn(min = 68.dp)
            .shadow(
                elevation = 4.dp,
                shape = HeroShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.05f),
                spotColor = Color.Black.copy(alpha = 0.06f),
            )
            .clip(HeroShape)
            .background(
                Brush.linearGradient(
                    listOf(scheme.surfaceContainerLowest, palette.heroSurfaceEnd),
                ),
            )
            .padding(horizontal = metrics.cardPaddingH, vertical = metrics.cardPaddingV),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(palette.primaryTint),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(19.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text(
                text = label,
                style = Micro,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = FigValue,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** A quick tool on its own pastel: the icon and the label, no card, no chevron. */
@Composable
fun PastelToolTile(
    icon: ImageVector,
    label: String,
    background: Color,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .heightIn(min = 78.dp)
            .clip(CardShape)
            .background(background)
            .border(1.dp, LocalAgeMasterPalette.current.hairline, CardShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = Caption,
            color = scheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

/** A white pill with a hairline, the quick-start hints of the empty state. */
@Composable
fun PillButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val metrics = LocalAgeMasterMetrics.current
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(CircleShape)
            .background(scheme.surfaceContainerLowest)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = metrics.pillPaddingH + 6.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}


private fun luminanceOf(color: Color): Double {
    fun linear(value: Float): Double {
        val channel = value.toDouble()
        return if (channel <= 0.03928) {
            channel / 12.92
        } else {
            Math.pow((channel + 0.055) / 1.055, 2.4)
        }
    }
    return 0.2126 * linear(color.red) + 0.7152 * linear(color.green) + 0.0722 * linear(color.blue)
}

/**
 * Whichever of the scheme's text colours reads best on [background]. Picking one fixed pair
 * assumes a single scheme; this measures the contrast, so a filled panel never comes out with
 * its text sinking into it, in any accent or appearance.
 */
fun onColorFor(background: Color, scheme: ColorScheme): Color {
    fun contrast(color: Color): Double {
        val backgroundLum = luminanceOf(background)
        val colorLum = luminanceOf(color)
        return (maxOf(backgroundLum, colorLum) + 0.05) / (minOf(backgroundLum, colorLum) + 0.05)
    }
    return listOf(
        scheme.onPrimaryContainer,
        scheme.onSurface,
        scheme.onPrimary,
    ).maxBy { contrast(it) }
}
