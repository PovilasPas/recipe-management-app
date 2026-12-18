package com.povilaspas.recipemanagementapp.ui.components.menu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.povilaspas.recipemanagementapp.ui.theme.extensions.ExtendedTheme

@Composable
fun ActionsMenu(
    actions: List<ActionsMenuItemData>
) {
    var isExpanded by remember { mutableStateOf(false) }

    Box {
        IconButton(
            onClick = { isExpanded = !isExpanded },
            modifier = Modifier.size(ExtendedTheme.dimensions.iconButtonLg)
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = null,
                modifier = Modifier.size(ExtendedTheme.dimensions.iconLg)
            )
        }

        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false }
        ) {
            actions.forEach { action ->
                DropdownMenuItem(
                    text = action.title,
                    leadingIcon = action.icon,
                    onClick = {
                        isExpanded = false
                        action.onClick()
                    },
                    enabled = action.isEnabled
                )
            }
        }
    }
}