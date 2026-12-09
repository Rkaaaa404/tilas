package id.tilas.demo.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import id.tilas.demo.AppSettings
import id.tilas.demo.R
import java.util.EnumMap
import java.util.concurrent.ConcurrentHashMap

/** Process-lifetime SoundPool for short UI/gameplay cues (never released, like [AppSettings]). */
object Sfx {
    enum class Cue(val res: Int, val volume: Float) {
        TAP(R.raw.sfx_tap, .35f),
        PIN_SELECT(R.raw.sfx_pin_select, .6f),
        ENVELOPE_OPEN(R.raw.sfx_envelope_open, .8f),
        DIALOGUE_BLIP(R.raw.sfx_dialogue_blip, .25f),
        SHUTTER(R.raw.sfx_shutter, .8f),
        PHOTO_OK(R.raw.sfx_photo_ok, .7f),
        PHOTO_RETAKE(R.raw.sfx_photo_retake, .6f),
        SHAKE_RATTLE(R.raw.sfx_shake_rattle, .8f),
        STAMP_THUD(R.raw.sfx_stamp_thud, .9f),
        CARD_REVEAL(R.raw.sfx_card_reveal, .9f),
        CARD_SLAM(R.raw.sfx_card_slam, .9f),
        FOG_WHOOSH(R.raw.sfx_fog_whoosh, .8f),
        FOG_CHIME(R.raw.sfx_fog_chime, .8f),
        ALBUM_FLIP(R.raw.sfx_album_flip, .6f),
    }

    private var pool: SoundPool? = null
    private val ids = EnumMap<Cue, Int>(Cue::class.java)
    private val loaded = ConcurrentHashMap.newKeySet<Int>()

    @Synchronized fun init(context: Context) {
        if (pool != null) return
        val app = context.applicationContext
        val p = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
        p.setOnLoadCompleteListener { _, sampleId, status -> if (status == 0) loaded += sampleId }
        Cue.entries.forEach { cue -> ids[cue] = p.load(app, cue.res, 1) }
        pool = p
    }

    fun play(cue: Cue, rate: Float = 1f) {
        if (!AppSettings.effects.value) return
        val p = pool ?: return
        val id = ids[cue] ?: return
        if (id !in loaded) return
        val v = cue.volume
        p.play(id, v, v, 1, 0, rate.coerceIn(.5f, 2f))
    }
}
