package com.povilaspas.recipemanagementapp.utils.services

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesDataStore(context: Context) {
    private val dataStore = context.dataStore
    private val HAS_REQUESTED_CAMERA_PERMISSION = booleanPreferencesKey(
        "is_camera_permission_permanently_denied"
    )

    fun hasRequestedCameraPermissionFlow(): Flow<Boolean> =
       dataStore
           .data
           .map {
               preferences -> preferences[HAS_REQUESTED_CAMERA_PERMISSION] ?: false
           }

    suspend fun editHasRequestedCameraPermission(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[HAS_REQUESTED_CAMERA_PERMISSION] = value
        }
    }
}