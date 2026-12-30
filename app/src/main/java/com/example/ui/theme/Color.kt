package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand & Editorial Luxury Palette
val DeepNavy = Color(0xFF033864)
val DeepNavyDark = Color(0xFF021C35)
val DeepNavyMid = Color(0xFF07477D)
val DeepNavyLight = Color(0xFF145E9E)
val NavyContainerLight = Color(0xFFDCEBFA)
val OnNavyContainerLight = Color(0xFF02203B)

val AccentAmber = Color(0xFFF59E0B)
val ChampagneGold = Color(0xFFFBBF24)
val AccentAmberDark = Color(0xFFD97706)
val AmberContainerLight = Color(0xFFFEF3C7)
val OnAmberContainerLight = Color(0xFF451A03)

val AccentBlue = Color(0xFF2563EB)
val SkyBlueLight = Color(0xFF6CB4F5)
val BlueContainerLight = Color(0xFFE0ECFF)
val OnBlueContainerLight = Color(0xFF1E3A8A)

// Refined Minimal Alabaster Surfaces (serene, distraction-free reading)
val LightBackground = Color(0xFFF8FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightOutline = Color(0xFFCBD5E1)
val LightHairline = Color(0xFFE2E8F0)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF52657A)

val DarkBackground = Color(0xFF070F1A)
val DarkSurface = Color(0xFF0F1D2F)
val DarkSurfaceVariant = Color(0xFF182A41)
val DarkOutline = Color(0xFF2A415E)
val DarkHairline = Color(0xFF1D314A)
val DarkTextPrimary = Color(0xFFF1F5F9)
val DarkTextSecondary = Color(0xFF94AAC2)

// Semantic Feedback Colors
val SuccessGreen = Color(0xFF15803D)
val SuccessGreenContainer = Color(0xFFDCFCE7)
val SuccessGreenDark = Color(0xFF4ADE80)
val SuccessGreenContainerDark = Color(0xFF113823)

val ErrorRed = Color(0xFFDC2626)
val ErrorRedContainer = Color(0xFFFEE2E2)
val ErrorRedDark = Color(0xFFF87171)
val ErrorRedContainerDark = Color(0xFF4A181D)

@Immutable
data class ArticleColorPalette(
    val derText: Color,
    val derBg: Color,
    val dieText: Color,
    val dieBg: Color,
    val dasText: Color,
    val dasBg: Color,
    val otherText: Color,
    val otherBg: Color,
    val successText: Color,
    val successBg: Color,
    val warningText: Color,
    val warningBg: Color,
    val hairline: Color,
)

val LightArticleColors = ArticleColorPalette(
    derText = Color(0xFF1D4ED8),
    derBg = Color(0xFFDBEAFE),
    dieText = Color(0xFFDC2626),
    dieBg = Color(0xFFFEE2E2),
    dasText = Color(0xFF15803D),
    dasBg = Color(0xFFDCFCE7),
    otherText = Color(0xFF033864),
    otherBg = Color(0xFFE6EEF8),
    successText = SuccessGreen,
    successBg = SuccessGreenContainer,
    warningText = Color(0xFFB45309),
    warningBg = AmberContainerLight,
    hairline = LightHairline,
)

val DarkArticleColors = ArticleColorPalette(
    derText = Color(0xFF60A5FA),
    derBg = Color(0xFF152E52),
    dieText = Color(0xFFF87171),
    dieBg = Color(0xFF471921),
    dasText = Color(0xFF4ADE80),
    dasBg = Color(0xFF113823),
    otherText = Color(0xFF93C5FD),
    otherBg = Color(0xFF1A2D45),
    successText = SuccessGreenDark,
    successBg = SuccessGreenContainerDark,
    warningText = ChampagneGold,
    warningBg = Color(0xFF3E290A),
    hairline = DarkHairline,
)

val LocalArticleColors = staticCompositionLocalOf { LightArticleColors }
