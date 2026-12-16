package com.selcuk.zenithplanner.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

val PlannerBlack = Color(0xFF11100E)
val PlannerInk = Color(0xFF25221D)
val PlannerCream = Color(0xFFF7F2E8)
val PlannerPaper = Color(0xFFFFFBF4)
val PlannerGold = Color(0xFFC9A24A)
val PlannerMuted = Color(0xFF766F62)
val PlannerRose = Color(0xFF8E4B4B)
val PlannerSage = Color(0xFF617462)

private val DarkBackground = Color(0xFF14120F)
private val DarkSurface = Color(0xFF1F1C17)
private val DarkSurfaceVariant = Color(0xFF2B2720)
private val DarkText = Color(0xFFF1EADB)
private val DarkMuted = Color(0xFFB5AB97)

private val LightColors: ColorScheme = lightColorScheme(
    primary = PlannerGold,
    onPrimary = PlannerBlack,
    secondary = PlannerSage,
    onSecondary = Color.White,
    tertiary = PlannerRose,
    onTertiary = Color.White,
    background = PlannerCream,
    onBackground = PlannerBlack,
    surface = PlannerPaper,
    onSurface = PlannerInk,
    surfaceVariant = Color(0xFFEDE5D7),
    onSurfaceVariant = PlannerMuted,
    outline = Color(0xFFD6C8B0),
    outlineVariant = Color(0xFFE7DCCB),
    inverseSurface = PlannerBlack,
    inverseOnSurface = Color.White
)

private val DarkColors: ColorScheme = darkColorScheme(
    primary = PlannerGold,
    onPrimary = PlannerBlack,
    secondary = Color(0xFF8FA68F),
    onSecondary = PlannerBlack,
    tertiary = Color(0xFFC98A8A),
    onTertiary = PlannerBlack,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = Color(0xFF4A4437),
    outlineVariant = Color(0xFF38332A),
    inverseSurface = PlannerGold,
    inverseOnSurface = PlannerBlack
)

/** Serif headings give the "premium journal" feel; body text keeps the readable system sans. */
private val PlannerTypography: Typography = Typography().let { base ->
    fun TextStyle.serif(weight: FontWeight = FontWeight.SemiBold) =
        copy(fontFamily = FontFamily.Serif, fontWeight = weight)
    base.copy(
        displaySmall = base.displaySmall.serif(),
        headlineLarge = base.headlineLarge.serif(),
        headlineMedium = base.headlineMedium.serif(FontWeight.Bold),
        headlineSmall = base.headlineSmall.serif(),
        titleLarge = base.titleLarge.serif()
    )
}

/** 0 = follow system, 1 = light, 2 = dark. */
object ThemeSettings {
    const val SYSTEM = 0
    const val LIGHT = 1
    const val DARK = 2
    private const val PREFS = "theme_prefs"
    private const val KEY = "mode"

    var mode by mutableIntStateOf(SYSTEM)
        private set

    fun load(context: Context) {
        mode = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY, SYSTEM)
    }

    fun save(context: Context, value: Int) {
        mode = value
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY, value).apply()
    }
}

@Composable
fun isPlannerDark(): Boolean = when (ThemeSettings.mode) {
    ThemeSettings.LIGHT -> false
    ThemeSettings.DARK -> true
    else -> isSystemInDarkTheme()
}

/** Dark "ink" fill used for secondary buttons; lifts slightly in dark mode so it stays visible. */
@Composable
fun plannerInk(): Color = if (isPlannerDark()) Color(0xFF3B3427) else PlannerInk

@Composable
fun ZenithPlannerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isPlannerDark()) DarkColors else LightColors,
        typography = PlannerTypography,
        content = content
    )
}
