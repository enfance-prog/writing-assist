package com.enfance.mushroomai.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.enfance.mushroomai.R

val ZenKakuFamily = FontFamily(
    Font(R.font.zen_kaku_gothic_new_regular, FontWeight.Normal),
    Font(R.font.zen_kaku_gothic_new_medium, FontWeight.Medium),
    Font(R.font.zen_kaku_gothic_new_medium, FontWeight.SemiBold),
    Font(R.font.zen_kaku_gothic_new_medium, FontWeight.Bold),
)

val ZenOldMinchoFamily = FontFamily(
    Font(R.font.zen_old_mincho_semibold, FontWeight.SemiBold),
    Font(R.font.zen_old_mincho_semibold, FontWeight.Bold),
)

val EnfanceTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = ZenOldMinchoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.08.em,
    ),
    headlineLarge = TextStyle(
        fontFamily = ZenOldMinchoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.08.em,
    ),
    headlineMedium = TextStyle(
        fontFamily = ZenOldMinchoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.08.em,
    ),
    headlineSmall = TextStyle(
        fontFamily = ZenOldMinchoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.08.em,
    ),
    titleLarge = TextStyle(
        fontFamily = ZenOldMinchoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.06.em,
    ),
    titleMedium = TextStyle(
        fontFamily = ZenKakuFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.05.em,
    ),
    titleSmall = TextStyle(
        fontFamily = ZenKakuFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.05.em,
    ),
    bodyLarge = TextStyle(
        fontFamily = ZenKakuFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 28.8.sp,
        letterSpacing = 0.05.em,
    ),
    bodyMedium = TextStyle(
        fontFamily = ZenKakuFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 25.2.sp,
        letterSpacing = 0.05.em,
    ),
    bodySmall = TextStyle(
        fontFamily = ZenKakuFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 21.6.sp,
        letterSpacing = 0.05.em,
    ),
    labelLarge = TextStyle(
        fontFamily = ZenKakuFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.em,
    ),
    labelMedium = TextStyle(
        fontFamily = ZenKakuFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.08.em,
    ),
    labelSmall = TextStyle(
        fontFamily = ZenKakuFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.05.em,
    ),
)
