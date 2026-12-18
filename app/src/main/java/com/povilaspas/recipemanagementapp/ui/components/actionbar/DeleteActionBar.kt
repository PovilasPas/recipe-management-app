package com.povilaspas.recipemanagementapp.ui.components.actionbar

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.povilaspas.recipemanagementapp.ui.theme.extensions.ExtendedTheme

@Composable
fun DeleteActionBar(
    modifier: Modifier = Modifier,
    title: String,
    onSelectionDelete: () -> Unit,
    onSelectionCancel: () -> Unit
) {
    ActionBar(
        modifier = modifier,
        content = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        },
        actions = {
            IconButton(
                onClick = onSelectionDelete,
                modifier = Modifier.size(ExtendedTheme.dimensions.iconButtonLg)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    modifier = Modifier.size(ExtendedTheme.dimensions.iconLg)
                )
            }
            IconButton(
                onClick = onSelectionCancel,
                modifier = Modifier.size(ExtendedTheme.dimensions.iconButtonLg)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    modifier = Modifier.size(ExtendedTheme.dimensions.iconLg)
                )
            }
        }
    )
}