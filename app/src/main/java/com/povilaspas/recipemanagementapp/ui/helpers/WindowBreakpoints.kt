package com.povilaspas.recipemanagementapp.ui.helpers

import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXTRA_LARGE_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_LARGE_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND

data class WindowBreakpoints(
    private val sizeClass: WindowSizeClass
) {
    val isSm: Boolean
        get() = sizeClass.isWidthAtLeastBreakpoint(
            WIDTH_DP_MEDIUM_LOWER_BOUND
        )

    val isMd: Boolean
        get() = sizeClass.isWidthAtLeastBreakpoint(
            WIDTH_DP_EXPANDED_LOWER_BOUND
        )

    val isLg: Boolean
        get() = sizeClass.isWidthAtLeastBreakpoint(
            WIDTH_DP_LARGE_LOWER_BOUND
        )

    val isXl: Boolean
        get() = sizeClass.isWidthAtLeastBreakpoint(
            WIDTH_DP_EXTRA_LARGE_LOWER_BOUND
        )
}
