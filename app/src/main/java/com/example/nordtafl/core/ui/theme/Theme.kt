package com.example.nordtafl.core.theme // <-- Mantenemos el paquete correcto

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext


private val DarkColorScheme = darkColorScheme(
    primary = GoldNorse,
    secondary = IceBlue,
    tertiary = BloodRed,
    background = DeepBlack,
    surface = DarkSlate,
    onPrimary = BoneWhite,
    onSecondary = BoneWhite,
    onBackground = BoneWhite,
    onSurface = BoneWhite,
    outline = BorderGray
)

private val LightColorScheme = lightColorScheme(
    primary = GoldNorse,
    secondary = IceBlue,
    tertiary = BloodRed,
    background = DeepBlack,
    surface = DarkSlate,
    onPrimary = BoneWhite,
    onSecondary = BoneWhite,
    onBackground = BoneWhite,
    onSurface = BoneWhite,
    outline = BorderGray
)

@Composable
fun NordtaflTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Apagado para que no interfiera con su paleta
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NordTaflTypography,
        content = content
    )
}