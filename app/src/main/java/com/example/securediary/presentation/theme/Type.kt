package com.example.securediary.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.securediary.R
import com.example.securediary.domain.model.FontFamilyOption

fun getFontFamily(option: FontFamilyOption): FontFamily {
    return when (option) {
        FontFamilyOption.SYSTEM_DEFAULT -> FontFamily.Default
        FontFamilyOption.HANDWRITTEN -> FontFamily(Font(R.font.caveat))
        FontFamilyOption.LUXURY -> FontFamily(Font(R.font.playfair))
        FontFamilyOption.CALM -> FontFamily(Font(R.font.nunito))
        FontFamilyOption.SOFT -> FontFamily(Font(R.font.quicksand))
        FontFamilyOption.CLASSIC -> FontFamily(Font(R.font.lora))
    }
}

fun getTypography(fontOption: FontFamilyOption): Typography {
    val family = getFontFamily(fontOption)
    return Typography(
        headlineLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp
        ),
        titleLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp
        ),
        titleMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 19.sp
        ),
        titleSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 17.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp
        ),
        labelLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        ),
        labelSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp
        )
    )
}
