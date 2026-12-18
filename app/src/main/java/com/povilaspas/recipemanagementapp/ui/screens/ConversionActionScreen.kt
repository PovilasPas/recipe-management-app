package com.povilaspas.recipemanagementapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.povilaspas.recipemanagementapp.data.enums.UnitsEnum
import com.povilaspas.recipemanagementapp.ui.components.selection.SelectField
import com.povilaspas.recipemanagementapp.ui.composables.rememberWindowBreakpoints
import com.povilaspas.recipemanagementapp.ui.states.forms.ConversionFormState
import com.povilaspas.recipemanagementapp.ui.theme.extensions.ExtendedTheme
import com.povilaspas.recipemanagementapp.viewmodels.ConversionViewModel
import com.povilaspas.recipemanagementapp.viewmodels.controllers.ConversionFormController
import kotlin.math.max

@Composable
fun ConversionActionScreen(
    viewModel: ConversionViewModel
) {
    val allowedSourceUnits by viewModel.allowedSourceDimensions.collectAsStateWithLifecycle()
    val allowedTargetUnits by viewModel.allowedTargetUnits.collectAsStateWithLifecycle()

    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val formController = viewModel.formController

    val breakpoints = rememberWindowBreakpoints()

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
        when {
            breakpoints.isMd -> HorizontalConversionActionForm(
                formState = formState,
                formController = formController,
                allowedSourceUnits = allowedSourceUnits,
                allowedTargetUnits = allowedTargetUnits
            )
            else -> VerticalConversionActionForm(
                formState = formState,
                formController = formController,
                allowedSourceUnits = allowedSourceUnits,
                allowedTargetUnits = allowedTargetUnits
            )
        }

        Button(
            onClick = viewModel::save,
            enabled = isSaveEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Save", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun ColumnScope.VerticalConversionActionForm(
    formState: ConversionFormState,
    formController: ConversionFormController,
    allowedSourceUnits: List<UnitsEnum>,
    allowedTargetUnits: List<UnitsEnum>,
) {
    Column(
        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm)
    ) {
        SourceInputFields(
            formState = formState,
            formController = formController,
            allowedUnits = allowedSourceUnits,
            modifier = Modifier.fillMaxWidth()
        )
        TargetInputFields(
            formState = formState,
            formController = formController,
            allowedUnits = allowedTargetUnits,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ColumnScope.HorizontalConversionActionForm(
    formState: ConversionFormState,
    formController: ConversionFormController,
    allowedSourceUnits: List<UnitsEnum>,
    allowedTargetUnits: List<UnitsEnum>
) {
    Row(
        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.lg)
    ) {
        SourceInputFields(
            formState = formState,
            formController = formController,
            allowedUnits = allowedSourceUnits,
            modifier = Modifier.weight(1f)
        )

        TargetInputFields(
            formState = formState,
            formController = formController,
            allowedUnits = allowedTargetUnits,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun SourceInputFields(
    formState: ConversionFormState,
    formController: ConversionFormController,
    allowedUnits: List<UnitsEnum>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm)
    ) {
        Column(
            modifier = Modifier.weight(0.6f)
        ) {
            OutlinedTextField(
                value = formState.sourceAmount.viewState,
                onValueChange = formController::onSourceAmountChange,
                isError = formState.isDirty && formState.sourceAmount.hasErrors,
                singleLine = true,
                label = { Text(text = "Source amount") },
                supportingText = {
                    if (formState.isDirty) {
                        formState.sourceAmount.errorMessage?.let { Text(text = it) }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Column(
            modifier =  Modifier.weight(0.4f)
        ) {
            SelectField(
                selected = formState.sourceUnit.viewState,
                onSelect = formController::onSourceUnitChange,
                options = allowedUnits,
                textProvider = { it.text },
                keyProvider = { it },
                isError = formState.isDirty && formState.sourceUnit.hasErrors,
                label = { Text(text = "Source units", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                supportingText = {
                    if (formState.isDirty) {
                        formState.sourceUnit.errorMessage?.let { Text(text = it) }
                    }
                }
            )
        }
    }
}

@Composable
fun TargetInputFields(
    formState: ConversionFormState,
    formController: ConversionFormController,
    allowedUnits: List<UnitsEnum>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ExtendedTheme.spacing.sm)
    ) {
        Column(
            modifier = Modifier.weight(0.6f)
        ) {
            OutlinedTextField(
                value = formState.targetAmount.viewState,
                onValueChange = formController::onTargetAmountChange,
                isError = formState.isDirty && formState.targetAmount.hasErrors,
                singleLine = true,
                label = { Text(text = "Target amount") },
                supportingText = {
                    if (formState.isDirty) {
                        formState.targetAmount.errorMessage?.let { Text(text = it) }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Column(
            modifier = Modifier.weight(0.4f)
        ) {
            SelectField(
                selected = formState.targetUnit.viewState,
                onSelect = formController::onTargetUnitChange,
                options = allowedUnits,
                textProvider = { it.text },
                keyProvider = { it },
                isError = formState.isDirty && formState.targetUnit.hasErrors,
                label = { Text(text = "Target units", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                supportingText = {
                    if (formState.isDirty) {
                        formState.targetUnit.errorMessage?.let { Text(text = it) }
                    }
                }
            )
        }
    }
}