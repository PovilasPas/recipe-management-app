package com.povilaspas.recipemanagementapp.ui.theme.extensions

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class colorSchemeExtension(
    val success: Color,
    val onSuccess: Color,
    val warning: Color,
    val onWarning: Color
)

val LightColorSchemeExtension = colorSchemeExtension(
    success = Color(0xFF2E7D32),
    onSuccess = Color(0xFFFFFFFF),
    warning = Color(0xFFF9A825),
    onWarning = Color(0xFF212121)
)

val DarkColorSchemeExtension = colorSchemeExtension(
    success = Color(0xFF81C784),
    onSuccess = Color(0xFF003909),
    warning = Color(0xFFFFD54F),
    onWarning = Color(0xFF332500)
)

val LocalColorSchemeExtension = staticCompositionLocalOf { LightColorSchemeExtension }