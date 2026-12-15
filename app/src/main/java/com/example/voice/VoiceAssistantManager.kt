package com.example.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class VoiceUiState(
    val isEngineReady: Boolean = false,
    val isEngineUnavailable: Boolean = false,
    val isSpeaking: Boolean = false,
    val activeUtteranceTag: String? = null,
    val speechRate: Float = 1.0f,
    val isLanguageAudioSupported: Boolean = true,
    val languageSupportMap: Map<AppLanguage, Boolean> = emptyMap(),
    val missingVoiceDataLanguages: Set<AppLanguage> = emptySet()
)

class VoiceAssistantManager(context: Context) : TextToSpeech.OnInitListener {

    private val _state = MutableStateFlow(VoiceUiState())
    val state: StateFlow<VoiceUiState> = _state.asStateFlow()

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var currentLanguage: AppLanguage = AppLanguage.ENGLISH

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _state.update { it.copy(isSpeaking = true) }
                }

                override fun onDone(utteranceId: String?) {
                    _state.update { it.copy(isSpeaking = false, activeUtteranceTag = null) }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _state.update { it.copy(isSpeaking = false, activeUtteranceTag = null) }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _state.update { it.copy(isSpeaking = false, activeUtteranceTag = null) }
                }
            })
            _state.update { it.copy(isEngineReady = true, isEngineUnavailable = false) }
            refreshLanguageAvailability()
            updateLanguage(currentLanguage)
        } else {
            _state.update {
                it.copy(
                    isEngineReady = false,
                    isEngineUnavailable = true,
                    isLanguageAudioSupported = false
                )
            }
        }
    }

    fun refreshLanguageAvailability() {
        val engine = tts ?: return
        if (!_state.value.isEngineReady) return
        val supportMap = mutableMapOf<AppLanguage, Boolean>()
        val missingSet = mutableSetOf<AppLanguage>()
        for (lang in AppLanguage.entries) {
            val code = engine.isLanguageAvailable(lang.ttsLocale)
            val available = code != TextToSpeech.LANG_MISSING_DATA &&
                code != TextToSpeech.LANG_NOT_SUPPORTED
            supportMap[lang] = available
            if (code == TextToSpeech.LANG_MISSING_DATA || code == TextToSpeech.LANG_NOT_SUPPORTED) {
                missingSet.add(lang)
            }
        }
        val currentSupported = supportMap[currentLanguage] ?: false
        _state.update {
            it.copy(
                languageSupportMap = supportMap,
                missingVoiceDataLanguages = missingSet,
                isLanguageAudioSupported = currentSupported
            )
        }
    }

    fun updateLanguage(language: AppLanguage) {
        currentLanguage = language
        val engine = tts ?: return
        if (!_state.value.isEngineReady) return
        val result = engine.setLanguage(language.ttsLocale)
        val supported = result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED
        _state.update { current ->
            val updatedMap = current.languageSupportMap.toMutableMap().apply { put(language, supported) }
            val updatedMissing = if (supported) {
                current.missingVoiceDataLanguages - language
            } else {
                current.missingVoiceDataLanguages + language
            }
            current.copy(
                isLanguageAudioSupported = supported,
                languageSupportMap = updatedMap,
                missingVoiceDataLanguages = updatedMissing
            )
        }
    }

    fun setSpeechRate(rate: Float) {
        _state.update { it.copy(speechRate = rate) }
        tts?.setSpeechRate(rate)
    }

    fun speak(text: String, tag: String) {
        val engine = tts ?: return
        if (!_state.value.isEngineReady) return

        // Toggle off if tapping the exact same utterance while playing
        if (_state.value.isSpeaking && _state.value.activeUtteranceTag == tag) {
            stop()
            return
        }

        val langRes = engine.setLanguage(currentLanguage.ttsLocale)
        val supported = langRes != TextToSpeech.LANG_MISSING_DATA &&
            langRes != TextToSpeech.LANG_NOT_SUPPORTED
        _state.update { it.copy(isLanguageAudioSupported = supported) }

        // Prevent sending Telugu/Hindi script to an incompatible voice engine
        if (!supported) {
            stop()
            return
        }

        engine.setSpeechRate(_state.value.speechRate)
        val utteranceId = "${tag}_${UUID.randomUUID()}"
        _state.update { it.copy(isSpeaking = true, activeUtteranceTag = tag) }
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
        _state.update { it.copy(isSpeaking = false, activeUtteranceTag = null) }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
