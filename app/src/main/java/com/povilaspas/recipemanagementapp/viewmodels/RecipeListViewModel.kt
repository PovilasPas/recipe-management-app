package com.povilaspas.recipemanagementapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.povilaspas.recipemanagementapp.MainApplication
import com.povilaspas.recipemanagementapp.data.db.entities.Recipe
import com.povilaspas.recipemanagementapp.data.models.RecipeListData
import com.povilaspas.recipemanagementapp.data.repositories.RecipeRepository
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.utils.data.NavigationEvent
import com.povilaspas.recipemanagementapp.utils.data.SnackbarEvent
import com.povilaspas.recipemanagementapp.utils.data.SnackbarTypeEnum
import com.povilaspas.recipemanagementapp.utils.services.EventSink
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class RecipeListViewModel(
    private val repository: RecipeRepository,
    private val navigationEventSink: EventSink<NavigationEvent>,
    private val snackbarEventSink: EventSink<SnackbarEvent>
) : ViewModel() {
    private val _selected = MutableStateFlow<Set<Long>>(setOf())
    val selected = _selected.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val recipes = searchQuery
        .map { it.trim() }
        .debounce(300.milliseconds)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            repository.observePaged(query)
        }
        .cachedIn(viewModelScope)

    fun onRecipeAddButtonClick() {
        viewModelScope.launch {
            navigationEventSink.sendEvent(NavigationEvent.NavigateTo(Route.RecipeAdd))
        }
    }

    fun onRecipeCardClick(id: Long) {
        if (_selected.value.isNotEmpty()) {
            selectRecipe(id)
        } else {
            viewModelScope.launch {
                navigationEventSink.sendEvent(NavigationEvent.NavigateTo(Route.RecipeEdit(id)))
            }
        }
    }

    fun onRecipeCardLongClick(id: Long) {
        selectRecipe(id)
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

    private fun selectRecipe(id: Long) {
        _selected.update { current ->
            if (id in current) {
                current - id
            } else {
                current + id
            }
        }
    }

    companion object {
        val factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as MainApplication
                RecipeListViewModel(
                    application.recipeRepository,
                    application.navigationEventSink,
                    application.snackbarEventSink
                )
            }
        }
    }
}