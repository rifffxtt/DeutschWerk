package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class GermanTtsManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _activeUtteranceKey = MutableStateFlow<String?>(null)
    val activeUtteranceKey: StateFlow<String?> = _activeUtteranceKey.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val engine = tts ?: return
            var result = engine.setLanguage(Locale.GERMAN)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                result = engine.setLanguage(Locale.GERMANY)
            }
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                _isReady.value = false
                _statusMessage.value = "German TTS voice data not installed on this device."
            } else {
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _activeUtteranceKey.value = utteranceId
                    }

                    override fun onDone(utteranceId: String?) {
                        if (_activeUtteranceKey.value == utteranceId) {
                            _activeUtteranceKey.value = null
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        if (_activeUtteranceKey.value == utteranceId) {
                            _activeUtteranceKey.value = null
                        }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        if (_activeUtteranceKey.value == utteranceId) {
                            _activeUtteranceKey.value = null
                        }
                    }
                })
                _isReady.value = true
                _statusMessage.value = null
            }
        } else {
            _isReady.value = false
            _statusMessage.value = "Text-to-Speech engine unavailable."
        }
    }

    fun speak(
        text: String,
        utteranceKey: String,
        speechRate: Float = 0.95f,
    ) {
        val cleanText = sanitizeForSpeech(text)
        if (cleanText.isBlank()) return
        val engine = tts ?: return
        if (!_isReady.value) return

        if (_activeUtteranceKey.value == utteranceKey) {
            stop()
            return
        }

        engine.setSpeechRate(speechRate.coerceIn(0.6f, 1.3f))
        _activeUtteranceKey.value = utteranceKey
        engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceKey)
    }

    fun stop() {
        tts?.stop()
        _activeUtteranceKey.value = null
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        _isReady.value = false
        _activeUtteranceKey.value = null
    }

    private fun sanitizeForSpeech(raw: String): String {
        return raw
            .replace(Regex("_{2,}"), " ... ")
            .replace("|", "")
            .replace("(+ D.)", "")
            .replace("(+ A.)", "")
            .trim()
    }
}
