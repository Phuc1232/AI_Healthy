package com.aihealthy.app.core.design.colors

import androidx.compose.ui.graphics.Color

/**
 * Vibrant Health palette derived from AI_Healthy_Agent_Handoff.md §4.
 * Pairing notes preserve WCAG contrast on light surfaces and colored fills.
 */
object AiHealthyColors {
    val Primary = Color(0xFF22B573)
    val PrimaryDark = Color(0xFF158352) // Accessible text/icon green on white (>= 4.5:1)
    val PrimarySoft = Color(0xFFC8F169)
    val PrimaryContainer = Color(0xFFE4F7ED)
    val OnPrimary = Color(0xFF0E291C) // Deep forest ink for high contrast on #22B573
    val OnPrimaryDark = Color(0xFFFFFFFF)
    val OnPrimaryContainer = Color(0xFF104B30)

    val AccentCoral = Color(0xFFFF786B)
    val AccentCoralContainer = Color(0xFFFFECEA)
    val OnAccentCoralContainer = Color(0xFF7D231B)

    val AccentPurple = Color(0xFF8975E8)
    val AccentPurpleDark = Color(0xFF5A45C4)
    val AccentPurpleContainer = Color(0xFFF0ECFD)
    val OnAccentPurpleContainer = Color(0xFF39288F)

    val AccentYellow = Color(0xFFFFC857)
    val AccentYellowContainer = Color(0xFFFFF5DC)
    val OnAccentYellowContainer = Color(0xFF6B4B00)

    val AccentBlue = Color(0xFF58B9E8)
    val AccentBlueDark = Color(0xFF1D74A1)
    val AccentBlueContainer = Color(0xFFE6F5FC)
    val OnAccentBlueContainer = Color(0xFF114A68)

    val Background = Color(0xFFF7F8F4)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceLow = Color(0xFFF2F4EE)
    val SurfaceHigh = Color(0xFFEBEFE6)

    val TextPrimary = Color(0xFF202A27)
    val TextSecondary = Color(0xFF5E6A65) // Muted sage-gray tuned for >= 4.5:1 on white/off-white
    val TextMuted = Color(0xFF6B7772)

    val Border = Color(0xFFE7ECE8)
    val Divider = Color(0xFFE2E8E3)

    val Error = Color(0xFFC63737)
    val OnError = Color(0xFFFFFFFF)
    val ErrorContainer = Color(0xFFFCEAEA)
    val OnErrorContainer = Color(0xFF7A1C1C)

    val Warning = Color(0xFFB56E00)
    val WarningContainer = Color(0xFFFFF3DC)
    val OnWarningContainer = Color(0xFF5E3800)

    val Success = Color(0xFF158352)
    val SuccessContainer = Color(0xFFE4F7ED)
    val OnSuccessContainer = Color(0xFF0E4A2F)

    // Scanner dark chrome
    val ScannerSurface = Color(0xFF121917)
    val ScannerOverlay = Color(0x990D1412)
    val ScannerFrame = Color(0xFFC8F169)

    // Hybrid 3D Vibrant Wellness World — Deep luminous surfaces (Onboarding & AI Coach)
    val DeepWorldTop = Color(0xFF102A2E)
    val DeepWorldMid = Color(0xFF143C38)
    val DeepWorldBottom = Color(0xFF1B1F42)
    val DeepGlowEmerald = Color(0xFF22B573)
    val DeepGlowLime = Color(0xFFC8F169)
    val DeepGlowBlue = Color(0xFF58B9E8)

    val CoachDeepTop = Color(0xFF191538)
    val CoachDeepMid = Color(0xFF271F5A)
    val CoachDeepBottom = Color(0xFF162447)
    val CoachGlowPurple = Color(0xFF8975E8)
    val CoachGlowCyan = Color(0xFF58B9E8)

    val OnDeepPrimary = Color(0xFFFFFFFF)
    val OnDeepSecondary = Color(0xFFD6DCF2)
    val OnDeepGlassBorder = Color(0x40FFFFFF)
    val OnDeepGlassFill = Color(0x24FFFFFF)
    val OnDeepGlassStrong = Color(0x33FFFFFF)

    // Soft per-area light world tints (used inside Compose Brush gradients)
    val HomeSkyTop = Color(0xFFE3F5FF)
    val HomeMintMid = Color(0xFFEAFBF1)
    val NutritionMintTop = Color(0xFFE1F9EB)
    val NutritionLimeGlow = Color(0xFFEEFCCF)
    val ActivitySkyTop = Color(0xFFDEF1FF)
    val ActivityLavenderGlow = Color(0xFFECE9FE)
    val ProgressMintTop = Color(0xFFE5FAF0)
    val ProgressSunGlow = Color(0xFFFFF4D6)
    val ProfileLavenderTop = Color(0xFFEDE9FE)
    val ProfileSkyGlow = Color(0xFFE3F3FC)
    val JournalMistTop = Color(0xFFEFF5F2)
}
