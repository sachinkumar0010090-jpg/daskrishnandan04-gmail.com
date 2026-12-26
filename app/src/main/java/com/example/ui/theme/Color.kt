package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light palette derived from St. Xavier Smart design system
val PrimaryLight = Color(0xFF00205F)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFF00338D)
val OnPrimaryContainerLight = Color(0xFFFFFFFF)

val SecondaryLight = Color(0xFF005BB2)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFD6E3FF)
val OnSecondaryContainerLight = Color(0xFF001B3D)

val TertiaryLight = Color(0xFF795900)
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFFFDF9F)
val OnTertiaryContainerLight = Color(0xFF261A00)

val ErrorLight = Color(0xFFBC1224)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFFDAD7)
val OnErrorContainerLight = Color(0xFF930016)

val BackgroundLight = Color(0xFFFAF8FF)
val OnBackgroundLight = Color(0xFF1A1B21)
val SurfaceLight = Color(0xFFFAF8FF)
val OnSurfaceLight = Color(0xFF1A1B21)
val SurfaceVariantLight = Color(0xFFE0E2F0)
val OnSurfaceVariantLight = Color(0xFF444652)

val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFF4F3FB)
val SurfaceContainerLight = Color(0xFFEEEDF5)
val SurfaceContainerHighLight = Color(0xFFE8E7F0)
val SurfaceContainerHighestLight = Color(0xFFE2E2EA)

val OutlineLight = Color(0xFF747683)
val OutlineVariantLight = Color(0xFFC4C6D4)
val InverseSurfaceLight = Color(0xFF2F3036)
val InverseOnSurfaceLight = Color(0xFFF1F0F8)
val InversePrimaryLight = Color(0xFFB4C5FF)

// Dark palette derived from St. Xavier Smart design system
val PrimaryDark = Color(0xFFB4C5FF)
val OnPrimaryDark = Color(0xFF002A77)
val PrimaryContainerDark = Color(0xFF00338D)
val OnPrimaryContainerDark = Color(0xFFDBE1FF)

val SecondaryDark = Color(0xFFA9C7FF)
val OnSecondaryDark = Color(0xFF003063)
val SecondaryContainerDark = Color(0xFF00468B)
val OnSecondaryContainerDark = Color(0xFFD6E3FF)

val TertiaryDark = Color(0xFFFABD0D)
val OnTertiaryDark = Color(0xFF402D00)
val TertiaryContainerDark = Color(0xFF5B4300)
val OnTertiaryContainerDark = Color(0xFFFFDF9F)

val ErrorDark = Color(0xFFFFB3AE)
val OnErrorDark = Color(0xFF68000C)
val ErrorContainerDark = Color(0xFF930016)
val OnErrorContainerDark = Color(0xFFFFDAD7)

val BackgroundDark = Color(0xFF121319)
val OnBackgroundDark = Color(0xFFE2E2EA)
val SurfaceDark = Color(0xFF121319)
val OnSurfaceDark = Color(0xFFE2E2EA)
val SurfaceVariantDark = Color(0xFF444652)
val OnSurfaceVariantDark = Color(0xFFC4C6D4)

val SurfaceContainerLowestDark = Color(0xFF0C0E13)
val SurfaceContainerLowDark = Color(0xFF1A1B21)
val SurfaceContainerDark = Color(0xFF1E1F25)
val SurfaceContainerHighDark = Color(0xFF282A30)
val SurfaceContainerHighestDark = Color(0xFF33343B)

val OutlineDark = Color(0xFF8E909D)
val OutlineVariantDark = Color(0xFF444652)
val InverseSurfaceDark = Color(0xFFE2E2EA)
val InverseOnSurfaceDark = Color(0xFF2F3036)
val InversePrimaryDark = Color(0xFF3759B3)

// Semantic brand & status colors
val RailNavy = Color(0xFF00205F)
val RailNavyContainer = Color(0xFF00338D)
val RailAccentGold = Color(0xFFFABD0D)
val OnRailText = Color(0xFFFFFFFF)
val OnRailMuted = Color(0xFFDBE1FF)

@Immutable
data class ExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val gold: Color,
    val onGold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
)

val LightExtendedColors = ExtendedColors(
    success = Color(0xFF006D30),
    onSuccess = Color(0xFFFFFFFF),
    successContainer = Color(0xFFD7F9DE),
    onSuccessContainer = Color(0xFF00210A),
    warning = Color(0xFF904D00),
    onWarning = Color(0xFFFFFFFF),
    warningContainer = Color(0xFFFFDCC3),
    onWarningContainer = Color(0xFF2F1500),
    gold = Color(0xFF795900),
    onGold = Color(0xFFFFFFFF),
    goldContainer = Color(0xFFFFDF9F),
    onGoldContainer = Color(0xFF261A00),
)

val DarkExtendedColors = ExtendedColors(
    success = Color(0xFF79DB8D),
    onSuccess = Color(0xFF003915),
    successContainer = Color(0xFF005323),
    onSuccessContainer = Color(0xFF95F8A7),
    warning = Color(0xFFFFB77D),
    onWarning = Color(0xFF4D2600),
    warningContainer = Color(0xFF6E3900),
    onWarningContainer = Color(0xFFFFDCC3),
    gold = Color(0xFFFABD0D),
    onGold = Color(0xFF402D00),
    goldContainer = Color(0xFF5B4300),
    onGoldContainer = Color(0xFFFFDF9F),
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }
