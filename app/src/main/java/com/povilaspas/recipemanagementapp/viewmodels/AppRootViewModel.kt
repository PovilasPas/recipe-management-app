package com.povilaspas.recipemanagementapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.povilaspas.recipemanagementapp.MainApplication
import com.povilaspas.recipemanagementapp.data.db.DatabaseManager
import com.povilaspas.recipemanagementapp.events.error.DatabaseErrorEvent
import com.povilaspas.recipemanagementapp.ui.states.UiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class AppRootViewModel(manager: DatabaseManager) : ViewModel() {
    val initialization: StateFlow<UiState<Unit, Unit, DatabaseErrorEvent>> = manager
        .initialize()
        .map { result ->
            result.fold(
                onSuccess = {
                    UiState.Success(Unit)
                },
                onFailure = {
                    UiState.Error(
                        DatabaseErrorEvent.InitializationFailed(
                            it.message
                        )
                    )
                }
            )
        }
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            UiState.Loading(Unit)
        )

    companion object {
        val factory : ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as MainApplication
                AppRootViewModel(application.databaseManager)
            }
        }
    }
}