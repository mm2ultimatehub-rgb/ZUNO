/*
 * ZUNO — Zunox AI conversation
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice.
 */

package moe.rukamori.archivetune.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.ai.AiIntegrationSettingsRepository
import moe.rukamori.archivetune.ai.AiTextService
import javax.inject.Inject

data class ZunoxChatMessage(
    val text: String,
    val fromUser: Boolean,
)

data class ZunoxAssistantUiState(
    val messages: List<ZunoxChatMessage> = listOf(
        ZunoxChatMessage(
            "Hey! I'm Zunox. Tell me what you feel like listening to, and let's find your next soundtrack.",
            false,
        ),
    ),
    val isSending: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class ZunoxAssistantViewModel
    @Inject
    constructor(
        private val settingsRepository: AiIntegrationSettingsRepository,
    ) : ViewModel() {
        private val _state = MutableStateFlow(ZunoxAssistantUiState())
        val state: StateFlow<ZunoxAssistantUiState> = _state.asStateFlow()

        fun sendMessage(rawMessage: String) {
            val message = rawMessage.trim()
            if (message.isEmpty() || _state.value.isSending) return

            val updatedMessages = _state.value.messages + ZunoxChatMessage(message, true)
            _state.update {
                it.copy(
                    messages = updatedMessages,
                    isSending = true,
                    error = null,
                )
            }

            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val settings = settingsRepository.currentSettings()
                    if (settings.provider.name != "GEMINI") {
                        throw IllegalStateException(
                            "Choose Gemini in Settings > AI Integration, add your API key, select a model and test the connection.",
                        )
                    }
                    if (settings.apiKey.isBlank()) {
                        throw IllegalStateException(
                            "Add your Gemini API key in Settings > AI Integration first.",
                        )
                    }
                    if (settings.selectedModel.isBlank()) {
                        throw IllegalStateException(
                            "Open Settings > AI Integration, fetch Gemini models, choose one and test the connection.",
                        )
                    }

                    val config = settings.toServiceConfig()
                    val conversation = updatedMessages
                        .takeLast(12)
                        .joinToString("\n\n") { item ->
                            val role = if (item.fromUser) "User" else "Zunox"
                            "$role: ${item.text}"
                        }
                    val response = completeWithTransientRetry(
                        config = config,
                        conversation = conversation,
                    ).trim()

                    if (response.isBlank()) {
                        throw IllegalStateException("Gemini returned an empty response. Try again.")
                    }
                    _state.update {
                        it.copy(
                            messages = it.messages + ZunoxChatMessage(response, false),
                            isSending = false,
                            error = null,
                        )
                    }
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    _state.update {
                        it.copy(
                            isSending = false,
                            error = error.message?.take(220)
                                ?: "Zunox couldn't connect. Check your AI settings and try again.",
                        )
                    }
                }
            }
        }

        private suspend fun completeWithTransientRetry(
            config: moe.rukamori.archivetune.ai.AiServiceConfig,
            conversation: String,
        ): String {
            var lastError: Exception? = null
            // Gemini can briefly return 503 while a model is overloaded.
            // Retry twice with a short backoff; never silently switch models.
            repeat(3) { attempt ->
                try {
                    return AiTextService.complete(
                        config = config,
                        systemPrompt = ZunoxSystemPrompt,
                        userPrompt = conversation,
                        temperature = 0.75,
                        maxTokens = 1200,
                    )
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    lastError = error
                    val isTemporaryOverload = error.message?.contains("AI API failed (503)") == true
                    if (!isTemporaryOverload || attempt == 2) {
                        if (isTemporaryOverload) {
                            throw IllegalStateException(
                                "Gemini is temporarily busy (503). Zunox tried again automatically. Please try once more in a minute, or choose another available Gemini model in Settings > AI Integration.",
                                error,
                            )
                        }
                        throw error
                    }
                    delay(if (attempt == 0) 1_200L else 2_400L)
                }
            }
            throw lastError ?: IllegalStateException("Zunox couldn't complete the request.")
        }

        companion object {
            private const val ZunoxSystemPrompt = """
                You are Zunox, the friendly music companion built into the ZUNO music player.
                Speak naturally, warmly and concisely. Match the user's language: Turkish, Azerbaijani,
                English, Russian, or whichever language they use. You can discuss music, moods, genres,
                artists, albums, listening ideas, playlists and lyrics in general terms.
                When asked for recommendations, give a short curated list and explain the mood.
                Be honest about your limits: you cannot see the user's live queue, library, playback state,
                or control the music player unless the app explicitly provides those tools. Never claim
                that you played, searched, downloaded, changed or queued a track. Ask a follow-up only
                when it is genuinely needed. Do not mention being a language model unless asked.
            """
        }
    }
