package com.povilaspas.recipemanagementapp

import android.app.Application
import com.povilaspas.recipemanagementapp.utils.http.services.openai.OpenAiNutritionService
import com.povilaspas.recipemanagementapp.utils.services.EncryptionService
import com.povilaspas.recipemanagementapp.utils.services.OAuthCallbackServerRunner
import com.povilaspas.recipemanagementapp.utils.services.OAuthSecurityService
import com.povilaspas.recipemanagementapp.utils.services.openai.OpenAiAuthDataStore
import com.povilaspas.recipemanagementapp.utils.services.openai.OpenAiAuthService
import java.security.SecureRandom
import android.net.ConnectivityManager
import com.povilaspas.recipemanagementapp.data.db.DatabaseManager
import com.povilaspas.recipemanagementapp.data.repositories.ImageRepository
import com.povilaspas.recipemanagementapp.data.repositories.IngredientRepository
import com.povilaspas.recipemanagementapp.data.repositories.IngredientUnitConversionRepository
import com.povilaspas.recipemanagementapp.data.repositories.RecipeIngredientRepository
import com.povilaspas.recipemanagementapp.data.repositories.RecipeRepository
import com.povilaspas.recipemanagementapp.utils.data.NavigationEvent
import com.povilaspas.recipemanagementapp.utils.data.SnackbarEvent
import com.povilaspas.recipemanagementapp.utils.http.services.openfoodfacts.OpenFoodFactsService
import com.povilaspas.recipemanagementapp.utils.services.ConversionResolutionService
import com.povilaspas.recipemanagementapp.utils.services.EventSink
import com.povilaspas.recipemanagementapp.utils.services.FileService
import com.povilaspas.recipemanagementapp.utils.services.IngredientManagementService
import com.povilaspas.recipemanagementapp.utils.services.NetworkMonitoringService
import com.povilaspas.recipemanagementapp.utils.services.RecipeManagementService

class MainApplication : Application() {
    val databaseManager by lazy {
        DatabaseManager(context = this)
    }

    val ingredientRepository by lazy {
        IngredientRepository(ingredientDao = databaseManager.ingredientDao)
    }

    val recipeRepository by lazy {
        RecipeRepository(
            recipeDao = databaseManager.recipeDao,
        )
    }

    val imageRepository by lazy {
        ImageRepository(
            imageDao = databaseManager.imageDao,
            fileService = fileService
        )
    }

    val recipeIngredientRepository by lazy {
        RecipeIngredientRepository(
            recipeIngredientDao = databaseManager.recipeIngredientDao
        )
    }

    val ingredientUnitConversionRepository by lazy {
        IngredientUnitConversionRepository(
            ingredientUnitConversionDao = databaseManager.ingredientUnitConversionDao,
        )
    }

    val openAiAuthService by lazy {
        OpenAiAuthService(
            dataStore = OpenAiAuthDataStore(this, EncryptionService(requireUserAuthentication = false)),
            oAuthSecurityService = OAuthSecurityService(SecureRandom()),
            oAuthCallbackServerRunner = OAuthCallbackServerRunner()
        )
    }

    val nutritionService by lazy { OpenAiNutritionService(openAiAuthService) }

    val openFoodFactsService by lazy {
        OpenFoodFactsService(context = this)
    }

    val fileService by lazy {
        FileService(context = this)
    }

    val networkMonitoringService by lazy {
        NetworkMonitoringService(
            manager = this.getSystemService(ConnectivityManager::class.java)
        )
    }

    val recipeManagementService by lazy {
        RecipeManagementService(
            imageRepository = imageRepository,
            recipeRepository = recipeRepository,
            recipeIngredientRepository = recipeIngredientRepository,
            conversionRepository = ingredientUnitConversionRepository,
            conversionResolutionService = ConversionResolutionService()
        )
    }

    val ingredientManagementService by lazy {
        IngredientManagementService(
            imageRepository = imageRepository,
            ingredientRepository = ingredientRepository
        )
    }

    val snackbarEventSink by lazy {
        EventSink<SnackbarEvent>()
    }

    val navigationEventSink by lazy {
        EventSink<NavigationEvent>()
    }
}
