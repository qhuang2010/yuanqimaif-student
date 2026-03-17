package com.tcm.clinical.ui.design

import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object TcmColorTokens {
    val Primary = Color(0xFF1F5A45)
    val PrimaryLight = Color(0xFF3F725C)
    val PrimaryDark = Color(0xFF163B2F)
    val PrimaryContainer = Color(0xFFDCEEE5)
    val OnPrimaryContainer = Color(0xFF103328)

    val Secondary = Color(0xFFB78552)
    val SecondaryLight = Color(0xFFD8AA72)
    val SecondaryDark = Color(0xFF7D5632)
    val SecondaryContainer = Color(0xFFF4E6D6)
    val OnSecondaryContainer = Color(0xFF5F3D1A)

    val Background = Color(0xFFF4F0E8)
    val Surface = Color(0xFFFFFCF7)
    val SurfaceMuted = Color(0xFFE6E0D4)

    val TextPrimary = Color(0xFF1F2622)
    val TextSecondary = Color(0xFF5B655D)
    val TextInverse = Color.White

    val Success = Color(0xFF2F7B59)
    val Warning = Color(0xFFB78552)
    val Error = Color(0xFFB53939)
}

object TcmSpacingTokens {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 24.dp
    val Xxl = 32.dp
}

object TcmShapeTokens {
    val Input = 18.dp
    val Card = 28.dp
    val Hero = 30.dp
    val Pill = 999.dp
}

val TcmLightColorScheme = lightColorScheme(
    primary = TcmColorTokens.Primary,
    onPrimary = TcmColorTokens.TextInverse,
    primaryContainer = TcmColorTokens.PrimaryContainer,
    onPrimaryContainer = TcmColorTokens.OnPrimaryContainer,
    secondary = TcmColorTokens.Secondary,
    onSecondary = TcmColorTokens.TextInverse,
    secondaryContainer = TcmColorTokens.SecondaryContainer,
    onSecondaryContainer = TcmColorTokens.OnSecondaryContainer,
    tertiary = TcmColorTokens.Success,
    background = TcmColorTokens.Background,
    onBackground = TcmColorTokens.TextPrimary,
    surface = TcmColorTokens.Surface,
    onSurface = TcmColorTokens.TextPrimary,
    surfaceVariant = TcmColorTokens.SurfaceMuted,
    onSurfaceVariant = TcmColorTokens.TextSecondary,
    outline = Color(0xFFD0C7B8),
    error = TcmColorTokens.Error
)

val TcmTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp
    )
)
