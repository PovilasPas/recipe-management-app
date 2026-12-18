package com.povilaspas.recipemanagementapp.ui.components.navigationbar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import com.povilaspas.recipemanagementapp.navigation.Route

object NavigationBarData {
    val items = listOf(
        NavigationBarItemData(
            route = Route.IngredientGraph,
            label = { Text("Ingredients") },
            icon = { Icon(imageVector = Icons.Default.Egg, contentDescription = null) }
        ),
        NavigationBarItemData(
            route = Route.RecipeGraph,
            label = { Text("Recipes") },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Default.ReceiptLong,
                    contentDescription =  null
                )
            }
        ),
        NavigationBarItemData(
            route = Route.SettingsGraph,
            label = { Text("Settings") },
            icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = null) }
        )
    )
}