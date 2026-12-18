package com.povilaspas.recipemanagementapp.ui.theme.extensions

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class spacingExtension(
    val xs: Dp,
    val sm: Dp,
    val md: Dp,
    val lg: Dp,
    val xl: Dp
)

val SpacingExtension = spacingExtension(
    xs = 4.dp,
    sm = 8.dp,
    md = 16.dp,
    lg = 24.dp,
    xl = 32.dp
)

val LocalSpacingExtension = staticCompositionLocalOf { SpacingExtension }

