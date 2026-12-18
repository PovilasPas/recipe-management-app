package com.povilaspas.recipemanagementapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import com.povilaspas.recipemanagementapp.ui.theme.extensions.DarkColorSchemeExtension
import com.povilaspas.recipemanagementapp.ui.theme.extensions.DimensionsExtension
import com.povilaspas.recipemanagementapp.ui.theme.extensions.LightColorSchemeExtension
import com.povilaspas.recipemanagementapp.ui.theme.extensions.LocalColorSchemeExtension
import com.povilaspas.recipemanagementapp.ui.theme.extensions.LocalDimensionsExtension
import com.povilaspas.recipemanagementapp.ui.theme.extensions.LocalSpacingExtension
import com.povilaspas.recipemanagementapp.ui.theme.extensions.SpacingExtension

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

@Composable
fun RecipeManagementAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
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

    val colorSchemeExtension = if (darkTheme) DarkColorSchemeExtension else LightColorSchemeExtension

    CompositionLocalProvider(
        LocalColorSchemeExtension provides colorSchemeExtension,
        LocalSpacingExtension provides SpacingExtension,
        LocalDimensionsExtension provides DimensionsExtension
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}