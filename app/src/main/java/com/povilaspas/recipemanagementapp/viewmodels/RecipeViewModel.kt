package com.povilaspas.recipemanagementapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.povilaspas.recipemanagementapp.MainApplication
import com.povilaspas.recipemanagementapp.data.models.NutritionCalculationResult
import com.povilaspas.recipemanagementapp.data.repositories.IngredientRepository
import com.povilaspas.recipemanagementapp.data.repositories.IngredientUnitConversionRepository
import com.povilaspas.recipemanagementapp.ui.states.forms.RecipeForm
import com.povilaspas.recipemanagementapp.ui.states.forms.RecipeFormState
import com.povilaspas.recipemanagementapp.ui.states.recipe.IngredientSelectionModalState
import com.povilaspas.recipemanagementapp.utils.data.NavigationEvent
import com.povilaspas.recipemanagementapp.utils.data.SnackbarEvent
import com.povilaspas.recipemanagementapp.utils.data.SnackbarTypeEnum
import com.povilaspas.recipemanagementapp.utils.result.Result
import com.povilaspas.recipemanagementapp.utils.services.ConversionResolutionService
import com.povilaspas.recipemanagementapp.utils.services.EventSink
import com.povilaspas.recipemanagementapp.utils.services.RecipeManagementService
import com.povilaspas.recipemanagementapp.utils.services.RecipeNutritionCalculationService
import com.povilaspas.recipemanagementapp.viewmodels.controllers.IngredientSelectionModalController
import com.povilaspas.recipemanagementapp.viewmodels.controllers.RecipeFormController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecipeViewModel(
    private val id: Long?,
    private val ingredientRepository: IngredientRepository,
    private val ingredientUnitConversionRepository: IngredientUnitConversionRepository,
    private val conversionResolutionService: ConversionResolutionService,
    private val recipeManagementService: RecipeManagementService,
    private val recipeNutritionCalculationService: RecipeNutritionCalculationService,
    private val navigationEventSink: EventSink<NavigationEvent>,
    private val snackbarEventSink: EventSink<SnackbarEvent>,
) : ViewModel() {
    private val form = RecipeForm()
    val formState = form
        .state
        .onStart { reload() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = form.state.value
        )
    val formController = RecipeFormController(form)

    private val _ingredientSelectionModalState = MutableStateFlow(IngredientSelectionModalState())
    val ingredientSelectionModalController = IngredientSelectionModalController(
        ingredientRepository = ingredientRepository,
        ingredientUnitConversionRepository = ingredientUnitConversionRepository,
        conversionResolutionService = conversionResolutionService,
        recipeManagementService = recipeManagementService,
        scope = viewModelScope,
        selectedIngredientIds = formState.map {
            state -> state
            .ingredients
            .viewState
            .map { item -> item.recipeIngredient.ingredient.id }
        },
    )

    val totalRecipeNutritionCalculationResult = formState
        .map { it.ingredients.viewState }
        .map { recipeNutritionCalculationService.calculateForIngredients(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = Result.Success(
                data = NutritionCalculationResult()
            )
        )

    fun onIngredientSelectionModalOpenAdd() {
        _ingredientSelectionModalState.update {
            it.copy(selectedIndex = null)
        }
        ingredientSelectionModalController.onOpen(null)
    }

    fun onIngredientSelectionModalOpenEdit(selectedIndex: Int) {
        _ingredientSelectionModalState.update {
            it.copy(selectedIndex = selectedIndex)
        }
        val recipeIngredient = form.ingredients.get().getOrNull(selectedIndex)?.recipeIngredient ?: return
        ingredientSelectionModalController.onOpen(recipeIngredient)
    }

    fun onIngredientSelectionModalCancel() {
        _ingredientSelectionModalState.update {
            it.copy(selectedIndex = null)
        }
        ingredientSelectionModalController.onCancel()
    }

    fun onIngredientSelectionModalSubmit() {
        val ingredientWithConversion = ingredientSelectionModalController.onSubmit() ?: return
        val selectedIndex = _ingredientSelectionModalState.value.selectedIndex

        if (selectedIndex != null) {
            formController.replaceIngredient(ingredientWithConversion, selectedIndex)
        } else {
            formController.addIngredient(ingredientWithConversion)
        }

        _ingredientSelectionModalState.update {
            it.copy(selectedIndex = null)
        }
    }

    fun onSelectedIngredientDelete(selectedIndex: Int) {
        formController.removeIngredient(selectedIndex)
    }

    fun save() {
        val recipeWithIngredientsData = formState.value.toRecipeWithIngredientsData() ?: return

        viewModelScope.launch {
            if (id == null) {
                recipeManagementService.insertRecipeWithIngredients(data = recipeWithIngredientsData)
                navigationEventSink.sendEvent(NavigationEvent.NavigateBack)
            } else {
                recipeManagementService.updateRecipeWithIngredients(recipeId = id, data = recipeWithIngredientsData)
                form.setState(
                    RecipeFormState.fromRecipeWithIngredientsData(
                        recipeManagementService.getRecipeWithIngredients(id)!!
                    )
                )
            }

            snackbarEventSink.sendEvent(
                SnackbarEvent(
                    message = "Recipe successfully saved",
                    type = SnackbarTypeEnum.SUCCESS
                )
            )
        }
    }

    private suspend fun reload() {
        if (id == null) {
            return
        }

        val recipeWithIngredientsData = recipeManagementService.getRecipeWithIngredients(id) ?: return

        form.setState(RecipeFormState.fromRecipeWithIngredientsData(recipeWithIngredientsData))
    }

    companion object {
        fun factory(
            id: Long? = null
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as MainApplication
                RecipeViewModel(
                    id,
                    application.ingredientRepository,
                    application.ingredientUnitConversionRepository,
                    ConversionResolutionService(),
                    application.recipeManagementService,
                    RecipeNutritionCalculationService(),
                    application.navigationEventSink,
                    application.snackbarEventSink
                )
            }
        }
    }
}