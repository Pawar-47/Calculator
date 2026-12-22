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

/**
 * The accents Settings offers. The stored values are the ones first shipped ("Cobalt", …), kept so
 * saved preferences keep working; each now renders its warm-editorial hue on the same porcelain.
 */
val ACCENT_THEMES = listOf("Cobalt", "Indigo", "Emerald", "Sunset")

private fun accentLight(stored: String): Color = when (stored) {
    "Indigo" -> OchreLight
    "Emerald" -> VerdigrisLight
    "Sunset" -> PrussianLight
    else -> TerracottaLight // "Cobalt" and anything unknown: the default Terracotta.
}

private fun accentDark(stored: String): Color = when (stored) {
    "Indigo" -> OchreDark
    "Emerald" -> VerdigrisDark
    "Sunset" -> PrussianDark
    else -> TerracottaDark
}

/**
 * Colours only the design system names: the porcelain pill tint behind chips and icon wells,
 * the hairline rules, the glass of floating chrome, and the inks. Material's scheme has no
 * token for them.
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
    /** The translucent chrome of floating tab bars and sheets: 92% warm surface in either theme. */
    val glass: Color,
    /** The 1dp border edge of glass chrome. */
    val specular: Color,
    // Alabaster Editorial tokens.
    val accent: Color,
    val accentCopper: Color,
    val pillTint: Color,
    val navBorder: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    /** The minor ruler tick tone and the page canvas (for punching holes behind markers). */
    val minorTick: Color,
    val canvas: Color,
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
    alabasterPalette(darkTheme = false, accent = TerracottaLight)
}

private fun alabasterScheme(darkTheme: Boolean, accent: Color) = if (darkTheme) {
    darkColorScheme(
        primary = accent,
        onPrimary = Color(0xFF1A120C),
        primaryContainer = DarkSurfacePillTint,
        onPrimaryContainer = DarkInkPrimary,
        secondary = DarkInkSecondary,
        onSecondary = DarkBackgroundAlabaster,
        secondaryContainer = DarkSurfacePillTint,
        onSecondaryContainer = DarkInkSecondary,
        tertiary = DarkAccentCopperArc,
        onTertiary = DarkBackgroundAlabaster,
        tertiaryContainer = DarkSurfacePillTint,
        onTertiaryContainer = DarkInkSecondary,
        error = DarkError,
        onError = DarkOnError,
        errorContainer = DarkErrorContainer,
        onErrorContainer = DarkOnErrorContainer,
        background = DarkBackgroundAlabaster,
        onBackground = DarkInkPrimary,
        surface = DarkBackgroundAlabaster,
        onSurface = DarkInkPrimary,
        surfaceVariant = DarkSurfacePillTint,
        onSurfaceVariant = DarkInkSecondary,
        surfaceContainerLowest = DarkCardAlabaster,
        surfaceContainerLow = Color(0xFF242019),
        surfaceContainer = DarkSurfacePillTint,
        surfaceContainerHigh = Color(0xFF3A332C),
        surfaceContainerHighest = Color(0xFF3A332C),
        outline = DarkInkMuted,
        outlineVariant = DarkHairlineRule,
        inverseSurface = DarkInkPrimary,
        inverseOnSurface = DarkBackgroundAlabaster,
        inversePrimary = DarkAccentTerracotta,
    )
} else {
    lightColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = SurfacePillTint,
        onPrimaryContainer = InkPrimary,
        secondary = InkSecondary,
        onSecondary = BackgroundAlabaster,
        secondaryContainer = SurfacePillTint,
        onSecondaryContainer = InkSecondary,
        tertiary = AccentCopperArc,
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFF4F1EC),
        onTertiaryContainer = InkSecondary,
        error = LightError,
        onError = LightOnError,
        errorContainer = LightErrorContainer,
        onErrorContainer = LightOnErrorContainer,
        background = BackgroundAlabaster,
        onBackground = InkPrimary,
        surface = BackgroundAlabaster,
        onSurface = InkPrimary,
        surfaceVariant = Color(0xFFF4F1EC),
        onSurfaceVariant = InkSecondary,
        surfaceContainerLowest = CardAlabaster,
        surfaceContainerLow = Color(0xFFF4F1EC),
        surfaceContainer = SurfacePillTint,
        surfaceContainerHigh = Color(0xFFEDE4D9),
        surfaceContainerHighest = Color(0xFFEDE4D9),
        outline = InkMuted,
        outlineVariant = HairlineRule,
        inverseSurface = InkPrimary,
        inverseOnSurface = BackgroundAlabaster,
        inversePrimary = TerracottaLight,
    )
}

private fun alabasterPalette(darkTheme: Boolean, accent: Color) = if (darkTheme) AgeMasterPalette(
    primaryTint = DarkSurfacePillTint,
    iconWell = Color(0xFF2A2521),
    onIconWell = DarkInkPrimary,
    hairline = DarkHairlineRule,
    heroSurface = DarkCardAlabaster,
    heroSurfaceEnd = DarkBackgroundAlabaster,
    onHeroSurface = DarkInkPrimary,
    roseTint = Color(0xFF2A2521),
    onRoseTint = DarkInkPrimary,
    mintTint = Color(0xFF2A2521),
    onMintTint = DarkInkPrimary,
    amberTint = DarkSurfacePillTint,
    onAmberTint = DarkInkPrimary,
    skyTint = Color(0xFF2A2521),
    onSkyTint = DarkInkPrimary,
    violetTint = Color(0xFF2A2521),
    onVioletTint = DarkInkPrimary,
    glass = DarkNavGlass,
    specular = DarkNavBorder,
    accent = accent,
    accentCopper = DarkAccentCopperArc,
    pillTint = DarkSurfacePillTint,
    navBorder = DarkNavBorder,
    inkPrimary = DarkInkPrimary,
    inkSecondary = DarkInkSecondary,
    inkMuted = DarkInkMuted,
    minorTick = DarkMinorTickWarm,
    canvas = DarkBackgroundAlabaster,
) else AgeMasterPalette(
    primaryTint = SurfacePillTint,
    iconWell = Color(0xFFF4F1EC),
    onIconWell = InkPrimary,
    hairline = HairlineRule,
    heroSurface = CardAlabaster,
    heroSurfaceEnd = BackgroundAlabaster,
    onHeroSurface = InkPrimary,
    roseTint = Color(0xFFF4F1EC),
    onRoseTint = InkPrimary,
    mintTint = Color(0xFFF4F1EC),
    onMintTint = InkPrimary,
    amberTint = SurfacePillTint,
    onAmberTint = InkPrimary,
    skyTint = Color(0xFFF4F1EC),
    onSkyTint = InkPrimary,
    violetTint = Color(0xFFF4F1EC),
    onVioletTint = InkPrimary,
    glass = SurfaceNavGlass,
    specular = NavBorder,
    accent = accent,
    accentCopper = AccentCopperArc,
    pillTint = SurfacePillTint,
    navBorder = NavBorder,
    inkPrimary = InkPrimary,
    inkSecondary = InkSecondary,
    inkMuted = InkMuted,
    minorTick = MinorTickWarm,
    canvas = BackgroundAlabaster,
)

private fun schemeFor(darkTheme: Boolean, accentTheme: String): ColorScheme =
    alabasterScheme(darkTheme, if (darkTheme) accentDark(accentTheme) else accentLight(accentTheme))

private fun paletteFor(scheme: ColorScheme, darkTheme: Boolean, accent: Color): AgeMasterPalette =
    alabasterPalette(darkTheme, accent)

@Composable
fun AgeMasterTheme(
    darkTheme: Boolean = false,
    accentTheme: String = "Cobalt",
    content: @Composable () -> Unit,
) {
    val accent = if (darkTheme) accentDark(accentTheme) else accentLight(accentTheme)
    val scheme = remember(darkTheme, accentTheme) { schemeFor(darkTheme, accentTheme) }
    val width = LocalConfiguration.current.screenWidthDp
    val metrics = remember(width) { metricsFor(width) }
    CompositionLocalProvider(
        LocalAgeMasterPalette provides paletteFor(scheme, darkTheme, accent),
        LocalAgeMasterMetrics provides metrics,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography,
            content = content,
        )
    }
}
