package com.povilaspas.recipemanagementapp.ui.composables

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.runtime.Composable
import com.povilaspas.recipemanagementapp.ui.theme.extensions.ExtendedTheme
import com.povilaspas.recipemanagementapp.utils.data.CustomSnackbarVisuals
import com.povilaspas.recipemanagementapp.utils.data.SnackbarTypeEnum

@Composable
fun CustomSnackbar(
    snackbarData: SnackbarData
) {
    val visuals = snackbarData.visuals as CustomSnackbarVisuals

    val (containerColor, contentColor) = when (visuals.type) {
        SnackbarTypeEnum.SUCCESS -> ExtendedTheme.colorScheme.success to ExtendedTheme.colorScheme.onSuccess
        SnackbarTypeEnum.ERROR -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.onError
        SnackbarTypeEnum.WARNING -> ExtendedTheme.colorScheme.warning to ExtendedTheme.colorScheme.onWarning
        SnackbarTypeEnum.INFO -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }

    Snackbar(
        snackbarData = snackbarData,
        containerColor = containerColor,
        contentColor = contentColor,
        actionColor = containerColor,
        actionContentColor = contentColor,
        dismissActionContentColor = contentColor
    )
}