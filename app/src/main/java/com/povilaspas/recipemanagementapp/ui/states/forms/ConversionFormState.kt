package com.povilaspas.recipemanagementapp.ui.states.forms

import com.povilaspas.recipemanagementapp.data.enums.UnitsEnum
import com.povilaspas.recipemanagementapp.data.models.IngredientUnitConversionData

data class ConversionFormState(
    val sourceAmount: FormFieldState<String, Double> =
        FormFieldState(
            viewState = "",
            modelState = FormFieldModelState.Unavailable
        ),

    val sourceUnit: FormFieldState<UnitsEnum?, UnitsEnum> =
        FormFieldState(
            viewState = null,
            modelState = FormFieldModelState.Unavailable
        ),

    val targetAmount: FormFieldState<String, Double> =
        FormFieldState(
            viewState = "",
            modelState = FormFieldModelState.Unavailable
        ),

    val targetUnit: FormFieldState<UnitsEnum?, UnitsEnum> =
        FormFieldState(
            viewState = null,
            modelState = FormFieldModelState.Unavailable
        )
) : FormState() {

    override val fields = listOf(
        sourceAmount,
        sourceUnit,
        targetAmount,
        targetUnit
    )

    fun toConversionData(id: Long?, ingredientId: Long): IngredientUnitConversionData? {
        if (hasErrors) {
            return null
        }

        val resolvedSourceAmount = sourceAmount.modelState.getOrThrow()
        val resolvedSourceUnit = sourceUnit.modelState.getOrThrow()
        val resolvedTargetAmount = targetAmount.modelState.getOrThrow()
        val resolvedTargetUnit = targetUnit.modelState.getOrThrow()

        return IngredientUnitConversionData(
            id = id,
            ingredientId = ingredientId,
            targetDimension = resolvedTargetUnit.dimension,
            targetUnit = resolvedTargetUnit,
            targetAmount = resolvedTargetAmount,
            sourceDimension = resolvedSourceUnit.dimension,
            sourceUnit = resolvedSourceUnit,
            sourceAmount = resolvedSourceAmount,
            directFactor = (resolvedTargetAmount * resolvedTargetUnit.baseFactor)
                    / (resolvedSourceAmount * resolvedSourceUnit.baseFactor),
            inverseFactor = (resolvedSourceAmount * resolvedSourceUnit.baseFactor)
                    / (resolvedTargetAmount * resolvedTargetUnit.baseFactor),
            isDirect = true
        )
    }

    companion object {
        fun fromConversionData(data: IngredientUnitConversionData): ConversionFormState {
            return ConversionFormState(
                sourceAmount = FormFieldState(
                    viewState = data.sourceAmount.toString(),
                    modelState = FormFieldModelState.Available(data.sourceAmount)
                ),
                sourceUnit = FormFieldState(
                    viewState = data.sourceUnit,
                    modelState = FormFieldModelState.Available(data.sourceUnit)
                ),
                targetAmount = FormFieldState(
                    viewState = data.targetAmount.toString(),
                    modelState = FormFieldModelState.Available(data.targetAmount)
                ),
                targetUnit = FormFieldState(
                    viewState = data.targetUnit,
                    modelState = FormFieldModelState.Available(data.targetUnit)
                )
            )
        }
    }
}