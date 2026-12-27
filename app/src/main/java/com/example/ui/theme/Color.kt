package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// JMHSS Editorial Navy & White Design System Palette
val NavyPrimary = Color(0xFF14243A)
val NavyDeep = Color(0xFF0E1B2E)
val SecondaryBlue = Color(0xFF315E91)
val SecondaryBlueSoft = Color(0xFFEAF0F7)
val OnSecondaryBlueContainer = Color(0xFF14243A)

val MainBackground = Color(0xFFF4F6FA)
val CardSurface = Color(0xFFFFFFFF)
val SubSurfaceLight = Color(0xFFF7F9FC)
val PrimaryText = Color(0xFF182230)
val SecondaryText = Color(0xFF56657A)
val BorderHairline = Color(0xFFDCE3EC)

val SuccessGreen = Color(0xFF1F7A52)
val SuccessContainerLight = Color(0xFFE7F4EE)
val WarningAmber = Color(0xFFB97B18)
val WarningContainerLight = Color(0xFFFDF3E1)
val ErrorRed = Color(0xFFC53B3B)
val ErrorContainerLight = Color(0xFFFCEBEB)
val InfoContainerLight = Color(0xFFECF2FA)

// Dark Mode Palette (crisp high-contrast Navy surfaces)
val DarkBackground = Color(0xFF0B121E)
val DarkCardSurface = Color(0xFF132033)
val DarkSubSurface = Color(0xFF1C2E47)
val DarkPrimaryBlue = Color(0xFF9AC0EB)
val DarkPrimaryContainer = Color(0xFF203B5E)
val DarkPrimaryText = Color(0xFFF3F6FA)
val DarkSecondaryText = Color(0xFFB4C2D6)
val DarkBorderHairline = Color(0xFF2D425F)
val DarkSuccessContainer = Color(0xFF143326)
val DarkWarningContainer = Color(0xFF3A2A10)
val DarkErrorContainer = Color(0xFF3B1A1D)
val DarkInfoContainer = Color(0xFF1B2E48)

// Accent on Dark Navy headers (crisp high-contrast ice blue)
val NavyHeaderSubtitle = Color(0xFFD3E1F4)

// Backward-compatible semantic aliases
val SchoolBluePrimary = NavyPrimary
val SchoolBlueDark = NavyDeep
val SchoolBlueLight = SecondaryBlue
val SchoolBlueContainer = SecondaryBlueSoft
val SchoolOnBlueContainer = NavyPrimary

val SkyAccent = SecondaryBlue
val SkyAccentVibrant = SecondaryBlue
val SkyContainer = InfoContainerLight
val OnSkyContainer = NavyPrimary

val SchoolMaroonPrimary = NavyPrimary
val SchoolMaroonDark = NavyDeep
val SchoolMaroonLight = SecondaryBlue
val SchoolMaroonContainer = SecondaryBlueSoft
val SchoolOnMaroonContainer = NavyPrimary

val GoldAccent = SecondaryBlue
val GoldAccentLight = Color(0xFF5D8CC2)
val GoldContainer = SecondaryBlueSoft
val OnGoldContainer = NavyPrimary

val AcademicTeal = SuccessGreen
val AcademicTealContainer = SuccessContainerLight

val BackgroundIvory = MainBackground
val SurfaceWhite = CardSurface
val SurfaceVariantLight = SubSurfaceLight
val OutlineVariantLight = BorderHairline

val TextPrimaryDark = PrimaryText
val TextSecondaryMuted = SecondaryText

// Status colors
val StatusPresentGreen = SuccessGreen
val StatusPresentBg = SuccessContainerLight
val StatusAbsentRed = ErrorRed
val StatusAbsentBg = ErrorContainerLight
val StatusPendingAmber = WarningAmber
val StatusPendingBg = WarningContainerLight
val StatusVanActive = SecondaryBlue
val StatusVanActiveBg = InfoContainerLight
