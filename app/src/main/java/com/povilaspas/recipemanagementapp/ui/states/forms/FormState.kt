package com.povilaspas.recipemanagementapp.ui.states.forms

 abstract class FormState {
     protected open val fields: List<FormFieldState<*, *>> = listOf()
     val hasErrors: Boolean get() = fields.any { it.hasErrors }
     val isDirty: Boolean get() = fields.any { it.isDirty }
}