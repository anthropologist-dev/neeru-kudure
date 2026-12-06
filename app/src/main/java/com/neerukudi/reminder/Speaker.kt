package com.neerukudi.reminder

import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * Speaks one Kannada sentence and then cleans up. [onFinished] is called on the main thread
 * when speech ends, fails, or times out.
 */
class Speaker(
    context: Context,
    private val timeoutMs: Long = 40_000L,
    private val onFinished: () -> Unit
) {
    private val ctx = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val audio = ctx.getSystemService(AudioManager::class.java)
    private var tts: TextToSpeech? = null
    private var focusRequest: AudioFocusRequest? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var finished = false

    fun speak(text: String, rate: Float) {
        wakeLock = ctx.getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "NeeruKudure:speak")
            .apply { acquire(timeoutMs + 5_000L) }
        handler.postDelayed({ finish() }, timeoutMs)
        tts = TextToSpeech(ctx, { status -> handler.post { onReady(status, text, rate) } }, enginePackage(ctx))
    }

    private fun onReady(status: Int, text: String, rate: Float) {
        val t = tts
        if (finished || t == null) return
        if (status != TextToSpeech.SUCCESS) {
            finish(); return
        }
        val res = t.setLanguage(KANNADA)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            Prefs(ctx).voiceMissing = true
            finish(); return
        }
        Prefs(ctx).voiceMissing = false

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        t.setAudioAttributes(attrs)
        t.setSpeechRate(rate)
        t.setPitch(1.1f) // a little brighter = a little happier
        t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                if (utteranceId == UTTERANCE_ID) handler.post { finish() }
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                handler.post { finish() }
            }
            override fun onError(utteranceId: String?, errorCode: Int) {
                handler.post { finish() }
            }
        })

        val fr = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(attrs)
            .build()
        focusRequest = fr
        audio.requestAudioFocus(fr)

        t.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
    }

    /** Stops speech and releases everything. Pass notify = false to skip the onFinished callback. */
    fun finish(notify: Boolean = true) {
        if (finished) return
        finished = true
        handler.removeCallbacksAndMessages(null)
        focusRequest?.let { audio.abandonAudioFocusRequest(it) }
        focusRequest = null
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        if (notify) onFinished()
    }

    companion object {
        val KANNADA: Locale = Locale("kn", "IN")
        private const val UTTERANCE_ID = "neeru_reminder"
        private const val GOOGLE_TTS = "com.google.android.tts"

        /** Prefer Google's engine (it has a Kannada voice); otherwise use the phone's default. */
        fun enginePackage(context: Context): String? = try {
            context.packageManager.getPackageInfo(GOOGLE_TTS, 0)
            GOOGLE_TTS
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }

        /** Checks whether a Kannada voice is installed. [callback] runs on the main thread. */
        fun checkKannada(context: Context, callback: (Boolean) -> Unit) {
            val ctx = context.applicationContext
            val h = Handler(Looper.getMainLooper())
            var engine: TextToSpeech? = null
            engine = TextToSpeech(ctx, { status ->
                h.post {
                    val t = engine
                    val ok = status == TextToSpeech.SUCCESS && t != null &&
                        t.isLanguageAvailable(KANNADA) >= TextToSpeech.LANG_AVAILABLE
                    try {
                        t?.shutdown()
                    } catch (_: Exception) {
                    }
                    callback(ok)
                }
            }, enginePackage(ctx))
        }
    }
}
