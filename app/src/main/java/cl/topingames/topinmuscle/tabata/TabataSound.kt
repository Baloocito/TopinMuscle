package cl.topingames.topinmuscle.tabata

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Pitidos del Tabata. Piden el audio "por un instante" para que la música
 * de YouTube/Spotify baje de volumen mientras suena el pitido y luego vuelva sola.
 */
@Singleton
class TabataSound @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val handler = Handler(Looper.getMainLooper())
    private var tone: ToneGenerator? = null
    private var focus: AudioFocusRequest? = null
    private val abandon = Runnable {
        focus?.let { audio.abandonAudioFocusRequest(it) }
        focus = null
    }

    private fun generator(): ToneGenerator =
        tone ?: ToneGenerator(AudioManager.STREAM_MUSIC, 100).also { tone = it }

    private fun play(toneType: Int, ms: Int) {
        handler.removeCallbacks(abandon)
        if (focus == null) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setWillPauseWhenDucked(false)
                .setOnAudioFocusChangeListener { }
                .build()
            audio.requestAudioFocus(req)
            focus = req
        }
        runCatching { generator().startTone(toneType, ms) }
        handler.postDelayed(abandon, ms + 1200L)
    }

    /** Pitido corto de cuenta regresiva (últimos 3 segundos). */
    fun tick() = play(ToneGenerator.TONE_PROP_BEEP, 120)

    /** Inicio de un tramo de trabajo. */
    fun start() = play(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 400)

    /** Fin de un tramo de trabajo. */
    fun end() = play(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 600)

    /** Ejercicio terminado. */
    fun exerciseDone() = play(ToneGenerator.TONE_CDMA_ABBR_ALERT, 1000)

    fun release() {
        handler.removeCallbacks(abandon)
        abandon.run()
        tone?.release()
        tone = null
    }
}
