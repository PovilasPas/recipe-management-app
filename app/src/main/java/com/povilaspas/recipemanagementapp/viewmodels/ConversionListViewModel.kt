package com.povilaspas.recipemanagementapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.povilaspas.recipemanagementapp.MainApplication
import com.povilaspas.recipemanagementapp.data.repositories.IngredientUnitConversionRepository
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.utils.data.NavigationEvent
import com.povilaspas.recipemanagementapp.utils.data.SnackbarEvent
import com.povilaspas.recipemanagementapp.utils.data.SnackbarTypeEnum
import com.povilaspas.recipemanagementapp.utils.services.ConversionResolutionService
import com.povilaspas.recipemanagementapp.utils.services.EventSink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ConversionListViewModel(
    private val ingredientId: Long,
    private val navigationEventSink: EventSink<NavigationEvent>,
    private val snackbarEventSink: EventSink<SnackbarEvent>,
    private val conversionResolutionService: ConversionResolutionService,
    private val repository: IngredientUnitConversionRepository
) : ViewModel() {
    val conversions = repository
        .observeForIngredient(ingredientId)
        .map { conversionResolutionService.resolveAllConversions(it) }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = listOf()
        )

    fun onConversionAddButtonClick() {
        viewModelScope.launch {
            navigationEventSink
                .sendEvent(
                    NavigationEvent.NavigateTo(Route.IngredientUnitConversionAdd(ingredientId))
                )
        }
    }

    fun onConversionEditButtonClick(conversionId: Long) {
        viewModelScope.launch {
            navigationEventSink
                .sendEvent(
                    NavigationEvent.NavigateTo(Route.IngredientUnitConversionEdit(ingredientId, conversionId))
                )
        }
    }

    fun onConversionDeleteButtonClick(conversionId: Long) {
        viewModelScope.launch {
            repository.delete(ingredientId, conversionId)

            snackbarEventSink.sendEvent(
                SnackbarEvent(
                    message = "Deletion successful",
                    type = SnackbarTypeEnum.SUCCESS
                )
            )
        }
    }
    companion object {
        fun factory(
            ingredientId: Long
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as MainApplication

                ConversionListViewModel(
                    ingredientId,
                    application.navigationEventSink,
                    application.snackbarEventSink,
                    ConversionResolutionService(),
                    application.ingredientUnitConversionRepository
                )
            }
        }
    }
}