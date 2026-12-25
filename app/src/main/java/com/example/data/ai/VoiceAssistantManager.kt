package com.example.data.ai

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

private const val TAG = "VoiceAssistantManager"

enum class TtsVoiceGender(val code: String, val label: String) {
    AUTO("AUTO", "Auto"),
    MALE("MALE", "Male"),
    FEMALE("FEMALE", "Female");

    companion object {
        fun fromCode(code: String?): TtsVoiceGender =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: AUTO
    }
}

data class VoicePlaybackState(
    val activeMessageId: Long? = null,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val isListening: Boolean = false,
    val voiceStatusMessage: String? = null
)

/**
 * Native Android multilingual Voice Assistant combining SpeechRecognizer (STT)
 * and sentence-chunked TextToSpeech (TTS) with Play / Pause / Stop, speed control,
 * male/female voice selection where supported by the device, and automatic locale mapping.
 */
class VoiceAssistantManager(context: Context) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _state = MutableStateFlow(VoicePlaybackState())
    val state: StateFlow<VoicePlaybackState> = _state.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    private var sentenceQueue: List<String> = emptyList()
    private var currentSentenceIndex = 0
    private var currentLanguage: DetectedLanguage = DetectedLanguage.ENGLISH
    private var currentSpeed: Float = 1.0f
    private var currentGender: TtsVoiceGender = TtsVoiceGender.AUTO
    private var pendingStartAfterInit: (() -> Unit)? = null

    fun localeForLanguage(language: DetectedLanguage): Locale = when (language) {
        DetectedLanguage.URDU -> Locale.forLanguageTag("ur-PK")
        DetectedLanguage.ARABIC -> Locale.forLanguageTag("ar-SA")
        DetectedLanguage.ROMAN_URDU -> Locale.forLanguageTag("en-PK")
        DetectedLanguage.HINDI -> Locale.forLanguageTag("hi-IN")
        DetectedLanguage.BENGALI -> Locale.forLanguageTag("bn-BD")
        DetectedLanguage.TURKISH -> Locale.forLanguageTag("tr-TR")
        DetectedLanguage.INDONESIAN -> Locale.forLanguageTag("id-ID")
        DetectedLanguage.MALAY -> Locale.forLanguageTag("ms-MY")
        DetectedLanguage.PERSIAN -> Locale.forLanguageTag("fa-IR")
        DetectedLanguage.FRENCH -> Locale.FRENCH
        DetectedLanguage.SPANISH -> Locale.forLanguageTag("es-ES")
        DetectedLanguage.ENGLISH, DetectedLanguage.AUTO, DetectedLanguage.OTHER -> Locale.US
    }

    fun startListening(
        preferredLanguage: DetectedLanguage,
        onPartialResult: (String) -> Unit,
        onFinalResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        stopSpeaking()
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            val msg = "Voice input is not available on this device."
            _state.value = _state.value.copy(isListening = false, voiceStatusMessage = msg)
            onError(msg)
            return
        }

        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _state.value = _state.value.copy(isListening = true, voiceStatusMessage = "Listening...")
                    }

                    override fun onBeginningOfSpeech() = Unit
                    override fun onRmsChanged(rmsdB: Float) = Unit
                    override fun onBufferReceived(buffer: ByteArray?) = Unit

                    override fun onEndOfSpeech() {
                        _state.value = _state.value.copy(voiceStatusMessage = "Processing speech...")
                    }

                    override fun onError(error: Int) {
                        val message = when (error) {
                            SpeechRecognizer.ERROR_AUDIO -> "Could not record audio. Please try again."
                            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                                "Please check your internet connection."
                            SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                                "No speech detected. Tap the microphone and speak clearly."
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                                "Microphone permission is needed for voice questions."
                            else -> "Voice input stopped. Please try again."
                        }
                        Log.w(TAG, "SpeechRecognizer error code=$error")
                        _state.value = _state.value.copy(isListening = false, voiceStatusMessage = message)
                        onError(message)
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull()?.trim().orEmpty()
                        _state.value = _state.value.copy(isListening = false, voiceStatusMessage = null)
                        if (text.isNotEmpty()) {
                            onFinalResult(text)
                        } else {
                            onError("No speech detected. Please try again.")
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val text = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            ?.trim()
                            .orEmpty()
                        if (text.isNotEmpty()) {
                            onPartialResult(text)
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                })
            }

            val languageTag = if (preferredLanguage == DetectedLanguage.AUTO) {
                Locale.getDefault().toLanguageTag()
            } else {
                localeForLanguage(preferredLanguage).toLanguageTag()
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            speechRecognizer?.startListening(intent)
            _state.value = _state.value.copy(isListening = true, voiceStatusMessage = "Listening...")
        } catch (e: Exception) {
            Log.e(TAG, "Unable to start speech recognizer", e)
            val msg = "Voice input could not be started on this device."
            _state.value = _state.value.copy(isListening = false, voiceStatusMessage = msg)
            onError(msg)
        }
    }

    fun stopListening() {
        runCatching {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
        }
        _state.value = _state.value.copy(isListening = false, voiceStatusMessage = null)
    }

    fun playMessage(
        messageId: Long,
        text: String,
        language: DetectedLanguage,
        speed: Float,
        gender: TtsVoiceGender
    ) {
        stopListening()
        currentSpeed = speed.coerceIn(0.6f, 1.75f)
        currentGender = gender

        // Resume paused playback for the same message
        if (_state.value.activeMessageId == messageId && _state.value.isPaused && sentenceQueue.isNotEmpty()) {
            _state.value = _state.value.copy(isPlaying = true, isPaused = false, voiceStatusMessage = null)
            speakCurrentSentence()
            return
        }

        // Toggle pause if already playing the same message
        if (_state.value.activeMessageId == messageId && _state.value.isPlaying) {
            pauseSpeaking()
            return
        }

        currentLanguage = language
        sentenceQueue = splitIntoReadableChunks(text)
        currentSentenceIndex = 0
        if (sentenceQueue.isEmpty()) return

        _state.value = VoicePlaybackState(
            activeMessageId = messageId,
            isPlaying = true,
            isPaused = false,
            isListening = false,
            voiceStatusMessage = null
        )

        ensureTtsInitialized {
            applyVoiceConfiguration()
            speakCurrentSentence()
        }
    }

    fun pauseSpeaking() {
        if (!_state.value.isPlaying) return
        runCatching { tts?.stop() }
        _state.value = _state.value.copy(isPlaying = false, isPaused = true)
    }

    fun stopSpeaking() {
        runCatching { tts?.stop() }
        sentenceQueue = emptyList()
        currentSentenceIndex = 0
        _state.value = _state.value.copy(
            activeMessageId = null,
            isPlaying = false,
            isPaused = false,
            voiceStatusMessage = null
        )
    }

    fun updateSpeechSettings(speed: Float, gender: TtsVoiceGender) {
        currentSpeed = speed.coerceIn(0.6f, 1.75f)
        currentGender = gender
        if (isTtsReady) {
            applyVoiceConfiguration()
        }
    }

    fun clearStatusMessage() {
        _state.value = _state.value.copy(voiceStatusMessage = null)
    }

    private fun ensureTtsInitialized(onReady: () -> Unit) {
        if (isTtsReady && tts != null) {
            onReady()
            return
        }
        pendingStartAfterInit = onReady
        if (tts != null) return

        tts = TextToSpeech(appContext) { status ->
            mainHandler.post {
                if (tts == null) return@post
                if (status == TextToSpeech.SUCCESS) {
                    isTtsReady = true
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit

                        override fun onDone(utteranceId: String?) {
                            mainHandler.post {
                                if (!_state.value.isPlaying) return@post
                                currentSentenceIndex += 1
                                if (currentSentenceIndex < sentenceQueue.size) {
                                    speakCurrentSentence()
                                } else {
                                    _state.value = _state.value.copy(
                                        activeMessageId = null,
                                        isPlaying = false,
                                        isPaused = false
                                    )
                                }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post {
                                _state.value = _state.value.copy(
                                    activeMessageId = null,
                                    isPlaying = false,
                                    isPaused = false,
                                    voiceStatusMessage = "Audio playback is unavailable for this language."
                                )
                            }
                        }
                    })
                    val callback = pendingStartAfterInit
                    pendingStartAfterInit = null
                    callback?.invoke()
                } else {
                    isTtsReady = false
                    pendingStartAfterInit = null
                    _state.value = _state.value.copy(
                        activeMessageId = null,
                        isPlaying = false,
                        isPaused = false,
                        voiceStatusMessage = "Voice playback is not available on this device."
                    )
                }
            }
        }
    }

    private fun applyVoiceConfiguration() {
        val engine = tts ?: return
        val targetLocale = localeForLanguage(currentLanguage)
        val availability = engine.setLanguage(targetLocale)
        if (availability == TextToSpeech.LANG_MISSING_DATA || availability == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Gracefully fall back to default English/device locale when a specific voice pack isn't installed.
            engine.setLanguage(Locale.US)
        }
        engine.setSpeechRate(currentSpeed)
        runCatching {
            val voices = engine.voices.orEmpty().filter {
                it.locale.language.equals(targetLocale.language, ignoreCase = true) &&
                    !it.isNetworkConnectionRequired
            }
            if (voices.isNotEmpty() && currentGender != TtsVoiceGender.AUTO) {
                val desiredKeywords = if (currentGender == TtsVoiceGender.MALE) {
                    listOf("male", "man", "-m-", "_m_", "iod", "iom", "tpd", "sfg")
                } else {
                    listOf("female", "woman", "-f-", "_f_", "iob", "iof", "tpc", "sfb")
                }
                val match = voices.firstOrNull { voice ->
                    val name = voice.name.lowercase(Locale.ENGLISH)
                    desiredKeywords.any { key -> key in name } &&
                        !(currentGender == TtsVoiceGender.MALE && "female" in name)
                }
                if (match != null) {
                    engine.voice = match
                }
            }
        }
    }

    private fun speakCurrentSentence() {
        val engine = tts ?: return
        val sentence = sentenceQueue.getOrNull(currentSentenceIndex) ?: return
        val utteranceId = "noor_ai_${_state.value.activeMessageId}_$currentSentenceIndex"
        engine.speak(sentence, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    private fun splitIntoReadableChunks(rawText: String): List<String> {
        val cleaned = rawText
            .replace(Regex("[*#`_~]+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleaned.isEmpty()) return emptyList()
        return cleaned
            .split(Regex("(?<=[.!?۔؟])\\s+"))
            .flatMap { part ->
                if (part.length <= 280) listOf(part) else part.chunked(260)
            }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    fun release() {
        stopListening()
        stopSpeaking()
        runCatching { speechRecognizer?.destroy() }
        speechRecognizer = null
        runCatching { tts?.shutdown() }
        tts = null
        isTtsReady = false
    }
}
