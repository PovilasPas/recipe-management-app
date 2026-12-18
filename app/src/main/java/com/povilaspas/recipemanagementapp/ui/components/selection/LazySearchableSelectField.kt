package com.povilaspas.recipemanagementapp.ui.components.selection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems

@Composable
fun <K : Any, T : Any> LazySearchableSelectField(
    value: T?,
    options: LazyPagingItems<T>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSelect: (T) -> Unit,
    keyProvider: (T) -> K,
    textProvider: (T) -> String,
    dialogTitle: String,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: @Composable () -> Unit = {}
) {
    var showDialog by rememberSaveable {
        mutableStateOf(false)
    }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = value?.let(textProvider).orEmpty(),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            isError = isError,
            supportingText = supportingText,
            singleLine = true,
            label = label,
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClick = {
                        onSearchQueryChange("")
                        showDialog = true
                    }
                )
        )
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
            },
            title = {
                Text(dialogTitle)
            },
            text = {
                LazySearchableSelectionInput(
                    isSelected = { value?.let(keyProvider) == keyProvider(it) },
                    textProvider = textProvider,
                    onSelect = {
                        onSelect(it)
                        showDialog = false
                    },
                    onSearchQueryChange = onSearchQueryChange,
                    options = options,
                    searchQuery = searchQuery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                )
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { showDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}