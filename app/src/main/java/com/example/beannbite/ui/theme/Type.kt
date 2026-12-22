package com.example.beannbite.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private fun serif(size: Int, line: Int) = TextStyle(
    fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
    fontSize = size.sp, lineHeight = line.sp, letterSpacing = (-0.3).sp
)

private fun sans(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = FontFamily.SansSerif, fontWeight = weight,
    fontSize = size.sp, lineHeight = line.sp, letterSpacing = 0.sp
)

/** Serif for headings, sans for everything people read or tap. */
val Typography = Typography(
    displaySmall = serif(36, 42),
    headlineLarge = serif(30, 36),
    headlineMedium = serif(26, 32),
    headlineSmall = serif(20, 26),
    titleLarge = sans(20, 26, FontWeight.Bold),
    titleMedium = sans(16, 22, FontWeight.SemiBold),
    titleSmall = sans(14, 19, FontWeight.SemiBold),
    bodyLarge = sans(16, 24),
    bodyMedium = sans(14, 21),
    bodySmall = sans(13, 18),
    labelLarge = sans(15, 20, FontWeight.SemiBold),
    labelMedium = sans(13, 17, FontWeight.Medium),
    labelSmall = sans(12, 16, FontWeight.Medium)
)
