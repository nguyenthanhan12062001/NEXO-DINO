package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage

val PixelDisplayFontFamily = FontFamily(
    Font(R.font.silkscreen, FontWeight.Normal)
)

val GameUiFontFamily = FontFamily(
    Font(R.font.chakra_petch, FontWeight.Normal)
)

val CjkUiFontFamily = FontFamily(
    Font(R.font.noto_sans_sc, FontWeight.Normal)
)

fun bodyFontFor(language: AppLanguage): FontFamily =
    if (language == AppLanguage.ZH_CN) CjkUiFontFamily else GameUiFontFamily

fun displayFontFor(language: AppLanguage): FontFamily =
    if (language == AppLanguage.EN || language == AppLanguage.ID) {
        PixelDisplayFontFamily
    } else if (language == AppLanguage.VI) {
        GameUiFontFamily
    } else {
        CjkUiFontFamily
    }

fun createNexoTypography(language: AppLanguage): Typography {
    val display = displayFontFor(language)
    val body = bodyFontFor(language)
    return Typography(
        displayLarge = TextStyle(
            fontFamily = PixelDisplayFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 36.sp,
            lineHeight = 42.sp,
            letterSpacing = 1.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 30.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp
        ),
        titleLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 24.sp
        ),
        titleMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 20.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        labelLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            lineHeight = 18.sp
        ),
        labelSmall = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp
        )
    )
}
