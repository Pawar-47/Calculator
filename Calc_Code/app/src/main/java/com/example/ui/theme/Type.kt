package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * The Alabaster Editorial pair: a high-contrast transitional serif (Lora) for editorial branding
 * and primary numerals, and a clean grotesque sans (Inter) for micro-labels and uppercase
 * headers. Both are variable fonts, so a weight is an axis setting rather than a second file.
 */
@OptIn(ExperimentalTextApi::class)
private fun variableFont(resId: Int, weight: Int): Font = Font(
    resId = resId,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

/** Editorial serif: app title, hero numerals, metric values. */
val Lora = FontFamily(
    variableFont(R.font.lora_variable, 400),
    variableFont(R.font.lora_variable, 500),
    variableFont(R.font.lora_variable, 600),
)

/** Grotesque sans: unit labels, section headers, pills, navigation. */
val Inter = FontFamily(
    variableFont(R.font.inter_variable, 400),
    variableFont(R.font.inter_variable, 500),
    variableFont(R.font.inter_variable, 600),
)

// ---- Named roles from the spec, used directly by the screens. ----

/** `AgeMaster` — serif Medium 24, tight. */
val AppTitle = TextStyle(
    fontFamily = Lora,
    fontWeight = FontWeight.Medium,
    fontSize = 24.sp,
    lineHeight = 30.sp,
    letterSpacing = (-0.3).sp,
)

/** `25` — serif Regular 84, tight, tabular. */
val HeroYears = TextStyle(
    fontFamily = Lora,
    fontWeight = FontWeight.Normal,
    fontSize = 84.sp,
    lineHeight = 88.sp,
    letterSpacing = (-2).sp,
    fontFeatureSettings = "tnum",
)

/** `11`, `21` — serif Regular 42, tabular. */
val HeroSub = TextStyle(
    fontFamily = Lora,
    fontWeight = FontWeight.Normal,
    fontSize = 42.sp,
    lineHeight = 46.sp,
    letterSpacing = (-1).sp,
    fontFeatureSettings = "tnum",
)

/** `YEARS`, `MO`, `DAYS` — sans Medium 11, tracked, caps. */
val HeroUnit = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Medium,
    fontSize = 11.sp,
    lineHeight = 14.sp,
    letterSpacing = 1.2.sp,
)

/** `9,486`, `227,664` — serif Medium 22, tabular. */
val MetricValue = TextStyle(
    fontFamily = Lora,
    fontWeight = FontWeight.Medium,
    fontSize = 22.sp,
    lineHeight = 26.sp,
    letterSpacing = (-0.3).sp,
    fontFeatureSettings = "tnum",
)

/** `LIFETIME METRICS` — sans SemiBold 10, tracked 1.4, caps. */
val SectionHeader = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.SemiBold,
    fontSize = 10.sp,
    lineHeight = 14.sp,
    letterSpacing = 1.4.sp,
)

/** `NEXT ORBIT IN 10 DAYS · JAN 1, 2027` — sans SemiBold 11, tracked 0.8, caps. */
val OrbitPill = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.SemiBold,
    fontSize = 11.sp,
    lineHeight = 15.sp,
    letterSpacing = 0.8.sp,
)

/** `25.97` on the ruler — sans SemiBold 12, tabular. */
val TimelineValue = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp,
    lineHeight = 15.sp,
    fontFeatureSettings = "tnum",
)

/** `Capricorn` — sans SemiBold 12. */
val SignatureValue = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp,
    lineHeight = 16.sp,
)

/** `Zodiac` — sans Regular 10, tracked 0.2. */
val SignatureLabel = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 10.sp,
    lineHeight = 13.sp,
    letterSpacing = 0.2.sp,
)

/** Bottom nav labels — sans Medium 10, tracked 0.2. */
val NavLabel = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Medium,
    fontSize = 10.sp,
    lineHeight = 13.sp,
    letterSpacing = 0.2.sp,
)

/** Axis labels under the ruler — sans Medium 10, tabular. */
val AxisLabel = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Medium,
    fontSize = 10.sp,
    lineHeight = 13.sp,
    fontFeatureSettings = "tnum",
)

// ---- Compatibility aliases. Existing screens read these; they now speak Alabaster. ----

/** Dates and counters: Inter with tabular figures, not a typewriter mono. */
val MonoMd = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Medium,
    fontSize = 13.sp,
    lineHeight = 18.sp,
    letterSpacing = 0.1.sp,
    fontFeatureSettings = "tnum",
)

val MonoBold = MonoMd.copy(fontWeight = FontWeight.SemiBold)
val MonoScreen = MonoMd.copy(fontSize = 15.sp, lineHeight = 20.sp)
val MonoSm = MonoMd.copy(fontSize = 11.sp, lineHeight = 15.sp)

/** Material roles, retuned onto the serif/sans pair. */
val Typography = Typography(
    // Hero figures: serif Medium, tabular, tight.
    displayLarge = TextStyle(
        fontFamily = Lora,
        fontWeight = FontWeight.Medium,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.8).sp,
        fontFeatureSettings = "tnum",
    ),
    displayMedium = TextStyle(
        fontFamily = Lora,
        fontWeight = FontWeight.Medium,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.6).sp,
        fontFeatureSettings = "tnum",
    ),
    displaySmall = TextStyle(
        fontFamily = Lora,
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = "tnum",
    ),
    // Screen titles: serif Medium, editorial.
    headlineLarge = TextStyle(
        fontFamily = Lora,
        fontWeight = FontWeight.Medium,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = Lora,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum",
    ),
    headlineSmall = TextStyle(
        fontFamily = Lora,
        fontWeight = FontWeight.Medium,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 21.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 17.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.1.sp,
    ),
    // Section headers: 10 semibold, tracked, uppercase — the spec's labelMedium.
    labelMedium = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.4.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp,
    ),
)

/** Pills and chips: sans semibold, tracked, caps. */
val Caption = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.SemiBold,
    fontSize = 11.sp,
    lineHeight = 14.sp,
    letterSpacing = 0.4.sp,
)

/** Small captions (`Total Days`, `Self`, `Zodiac`). */
val Micro = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Medium,
    fontSize = 10.sp,
    lineHeight = 13.sp,
    letterSpacing = 0.2.sp,
)

/** Card headline numbers: serif Medium, tabular, never jitter. */
val FigValue = TextStyle(
    fontFamily = Lora,
    fontWeight = FontWeight.Medium,
    fontSize = 18.sp,
    lineHeight = 23.sp,
    letterSpacing = (-0.2).sp,
    fontFeatureSettings = "tnum",
)

/** Body text with tabular numerals, for live counters and ages in running text. */
val Tabular: TextStyle = TextStyle(fontFeatureSettings = "tnum")
