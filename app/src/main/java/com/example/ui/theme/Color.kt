package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// JMHSS Editorial Navy & White Design System Palette
val NavyPrimary = Color(0xFF14243A)
val NavyDeep = Color(0xFF0E1B2E)
val SecondaryBlue = Color(0xFF315E91)
val SecondaryBlueSoft = Color(0xFFEAF0F7)
val OnSecondaryBlueContainer = Color(0xFF14243A)

val MainBackground = Color(0xFFF5F7FA)
val CardSurface = Color(0xFFFFFFFF)
val SubSurfaceLight = Color(0xFFF8FAFC)
val PrimaryText = Color(0xFF202B3C)
val SecondaryText = Color(0xFF778397)
val BorderHairline = Color(0xFFE7EBF0)

val SuccessGreen = Color(0xFF27845B)
val SuccessContainerLight = Color(0xFFEAF5F0)
val WarningAmber = Color(0xFFD69A35)
val WarningContainerLight = Color(0xFFFAF3E4)
val ErrorRed = Color(0xFFD95353)
val ErrorContainerLight = Color(0xFFFBEEEE)
val InfoContainerLight = Color(0xFFEDF2F8)

// Dark Mode Palette
val DarkBackground = Color(0xFF0C1522)
val DarkCardSurface = Color(0xFF132033)
val DarkSubSurface = Color(0xFF1B2B42)
val DarkPrimaryBlue = Color(0xFF8FB4DF)
val DarkPrimaryContainer = Color(0xFF1E3756)
val DarkPrimaryText = Color(0xFFF0F4F8)
val DarkSecondaryText = Color(0xFF9AA8BC)
val DarkBorderHairline = Color(0xFF24354D)
val DarkSuccessContainer = Color(0xFF132E22)
val DarkWarningContainer = Color(0xFF332711)
val DarkErrorContainer = Color(0xFF35181A)
val DarkInfoContainer = Color(0xFF1A2A40)

// Accent on Dark Navy headers (crisp high-contrast ice blue)
val NavyHeaderSubtitle = Color(0xFFC5D5EA)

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
