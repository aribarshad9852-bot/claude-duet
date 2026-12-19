package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class DuetColorPalette(
    val isDark: Boolean,
    val background: Color,
    val drawerBackground: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceCard: Color,
    val surfacePill: Color,
    val secondaryButtonBg: Color,
    val border: Color,
    val borderStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val divider: Color,
    val primaryButtonBg: Color,
    val primaryButtonText: Color,
    val assistantBubble: Color,
    val userBubble: Color,
    val userBubbleText: Color,
    val accent: Color,
    val accentBright: Color,
    val accentTint: Color,
    val accentTintText: Color,
    val statusGreen: Color,
    val statusAmber: Color,
    val statusBlue: Color,
    val linkBlue: Color,
    val skeletonPrimary: Color,
    val skeletonSecondary: Color,
    val sheetBackground: Color,
    val scrim: Color,
    val activeNavPill: Color,
    val drawerSelected: Color,
    val meetingPrepTint: Color,
    val mascotOrbBg: Color,
    val mascotWaveColor: Color,
    val talkButtonBg: Color,
    val talkButtonContent: Color,
)

private val DarkDuetPalette = DuetColorPalette(
    isDark = true,
    background = DarkBackground,
    drawerBackground = DarkDrawerBackground,
    surface = DarkSurface,
    surfaceElevated = DarkSurfaceElevated,
    surfaceCard = DarkSurfaceCard,
    surfacePill = DarkSurfacePill,
    secondaryButtonBg = DarkSurfaceButtonSecondary,
    border = DarkBorder,
    borderStrong = DarkBorderStrong,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textTertiary = DarkTextTertiary,
    divider = DarkDivider,
    primaryButtonBg = DarkPrimaryButtonBg,
    primaryButtonText = DarkPrimaryButtonText,
    assistantBubble = DarkSurfaceElevated,
    userBubble = TerracottaUserBubbleDark,
    userBubbleText = DarkTextPrimary,
    accent = TerracottaCoral,
    accentBright = TerracottaBright,
    accentTint = TerracottaTintDark,
    accentTintText = TerracottaTintTextDark,
    statusGreen = StatusGreenDark,
    statusAmber = StatusAmberDark,
    statusBlue = StatusBlueDark,
    linkBlue = LinkBlueDark,
    skeletonPrimary = DarkSkeletonPrimary,
    skeletonSecondary = DarkSkeletonSecondary,
    sheetBackground = DarkSheetBackground,
    scrim = DarkScrim,
    activeNavPill = DarkActiveNavPill,
    drawerSelected = DarkDrawerSelected,
    meetingPrepTint = DarkMeetingPrepTint,
    mascotOrbBg = DarkSurfaceElevated,
    mascotWaveColor = DarkBackground,
    talkButtonBg = DarkPrimaryButtonBg,
    talkButtonContent = DarkPrimaryButtonText,
)

private val LightDuetPalette = DuetColorPalette(
    isDark = false,
    background = LightBackground,
    drawerBackground = LightDrawerBackground,
    surface = LightSurface,
    surfaceElevated = LightSurfaceElevated,
    surfaceCard = LightSurfaceCard,
    surfacePill = LightSurfacePill,
    secondaryButtonBg = LightSurfaceButtonSecondary,
    border = LightBorder,
    borderStrong = LightBorderStrong,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textTertiary = LightTextTertiary,
    divider = LightDivider,
    primaryButtonBg = LightPrimaryButtonBg,
    primaryButtonText = LightPrimaryButtonText,
    assistantBubble = LightAssistantBubble,
    userBubble = TerracottaUserBubbleLight,
    userBubbleText = LightTextPrimary,
    accent = TerracottaCoral,
    accentBright = TerracottaBright,
    accentTint = Color(0xFFFBE7DF),
    accentTintText = Color(0xFFA94B2F),
    statusGreen = StatusGreenLight,
    statusAmber = StatusAmberLight,
    statusBlue = StatusBlueLight,
    linkBlue = LinkBlueLight,
    skeletonPrimary = LightSkeletonPrimary,
    skeletonSecondary = LightSkeletonSecondary,
    sheetBackground = LightSheetBackground,
    scrim = LightScrim,
    activeNavPill = LightActiveNavPill,
    drawerSelected = LightDrawerSelected,
    meetingPrepTint = LightMeetingPrepTint,
    mascotOrbBg = LightSurface,
    mascotWaveColor = LightTextPrimary,
    talkButtonBg = LightPrimaryButtonBg,
    talkButtonContent = LightPrimaryButtonText,
)

private val DarkM3Scheme = darkColorScheme(
    primary = TerracottaCoral,
    onPrimary = DarkTextPrimary,
    secondary = DarkSurfaceElevated,
    onSecondary = DarkTextPrimary,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
)

private val LightM3Scheme = lightColorScheme(
    primary = TerracottaCoral,
    onPrimary = Color.White,
    secondary = LightAssistantBubble,
    onSecondary = LightTextPrimary,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceButtonSecondary,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
)

val LocalDuetColors = staticCompositionLocalOf { DarkDuetPalette }

object DuetTheme {
    val colors: DuetColorPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalDuetColors.current
}

@Composable
fun ClaudeDuetTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkDuetPalette else LightDuetPalette
    val colorScheme = if (darkTheme) DarkM3Scheme else LightM3Scheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalDuetColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DuetTypography,
            content = content,
        )
    }
}
