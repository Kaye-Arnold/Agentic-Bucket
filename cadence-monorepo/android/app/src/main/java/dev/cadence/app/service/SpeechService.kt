package dev.cadence.app.service

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

/** On-device only speech. Missing model/provider, errors, and timeout return null for manual entry. */
class SpeechService(private val context: Context) {
    suspend fun listenForCommand(): String? = withTimeoutOrNull(TIMEOUT_MS) {
        if (!SpeechRecognizer.isRecognitionAvailable(context) ||
            !SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
        ) return@withTimeoutOrNull null

        suspendCancellableCoroutine { continuation ->
            val recognizer = try {
                SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
            } catch (_: Exception) {
                continuation.resume(null)
                return@suspendCancellableCoroutine
            }
            val finished = AtomicBoolean(false)
            fun finish(value: String?) {
                if (finished.compareAndSet(false, true)) {
                    runCatching { recognizer.cancel() }
                    recognizer.destroy()
                    if (continuation.isActive) continuation.resume(value)
                }
            }
            continuation.invokeOnCancellation {
                if (finished.compareAndSet(false, true)) {
                    runCatching { recognizer.cancel() }
                    recognizer.destroy()
                }
            }
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit
                override fun onError(error: Int) = finish(null)
                override fun onResults(results: Bundle?) {
                    finish(results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull())
                }
                override fun onPartialResults(partialResults: Bundle?) = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            try {
                recognizer.startListening(intent)
            } catch (_: Exception) {
                finish(null)
            }
        }
    }

    companion object { const val TIMEOUT_MS = 4_000L }
}
