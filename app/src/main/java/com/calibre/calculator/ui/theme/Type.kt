package com.calibre.calculator.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.calibre.calculator.R

enum class CalcFontStyle(val id: String, val label: String, val preview: String) {
    RETRO_TECH("retro_tech", "Retro Tech", "28 + 67 = 95"),
    DIGITAL_LCD("digital_lcd", "Digital LCD", "28 + 67 = 95"),
    STUDIO_MONO("studio_mono", "Studio Mono", "28 + 67 = 95"),
    MODERN_SANS("modern_sans", "Modern Sans", "28 + 67 = 95");

    companion object {
        fun fromId(id: String?): CalcFontStyle = entries.firstOrNull { it.id == id } ?: RETRO_TECH
    }
}

private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val orbitronFont = GoogleFont("Orbitron")
private val chakraPetchFont = GoogleFont("Chakra Petch")
private val spaceGroteskFont = GoogleFont("Space Grotesk")
private val dmMonoFont = GoogleFont("DM Mono")
private val interFont = GoogleFont("Inter")

val RetroTechFontFamily = FontFamily(
    Font(googleFont = orbitronFont, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = orbitronFont, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = orbitronFont, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = orbitronFont, fontProvider = googleFontProvider, weight = FontWeight.Bold)
)

val DigitalLcdFontFamily = FontFamily(
    Font(googleFont = chakraPetchFont, fontProvider = googleFontProvider, weight = FontWeight.Light),
    Font(googleFont = chakraPetchFont, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = chakraPetchFont, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = chakraPetchFont, fontProvider = googleFontProvider, weight = FontWeight.SemiBold)
)

val DisplayFontFamily = FontFamily(
    Font(googleFont = spaceGroteskFont, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = spaceGroteskFont, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = spaceGroteskFont, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = spaceGroteskFont, fontProvider = googleFontProvider, weight = FontWeight.Bold)
)

val MonoFontFamily = FontFamily(
    Font(googleFont = dmMonoFont, fontProvider = googleFontProvider, weight = FontWeight.Light),
    Font(googleFont = dmMonoFont, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = dmMonoFont, fontProvider = googleFontProvider, weight = FontWeight.Medium)
)

val BodyFontFamily = FontFamily(
    Font(googleFont = interFont, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = interFont, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = interFont, fontProvider = googleFontProvider, weight = FontWeight.SemiBold)
)

fun CalcFontStyle.toFontFamily(): FontFamily = when (this) {
    CalcFontStyle.RETRO_TECH -> RetroTechFontFamily
    CalcFontStyle.DIGITAL_LCD -> DigitalLcdFontFamily
    CalcFontStyle.STUDIO_MONO -> MonoFontFamily
    CalcFontStyle.MODERN_SANS -> DisplayFontFamily
}

val LocalCalcFontFamily = staticCompositionLocalOf<FontFamily> { RetroTechFontFamily }

val CalibreTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = RetroTechFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 52.sp,
        lineHeight = 58.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.2.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = MonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontFeatureSettings = "tnum"
    ),
    labelMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.6.sp
    ),
    labelLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 26.sp
    )
)
