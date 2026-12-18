package com.povilaspas.recipemanagementapp.ui.theme.extensions

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class dimensionsExtension(
    val iconSm: Dp,
    val iconMd: Dp,
    val iconLg: Dp,

    val iconButtonSm: Dp,
    val iconButtonMd: Dp,
    val iconButtonLg: Dp,

    val cardElevation: Dp,

    val dividerThickness: Dp,
    val minHeadingHeight: Dp
)

val DimensionsExtension = dimensionsExtension(
    iconSm = 16.dp,
    iconMd = 20.dp,
    iconLg = 24.dp,

    iconButtonSm = 32.dp,
    iconButtonMd = 40.dp,
    iconButtonLg = 48.dp,

    cardElevation = 6.dp,

    dividerThickness = 1.dp,
    minHeadingHeight = 48.dp
)

val LocalDimensionsExtension = staticCompositionLocalOf { DimensionsExtension }
