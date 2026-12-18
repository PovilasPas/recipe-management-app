package com.povilaspas.recipemanagementapp.utils.services.openai

import com.povilaspas.recipemanagementapp.data.enums.UnitDimensionsEnum
import com.povilaspas.recipemanagementapp.ui.states.forms.IngredientFrom
import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiTokens
import com.povilaspas.recipemanagementapp.utils.http.responses.OpenAiTokenResponse
import com.povilaspas.recipemanagementapp.utils.http.services.openai.*
import com.povilaspas.recipemanagementapp.viewmodels.controllers.IngredientFormController
import kotlinx.serialization.json.*
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class NutritionEstimateTest {
    private val apple = """{"product":{"product_name":"Apple","nutriments":{"energy-kcal_100g":52,"fat_100g":0.2,"carbohydrates_100g":14,"proteins_100g":0.3}}}"""

    @Test fun usesActiveAccountForCatalogAndImageAnalysis() = runBlocking {
        val requests = mutableListOf<okhttp3.Request>()
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            requests.add(request)
            val body = if (request.method == "GET") {
                """{"models":[{"slug":"vision","visibility":"list","input_modalities":["image"]}]}"""
            } else {
                """data: {"type":"response.completed","response":{"output":[{"type":"message","content":[{"type":"output_text","text":${JsonPrimitive(apple)}}]}]}}"""
            }
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").body(body.toResponseBody()).build()
        }.build()
        val service = OpenAiNutritionService({ id -> "token-for-$id" }, client)
        val result = service.estimate("current", byteArrayOf(1, 2, 3))
        assertEquals(parseEstimate(apple), result)
        assertEquals(listOf("https://api.openai.com/v1/models", "https://api.openai.com/v1/responses"),
            requests.map { it.url.toString() })
        assertTrue(requests.all { it.header("Authorization") == "Bearer token-for-current" })
        val payload = Buffer()
        requireNotNull(requests.last().body).writeTo(payload)
        assertEquals(nutritionRequest("vision", byteArrayOf(1, 2, 3)), Json.parseToJsonElement(payload.readUtf8()))
    }

    @Test fun completedStreamPopulatesEditableFormPer100Grams() {
        val stream = Buffer()
            .writeUtf8("event: response.output_text.delta\ndata: {\"type\":\"response.output_text.delta\"}\n\n")
            .writeUtf8("""data: {"type":"response.completed","response":{"output":[{"type":"reasoning"},{"type":"message","content":[{"type":"output_text","text":${JsonPrimitive(apple)}}]}]}}""")
            .writeUtf8("\n\ndata: [DONE]\n")
        val form = IngredientFrom()
        val controller = IngredientFormController(form)
        controller.onUnitDimensionChange(UnitDimensionsEnum.VOLUME)
        controller.applyProduct(requireNotNull(readEstimate(stream)))
        val ingredient = requireNotNull(form.state.value.toIngredientData()).ingredient
        assertTrue(form.state.value.isDirty)
        assertEquals("Apple", ingredient.name)
        assertEquals(UnitDimensionsEnum.MASS, ingredient.dimension)
        assertEquals(100.0, ingredient.amount, 0.0)
        assertEquals(52.0, ingredient.calories, 0.0)
        assertEquals(0.2, ingredient.fat, 0.0)
        assertEquals(14.0, ingredient.carbohydrates, 0.0)
        assertEquals(0.3, ingredient.protein, 0.0)
        controller.onFatChange("1.2")
        assertEquals("1.2", form.state.value.fat.viewState)
    }

    @Test fun noIngredientAndInvalidEstimatesAreNotApplied() {
        assertNull(parseEstimate("""{"product":null}"""))
        for (invalid in listOf("-1", "101", "null", "\"1\"")) {
            assertThrows(IllegalArgumentException::class.java) {
                parseEstimate(apple.replace("0.2", invalid))
            }
        }
    }

    @Test fun incompleteAndFailedStreamsDoNotYieldEstimates() {
        assertThrows(IOException::class.java) { readEstimate(Buffer().writeUtf8("data: [DONE]\n")) }
        assertThrows(PlanLimitReached::class.java) {
            readEstimate(Buffer().writeUtf8("""data: {"type":"response.failed","response":{"error":{"code":"subscription_sharing_usage_limit_exceeded"}}}"""))
        }
    }

    @Test fun requestUsesPhotoAndStrictSchemaWithoutStorage() {
        val request = nutritionRequest("vision", byteArrayOf(1, 2, 3))
        assertEquals(JsonPrimitive(false), request["store"])
        assertEquals(JsonPrimitive(true), request["stream"])
        val format = request.getValue("text").jsonObject.getValue("format").jsonObject
        assertEquals(JsonPrimitive(true), format["strict"])
        val content = request.getValue("input").jsonArray.single().jsonObject.getValue("content").jsonArray
        assertEquals(JsonPrimitive("data:image/jpeg;base64,AQID"), content.single().jsonObject["image_url"])
    }

    @Test fun skipsHiddenAndTextOnlyModels() {
        val catalog = Json.parseToJsonElement("""{"models":[
            {"visibility":"hidden","slug":"hidden"},
            {"visibility":"list","slug":"text","input_modalities":["text"]},
            {"visibility":"list","slug":"photo","input_modalities":["text","image"]}
        ]}""").jsonObject
        assertEquals("photo", selectImageModel(catalog))
    }

    @Test fun refreshRotatesCredentialsAndKeepsVerifiedHintAndScope() {
        val prior = OpenAiTokens("a", "r", "hint", "Bearer", setOf("scope"), 3600, 0)
        val body = """{"access_token":"new","refresh_token":"next","token_type":"Bearer","expires_in":3600}"""
        val updated = Json.decodeFromString<OpenAiTokenResponse>(body).tokens(100, prior)
        assertEquals(prior.copy(accessToken = "new", refreshToken = "next", savedAtEpochMillis = 100), updated)
    }
}
