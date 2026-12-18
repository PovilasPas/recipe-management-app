package com.povilaspas.recipemanagementapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.povilaspas.recipemanagementapp.MainApplication
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.ui.states.forms.IngredientFormState
import com.povilaspas.recipemanagementapp.ui.states.forms.IngredientFrom
import com.povilaspas.recipemanagementapp.utils.data.BarcodeData
import com.povilaspas.recipemanagementapp.utils.data.NavigationEvent
import com.povilaspas.recipemanagementapp.utils.data.SnackbarEvent
import com.povilaspas.recipemanagementapp.utils.data.SnackbarTypeEnum
import com.povilaspas.recipemanagementapp.utils.http.responses.ErrorResponseBody
import com.povilaspas.recipemanagementapp.utils.http.services.openfoodfacts.OpenFoodFactsService
import com.povilaspas.recipemanagementapp.utils.result.onError
import com.povilaspas.recipemanagementapp.utils.result.onSuccess
import com.povilaspas.recipemanagementapp.utils.services.EventSink
import com.povilaspas.recipemanagementapp.utils.services.IngredientManagementService
import com.povilaspas.recipemanagementapp.utils.services.NetworkMonitoringService
import com.povilaspas.recipemanagementapp.viewmodels.controllers.IngredientFormController
import com.povilaspas.recipemanagementapp.utils.data.PhotoCapture
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import com.povilaspas.recipemanagementapp.utils.http.configs.OpenAiOAuthConfig
import com.povilaspas.recipemanagementapp.utils.http.services.openai.NoImageModel
import com.povilaspas.recipemanagementapp.utils.http.services.openai.OpenAiNutritionService
import com.povilaspas.recipemanagementapp.utils.http.services.openai.PlanLimitReached
import com.povilaspas.recipemanagementapp.utils.services.openai.OpenAiAuthService
import com.povilaspas.recipemanagementapp.utils.services.openai.OpenAiSignInRequired
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

enum class PhotoStep { CLOSED, CHECKING, ANALYZING }

class IngredientViewModel(
    private val id: Long?,
    barcodeChannel: ReceiveChannel<BarcodeData>,
    photoChannel: ReceiveChannel<PhotoCapture>,
    private val navigationEventSink: EventSink<NavigationEvent>,
    private val snackbarEventSink: EventSink<SnackbarEvent>,
    private val auth: OpenAiAuthService,
    private val nutritionService: OpenAiNutritionService,
    private val openFoodFactsService: OpenFoodFactsService,
    private val ingredientManagementService: IngredientManagementService,
    private val networkMonitoringService: NetworkMonitoringService
) : ViewModel() {
    private val form = IngredientFrom()
    val formController = IngredientFormController(form)
    val formState = form.state

    val isConnectedToInternet = networkMonitoringService.isConnected

    val isEditing: Boolean
        get() = id != null

    private val photo = MutableStateFlow(PhotoStep.CLOSED)
    val photoStep = photo.asStateFlow()
    private var connectionCheck: Job? = null
    private var photoClientId: String? = null

    init {
        viewModelScope.launch { reload() }
        barcodeChannel.receiveAsFlow()
            .onEach { onBarcodeDataReceived(it) }
            .launchIn(viewModelScope)
        photoChannel.receiveAsFlow()
            .onEach { capture ->
                when (capture) {
                    is PhotoCapture.Captured -> onPhotoReceived(capture.jpeg)
                    PhotoCapture.Failed ->
                        finishPhoto("Could not capture a photo. Check your camera and try again.")
                }
            }
            .launchIn(viewModelScope)
    }

    fun save() {
        val ingredientData = formState.value.toIngredientData() ?: return

        viewModelScope.launch {
            if (id == null) {
                ingredientManagementService.insert(ingredientData)
                navigationEventSink.sendEvent(NavigationEvent.NavigateBack)
            } else {
                ingredientManagementService.update(id, ingredientData)
                form.setState(IngredientFormState.fromIngredientData(ingredientData))
            }

            snackbarEventSink.sendEvent(
                SnackbarEvent(
                    message = "Ingredient successfully saved",
                    type = SnackbarTypeEnum.SUCCESS,
                )
            )
        }
    }

    fun onConversionsButtonClick() {
        id?.let {
            viewModelScope.launch {
                navigationEventSink.sendEvent(
                    NavigationEvent.NavigateTo(Route.IngredientUnitConversionList(it))
                )
            }
        }
    }

    fun onScannerButtonClick() {
        viewModelScope.launch {
            navigationEventSink.sendEvent(
                NavigationEvent.NavigateTo(Route.Scanner)
            )
        }
    }

    private suspend fun reload() {
        if (id == null) {
            return
        }

        val data = ingredientManagementService.getById(id) ?: return

        form.setState(IngredientFormState.fromIngredientData(data))
    }

    fun startPhoto() {
        if (photo.value != PhotoStep.CLOSED) return
        photo.value = PhotoStep.CHECKING
        connectionCheck = viewModelScope.launch {
            val account = try {
                auth.connectedAccount.first()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                return@launch finishPhoto("Could not read the OpenAI account.")
            }
            when {
                account == null -> finishPhoto("Connect to OpenAI in Settings to estimate nutrition.")
                account.tokens?.scopes?.contains(OpenAiOAuthConfig.PLAN_USAGE_SCOPE) != true ->
                    finishPhoto("Reconnect in Settings and allow ChatGPT plan access.")
                else -> {
                    photoClientId = account.clientId
                    photo.value = PhotoStep.CLOSED
                    navigationEventSink.sendEvent(NavigationEvent.NavigateTo(Route.IngredientPhoto))
                }
            }
        }
    }

    fun cancelConnectionCheck() {
        if (photo.value != PhotoStep.CHECKING) return
        connectionCheck?.cancel()
        photoClientId = null
        photo.value = PhotoStep.CLOSED
    }

    private suspend fun finishPhoto(message: String, success: Boolean = false) {
        photoClientId = null
        photo.value = PhotoStep.CLOSED
        val type = if (success) SnackbarTypeEnum.SUCCESS else SnackbarTypeEnum.ERROR
        snackbarEventSink.sendEvent(SnackbarEvent(message, type))
    }

    private suspend fun onPhotoReceived(jpeg: ByteArray) {
        val clientId = photoClientId ?: return finishPhoto("Please reopen the camera and take another photo.")
        photoClientId = null
        photo.value = PhotoStep.ANALYZING
        viewModelScope.launch {
            val product = try {
                nutritionService.estimate(clientId, jpeg)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = when {
                    e is OpenAiSignInRequired || e is HttpException && e.code() in listOf(401, 403) ->
                        "Reconnect to OpenAI in Settings to estimate nutrition."
                    e is PlanLimitReached || e is HttpException && e.code() == 429 ->
                        "ChatGPT usage is limited. Check your plan or try again later."
                    e is NoImageModel -> "No image model is available for this ChatGPT account."
                    else -> "Could not estimate nutrition. Check your connection and try again."
                }
                return@launch finishPhoto(message)
            }
            if (product == null) {
                finishPhoto("No clear ingredient found. Try a photo of one ingredient.")
            } else {
                formController.applyProduct(product)
                finishPhoto("Estimated nutrition per 100 g. Check the values before saving.", success = true)
            }
        }
    }

    private suspend fun onBarcodeDataReceived(data: BarcodeData) {
        openFoodFactsService
            .getProductByBarcode(data.value)
            .onSuccess { body ->
                body?.product?.let { product ->
                    formController.applyProduct(product)
                }
            }
            .onError { body ->
                when (body) {
                    is ErrorResponseBody.StatusError -> snackbarEventSink.sendEvent(
                        SnackbarEvent(
                            message = "${body.message} (${body.code})",
                            type = SnackbarTypeEnum.ERROR
                        )
                    )
                    else -> snackbarEventSink.sendEvent(
                        SnackbarEvent(
                            message = body.message,
                            type = SnackbarTypeEnum.ERROR
                        )
                    )
                }
            }
    }

    companion object {
        fun factory(
            id: Long? = null,
            barcodeChannel: ReceiveChannel<BarcodeData>,
            photoChannel: ReceiveChannel<PhotoCapture>
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as MainApplication
                IngredientViewModel(
                    id,
                    barcodeChannel,
                    photoChannel,
                    application.navigationEventSink,
                    application.snackbarEventSink,
                    application.openAiAuthService,
                    application.nutritionService,
                    application.openFoodFactsService,
                    application.ingredientManagementService,
                    application.networkMonitoringService
                )
            }
        }
    }
}
