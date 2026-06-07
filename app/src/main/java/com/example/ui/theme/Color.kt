package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Brand colors - Professional Polish Theme
val SenthurNavy = Color(0xFF6750A4)       // Primary brand purple
val SenthurNavyLight = Color(0xFFF3EDF7)  // Soft lavender background / navigation
val SenthurGold = Color(0xFFEADDFF)       // Light lavender container accent
val SenthurGoldDark = Color(0xFF21005D)   // Rich dark text/onPrimary style
val SenthurCream = Color(0xFFFDFCFB)      // Warm light off-white canvas
val SenthurCrimson = Color(0xFFB3261E)    // Core emergency crimson
val SenthurOrange = Color(0xFFEF6C00)     // Premium high-contrast brand orange
val TextDark = Color(0xFF1D1B1E)          // Main high-contrast dark text
val TextLight = Color(0xFF49454F)         // Medium-high contrast muted text

// Extra theme helpers
val HighlightPill = Color(0xFFE8DEF8)     // Selected tab highlight pill
val MutedRedContainer = Color(0xFFF2B8B5) // Muted helper container for SOS background
val DarkRedText = Color(0xFF601410)       // Deep red text for emergency notification

// Navigation & Design HTML naming mappings
val ProfessionalPurple = SenthurNavy
val ProfessionalPurpleDark = SenthurGoldDark
val ProfessionalPurpleLight = SenthurGold
val ProfessionalPurpleBlur = Color(0xFFD0BCFF)
val ProfessionalBackground = SenthurCream
val ProfessionalTextDark = TextDark
val ProfessionalTextMuted = TextLight
val ProfessionalBorder = Color(0xFFCAC4D0)
val ProfessionalBorderLight = Color(0xFFE8E1E9)
val ProfessionalMutedContainer = Color(0xFFF7F2FA)
val ProfessionalActivePillBackground = HighlightPill
val ProfessionalBottomBarBg = Color(0xFFF3EDF7)

// Emergency/SOS Alert
val ProfessionalEmergencyBg = MutedRedContainer
val ProfessionalEmergencyIconBg = SenthurCrimson
val ProfessionalEmergencyText = DarkRedText

// M3 colors
val PrimaryDark = SenthurGold
val OnPrimaryDark = SenthurNavy
val SecondaryDark = HighlightPill
val BackgroundDark = SenthurGoldDark

val PrimaryLight = SenthurNavy
val OnPrimaryLight = Color.White
val SecondaryLight = SenthurGold
val BackgroundLight = SenthurCream
val SurfaceLight = Color.White
