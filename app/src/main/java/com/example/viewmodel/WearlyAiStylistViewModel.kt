package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ClothingItem
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "WearlyAiStylistVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class StylistChatMessage(
    val id: Long = System.currentTimeMillis(),
    val isUser: Boolean,
    val text: String,
    val hasAttachedPhoto: Boolean = false
)

data class AiOutfitBlueprint(
    val lookTitle: String,
    val editorialRationale: String,
    val colorStory: String,
    val stylingNotes: List<String>,
    val recommendedItemNames: List<String>
)

sealed interface AiStylistUiState {
    data object Idle : AiStylistUiState
    data object Loading : AiStylistUiState
    data class Streaming(val partialReply: String) : AiStylistUiState
    data class Success(val reply: String) : AiStylistUiState
    data class Error(val message: String) : AiStylistUiState
}

sealed interface AiOutfitLookupState {
    data object Idle : AiOutfitLookupState
    data object Loading : AiOutfitLookupState
    data class Success(val blueprint: AiOutfitBlueprint) : AiOutfitLookupState
    data class Error(val message: String) : AiOutfitLookupState
}

class WearlyAiStylistViewModel : ViewModel() {

    private val systemPrompt = content {
        text(
            "You are Wearly's Private Luxury Editorial Stylist. Speak with calm, refined fashion-magazine authority " +
                "(Vogue / Loro Piana / The Row sensibility). Provide concise, actionable outfit pairings, color harmony advice, " +
                "fabric layering notes, and cost-per-wear wisdom."
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val outfitBlueprintSchema = Schema.obj(
        properties = mapOf(
            "lookTitle" to Schema.string(description = "Editorial title for the outfit look"),
            "editorialRationale" to Schema.string(description = "Why these pieces work for the mood, weather, and occasion"),
            "colorStory" to Schema.string(description = "Color palette harmony description"),
            "stylingNotes" to Schema.array(
                items = Schema.string(),
                description = "3 concise luxury styling tips for wearing this look"
            ),
            "recommendedItemNames" to Schema.array(
                items = Schema.string(),
                description = "Exact or closest garment names selected from the user's wardrobe inventory"
            )
        )
    )

    private fun createBlueprintModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = outfitBlueprintSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryBlueprintModel by lazy {
        createBlueprintModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackBlueprintModel by lazy {
        createBlueprintModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val chatHistory = mutableListOf<Content>()

    private val _messages = MutableStateFlow(
        listOf(
            StylistChatMessage(
                id = 1L,
                isUser = false,
                text = "Welcome to your private Wearly Atelier. Ask me to style a look from your closet for any occasion, weather, or mood—or attach a garment photo for editorial feedback."
            )
        )
    )
    val messages: StateFlow<List<StylistChatMessage>> = _messages.asStateFlow()

    private val _chatState = MutableStateFlow<AiStylistUiState>(AiStylistUiState.Idle)
    val chatState: StateFlow<AiStylistUiState> = _chatState.asStateFlow()

    private val _outfitBlueprintState = MutableStateFlow<AiOutfitLookupState>(AiOutfitLookupState.Idle)
    val outfitBlueprintState: StateFlow<AiOutfitLookupState> = _outfitBlueprintState.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun sendStylistMessage(
        userPrompt: String,
        wardrobeItems: List<ClothingItem>,
        styleDnaSummary: String,
        attachedBitmap: Bitmap? = null
    ) {
        val trimmed = userPrompt.trim()
        if (trimmed.isEmpty() && attachedBitmap == null) return

        val displayPrompt = if (trimmed.isNotEmpty()) trimmed else "Please critique this garment photo and suggest luxury pairings."
        _messages.value = _messages.value + StylistChatMessage(
            id = System.currentTimeMillis(),
            isUser = true,
            text = displayPrompt,
            hasAttachedPhoto = attachedBitmap != null
        )

        val wardrobeSnapshot = wardrobeItems
            .filter { !it.isArchived }
            .take(25)
            .joinToString("; ") { "${it.name} (${it.category}, ${it.color}, worn ${it.wearCount}x)" }
            .ifBlank { "No garments added yet—recommend foundational capsule pieces." }

        val contextualPrompt = buildString {
            appendLine("Client Style DNA: $styleDnaSummary")
            appendLine("Client Wardrobe Inventory: $wardrobeSnapshot")
            appendLine("Client Request: $displayPrompt")
        }

        viewModelScope.launch {
            _chatState.value = AiStylistUiState.Loading
            try {
                val replyText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                    _chatState.value = AiStylistUiState.Loading
                    val accumulated = StringBuilder()
                    if (attachedBitmap != null) {
                        val multimodalInput = content {
                            image(attachedBitmap)
                            text(contextualPrompt)
                        }
                        model.generateContentStream(multimodalInput).collect { chunk ->
                            val delta = chunk.text
                            if (!delta.isNullOrEmpty()) {
                                accumulated.append(delta)
                                _chatState.value = AiStylistUiState.Streaming(accumulated.toString())
                            }
                        }
                    } else {
                        val chat = model.startChat(history = chatHistory.toList())
                        chat.sendMessageStream(contextualPrompt).collect { chunk ->
                            val delta = chunk.text
                            if (!delta.isNullOrEmpty()) {
                                accumulated.append(delta)
                                _chatState.value = AiStylistUiState.Streaming(accumulated.toString())
                            }
                        }
                    }
                    accumulated.toString()
                }

                if (replyText.isNotBlank()) {
                    if (attachedBitmap == null) {
                        chatHistory.add(content("user") { text(contextualPrompt) })
                        chatHistory.add(content("model") { text(replyText) })
                    }
                    _messages.value = _messages.value + StylistChatMessage(
                        id = System.currentTimeMillis() + 1,
                        isUser = false,
                        text = replyText
                    )
                    _chatState.value = AiStylistUiState.Success(replyText)
                } else {
                    _chatState.value = AiStylistUiState.Error("Stylist returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Stylist chat timed out after fallback attempt", e)
                _chatState.value = AiStylistUiState.Error("Stylist response timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Stylist chat generation failed", e)
                _chatState.value = AiStylistUiState.Error(e.localizedMessage ?: "AI Stylist request failed.")
            }
        }
    }

    fun generateAiOutfitBlueprint(
        mood: String,
        occasion: String,
        weather: String,
        colorMatch: String,
        wardrobeItems: List<ClothingItem>
    ) {
        val inventoryLines = wardrobeItems
            .filter { !it.isArchived }
            .take(35)
            .joinToString("\n") { "- ${it.name} [${it.category} / ${it.subcategory}, color: ${it.color}, season: ${it.season}]" }
            .ifBlank { "- Classic White Poplin Shirt [Tops]\n- Tailored Charcoal Wool Trousers [Bottoms]\n- Champagne Leather Loafers [Shoes]" }

        val prompt = """
            Curate a cohesive luxury outfit for:
            - Mood: $mood
            - Occasion: $occasion
            - Weather: $weather
            - Color Harmony Preference: $colorMatch
            
            Available Wardrobe Pieces:
            $inventoryLines
            
            Select the best matching pieces from the list above (or suggest classic equivalents if the closet has fewer than 2 items) and return the structured JSON outfit blueprint.
        """.trimIndent()

        viewModelScope.launch {
            _outfitBlueprintState.value = AiOutfitLookupState.Loading
            try {
                val jsonString = runWithFallback(primaryBlueprintModel, fallbackBlueprintModel) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        buffer.append(chunk.text.orEmpty())
                    }
                    buffer.toString()
                }

                if (jsonString.isBlank()) {
                    _outfitBlueprintState.value = AiOutfitLookupState.Error("Model returned an empty outfit blueprint.")
                    return@launch
                }

                val json = JSONObject(jsonString)
                val lookTitle = json.optString("lookTitle", "Editorial $mood Ensemble")
                val rationale = json.optString("editorialRationale", "Tailored for $occasion in $weather conditions.")
                val colorStory = json.optString("colorStory", colorMatch)
                val notesArr = json.optJSONArray("stylingNotes")
                val notes = buildList {
                    if (notesArr != null) {
                        for (i in 0 until notesArr.length()) {
                            add(notesArr.getString(i))
                        }
                    }
                }
                val itemsArr = json.optJSONArray("recommendedItemNames")
                val items = buildList {
                    if (itemsArr != null) {
                        for (i in 0 until itemsArr.length()) {
                            add(itemsArr.getString(i))
                        }
                    }
                }

                _outfitBlueprintState.value = AiOutfitLookupState.Success(
                    AiOutfitBlueprint(
                        lookTitle = lookTitle,
                        editorialRationale = rationale,
                        colorStory = colorStory,
                        stylingNotes = notes,
                        recommendedItemNames = items
                    )
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI outfit blueprint timed out after fallback", e)
                _outfitBlueprintState.value = AiOutfitLookupState.Error("AI outfit suggestion timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate or parse AI outfit blueprint", e)
                _outfitBlueprintState.value = AiOutfitLookupState.Error(e.localizedMessage ?: "Failed to generate AI outfit suggestion.")
            }
        }
    }

    fun dismissBlueprintError() {
        _outfitBlueprintState.value = AiOutfitLookupState.Idle
    }
}
