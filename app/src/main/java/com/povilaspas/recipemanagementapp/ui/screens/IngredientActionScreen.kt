package com.povilaspas.recipemanagementapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextButton
import com.povilaspas.recipemanagementapp.viewmodels.PhotoStep
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.povilaspas.recipemanagementapp.data.enums.UnitDimensionsEnum
import com.povilaspas.recipemanagementapp.data.enums.UnitsEnum
import com.povilaspas.recipemanagementapp.ui.components.input.ImageUpload
import com.povilaspas.recipemanagementapp.ui.components.menu.ActionsMenu
import com.povilaspas.recipemanagementapp.ui.components.menu.ActionsMenuItemData
import com.povilaspas.recipemanagementapp.ui.components.selection.SelectField
import com.povilaspas.recipemanagementapp.ui.composables.rememberWindowBreakpoints
import com.povilaspas.recipemanagementapp.ui.icons.ArrowRange
import com.povilaspas.recipemanagementapp.ui.icons.BarcodeScanner
import com.povilaspas.recipemanagementapp.ui.states.forms.IngredientFormState
import com.povilaspas.recipemanagementapp.ui.theme.extensions.ExtendedTheme
import com.povilaspas.recipemanagementapp.viewmodels.IngredientViewModel
import com.povilaspas.recipemanagementapp.viewmodels.controllers.IngredientFormController

@Composable
fun IngredientActionScreen(
    viewModel: IngredientViewModel,
) {
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val formController = viewModel.formController

    val isConnectedToInternet by viewModel.isConnectedToInternet.collectAsStateWithLifecycle()

    val photoStep by viewModel.photoStep.collectAsStateWithLifecycle()
    if (photoStep != PhotoStep.CLOSED) {
        val checking = photoStep == PhotoStep.CHECKING
        AlertDialog(
            onDismissRequest = viewModel::cancelConnectionCheck,
            properties = DialogProperties(
                dismissOnBackPress = checking,
                dismissOnClickOutside = checking
            ),
            title = {
                Text(if (checking) "Checking OpenAI connection…" else "Estimating nutrition…")
            },
            text = { LinearProgressIndicator(Modifier.fillMaxWidth()) },
            confirmButton = {
                if (checking) {
                    TextButton(onClick = viewModel::cancelConnectionCheck) { Text("Cancel") }
                }
            }
        )
    }

    val breakpoints = rememberWindowBreakpoints()

    Box(modifier = Modifier.fillMaxSize().imePadding()) {
        when {
            breakpoints.isMd -> HorizontalIngredientActionForm(
                formController = formController,
                formState = formState,
                isEditing = viewModel.isEditing,
                isConnectedToInternet = isConnectedToInternet,
                onSaveButtonClick = viewModel::save,
                onScannerButtonClick = viewModel::onScannerButtonClick,
                onPhotoClick = viewModel::startPhoto,
                onConversionButtonClick = viewModel::onConversionsButtonClick
            )
            else -> VerticalIngredientActionForm(
                formController = formController,
                formState = formState,
                isEditing = viewModel.isEditing,
                isConnectedToInternet = isConnectedToInternet,
                onSaveButtonClick = viewModel::save,
                onScannerButtonClick = viewModel::onScannerButtonClick,
                onPhotoClick = viewModel::startPhoto,
                onConversionButtonClick = viewModel::onConversionsButtonClick
            )
        }
    }
}

@Composable
fun HorizontalIngredientActionForm(
    formController: IngredientFormController,
    formState: IngredientFormState,
    isEditing: Boolean,
    isConnectedToInternet: Boolean,
    onSaveButtonClick: () -> Unit,
    onScannerButtonClick: () -> Unit,
    onPhotoClick: () -> Unit,
    onConversionButtonClick: () -> Unit
) {
    val isSaveEnabled = formState.isDirty && !formState.hasErrors

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = ExtendedTheme.spacing.md,
                vertical = ExtendedTheme.spacing.sm
            ),
        horizontalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.md)
    ) {
        ImageUpload(
            selectedImageUri = formState.image.viewState?.uri,
            onImageSelected = formController::onImageSelected
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm)
            ) {
                IngredientFormFields(
                    formController = formController,
                    formState = formState
                )
            }

            IngredientFromActions(
                isEditing = isEditing,
                isConnectedToInternet = isConnectedToInternet,
                isSaveEnabled = isSaveEnabled,
                onSaveButtonClick = onSaveButtonClick,
                onScannerButtonClick = onScannerButtonClick,
                onPhotoClick = onPhotoClick,
                onConversionButtonClick = onConversionButtonClick
            )
        }
    }
}

@Composable
fun VerticalIngredientActionForm(
    formController: IngredientFormController,
    formState: IngredientFormState,
    isEditing: Boolean,
    isConnectedToInternet: Boolean,
    onSaveButtonClick: () -> Unit,
    onScannerButtonClick: () -> Unit,
    onPhotoClick: () -> Unit,
    onConversionButtonClick: () -> Unit,
) {
    val isSaveEnabled = formState.isDirty && !formState.hasErrors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = ExtendedTheme.spacing.md,
                vertical = ExtendedTheme.spacing.sm
            ),
        verticalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm)
        ) {
            ImageUpload(
                selectedImageUri = formState.image.viewState?.uri,
                onImageSelected = formController::onImageSelected
            )

            IngredientFormFields(
                formController = formController,
                formState = formState
            )
        }

        IngredientFromActions(
            isEditing = isEditing,
            isConnectedToInternet = isConnectedToInternet,
            isSaveEnabled = isSaveEnabled,
            onSaveButtonClick = onSaveButtonClick,
            onScannerButtonClick = onScannerButtonClick,
            onPhotoClick = onPhotoClick,
            onConversionButtonClick = onConversionButtonClick
        )
    }
}

@Composable
fun IngredientFormFields(
    formController: IngredientFormController,
    formState: IngredientFormState,
) {
    Column(
        modifier = Modifier.fillMaxWidth()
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

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        SelectField(
            selected = formState.unitDimension.viewState,
            onSelect = formController::onUnitDimensionChange,
            options = UnitDimensionsEnum.entries,
            textProvider = { it.text },
            keyProvider = { it },
            isError = formState.isDirty && formState.unitDimension.hasErrors,
            label = { Text(text = "Measured by") },
            supportingText = {
                if (formState.isDirty) {
                    formState.unitDimension.errorMessage?.let { Text(text = it) }
                }
            }
        )
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = formState.amount.viewState,
                onValueChange = formController::onAmountChange,
                suffix = { Text(formState.unitDimension.viewState?.baseUnit?.abbreviation ?: "") },
                isError = formState.isDirty && formState.amount.hasErrors,
                singleLine = true,
                label = { Text(text = "Amount") },
                supportingText = {
                    if (formState.isDirty) {
                        formState.amount.errorMessage?.let { Text(text = it) }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Column(
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = formState.calories.viewState,
                onValueChange = formController::onCaloriesChange,
                suffix = { Text("Kcal") },
                isError = formState.isDirty && formState.calories.hasErrors,
                singleLine = true,
                label = { Text(text = "Calories") },
                supportingText = {
                    if (formState.isDirty) {
                        formState.calories.errorMessage?.let { Text(text = it) }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    Row (
        horizontalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            OutlinedTextField(
                value = formState.fat.viewState,
                onValueChange = formController::onFatChange,
                suffix = { Text(UnitsEnum.GRAMS.abbreviation) },
                isError = formState.isDirty && formState.fat.hasErrors,
                singleLine = true,
                label = { Text(text = "Fat") },
                supportingText = {
                    if (formState.isDirty) {
                        formState.fat.errorMessage?.let { Text(text = it) }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            OutlinedTextField(
                value = formState.carbohydrates.viewState,
                onValueChange = formController::onCarbohydratesChange,
                suffix = { Text(UnitsEnum.GRAMS.abbreviation) },
                isError = formState.isDirty && formState.carbohydrates.hasErrors,
                singleLine = true,
                label = { Text(text = "Carbohydrates", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                supportingText = {
                    if (formState.isDirty) {
                        formState.carbohydrates.errorMessage?.let { Text(text = it) }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            OutlinedTextField(
                value = formState.protein.viewState,
                onValueChange = formController::onProteinChange,
                suffix = { Text(UnitsEnum.GRAMS.abbreviation) },
                isError = formState.isDirty && formState.protein.hasErrors,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                label = { Text(text = "Protein") },
                supportingText = {
                    if (formState.isDirty) {
                        formState.protein.errorMessage?.let { Text(text = it) }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun IngredientFromActions(
    isEditing: Boolean,
    isConnectedToInternet: Boolean,
    isSaveEnabled: Boolean,
    onSaveButtonClick: () -> Unit,
    onScannerButtonClick: () -> Unit,
    onPhotoClick: () -> Unit,
    onConversionButtonClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onSaveButtonClick,
            enabled = isSaveEnabled,
            modifier = Modifier.weight(1f)
        ) {
            Text(text = "Save", style = MaterialTheme.typography.labelLarge)
        }

        ActionsMenu(
            actions = mutableListOf(
                ActionsMenuItemData(
                    title = { Text(text = "Scan barcode") },
                    icon = { Icon(imageVector = BarcodeScanner, contentDescription = null) },
                    onClick = onScannerButtonClick,
                    isEnabled = isConnectedToInternet
                ),
                ActionsMenuItemData(
                    title = { Text("Estimate nutrition from photo") },
                    icon = { Icon(Icons.Outlined.PhotoCamera, contentDescription = null) },
                    onClick = onPhotoClick,
                    isEnabled = isConnectedToInternet
                ),
                ActionsMenuItemData(
                    title = { Text(text = "Manage conversions") },
                    icon = {  Icon(imageVector = ArrowRange, contentDescription = null) },
                    onClick = onConversionButtonClick,
                    isEnabled = isEditing
                )
            )
        )
    }
}
