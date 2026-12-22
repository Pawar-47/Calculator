package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// AgeMaster — Alabaster Editorial design system.
// Warm alabaster horological editorial: flat porcelain surfaces, crisp 1dp hairline rules,
// muted copper/terracotta accents, high-contrast editorial serif numerals and clean
// grotesque sans labels. Surfaces carry the content by tone; hairlines divide, never box.

// ---- Light (Alabaster) tokens, straight from the spec. ----
val BackgroundAlabaster = Color(0xFFFAF7F2)
val SurfacePillTint = Color(0xFFEFE6DC)
val SurfaceNavGlass = Color(0xF2F4F1EC.toInt()) // #F4F1EC at 92% alpha
val InkPrimary = Color(0xFF1C1B1A)
val InkSecondary = Color(0xFF5C5650)
val InkMuted = Color(0xFF8A837C)
val AccentTerracotta = Color(0xFFC85A32)
val AccentCopperArc = Color(0xFFB8866B)
val HairlineRule = Color(0xFFE3DCD2)
val ShadowSoft = Color(0xFF1A1816)
val HairlineWarm = Color(0xFFE5D7C8) // pill border
val NavBorder = Color(0xFFE8E2DA) // nav pill border
val MinorTickWarm = Color(0xFFC8BFB5) // minor ruler ticks
val CardAlabaster = Color(0xFFFFFFFF) // the one elevated tone: interactive wells

// Dark ("Obsidian") counterparts, warm-inked rather than blue-grey.
val DarkBackgroundAlabaster = Color(0xFF141210)
val DarkSurfacePillTint = Color(0xFF2E2925)
val DarkNavGlass = Color(0xF2201E1B.toInt()) // warm dark glass at 92% alpha
val DarkInkPrimary = Color(0xFFF2EDE6)
val DarkInkSecondary = Color(0xFFB4ACA2)
val DarkInkMuted = Color(0xFF857D74)
val DarkAccentTerracotta = Color(0xFFD9703F)
val DarkAccentCopperArc = Color(0xFFC99B7E)
val DarkHairlineRule = Color(0xFF3A342E)
val DarkHairlineWarm = Color(0xFF463B30)
val DarkNavBorder = Color(0xFF463F37)
val DarkMinorTickWarm = Color(0xFF57504A)
val DarkCardAlabaster = Color(0xFF1E1B18)

// Error stays legible on porcelain and obsidian alike.
val LightError = Color(0xFFB3261E)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFF9DEDC)
val LightOnErrorContainer = Color(0xFF8C1D18)
val DarkError = Color(0xFFF2B8B5)
val DarkOnError = Color(0xFF601410)
val DarkErrorContainer = Color(0xFF8C1D18)
val DarkOnErrorContainer = Color(0xFFF9DEDC)

// ---- The accent family Settings swaps: four hue-separated editorial accents that all sit
// ---- honestly on porcelain and obsidian. Stored values stay stable ("Cobalt", …) so saved
// ---- preferences keep working; each key now renders its crafted hue.
val TerracottaLight = Color(0xFFC85A32) // burnt orange — the design's own accent
val TerracottaDark = Color(0xFFD9703F)
val OchreLight = Color(0xFFA07315) // manuscript gold
val OchreDark = Color(0xFFD2A63F)
val VerdigrisLight = Color(0xFF2E6F5E) // patina green
val VerdigrisDark = Color(0xFF5EA892)
val PrussianLight = Color(0xFF3D5E8C) // deep drafting blue
val PrussianDark = Color(0xFF82A5CC)

// Swatches the AccentPicker draws, in the order it shows them.
val TerracottaSwatch = TerracottaLight
val OchreSwatch = OchreLight
val VerdigrisSwatch = VerdigrisLight
val PrussianSwatch = PrussianLight
