package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The accents Settings offers, in the order the picker shows them. */
val ACCENT_THEMES = listOf("Cobalt", "Indigo", "Emerald", "Sunset")

/**
 * Colours only the design system names: the faint tint behind icon wells, the avatar and count
 * pills, and the pastel families the cards use. Material's scheme has no token for them.
 */
data class AgeMasterPalette(
    val primaryTint: Color,
    val iconWell: Color,
    val onIconWell: Color,
    val hairline: Color,
    val heroSurface: Color,
    val heroSurfaceEnd: Color,
    val onHeroSurface: Color,
    val roseTint: Color,
    val onRoseTint: Color,
    val mintTint: Color,
    val onMintTint: Color,
    val amberTint: Color,
    val onAmberTint: Color,
    val skyTint: Color,
    val onSkyTint: Color,
    val violetTint: Color,
    val onVioletTint: Color,
    /** The translucent chrome of floating tab bars and sheets: 72% surface in either theme. */
    val glass: Color,
    /** The 1px specular inner edge of glass chrome. */
    val specular: Color,
)

/**
 * The spacing a window gets, from the same breakpoints the platform's window size classes use
 * (compact width under 600dp, medium 600-839dp, expanded 840dp and wider). The dimens mirror
 * these in res/values-sw320dp..sw840dp for anything that asks the resource system instead.
 */
data class AgeMasterMetrics(
    val pageMargin: Dp,
    val cardPaddingH: Dp,
    val cardPaddingV: Dp,
    val gridGap: Dp,
    val pillPaddingH: Dp,
    val dateCardHeight: Dp,
    val bottomBarHeight: Dp,
    val contentMaxWidth: Dp,
    val wide: Boolean,
)

val LocalAgeMasterMetrics = staticCompositionLocalOf {
    AgeMasterMetrics(
        pageMargin = 20.dp,
        cardPaddingH = 12.dp,
        cardPaddingV = 8.dp,
        gridGap = 8.dp,
        pillPaddingH = 10.dp,
        dateCardHeight = 46.dp,
        bottomBarHeight = 60.dp,
        contentMaxWidth = 600.dp,
        wide = false,
    )
}

private fun metricsFor(width: Int): AgeMasterMetrics = when {
    // Edge-safe margins never go under 20dp, so rounded display corners never clip a label.
    width < 360 -> AgeMasterMetrics(20.dp, 10.dp, 8.dp, 6.dp, 8.dp, 48.dp, 56.dp, 520.dp, wide = false)
    width < 480 -> AgeMasterMetrics(20.dp, 12.dp, 8.dp, 8.dp, 10.dp, 48.dp, 60.dp, 600.dp, wide = false)
    width < 600 -> AgeMasterMetrics(24.dp, 14.dp, 10.dp, 10.dp, 10.dp, 52.dp, 64.dp, 640.dp, wide = false)
    // Master-detail starts at the 768dp tablet/foldable breakpoint.
    width < 768 -> AgeMasterMetrics(24.dp, 16.dp, 12.dp, 12.dp, 12.dp, 52.dp, 64.dp, 720.dp, wide = false)
    width < 1200 -> AgeMasterMetrics(24.dp, 16.dp, 12.dp, 12.dp, 12.dp, 52.dp, 64.dp, 1024.dp, wide = true)
    else -> AgeMasterMetrics(32.dp, 16.dp, 12.dp, 12.dp, 12.dp, 52.dp, 64.dp, 1120.dp, wide = true)
}

val LocalAgeMasterPalette = staticCompositionLocalOf {
    AgeMasterPalette(
        primaryTint = LightPrimaryTint,
        iconWell = LightPrimaryContainer.copy(alpha = 0.16f),
        onIconWell = LightPrimary,
        hairline = LightOutlineVariant,
        heroSurface = LightHeroSurface,
        heroSurfaceEnd = LightHeroSurfaceEnd,
        onHeroSurface = LightOnHeroSurface,
        roseTint = LightRoseTint,
        onRoseTint = LightOnRoseTint,
        mintTint = LightMintTint,
        onMintTint = LightOnMintTint,
        amberTint = LightAmberTint,
        onAmberTint = LightOnAmberTint,
        skyTint = LightSkyTint,
        onSkyTint = LightOnSkyTint,
        violetTint = LightVioletTint,
        onVioletTint = LightOnVioletTint,
        glass = Color(0xB8FFFFFF),
        specular = Color(0x99FFFFFF),
    )
}

private fun cobaltLight() = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainerLow,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
)

private fun cobaltDark() = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainerLow,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
)

private fun indigoLight() = cobaltLight().copy(
    primary = IndigoLightPrimary,
    primaryContainer = IndigoLightPrimaryContainer,
    onPrimaryContainer = IndigoLightOnPrimaryContainer,
)

private fun indigoDark() = cobaltDark().copy(
    primary = IndigoDarkPrimary,
    onPrimary = IndigoDarkOnPrimary,
    primaryContainer = IndigoDarkPrimaryContainer,
    onPrimaryContainer = IndigoDarkOnPrimaryContainer,
)

private fun emeraldLight() = cobaltLight().copy(
    primary = EmeraldLightPrimary,
    primaryContainer = EmeraldLightPrimaryContainer,
    onPrimaryContainer = EmeraldLightOnPrimaryContainer,
)

private fun emeraldDark() = cobaltDark().copy(
    primary = EmeraldDarkPrimary,
    onPrimary = EmeraldDarkOnPrimary,
    primaryContainer = EmeraldDarkPrimaryContainer,
    onPrimaryContainer = EmeraldDarkOnPrimaryContainer,
)

private fun sunsetLight() = cobaltLight().copy(
    primary = SunsetLightPrimary,
    primaryContainer = SunsetLightPrimaryContainer,
    onPrimaryContainer = SunsetLightOnPrimaryContainer,
)

private fun sunsetDark() = cobaltDark().copy(
    primary = SunsetDarkPrimary,
    onPrimary = SunsetDarkOnPrimary,
    primaryContainer = SunsetDarkPrimaryContainer,
    onPrimaryContainer = SunsetDarkOnPrimaryContainer,
)

private fun schemeFor(darkTheme: Boolean, accentTheme: String): ColorScheme = when (accentTheme) {
    "Indigo" -> if (darkTheme) indigoDark() else indigoLight()
    "Emerald" -> if (darkTheme) emeraldDark() else emeraldLight()
    "Sunset" -> if (darkTheme) sunsetDark() else sunsetLight()
    else -> if (darkTheme) cobaltDark() else cobaltLight()
}

private fun paletteFor(scheme: ColorScheme, darkTheme: Boolean) = AgeMasterPalette(
    primaryTint = if (darkTheme) scheme.onPrimary.copy(alpha = 0.10f) else LightPrimaryTint,
    iconWell = if (darkTheme) {
        scheme.onPrimary.copy(alpha = 0.12f)
    } else {
        scheme.primaryContainer.copy(alpha = 0.16f)
    },
    onIconWell = scheme.primary,
    hairline = scheme.outlineVariant,
    heroSurface = if (darkTheme) DarkHeroSurface else LightHeroSurface,
    heroSurfaceEnd = if (darkTheme) DarkHeroSurfaceEnd else LightHeroSurfaceEnd,
    onHeroSurface = if (darkTheme) DarkOnHeroSurface else LightOnHeroSurface,
    roseTint = if (darkTheme) DarkRoseTint else LightRoseTint,
    onRoseTint = if (darkTheme) DarkOnRoseTint else LightOnRoseTint,
    mintTint = if (darkTheme) DarkMintTint else LightMintTint,
    onMintTint = if (darkTheme) DarkOnMintTint else LightOnMintTint,
    amberTint = if (darkTheme) DarkAmberTint else LightAmberTint,
    onAmberTint = if (darkTheme) DarkOnAmberTint else LightOnAmberTint,
    skyTint = if (darkTheme) DarkSkyTint else LightSkyTint,
    onSkyTint = if (darkTheme) DarkOnSkyTint else LightOnSkyTint,
    violetTint = if (darkTheme) DarkVioletTint else LightVioletTint,
    onVioletTint = if (darkTheme) DarkOnVioletTint else LightOnVioletTint,
    glass = if (darkTheme) Color(0xB81C1C1E) else Color(0xB8FFFFFF),
    specular = if (darkTheme) Color(0x2EFFFFFF) else Color(0x99FFFFFF),
)

@Composable
fun AgeMasterTheme(
    darkTheme: Boolean = false,
    accentTheme: String = "Cobalt",
    content: @Composable () -> Unit,
) {
    val scheme = schemeFor(darkTheme, accentTheme)
    val width = LocalConfiguration.current.screenWidthDp
    val metrics = remember(width) { metricsFor(width) }
    CompositionLocalProvider(
        LocalAgeMasterPalette provides paletteFor(scheme, darkTheme),
        LocalAgeMasterMetrics provides metrics,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography,
            content = content,
        )
    }
}
