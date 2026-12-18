package com.povilaspas.recipemanagementapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.paging.cachedIn
import com.povilaspas.recipemanagementapp.MainApplication
import com.povilaspas.recipemanagementapp.data.models.IngredientListData
import com.povilaspas.recipemanagementapp.data.repositories.IngredientRepository
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.utils.data.NavigationEvent
import com.povilaspas.recipemanagementapp.utils.data.SnackbarEvent
import com.povilaspas.recipemanagementapp.utils.data.SnackbarTypeEnum
import com.povilaspas.recipemanagementapp.utils.services.EventSink
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class IngredientListViewModel(
    private val repository: IngredientRepository,
    private val snackbarEventSink: EventSink<SnackbarEvent>,
    private val navigationEventSink: EventSink<NavigationEvent>,
) : ViewModel() {
    private val _selected = MutableStateFlow(setOf<Long>())
    val selected = _selected.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val ingredients = searchQuery
        .map { it.trim() }
        .debounce(300.milliseconds)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            repository.observePaged(query)
        }
        .cachedIn(viewModelScope)

    fun onIngredientAddButtonClick() {
        viewModelScope.launch {
            navigationEventSink.sendEvent(
                NavigationEvent.NavigateTo(Route.IngredientAdd)
            )
        }
    }

    fun onIngredientCardClick(ingredient: IngredientListData) {
        if (_selected.value.isNotEmpty()) {
            selectIngredient(ingredient)
        } else {
            viewModelScope.launch {
                navigationEventSink.sendEvent(
                    NavigationEvent.NavigateTo(
                        Route.IngredientEdit(ingredient.ingredient.id)
                    )
                )
            }
        }
    }

    fun onIngredientCardLongClick(ingredient: IngredientListData) {
        selectIngredient(ingredient)
    }

    fun onSelectionDelete() {
        viewModelScope.launch {
            repository.bulkDelete(_selected.value)
            _selected.update { setOf() }

            snackbarEventSink.sendEvent(
                SnackbarEvent(
                    message = "Deletion successful",
                    type = SnackbarTypeEnum.SUCCESS
                )
            )
        }
    }

    fun onSelectionCancel() {
        _selected.update { setOf() }
    }

    fun onSearchQueryChange(value: String) {
        _searchQuery.update { value }
    }

    private fun selectIngredient(ingredient: IngredientListData) {
        if (ingredient.isUsedInRecipe) {
            viewModelScope.launch {
                snackbarEventSink.sendEvent(
                    SnackbarEvent(
                        message = "Ingredient is used in a recipe!",
                        type = SnackbarTypeEnum.ERROR
                    )
                )
            }

            return
        }

        _selected.update { current ->
            if (ingredient.ingredient.id in current) {
                current - ingredient.ingredient.id
            } else {
                current + ingredient.ingredient.id
            }
        }
    }

    companion object {
        val factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as MainApplication
                IngredientListViewModel(
                    application.ingredientRepository,
                    application.snackbarEventSink,
                    application.navigationEventSink
                )
            }
        }
    }
}