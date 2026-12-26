package com.calibre.calculator.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.calibre.calculator.data.preferences.AppDesignStyle

@Immutable
data class CalibreColors(
    val isDark: Boolean,
    val isRetro3D: Boolean,
    val background: Color,
    val surface: Color,
    val hairline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    // Inverted retro LCD panel colors (for Classic Minimal, matches background seamlessly)
    val lcdBackground: Color,
    val lcdBorder: Color,
    val lcdTextPrimary: Color,
    val lcdTextSecondary: Color,
    val lcdOperator: Color,
    val lcdError: Color,
    // Keycap colors
    val numberKey: Color,
    val numberKeyPressed: Color,
    val numberKeyLip: Color,
    val numberKeyHighlight: Color,
    val numberKeyText: Color,
    val utilityKey: Color,
    val utilityKeyPressed: Color,
    val utilityKeyLip: Color,
    val utilityKeyHighlight: Color,
    val utilityContent: Color,
    val operatorKey: Color,
    val operatorKeyPressed: Color,
    val operatorKeyLip: Color,
    val operatorKeyHighlight: Color,
    val operatorContent: Color,
    val operatorActiveBg: Color,
    val operatorActiveContent: Color,
    val equalsKey: Color,
    val equalsKeyPressed: Color,
    val equalsKeyLip: Color,
    val equalsKeyHighlight: Color,
    val equalsContent: Color,
    val numberKeyBorder: Color,
    val accent: Color,
    val error: Color
)

private val RetroDarkColors = CalibreColors(
    isDark = true,
    isRetro3D = true,
    background = DarkChassisBg,
    surface = DarkChassisSurface,
    hairline = DarkChassisHairline,
    textPrimary = DarkChassisText,
    textSecondary = DarkChassisTextMuted,
    textTertiary = DarkChassisTextMuted.copy(alpha = 0.7f),
    lcdBackground = DarkLcdBackground,
    lcdBorder = DarkLcdBorder,
    lcdTextPrimary = DarkLcdTextPrimary,
    lcdTextSecondary = DarkLcdTextSecondary,
    lcdOperator = DarkLcdOperator,
    lcdError = DarkLcdError,
    numberKey = RetroCoral,
    numberKeyPressed = RetroCoralPressed,
    numberKeyLip = RetroCoralLip,
    numberKeyHighlight = RetroCoralHighlight,
    numberKeyText = Color(0xFF1A1B1D),
    utilityKey = RetroTaupe,
    utilityKeyPressed = RetroTaupePressed,
    utilityKeyLip = RetroTaupeLip,
    utilityKeyHighlight = RetroTaupeHighlight,
    utilityContent = Color(0xFF1A1B1D),
    operatorKey = RetroSlateBlue,
    operatorKeyPressed = RetroSlateBluePressed,
    operatorKeyLip = RetroSlateBlueLip,
    operatorKeyHighlight = RetroSlateBlueHighlight,
    operatorContent = Color(0xFF161A1E),
    operatorActiveBg = Color(0xFFEAE5D8),
    operatorActiveContent = Color(0xFF1A1B1D),
    equalsKey = RetroSlateBlue,
    equalsKeyPressed = RetroSlateBluePressed,
    equalsKeyLip = RetroSlateBlueLip,
    equalsKeyHighlight = RetroSlateBlueHighlight,
    equalsContent = Color(0xFF161A1E),
    numberKeyBorder = Color.Transparent,
    accent = RetroCoral,
    error = DarkLcdError
)

private val RetroLightColors = CalibreColors(
    isDark = false,
    isRetro3D = true,
    background = LightChassisBg,
    surface = LightChassisSurface,
    hairline = LightChassisHairline,
    textPrimary = LightChassisText,
    textSecondary = LightChassisTextMuted,
    textTertiary = LightChassisTextMuted.copy(alpha = 0.72f),
    lcdBackground = LightLcdBackground,
    lcdBorder = LightLcdBorder,
    lcdTextPrimary = LightLcdTextPrimary,
    lcdTextSecondary = LightLcdTextSecondary,
    lcdOperator = LightLcdOperator,
    lcdError = LightLcdError,
    numberKey = RetroCoral,
    numberKeyPressed = RetroCoralPressed,
    numberKeyLip = RetroCoralLip,
    numberKeyHighlight = RetroCoralHighlight,
    numberKeyText = Color(0xFF1B1C1E),
    utilityKey = RetroTaupe,
    utilityKeyPressed = RetroTaupePressed,
    utilityKeyLip = RetroTaupeLip,
    utilityKeyHighlight = RetroTaupeHighlight,
    utilityContent = Color(0xFF1B1C1E),
    operatorKey = RetroSlateBlue,
    operatorKeyPressed = RetroSlateBluePressed,
    operatorKeyLip = RetroSlateBlueLip,
    operatorKeyHighlight = RetroSlateBlueHighlight,
    operatorContent = Color(0xFF15191D),
    operatorActiveBg = Color(0xFF1E1F21),
    operatorActiveContent = Color(0xFFECE7DA),
    equalsKey = RetroSlateBlue,
    equalsKeyPressed = RetroSlateBluePressed,
    equalsKeyLip = RetroSlateBlueLip,
    equalsKeyHighlight = RetroSlateBlueHighlight,
    equalsContent = Color(0xFF15191D),
    numberKeyBorder = Color.Transparent,
    accent = RetroCoral,
    error = LightLcdError
)

private val ClassicDarkColors = CalibreColors(
    isDark = true,
    isRetro3D = false,
    background = Color(0xFF111110),
    surface = Color(0xFF181715),
    hairline = Color(0xFF2A2825),
    textPrimary = Color(0xFFF2EFEA),
    textSecondary = Color(0xFF8C867D),
    textTertiary = Color(0xFF635E56),
    lcdBackground = Color(0xFF111110),
    lcdBorder = Color.Transparent,
    lcdTextPrimary = Color(0xFFF2EFEA),
    lcdTextSecondary = Color(0xFF8C867D),
    lcdOperator = Color(0xFFE07A47),
    lcdError = Color(0xFFE05A47),
    numberKey = Color(0xFF1C1B19),
    numberKeyPressed = Color(0xFF2A2824),
    numberKeyLip = Color.Transparent,
    numberKeyHighlight = Color(0xFF2E2C28),
    numberKeyText = Color(0xFFF2EFEA),
    utilityKey = Color(0xFF262421),
    utilityKeyPressed = Color(0xFF35322E),
    utilityKeyLip = Color.Transparent,
    utilityKeyHighlight = Color.Transparent,
    utilityContent = Color(0xFFCEC8BD),
    operatorKey = Color(0xFF211F1C),
    operatorKeyPressed = Color(0xFF322E29),
    operatorKeyLip = Color.Transparent,
    operatorKeyHighlight = Color.Transparent,
    operatorContent = Color(0xFFE07A47),
    operatorActiveBg = Color(0xFFE07A47),
    operatorActiveContent = Color(0xFF111110),
    equalsKey = Color(0xFFD96B38),
    equalsKeyPressed = Color(0xFFC25C2E),
    equalsKeyLip = Color.Transparent,
    equalsKeyHighlight = Color.Transparent,
    equalsContent = Color(0xFFFAF7F2),
    numberKeyBorder = Color(0xFF282623),
    accent = Color(0xFFE07A47),
    error = Color(0xFFE05A47)
)

private val ClassicLightColors = CalibreColors(
    isDark = false,
    isRetro3D = false,
    background = Color(0xFFF4F1EC),
    surface = Color(0xFFECE8E0),
    hairline = Color(0xFFD8D2C8),
    textPrimary = Color(0xFF171614),
    textSecondary = Color(0xFF726C63),
    textTertiary = Color(0xFF968F84),
    lcdBackground = Color(0xFFF4F1EC),
    lcdBorder = Color.Transparent,
    lcdTextPrimary = Color(0xFF171614),
    lcdTextSecondary = Color(0xFF726C63),
    lcdOperator = Color(0xFFB84E20),
    lcdError = Color(0xFFB33A2B),
    numberKey = Color(0xFFFCFBF8),
    numberKeyPressed = Color(0xFFEBE7E0),
    numberKeyLip = Color.Transparent,
    numberKeyHighlight = Color.Transparent,
    numberKeyText = Color(0xFF171614),
    utilityKey = Color(0xFFE7E2D9),
    utilityKeyPressed = Color(0xFFD8D2C7),
    utilityKeyLip = Color.Transparent,
    utilityKeyHighlight = Color.Transparent,
    utilityContent = Color(0xFF45403A),
    operatorKey = Color(0xFFEBE5DC),
    operatorKeyPressed = Color(0xFFDCD5C9),
    operatorKeyLip = Color.Transparent,
    operatorKeyHighlight = Color.Transparent,
    operatorContent = Color(0xFFB84E20),
    operatorActiveBg = Color(0xFFB84E20),
    operatorActiveContent = Color(0xFFFCFBF8),
    equalsKey = Color(0xFFC45525),
    equalsKeyPressed = Color(0xFFA9461C),
    equalsKeyLip = Color.Transparent,
    equalsKeyHighlight = Color.Transparent,
    equalsContent = Color(0xFFFCFBF8),
    numberKeyBorder = Color(0xFFE2DDD3),
    accent = Color(0xFFC45525),
    error = Color(0xFFB33A2B)
)

val LocalCalibreColors = staticCompositionLocalOf { RetroLightColors }

@Composable
fun CalibreTheme(
    darkTheme: Boolean,
    designStyle: AppDesignStyle = AppDesignStyle.RETRO_3D,
    fontStyle: CalcFontStyle = CalcFontStyle.RETRO_TECH,
    content: @Composable () -> Unit
) {
    val target = when (designStyle) {
        AppDesignStyle.RETRO_3D -> if (darkTheme) RetroDarkColors else RetroLightColors
        AppDesignStyle.CLASSIC_MINIMAL -> if (darkTheme) ClassicDarkColors else ClassicLightColors
    }
    val spec = tween<Color>(durationMillis = 220)

    val animatedColors = target.copy(
        background = animateColorAsState(target.background, spec, label = "bg").value,
        surface = animateColorAsState(target.surface, spec, label = "surface").value,
        hairline = animateColorAsState(target.hairline, spec, label = "hairline").value,
        textPrimary = animateColorAsState(target.textPrimary, spec, label = "textPrimary").value,
        textSecondary = animateColorAsState(target.textSecondary, spec, label = "textSecondary").value,
        lcdBackground = animateColorAsState(target.lcdBackground, spec, label = "lcdBg").value,
        lcdBorder = animateColorAsState(target.lcdBorder, spec, label = "lcdBorder").value,
        lcdTextPrimary = animateColorAsState(target.lcdTextPrimary, spec, label = "lcdText").value,
        lcdTextSecondary = animateColorAsState(target.lcdTextSecondary, spec, label = "lcdSec").value,
        lcdOperator = animateColorAsState(target.lcdOperator, spec, label = "lcdOp").value
    )

    val materialScheme = if (darkTheme) {
        darkColorScheme(
            background = animatedColors.background,
            surface = animatedColors.surface,
            primary = animatedColors.accent,
            onPrimary = animatedColors.equalsContent,
            onBackground = animatedColors.textPrimary,
            onSurface = animatedColors.textPrimary,
            error = animatedColors.error
        )
    } else {
        lightColorScheme(
            background = animatedColors.background,
            surface = animatedColors.surface,
            primary = animatedColors.accent,
            onPrimary = animatedColors.equalsContent,
            onBackground = animatedColors.textPrimary,
            onSurface = animatedColors.textPrimary,
            error = animatedColors.error
        )
    }

    CompositionLocalProvider(
        LocalCalibreColors provides animatedColors,
        LocalCalcFontFamily provides fontStyle.toFontFamily()
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = CalibreTypography,
            content = content
        )
    }
}

object CalibreTheme {
    val colors: CalibreColors
        @Composable get() = LocalCalibreColors.current

    val calcFont: FontFamily
        @Composable get() = LocalCalcFontFamily.current
}
