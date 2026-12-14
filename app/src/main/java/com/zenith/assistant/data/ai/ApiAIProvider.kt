package com.zenith.assistant.data.ai

import com.zenith.assistant.domain.model.AppSettings
import com.zenith.assistant.domain.model.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * OpenAI-compatible chat-completions provider.
 *
 * Works with any endpoint that accepts:
 *   POST { "model": "...", "messages": [{"role": "user", "content": "..."}] }
 * and returns choices[0].message.content. That includes OpenAI and the
 * OpenAI-compatible endpoints offered by several other providers, so the
 * endpoint + model are fully configurable in Settings.
 *
 * Implemented with HttpURLConnection + org.json (both built into Android) to
 * keep Phase 1 dependency-light. The UI never sees any of this.
 *
 * SECURITY: calling a provider directly from the app means the API key lives
 * on the device. That is acceptable for a personal prototype only. For a
 * public release, put a backend you control between the app and the provider
 * and keep the key on the server. See README.md.
 */
class ApiAIProvider(
    private val settings: AppSettings
) : AIProvider {

    override suspend fun generateResponse(messages: List<ChatMessage>): Result<String> {
        val endpoint = settings.apiEndpoint.trim()
        val model = settings.modelName.trim()

        if (endpoint.isEmpty() || model.isEmpty()) {
            return Result.failure(
                AIProviderException(
                    "API provider is not configured. Add an endpoint and model name in Settings, or switch back to Mock mode."
                )
            )
        }
        if (!endpoint.startsWith("https://", ignoreCase = true)) {
            return Result.failure(
                AIProviderException("The API endpoint must start with https:// so your key and messages are encrypted in transit.")
            )
        }

        return withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val payload = buildRequestBody(model, messages)

                connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = TIMEOUT_MILLIS
                    readTimeout = TIMEOUT_MILLIS
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Accept", "application/json")
                    if (settings.apiKey.isNotBlank()) {
                        setRequestProperty("Authorization", "Bearer ${settings.apiKey.trim()}")
                    }
                }

                connection.outputStream.use { stream ->
                    stream.write(payload.toString().toByteArray(Charsets.UTF_8))
                }

                val status = connection.responseCode
                val responseText = readBody(connection, success = status in 200..299)

                if (status !in 200..299) {
                    Result.failure(
                        AIProviderException(
                            "AI provider returned HTTP $status. ${extractErrorMessage(responseText)}".trim()
                        )
                    )
                } else {
                    val content = extractAssistantContent(responseText)
                    if (content.isNullOrBlank()) {
                        Result.failure(
                            AIProviderException("The AI provider replied, but no message content was found in its response.")
                        )
                    } else {
                        Result.success(content.trim())
                    }
                }
            } catch (e: Exception) {
                Result.failure(
                    AIProviderException(
                        "Could not reach the AI provider. Check your connection, endpoint, model, and API key. (${e.message ?: e.javaClass.simpleName})",
                        e
                    )
                )
            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun buildRequestBody(model: String, messages: List<ChatMessage>): JSONObject {
        val messageArray = JSONArray()
        // A short system prompt gives ZENITH its identity without pretending
        // Phase 1 has memory or automation.
        messageArray.put(
            JSONObject()
                .put("role", "system")
                .put(
                    "content",
                    "You are ZENITH, a personal AI assistant. Tagline: Think. Assist. Automate. " +
                        "Be clear, helpful, and concise unless asked for detail."
                )
        )
        messages.forEach { message ->
            messageArray.put(
                JSONObject()
                    .put("role", message.role.apiValue)
                    .put("content", message.content)
            )
        }

        return JSONObject()
            .put("model", model)
            .put("messages", messageArray)
            .put("temperature", 0.7)
    }

    private fun readBody(connection: HttpURLConnection, success: Boolean): String {
        val stream = if (success) connection.inputStream else connection.errorStream
            ?: return ""
        return BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
            reader.readText()
        }
    }

    private fun extractAssistantContent(responseText: String): String? {
        return try {
            val root = JSONObject(responseText)
            val choices = root.optJSONArray("choices") ?: return null
            if (choices.length() == 0) return null
            choices.getJSONObject(0)
                .optJSONObject("message")
                ?.optString("content")
                ?.takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        }
    }

    private fun extractErrorMessage(responseText: String): String {
        if (responseText.isBlank()) return ""
        return try {
            val root = JSONObject(responseText)
            val error = root.optJSONObject("error")
            val message = error?.optString("message")?.takeIf { it.isNotBlank() }
                ?: root.optString("message").takeIf { it.isNotBlank() }
            message?.let { "Provider said: $it" } ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    private companion object {
        const val TIMEOUT_MILLIS = 30_000
    }
}
