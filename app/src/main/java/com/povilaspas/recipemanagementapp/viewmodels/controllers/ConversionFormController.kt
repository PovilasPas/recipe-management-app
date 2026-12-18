package com.povilaspas.recipemanagementapp.viewmodels.controllers

import com.povilaspas.recipemanagementapp.data.enums.UnitsEnum
import com.povilaspas.recipemanagementapp.ui.states.forms.ConversionForm

class ConversionFormController(
    private val form: ConversionForm
) {
    fun onSourceUnitChange(value: UnitsEnum?) {
        form.sourceUnit.set(value)
    }

    fun onSourceAmountChange(value: String) {
        form.sourceAmount.set(value)
    }

    fun onTargetUnitChange(value: UnitsEnum?) {
        form.targetUnit.set(value)
    }

    fun onTargetAmountChange(value: String) {
        form.targetAmount.set(value)
    }
}