package com.povilaspas.recipemanagementapp.ui.theme.extensions

import androidx.compose.runtime.Composable

object ExtendedTheme {
    val colorScheme: colorSchemeExtension
        @Composable
        get() = LocalColorSchemeExtension.current

    val spacing: spacingExtension
        @Composable
        get() = LocalSpacingExtension.current

    val dimensions: dimensionsExtension
        @Composable
        get() = LocalDimensionsExtension.current
}