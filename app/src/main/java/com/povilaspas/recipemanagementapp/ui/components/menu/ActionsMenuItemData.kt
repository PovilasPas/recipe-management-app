package com.povilaspas.recipemanagementapp.ui.components.menu

import androidx.compose.runtime.Composable

data class ActionsMenuItemData(
    val title: @Composable () -> Unit,
    val icon: @Composable () -> Unit,
    val onClick: () -> Unit,
    val isEnabled: Boolean = true
)
