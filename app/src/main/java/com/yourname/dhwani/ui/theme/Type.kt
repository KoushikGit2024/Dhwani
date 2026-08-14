package com.yourname.dhwani.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.yourname.dhwani.R

val PoppinsFontFamily = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_regular, FontWeight.Medium),
    Font(R.font.poppins_bold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold)
)


val TillanaFontFamily = FontFamily(
    Font(R.font.tillana_regular, FontWeight.Normal),
    Font(R.font.tillana_medium, FontWeight.Medium),
    Font(R.font.tillana_semibold, FontWeight.SemiBold),
    Font(R.font.tillana_bold, FontWeight.Bold)
)

val RozhaOneFontFamily = FontFamily(
    Font(R.font.rozhaone_regular, FontWeight.Normal),
    Font(R.font.rozhaone_regular, FontWeight.Medium),
    Font(R.font.rozhaone_regular, FontWeight.SemiBold),
    Font(R.font.rozhaone_regular, FontWeight.Bold)
)

val ShareTechMonoFontFamily = FontFamily(
    Font(R.font.sharetechmono_regular, FontWeight.Normal),
    Font(R.font.sharetechmono_regular, FontWeight.Medium),
    Font(R.font.sharetechmono_regular, FontWeight.SemiBold),
    Font(R.font.sharetechmono_regular, FontWeight.Bold)
)

// Set Poppins as the default global font family for a premium look across all sectors
private val AppFontFamily = PoppinsFontFamily
private val HeaderFontFamily = RozhaOneFontFamily

val Typography = Typography(
    // Display — 45sp — used sparingly for hero numbers/icons
    displayLarge = TextStyle(
        fontFamily   = HeaderFontFamily,
        fontWeight   = FontWeight.Bold,
        fontSize     = 45.sp,
        lineHeight   = 52.sp,
        letterSpacing = (-0.25).sp
    ),
    displayMedium = TextStyle(
        fontFamily   = HeaderFontFamily,
        fontWeight   = FontWeight.Bold,
        fontSize     = 36.sp,
        lineHeight   = 44.sp,
        letterSpacing = 0.sp
    ),
    displaySmall = TextStyle(
        fontFamily   = HeaderFontFamily,
        fontWeight   = FontWeight.SemiBold,
        fontSize     = 30.sp,
        lineHeight   = 38.sp,
        letterSpacing = 0.sp
    ),
    // Headline — used for screen titles, Now Playing song title
    headlineLarge = TextStyle(
        fontFamily   = HeaderFontFamily,
        fontWeight   = FontWeight.Bold,
        fontSize     = 28.sp,
        lineHeight   = 36.sp,
        letterSpacing = (-0.1).sp
    ),
    headlineMedium = TextStyle(
        fontFamily   = HeaderFontFamily,
        fontWeight   = FontWeight.SemiBold,
        fontSize     = 24.sp,
        lineHeight   = 32.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily   = HeaderFontFamily,
        fontWeight   = FontWeight.SemiBold,
        fontSize     = 20.sp,
        lineHeight   = 28.sp,
        letterSpacing = 0.sp
    ),
    // Title — app bar titles, section headers, card titles
    titleLarge = TextStyle(
        fontFamily   = AppFontFamily,
        fontWeight   = FontWeight.SemiBold,
        fontSize     = 18.sp,
        lineHeight   = 26.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily   = AppFontFamily,
        fontWeight   = FontWeight.Medium,
        fontSize     = 16.sp,
        lineHeight   = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontFamily   = AppFontFamily,
        fontWeight   = FontWeight.Medium,
        fontSize     = 14.sp,
        lineHeight   = 20.sp,
        letterSpacing = 0.1.sp
    ),
    // Body — song lists, descriptions
    bodyLarge = TextStyle(
        fontFamily   = AppFontFamily,
        fontWeight   = FontWeight.Normal,
        fontSize     = 16.sp,
        lineHeight   = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily   = AppFontFamily,
        fontWeight   = FontWeight.Normal,
        fontSize     = 14.sp,
        lineHeight   = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontFamily   = AppFontFamily,
        fontWeight   = FontWeight.Normal,
        fontSize     = 12.sp,
        lineHeight   = 16.sp,
        letterSpacing = 0.4.sp
    ),
    // Label — chips, tabs, navigation, time codes
    labelLarge = TextStyle(
        fontFamily   = AppFontFamily,
        fontWeight   = FontWeight.Medium,
        fontSize     = 14.sp,
        lineHeight   = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily   = AppFontFamily,
        fontWeight   = FontWeight.Medium,
        fontSize     = 12.sp,
        lineHeight   = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily   = AppFontFamily,
        fontWeight   = FontWeight.Medium,
        fontSize     = 11.sp,
        lineHeight   = 16.sp,
        letterSpacing = 0.5.sp
    ),
)
