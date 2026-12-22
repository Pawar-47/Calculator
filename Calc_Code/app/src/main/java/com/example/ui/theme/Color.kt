package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// AgeMaster — warm ivory editorial design system.
// Warm ivory page, warm-white cards, thin beige dividers, a restrained burnt-copper accent,
// near-black warm charcoal text, serif numerals. Tokens live here; nothing scatters raw hexes.

// ---- Light tokens, from the design contract. ----
val BackgroundIvory = Color(0xFFFBF6F0)
val SurfaceWarmWhite = Color(0xFFFFF9F4)
val SurfaceAlt = Color(0xFFF7EEE7)
val TextPrimary = Color(0xFF211A17)
val TextSecondary = Color(0xFF66554D)
val TextMuted = Color(0xFF8A766C)
val Copper = Color(0xFFB85C2B)
val CopperDeep = Color(0xFFA84920)
val CopperLight = Color(0xFFE9B99D)
val DividerWarm = Color(0xFFE5CFC0)
val ShadowWarm = Color(0xFF2A170D)
// A very pale copper wash for icon circles and the selected nav capsule.
val CopperWash = Color(0xFFF6E7DA)
val PeachCapsule = Color(0xFFF8E7DB)

// ---- Dark counterparts: deep warm graphite, never a plain inversion. ----
val DarkBackgroundIvory = Color(0xFF171310)
val DarkSurfaceWarmWhite = Color(0xFF211B17)
val DarkSurfaceAlt = Color(0xFF2A221C)
val DarkTextPrimary = Color(0xFFF3EAE3)
val DarkTextSecondary = Color(0xFFBBA79B)
val DarkTextMuted = Color(0xFF8E7A6D)
val DarkCopper = Color(0xFFD08154)
val DarkCopperDeep = Color(0xFFE5A374)
val DarkCopperLight = Color(0xFF4A3628)
val DarkDividerWarm = Color(0xFF3B2F26)
val DarkCopperWash = Color(0xFF2F241D)
val DarkPeachCapsule = Color(0xFF3A2A20)

// Error stays legible on ivory and graphite alike.
val LightError = Color(0xFFB3261E)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFF9DEDC)
val LightOnErrorContainer = Color(0xFF8C1D18)
val DarkError = Color(0xFFF2B8B5)
val DarkOnError = Color(0xFF601410)
val DarkErrorContainer = Color(0xFF8C1D18)
val DarkOnErrorContainer = Color(0xFFF9DEDC)

// ---- The accent family Settings swaps: four hue-separated editorial accents on ivory. ----
// Stored values stay stable ("Cobalt", …) so saved preferences keep working; each key now
// renders its crafted hue.
val TerracottaLight = Color(0xFFB85C2B)
val TerracottaDark = Color(0xFFD08154)
val OchreLight = Color(0xFF9A6D14)
val OchreDark = Color(0xFFD2A63F)
val VerdigrisLight = Color(0xFF2E6F5E)
val VerdigrisDark = Color(0xFF5EA892)
val PrussianLight = Color(0xFF3D5E8C)
val PrussianDark = Color(0xFF82A5CC)

// Swatches the AccentPicker draws, in the order it shows them.
val TerracottaSwatch = TerracottaLight
val OchreSwatch = OchreLight
val VerdigrisSwatch = VerdigrisLight
val PrussianSwatch = PrussianLight
