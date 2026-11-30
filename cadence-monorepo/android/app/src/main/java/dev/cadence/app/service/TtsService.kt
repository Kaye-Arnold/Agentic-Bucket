package dev.cadence.app.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.app.NotificationManager
import dev.cadence.app.data.TaskEntity
import java.util.Locale

/** A short-lived TTS coordinator. It never requests DND access or forces audio through silence. */
class TtsService(private val context: Context) : TextToSpeech.OnInitListener {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private var engine: TextToSpeech? = null
    private var focusRequest: AudioFocusRequest? = null
    private var pendingTask: TaskEntity? = null

    fun announceOrNotify(task: TaskEntity) {
        pendingTask = task
        if (prefs.getBoolean(KEY_SPOKEN_REMINDERS, true) && shouldSpeak()) {
            engine = TextToSpeech(context.applicationContext, this)
        } else {
            NotificationHelper.postTaskPrompt(context, task)
        }
    }

    override fun onInit(status: Int) {
        val task = pendingTask ?: run { release(); return }
        val tts = engine
        if (status != TextToSpeech.SUCCESS || tts == null) {
            fallback(task)
            return
        }
        // Explicitly select a voice marked as local; do not let the engine silently use a network voice.
        val offlineVoice = tts.voices?.firstOrNull {
            it.locale.language == Locale.getDefault().language && !it.isNetworkConnectionRequired
        }
        if (offlineVoice == null) {
            fallback(task)
            return
        }
        tts.voice = offlineVoice
        val languageResult = tts.setLanguage(offlineVoice.locale)
        if (languageResult == TextToSpeech.LANG_MISSING_DATA || languageResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            fallback(task)
            return
        }
        if (!requestFocus()) {
            fallback(task)
            return
        }
        tts.setSpeechRate(0.96f)
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) = release()
            @Deprecated("Deprecated in Android API")
            override fun onError(utteranceId: String?) = fallback(task)
            override fun onError(utteranceId: String?, errorCode: Int) = fallback(task)
        })
        val result = tts.speak("It is time for ${task.title}", TextToSpeech.QUEUE_FLUSH, null, task.id)
        if (result == TextToSpeech.ERROR) fallback(task)
    }

    private fun shouldSpeak(): Boolean {
        val manager = audioManager ?: return false
        if (manager.ringerMode != AudioManager.RINGER_MODE_NORMAL) return false
        if (manager.getStreamVolume(AudioManager.STREAM_MUSIC) == 0) return false
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        // Without policy access DND state is unknown, so prefer the silent notification fallback.
        if (!notificationManager.isNotificationPolicyAccessGranted) return false
        if (notificationManager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL) return false
        return true
    }

    private fun requestFocus(): Boolean {
        val manager = audioManager ?: return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setOnAudioFocusChangeListener { }
                .build()
            focusRequest = request
            return manager.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
        @Suppress("DEPRECATION")
        return manager.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }

    private fun fallback(task: TaskEntity) {
        NotificationHelper.postTaskPrompt(context, task)
        release()
    }

    private fun release() {
        val manager = audioManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) focusRequest?.let { manager?.abandonAudioFocusRequest(it) }
        else {
            @Suppress("DEPRECATION")
            manager?.abandonAudioFocus(null)
        }
        focusRequest = null
        engine?.stop()
        engine?.shutdown()
        engine = null
    }

    companion object {
        const val PREFS = "cadence_settings"
        const val KEY_SPOKEN_REMINDERS = "spoken_reminders_enabled"
    }
}
