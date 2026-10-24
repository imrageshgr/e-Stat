package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Pure Universal Monochrome Palette (Dark & Light)
// Strict Rule: Black, White, and Neutral Greys for all UI frames, cards, buttons & text.

// Dark Mode Tokens
val DarkBackground = Color(0xFF000000)      // Pure Black
val DarkSurface = Color(0xFF101010)         // Elevated surface
val DarkSurfaceVariant = Color(0xFF1A1A1A)  // Card / element container
val DarkSurfaceBorder = Color(0xFF2A2A2A)   // Subtle crisp border
val DarkTextPrimary = Color(0xFFFFFFFF)     // Pure White
val DarkTextSecondary = Color(0xFFA0A0A0)   // Medium Grey
val DarkTextMuted = Color(0xFF666666)       // Dim Grey
val DarkAction = Color(0xFFFFFFFF)          // Active button (White on Black)
val DarkActionText = Color(0xFF000000)      // Text on action button

// Light Mode Tokens
val LightBackground = Color(0xFFFFFFFF)     // Pure White
val LightSurface = Color(0xFFF7F7F8)        // Off-white surface
val LightSurfaceVariant = Color(0xFFEEEEF0) // Card / element container
val LightSurfaceBorder = Color(0xFFD6D6DC)  // Subtle border
val LightTextPrimary = Color(0xFF000000)    // Pure Black
val LightTextSecondary = Color(0xFF555558)  // Medium Grey
val LightTextMuted = Color(0xFF99999E)      // Dim Grey
val LightAction = Color(0xFF000000)         // Active button (Black on White)
val LightActionText = Color(0xFFFFFFFF)     // Text on action button

// Accent for live indicator (only standard video live badge)
val LivePulseRed = Color(0xFFFF2A2A)
val OnlineGreen = Color(0xFF22C55E)
