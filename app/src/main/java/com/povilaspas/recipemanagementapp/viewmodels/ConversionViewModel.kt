package com.povilaspas.recipemanagementapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.povilaspas.recipemanagementapp.MainApplication
import com.povilaspas.recipemanagementapp.data.enums.UnitDimensionsEnum
import com.povilaspas.recipemanagementapp.data.repositories.IngredientUnitConversionRepository
import com.povilaspas.recipemanagementapp.ui.states.forms.ConversionForm
import com.povilaspas.recipemanagementapp.ui.states.forms.ConversionFormState
import com.povilaspas.recipemanagementapp.utils.data.NavigationEvent
import com.povilaspas.recipemanagementapp.utils.data.SnackbarEvent
import com.povilaspas.recipemanagementapp.utils.data.SnackbarTypeEnum
import com.povilaspas.recipemanagementapp.utils.services.ConversionResolutionService
import com.povilaspas.recipemanagementapp.utils.services.EventSink
import com.povilaspas.recipemanagementapp.utils.services.NetworkMonitoringService
import com.povilaspas.recipemanagementapp.viewmodels.controllers.ConversionFormController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ConversionViewModel(
    private val ingredientId: Long,
    private val conversionId: Long?,
    private val navigationEventSink: EventSink<NavigationEvent>,
    private val snackbarEventSink: EventSink<SnackbarEvent>,
    private val conversionResolutionService: ConversionResolutionService,
    private val repository: IngredientUnitConversionRepository,
) : ViewModel() {
    private val form = ConversionForm()
    val formController = ConversionFormController(form)
    val formState = form
        .state
        .onStart { reload() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = form.state.value
        )

    private val _selectedSourceUnit = formState
        .map { it.sourceUnit }
        .distinctUntilChanged()

    private val _selectedTargetUnit = formState
        .map { it.targetUnit }
        .distinctUntilChanged()

    private val _groupedForbiddenDimensions = repository
        .observeForIngredient(ingredientId)
        .map { items -> items.filter { item -> item.id != conversionId } }
        .map { conversionResolutionService.resolveAllConversions(it) }
        .map { items ->
            val result = mutableMapOf<Long, MutableSet<UnitDimensionsEnum>>()

            items.forEach { item ->
                result
                    .getOrPut(item.sourceDimension.id) { mutableSetOf() }
                    .add(item.targetDimension)

                result
                    .getOrPut(item.targetDimension.id) { mutableSetOf() }
                    .add(item.sourceDimension)
            }

            result
        }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyMap()
        )


    val allowedTargetUnits = combine(
        _selectedSourceUnit,
        _groupedForbiddenDimensions,
    ) { selected, groupedForbiddenDimensions ->
        val forbiddenDimensions = groupedForbiddenDimensions[selected.viewState?.dimension?.id].orEmpty()

        UnitDimensionsEnum.entries
            .filter {
                it != selected.viewState?.dimension
                && !forbiddenDimensions.contains(it)
            }
            .flatMap { it.getUnits() }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val allowedSourceDimensions = combine(
        _selectedTargetUnit,
        _groupedForbiddenDimensions,
    ) { selected, groupedForbiddenDimensions ->
        val forbiddenDimensions = groupedForbiddenDimensions[selected.viewState?.dimension?.id].orEmpty()

        UnitDimensionsEnum.entries
            .filter {
                it != selected.viewState?.dimension
                && !forbiddenDimensions.contains(it)
            }
            .flatMap { it.getUnits() }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    fun save() {
        val conversionData = formState.value.toConversionData(conversionId, ingredientId) ?: return

        viewModelScope.launch {
            if (conversionId == null) {
                repository.insert(ingredientId, conversionData)
                navigationEventSink.sendEvent(NavigationEvent.NavigateBack)
            } else {
                repository.update(ingredientId, conversionId, conversionData)
                form.setState(ConversionFormState.fromConversionData(conversionData))
            }

            snackbarEventSink.sendEvent(
                SnackbarEvent(
                    message = "Conversion successfully saved",
                    type = SnackbarTypeEnum.SUCCESS
                )
            )
        }
    }

    private suspend fun reload() {
        if (conversionId == null) {
            return
        }

        val data = repository.getById(ingredientId, conversionId) ?: return

        form.setState(ConversionFormState.fromConversionData(data))
    }

    companion object {
        fun factory(
            ingredientId: Long,
            conversionId: Long? = null,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as MainApplication

                ConversionViewModel(
                    ingredientId,
                    conversionId,
                    application.navigationEventSink,
                    application.snackbarEventSink,
                    ConversionResolutionService(),
                    application.ingredientUnitConversionRepository,
                )
            }
        }
    }
}