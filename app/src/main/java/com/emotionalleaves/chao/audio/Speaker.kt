package com.emotionalleaves.chao.audio

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

enum class Voice { Loading, Ready, Missing, NoEngine }

/** Speaks Vietnamese with the phone's own text-to-speech voice. Works offline once the voice is installed. */
class Speaker(context: Context) : TextToSpeech.OnInitListener {
    private val app = context.applicationContext
    private val vi: Locale = Locale.forLanguageTag("vi-VN")
    private val _voice = MutableStateFlow(Voice.Loading)
    val voice: StateFlow<Voice> = _voice
    var rate: Float = 0.9f

    private var tts: TextToSpeech? = TextToSpeech(app, this)

    override fun onInit(status: Int) {
        val engine = tts
        if (status != TextToSpeech.SUCCESS || engine == null) {
            _voice.value = Voice.NoEngine
            return
        }
        recheck()
    }

    /** Looks again, for when the learner comes back from installing the voice. */
    fun recheck() {
        val engine = tts ?: return
        val result = runCatching { engine.setLanguage(vi) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        _voice.value = if (result >= TextToSpeech.LANG_AVAILABLE) Voice.Ready else Voice.Missing
    }

    fun say(text: String, slow: Boolean = false) {
        val engine = tts ?: return
        if (_voice.value == Voice.Loading) recheck()
        engine.setSpeechRate(if (slow) 0.5f else rate)
        engine.speak(text.replace("…", ""), TextToSpeech.QUEUE_FLUSH, null, text.hashCode().toString())
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.shutdown()
        tts = null
    }

    companion object {
        /** Opens the system screen that downloads the Vietnamese voice. Returns false if nothing could open. */
        fun openInstall(context: Context): Boolean = listOf(
            Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA),
            Intent("com.android.settings.TTS_SETTINGS"),
        ).any { intent ->
            try {
                context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); true
            } catch (_: ActivityNotFoundException) {
                false
            } catch (_: SecurityException) {
                false
            }
        }
    }
}
