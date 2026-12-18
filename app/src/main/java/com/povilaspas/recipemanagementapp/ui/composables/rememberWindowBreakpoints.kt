package com.povilaspas.recipemanagementapp.ui.composables

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.povilaspas.recipemanagementapp.ui.helpers.WindowBreakpoints

@Composable
fun rememberWindowBreakpoints(): WindowBreakpoints {
    val sizeClass = currentWindowAdaptiveInfoV2().windowSizeClass

    return remember(sizeClass) { WindowBreakpoints(sizeClass) }
}