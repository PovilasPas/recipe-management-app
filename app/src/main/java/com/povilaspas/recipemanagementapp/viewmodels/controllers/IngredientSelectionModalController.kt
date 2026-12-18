package com.povilaspas.recipemanagementapp.viewmodels.controllers

import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.povilaspas.recipemanagementapp.data.enums.UnitDimensionsEnum
import com.povilaspas.recipemanagementapp.data.models.ExistingIngredientData
import com.povilaspas.recipemanagementapp.data.models.IngredientSearchFilter
import com.povilaspas.recipemanagementapp.data.models.RecipeIngredientData
import com.povilaspas.recipemanagementapp.data.models.RecipeIngredientWithConversionData
import com.povilaspas.recipemanagementapp.data.repositories.IngredientRepository
import com.povilaspas.recipemanagementapp.data.repositories.IngredientUnitConversionRepository
import com.povilaspas.recipemanagementapp.ui.states.forms.RecipeIngredientSelectionForm
import com.povilaspas.recipemanagementapp.ui.states.forms.RecipeIngredientSelectionFormState
import com.povilaspas.recipemanagementapp.utils.services.ConversionResolutionService
import com.povilaspas.recipemanagementapp.utils.services.RecipeManagementService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.milliseconds

class IngredientSelectionModalController(
    private val ingredientRepository: IngredientRepository,
    private val ingredientUnitConversionRepository: IngredientUnitConversionRepository,
    private val conversionResolutionService: ConversionResolutionService,
    private val recipeManagementService: RecipeManagementService,
    private val scope: CoroutineScope,
    selectedIngredientIds: Flow<List<Long>>
) {
    private val form = RecipeIngredientSelectionForm()
    val formController = RecipeIngredientSelectionFormController(form)
    val formState = form.state

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isEditing = MutableStateFlow(false)
    val isEditing = _isEditing.asStateFlow()

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val ingredientOptions: Flow<PagingData<ExistingIngredientData>> = combine(
        _searchQuery.map { it.trim() }.distinctUntilChanged().debounce(300.milliseconds),
        selectedIngredientIds,
        formState.map { it.ingredient.viewState?.id }
    ) { query, selectedIds, currentId ->
        IngredientSearchFilter(
            query = query,
            excludedIds = selectedIds.filter { it != currentId }.toSet()
        )
    }
        .distinctUntilChanged()
        .flatMapLatest { filter ->
            ingredientRepository.search(filter)
        }
        .cachedIn(scope)


    @OptIn(ExperimentalCoroutinesApi::class)
    private val _conversions = formState
        .map { it.ingredient.viewState }
        .flatMapLatest { value ->
            if (value == null) {
                flowOf(listOf())
            } else {
                ingredientUnitConversionRepository
                    .observeForIngredient(value.id)
                    .map { conversionResolutionService.resolveAllConversions(it) }
                    .flowOn(Dispatchers.Default)
                    .map { items ->
                        items.filter { item ->
                            item.sourceDimension == value.dimension ||
                            item.targetDimension == value.dimension
                        }
                    }
            }
        }
        .stateIn(
            scope = scope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = listOf()
        )

    val unitOptions = combine(
        formState.map { it.ingredient.viewState },
        _conversions
    ) { value, items ->

        val dimensions = mutableSetOf<UnitDimensionsEnum>()

        value?.dimension?.let {
            dimensions.add(it)
        }

        items.forEach { item ->
            dimensions.add(item.sourceDimension)
            dimensions.add(item.targetDimension)
        }

        dimensions.flatMap { it.getUnits() }
    }.stateIn(
        scope = scope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = listOf()
    )

    fun onSearchQueryChange(value: String) {
        _searchQuery.update { value }
    }

    fun onCancel() {
        reset()
    }

    fun onOpen(ingredient: RecipeIngredientData?) {
        if (ingredient == null) {
            return
        }

        _isEditing.update { true }
        form.setState(RecipeIngredientSelectionFormState.fromRecipeIngredientData(ingredient))
    }

    fun onSubmit(): RecipeIngredientWithConversionData? {
        val ingredient = formState.value.toRecipeIngredientData()
        val conversions = _conversions.value

        reset()

        if (ingredient == null) {
            return null
        }

        return recipeManagementService.buildRecipeIngredientWithConversion(ingredient, conversions)
    }

    private fun reset() {
        _isEditing.update { false }
        form.setState(RecipeIngredientSelectionFormState())
    }
}