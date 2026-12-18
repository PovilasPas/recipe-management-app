package com.povilaspas.recipemanagementapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.povilaspas.recipemanagementapp.data.models.NutritionCalculationError
import com.povilaspas.recipemanagementapp.data.models.NutritionCalculationResult
import com.povilaspas.recipemanagementapp.ui.components.extras.BulletPoint
import com.povilaspas.recipemanagementapp.ui.components.input.ImageUpload
import com.povilaspas.recipemanagementapp.ui.components.recipe.RecipeIngredientSelectionModal
import com.povilaspas.recipemanagementapp.ui.composables.Heading
import com.povilaspas.recipemanagementapp.ui.composables.rememberWindowBreakpoints
import com.povilaspas.recipemanagementapp.ui.states.forms.RecipeFormState
import com.povilaspas.recipemanagementapp.ui.theme.extensions.ExtendedTheme
import com.povilaspas.recipemanagementapp.utils.result.Result
import com.povilaspas.recipemanagementapp.viewmodels.RecipeViewModel
import com.povilaspas.recipemanagementapp.viewmodels.controllers.RecipeFormController

@Composable
fun RecipeActionScreen(viewModel: RecipeViewModel) {
    val totalNutritionCalculationResult by viewModel
        .totalRecipeNutritionCalculationResult
        .collectAsStateWithLifecycle()

    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val formController = viewModel.formController
    val modalController = viewModel.ingredientSelectionModalController

    val breakpoints = rememberWindowBreakpoints()
    var isIngredientModalOpen by rememberSaveable { mutableStateOf(false) }

    when {
        breakpoints.isMd -> HorizontalRecipeActionForm(
            formState = formState,
            formController = formController,
            totalNutritionCalculationResult = totalNutritionCalculationResult,
            onIngredientAdd = viewModel::onIngredientSelectionModalOpenAdd,
            onIngredientEdit = viewModel::onIngredientSelectionModalOpenEdit,
            onIngredientDelete = viewModel::onSelectedIngredientDelete,
            onSaveButtonClick = viewModel::save
        )
        else -> VerticalRecipeActionForm(
            formState = formState,
            formController = formController,
            totalNutritionCalculationResult = totalNutritionCalculationResult,
            onIngredientAdd = {
                viewModel.onIngredientSelectionModalOpenAdd()
                isIngredientModalOpen = true
            },
            onIngredientEdit = { selectedIndex ->
                viewModel.onIngredientSelectionModalOpenEdit(selectedIndex)
                isIngredientModalOpen = true
            },
            onIngredientDelete = viewModel::onSelectedIngredientDelete,
            onSaveButtonClick = viewModel::save
        )
    }

    if (isIngredientModalOpen) {
        RecipeIngredientSelectionModal(
            onCancel = {
                viewModel.onIngredientSelectionModalCancel()
                isIngredientModalOpen = false
            },
            onSubmit = {
                viewModel.onIngredientSelectionModalSubmit()
                isIngredientModalOpen = false
            },
            controller = modalController
        )
    }
}

@Composable
fun HorizontalRecipeActionForm(
    formState: RecipeFormState,
    formController: RecipeFormController,
    totalNutritionCalculationResult: Result<NutritionCalculationResult, NutritionCalculationError>,
    onIngredientAdd: () -> Unit,
    onIngredientEdit: (Int) -> Unit,
    onIngredientDelete: (Int) -> Unit,
    onSaveButtonClick: () -> Unit
) {
    val isSaveEnabled = formState.isDirty && !formState.hasErrors

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                vertical = ExtendedTheme.spacing.sm
            ),
        horizontalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.md)
    ) {
        ImageUpload(
            selectedImageUri = formState.image.viewState?.uri,
            onImageSelected = formController::onImageSelected,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm)
            ) {
                recipeFormFields(formState, formController)
                recipeIngredientList(
                    formState = formState,
                    onIngredientAdd = onIngredientAdd,
                    onIngredientEdit = onIngredientEdit,
                    onIngredientDelete = onIngredientDelete
                )
                recipeNutritionalInformation(totalNutritionCalculationResult)
            }

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ExtendedTheme.spacing.sm),
                onClick = onSaveButtonClick,
                enabled = isSaveEnabled
            ) {
                Text(text = "Save", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun VerticalRecipeActionForm(
    formState: RecipeFormState,
    formController: RecipeFormController,
    totalNutritionCalculationResult: Result<NutritionCalculationResult, NutritionCalculationError>,
    onIngredientAdd: () -> Unit,
    onIngredientEdit: (Int) -> Unit,
    onIngredientDelete: (Int) -> Unit,
    onSaveButtonClick: () -> Unit
) {
    val isSaveEnabled = formState.isDirty && !formState.hasErrors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = ExtendedTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm)
        ) {
            item {
                ImageUpload(
                    selectedImageUri = formState.image.viewState?.uri,
                    onImageSelected = formController::onImageSelected,
                    modifier = Modifier.padding(horizontal = ExtendedTheme.spacing.sm)
                )
            }

            recipeFormFields(formState, formController)
            recipeIngredientList(
                formState = formState,
                onIngredientAdd = onIngredientAdd,
                onIngredientEdit = onIngredientEdit,
                onIngredientDelete = onIngredientDelete
            )
            recipeNutritionalInformation(totalNutritionCalculationResult)
        }

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ExtendedTheme.spacing.sm),
            onClick = onSaveButtonClick,
            enabled = isSaveEnabled
        ) {
            Text(text = "Save", style = MaterialTheme.typography.labelLarge)
        }
    }
}

fun LazyListScope.recipeFormFields(
    formState: RecipeFormState,
    formController: RecipeFormController
) {
    item {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ExtendedTheme.spacing.sm)
        ) {
            OutlinedTextField(
                value = formState.name.viewState,
                onValueChange = formController::onNameChange,
                isError = formState.isDirty && formState.name.hasErrors,
                singleLine = true,
                label = { Text(text = "Name") },
                supportingText = {
                    if (formState.isDirty) {
                        formState.name.errorMessage?.let { Text(text = it) }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

fun LazyListScope.recipeIngredientList(
    formState: RecipeFormState,
    onIngredientAdd: () -> Unit,
    onIngredientEdit: (Int) -> Unit,
    onIngredientDelete: (Int) -> Unit
) {
    item {
        Heading(
            title = "Ingredients",
        ) {
            IconButton(
                onClick = onIngredientAdd,
                modifier = Modifier.size(ExtendedTheme.dimensions.iconButtonMd)

            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(ExtendedTheme.dimensions.iconMd)
                )
            }
        }
    }

    if (formState.ingredients.viewState.isEmpty()) {
        item {
            ListItem(
                modifier = Modifier.padding(horizontal = ExtendedTheme.spacing.sm)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Ingredient list is empty")
                }
            }
        }
    } else {
        itemsIndexed(formState.ingredients.viewState) { index, item ->
            ListItem(
                modifier = Modifier.padding(horizontal = ExtendedTheme.spacing.sm),
                leadingContent = { BulletPoint() },
                supportingContent = {
                    Text(text = "${item.recipeIngredient.amount} ${item.recipeIngredient.units.abbreviation}")
                },
                trailingContent = {
                    Row {
                        IconButton(
                            onClick = { onIngredientEdit(index) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null
                            )
                        }
                        IconButton(
                            onClick = { onIngredientDelete(index) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null
                            )
                        }
                    }
                }
            ) {
                Text(text = item.recipeIngredient.ingredient.name)
            }
        }
    }
}

fun LazyListScope.recipeNutritionalInformation(
    totalNutritionCalculationResult:  Result<NutritionCalculationResult, NutritionCalculationError>
) {
    item {
        Heading(title = "Nutritional Facts")
    }

    item {
        Column(
            modifier = Modifier.padding(horizontal = ExtendedTheme.spacing.sm)
        ) {
            when (totalNutritionCalculationResult) {
                is Result.Success -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Calories:", modifier = Modifier.weight(1f))
                        Text(text = "${"%.2f".format(totalNutritionCalculationResult.data.calories)} kcal")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Protein:", modifier = Modifier.weight(1f))
                        Text(text = "${"%.2f".format(totalNutritionCalculationResult.data.protein)} g",)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Carbohydrates:", modifier = Modifier.weight(1f))
                        Text(text = "${"%.2f".format(totalNutritionCalculationResult.data.carbohydrates)} g",)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Fat:", modifier = Modifier.weight(1f))
                        Text(text = "${"%.2f".format(totalNutritionCalculationResult.data.fat)} g",)
                    }
                }
                is Result.Error -> {
                    Text(text = "Total calories could not be resolved.")
                    Text(text = "Total protein could not be resolved.")
                    Text(text = "Total carbohydrates could not be resolved.")
                    Text(text = "Total fat could not be resolved.")
                }
            }
        }
    }
}