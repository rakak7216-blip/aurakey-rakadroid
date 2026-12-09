package com.example.audio

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs

private const val TAG = "HybridVoiceRecognizer"
private const val WAVEFORM_BARS = 24
private const val MAX_SILENT_TRANSIENT_RESTARTS = 5
private const val SILENT_RESTART_DELAY_MS = 120L

/**
 * Stage 1 of the 2-Stage Hybrid Voice Pipeline:
 * Uses Android's native SpeechRecognizer (bn-BD / en-US) strictly on the Main Looper
 * with automatic silent recovery for transient Error 11 (ERROR_SERVER_DISCONNECTED),
 * Error 7 (ERROR_NO_MATCH), and Error 6 (ERROR_SPEECH_TIMEOUT) so voice typing never
 * interrupts the user with transient error banners.
 */
class HybridVoiceRecognizer(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val mainScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _waveformLevels = MutableStateFlow(List(WAVEFORM_BARS) { 0.10f })
    val waveformLevels: StateFlow<List<Float>> = _waveformLevels.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private var sessionDeferred: CompletableDeferred<Result<String>>? = null
    private var activeAutoCompletedCallback: ((Result<String>) -> Unit)? = null
    private var latestPartialText: String = ""
    private var activeLocaleTag: String = "en-US"
    private var userStoppedSession: Boolean = false
    private var isCancelledSession: Boolean = false
    private var silentRestartCount: Int = 0
    private val rollingBars = MutableList(WAVEFORM_BARS) { 0.10f }

    fun hasRecordPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isServiceAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    fun startListening(
        localeTag: String,
        onAutoCompleted: ((Result<String>) -> Unit)? = null
    ): Result<Unit> {
        if (!hasRecordPermission()) {
            return Result.failure(
                IllegalStateException("Microphone permission required — grant it in AuraKey Setup")
            )
        }
        if (!isServiceAvailable()) {
            return Result.failure(
                IllegalStateException("System Speech Recognition service is not available on this device")
            )
        }

        activeLocaleTag = normalizeVoiceLocale(localeTag)
        latestPartialText = ""
        _partialTranscript.value = ""
        userStoppedSession = false
        isCancelledSession = false
        silentRestartCount = 0
        activeAutoCompletedCallback = onAutoCompleted

        val deferred = CompletableDeferred<Result<String>>()
        sessionDeferred?.cancel()
        sessionDeferred = deferred

        _isListening.value = true

        runOnMainLooper {
            startOrRestartRecognizerOnMain(deferred)
        }

        return Result.success(Unit)
    }

    private fun startOrRestartRecognizerOnMain(deferred: CompletableDeferred<Result<String>>) {
        if (isCancelledSession || deferred.isCompleted) return

        mainScope.launch(Dispatchers.Main) {
            if (isCancelledSession || deferred.isCompleted) return@launch
            try {
                destroyRecognizerOnMain()

                val recognizer = SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
                speechRecognizer = recognizer

                recognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        if (!isCancelledSession && !deferred.isCompleted) {
                            _isListening.value = true
                        }
                    }

                    override fun onBeginningOfSpeech() {}

                    override fun onRmsChanged(rmsdB: Float) {
                        val normalized = ((rmsdB + 2f) / 12f).coerceIn(0.10f, 1.0f)
                        rollingBars.removeAt(0)
                        rollingBars.add(normalized)
                        _waveformLevels.value = rollingBars.toList()
                    }

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        // Keep listening state visual until onResults or silent restart completes
                    }

                    override fun onError(error: Int) {
                        if (isCancelledSession || deferred.isCompleted) return

                        val partial = latestPartialText.trim()
                        val isTransient = isTransientRecoverableError(error)

                        if (isTransient) {
                            if (partial.isNotEmpty()) {
                                _isListening.value = false
                                resetWaveform()
                                completeSession(deferred, Result.success(partial))
                                return
                            }

                            if (!userStoppedSession && silentRestartCount < MAX_SILENT_TRANSIENT_RESTARTS) {
                                silentRestartCount++
                                Log.d(
                                    TAG,
                                    "Transient SpeechRecognizer code $error — silently restarting ($silentRestartCount/$MAX_SILENT_TRANSIENT_RESTARTS)"
                                )
                                mainScope.launch(Dispatchers.Main) {
                                    delay(SILENT_RESTART_DELAY_MS)
                                    startOrRestartRecognizerOnMain(deferred)
                                }
                                return
                            }

                            // Clean silent reset without showing any error banner
                            _isListening.value = false
                            resetWaveform()
                            completeSession(deferred, Result.success(""))
                            return
                        }

                        _isListening.value = false
                        resetWaveform()
                        completeSession(
                            deferred,
                            Result.failure(IllegalStateException(mapSpeechError(error, activeLocaleTag)))
                        )
                    }

                    override fun onResults(results: Bundle?) {
                        if (isCancelledSession || deferred.isCompleted) return

                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val finalText = matches?.firstOrNull()?.trim().orEmpty()
                            .ifEmpty { latestPartialText.trim() }

                        if (finalText.isEmpty() && !userStoppedSession && silentRestartCount < MAX_SILENT_TRANSIENT_RESTARTS) {
                            silentRestartCount++
                            mainScope.launch(Dispatchers.Main) {
                                delay(SILENT_RESTART_DELAY_MS)
                                startOrRestartRecognizerOnMain(deferred)
                            }
                            return
                        }

                        _isListening.value = false
                        resetWaveform()
                        completeSession(deferred, Result.success(finalText))
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            ?.trim()
                            .orEmpty()
                        if (partial.isNotEmpty()) {
                            latestPartialText = partial
                            _partialTranscript.value = partial
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, activeLocaleTag)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, activeLocaleTag)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, false)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                    putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                }

                _isListening.value = true
                recognizer.startListening(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Failed starting SpeechRecognizer on main looper", e)
                _isListening.value = false
                resetWaveform()
                val msg = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Failed to start SpeechRecognizer (${e::class.simpleName})"
                completeSession(deferred, Result.failure(IllegalStateException(msg, e)))
            }
        }
    }

    suspend fun stopAndAwaitTranscript(): Result<String> {
        val deferred = sessionDeferred ?: return Result.success("")

        withContext(Dispatchers.Main) {
            userStoppedSession = true
            _isListening.value = false
            runCatching { speechRecognizer?.stopListening() }
        }

        val completed = withTimeoutOrNull(4_500L) {
            deferred.await()
        }

        return completed ?: run {
            val partial = latestPartialText.trim()
            cancelListening()
            Result.success(partial)
        }
    }

    fun cancelListening() {
        isCancelledSession = true
        userStoppedSession = true
        runOnMainLooper {
            _isListening.value = false
            resetWaveform()
            runCatching { speechRecognizer?.cancel() }
            destroyRecognizerOnMain()
            sessionDeferred?.cancel()
            sessionDeferred = null
        }
    }

    fun release() {
        isCancelledSession = true
        userStoppedSession = true
        runOnMainLooper {
            _isListening.value = false
            resetWaveform()
            destroyRecognizerOnMain()
            sessionDeferred?.cancel()
            sessionDeferred = null
            mainScope.cancel()
        }
    }

    private fun destroyRecognizerOnMain() {
        runCatching {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
    }

    private fun runOnMainLooper(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    private fun completeSession(
        deferred: CompletableDeferred<Result<String>>,
        result: Result<String>
    ) {
        if (deferred.complete(result)) {
            activeAutoCompletedCallback?.invoke(result)
        }
    }

    private fun resetWaveform() {
        for (i in rollingBars.indices) {
            rollingBars[i] = 0.10f
        }
        _waveformLevels.value = rollingBars.toList()
    }

    companion object {
        private const val ERROR_SERVER_DISCONNECTED_CODE = 11

        fun normalizeVoiceLocale(localeTag: String): String {
            return if (localeTag.startsWith("bn", ignoreCase = true)) "bn-BD" else "en-US"
        }

        fun isTransientRecoverableError(errorCode: Int): Boolean {
            return errorCode == SpeechRecognizer.ERROR_SERVER_DISCONNECTED ||
                errorCode == ERROR_SERVER_DISCONNECTED_CODE ||
                errorCode == SpeechRecognizer.ERROR_NO_MATCH ||
                errorCode == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ||
                errorCode == SpeechRecognizer.ERROR_RECOGNIZER_BUSY
        }

        fun mapSpeechError(errorCode: Int, localeTag: String): String {
            return when (errorCode) {
                SpeechRecognizer.ERROR_AUDIO -> "Audio recording error — check microphone"
                SpeechRecognizer.ERROR_CLIENT -> "Voice capture interrupted"
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required"
                SpeechRecognizer.ERROR_NETWORK -> "Speech service network unavailable"
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Speech service network timed out"
                SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that — try speaking clearly"
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer busy — try again"
                SpeechRecognizer.ERROR_SERVER -> "Speech server unavailable — check connection"
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech heard — hold mic and speak"
                SpeechRecognizer.ERROR_SERVER_DISCONNECTED -> "Speech service reconnecting"
                SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
                    "Voice language $localeTag unavailable on device"
                else -> "Speech recognizer error (code ${abs(errorCode)})"
            }
        }
    }
}
