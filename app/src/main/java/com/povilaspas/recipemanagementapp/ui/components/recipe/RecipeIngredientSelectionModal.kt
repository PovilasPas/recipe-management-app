package com.povilaspas.recipemanagementapp.ui.components.recipe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.povilaspas.recipemanagementapp.ui.theme.extensions.ExtendedTheme
import com.povilaspas.recipemanagementapp.ui.components.selection.LazySearchableSelectField
import com.povilaspas.recipemanagementapp.ui.components.selection.SelectField
import com.povilaspas.recipemanagementapp.viewmodels.controllers.IngredientSelectionModalController

@Composable
fun RecipeIngredientSelectionModal(
    onSubmit: () -> Unit,
    onCancel: () -> Unit,
    controller: IngredientSelectionModalController
) {
    val formState by controller.formState.collectAsStateWithLifecycle()
    val ingredientOptions = controller.ingredientOptions.collectAsLazyPagingItems()
    val unitOptions by controller.unitOptions.collectAsStateWithLifecycle()
    val searchQuery by controller.searchQuery.collectAsStateWithLifecycle()
    val isEditing by controller.isEditing.collectAsStateWithLifecycle()

    val isSaveEnabled = formState.isDirty && !formState.hasErrors
    val formController = controller.formController

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        OutlinedCard(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .padding(horizontal = ExtendedTheme.spacing.md)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = ExtendedTheme.spacing.md,
                        vertical = ExtendedTheme.spacing.sm
                    ),
                verticalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        LazySearchableSelectField(
                            value = formState.ingredient.viewState,
                            options = ingredientOptions,
                            searchQuery = searchQuery,
                            onSearchQueryChange = controller::onSearchQueryChange,
                            onSelect = formController::onIngredientSelect,
                            keyProvider = { it.id },
                            textProvider = { it.name },
                            dialogTitle = "Select ingredient",
                            isError = formState.isDirty && formState.ingredient.hasErrors,
                            label = { Text(text = "Ingredient") },
                            supportingText = {
                                if (formState.isDirty) {
                                    formState.ingredient.errorMessage?.let { Text(text = it) }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.md),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value  = formState.amount.viewState,
                            onValueChange = formController::onAmountChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            isError = formState.isDirty && formState.amount.hasErrors,
                            label = { Text(text = "Amount") },
                            supportingText = {
                                if (formState.isDirty) {
                                    formState.amount.errorMessage?.let { Text(text = it) }
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            ),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        SelectField(
                            selected = formState.units.viewState,
                            onSelect = formController::onUnitsSelect,
                            options = unitOptions,
                            textProvider = { it.text },
                            keyProvider = { it },
                            isError = formState.isDirty && formState.units.hasErrors,
                            label = { Text(text = "Units") },
                            supportingText = {
                                if (formState.isDirty) {
                                    formState.units.errorMessage?.let { Text(text = it) }
                                }
                            }
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm)
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Button(
                            onClick = onSubmit,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ExtendedTheme.colorScheme.success,
                                contentColor = ExtendedTheme.colorScheme.onSuccess
                            ),
                            enabled = isSaveEnabled,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (isEditing) {
                                Text("Save")
                            } else {
                                Text("Add")
                            }
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Button(
                            onClick = onCancel,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cancel")
                        }
                    }
                }
            }
        }
    }
}