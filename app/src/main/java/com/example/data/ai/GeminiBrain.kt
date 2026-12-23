package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.local.MessageEntity
import com.example.domain.model.GeminiModelOption
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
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
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiBrain"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val IMAGE_TIMEOUT_MS = 60_000L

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
    "deadline exceeded",
)

data class StructuredIntent(
    val intent: String,
    val confidence: Double,
    val parameter: String,
    val secondaryParam: String
)

class GeminiBrain {

    private val intentSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "intent" to Schema.enumeration(
                    values = listOf(
                        "chat", "call", "sms", "whatsapp", "music", "video",
                        "open_app", "flashlight_on", "flashlight_off", "alarm",
                        "timer", "reminder", "notifications", "maps", "settings",
                        "study", "note"
                    ),
                    description = "Detected user command intent"
                ),
                "confidence" to Schema.double(description = "Confidence score from 0.0 to 1.0"),
                "parameter" to Schema.string(description = "Primary extracted entity such as contact, app, query, or time"),
                "secondaryParam" to Schema.string(description = "Optional message body or extra parameter")
            ),
            optionalProperties = listOf("secondaryParam")
        )
    }

    private val imageModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    private fun buildModel(modelName: String, level: ThinkingLevel, systemPrompt: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content { text(systemPrompt) }
        )

    private fun buildIntentModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = intentSchema
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private fun thinkingFor(modelOption: GeminiModelOption): ThinkingLevel = when (modelOption) {
        GeminiModelOption.FLASH_LITE -> ThinkingLevel.MINIMAL
        GeminiModelOption.HYDROGEN, GeminiModelOption.FLASH_38 -> ThinkingLevel.LOW
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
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
            Log.w(TAG, "Primary model timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChat(
        modelOption: GeminiModelOption,
        systemInstruction: String,
        history: List<MessageEntity>,
        userMessage: String,
        attachedImage: Bitmap? = null,
        onPartial: (String) -> Unit
    ): String {
        val primary = buildModel(modelOption.modelId, thinkingFor(modelOption), systemInstruction)
        val fallback = buildModel(
            GeminiModelOption.FLASH_LITE.modelId,
            ThinkingLevel.MINIMAL,
            systemInstruction
        )

        val chatHistory: List<Content> = history.takeLast(14).map { msg ->
            content(role = if (msg.role == "user") "user" else "model") {
                text(msg.content)
            }
        }

        val payload: Content = content("user") {
            if (attachedImage != null) {
                image(attachedImage)
            }
            text(userMessage)
        }

        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(payload).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateQuickText(
        modelOption: GeminiModelOption,
        systemInstruction: String,
        prompt: String
    ): String {
        val primary = buildModel(modelOption.modelId, thinkingFor(modelOption), systemInstruction)
        val fallback = buildModel(
            GeminiModelOption.FLASH_LITE.modelId,
            ThinkingLevel.MINIMAL,
            systemInstruction
        )
        return runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
    }

    suspend fun classifyIntent(userMessage: String): StructuredIntent? {
        val primary = buildIntentModel(GeminiModelOption.HYDROGEN.modelId, ThinkingLevel.LOW)
        val fallback = buildIntentModel(GeminiModelOption.FLASH_LITE.modelId, ThinkingLevel.MINIMAL)
        val jsonStr = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(
                "Classify the user's assistant request (Bengali, English, or Hindi) into one intent and extract parameter/secondaryParam: \"$userMessage\""
            ).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonStr.isBlank()) return null
        val json = JSONObject(jsonStr)
        return StructuredIntent(
            intent = json.optString("intent", "chat"),
            confidence = json.optDouble("confidence", 0.5),
            parameter = json.optString("parameter", ""),
            secondaryParam = json.optString("secondaryParam", "")
        )
    }

    suspend fun generateImage(prompt: String): Bitmap? {
        return withTimeout(IMAGE_TIMEOUT_MS) {
            val response = imageModel.generateContent(prompt)
            val imagePart = response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<ImagePart>()
                ?.firstOrNull()
            imagePart?.image
        }
    }

    suspend fun testConnection(modelOption: GeminiModelOption): String {
        val text = generateQuickText(
            modelOption = modelOption,
            systemInstruction = "Respond with exactly OK and your role in one short phrase.",
            prompt = "Health ping"
        )
        return text.ifBlank { "Empty response received" }
    }
}
