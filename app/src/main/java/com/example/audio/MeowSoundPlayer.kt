package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.example.R
import java.util.concurrent.Executors

class MeowSoundPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val soundPool: SoundPool
    private val loadExecutor = Executors.newSingleThreadExecutor()

    @Volatile
    private var soundId: Int = 0

    @Volatile
    private var isLoaded = false

    @Volatile
    private var isReleased = false

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(attrs)
            .build()
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0 && sampleId == soundId) {
                isLoaded = true
            }
        }
        loadExecutor.execute {
            if (!isReleased) {
                soundId = soundPool.load(appContext, R.raw.cat_meow, 1)
            }
        }
    }

    fun warmUp() {
        // SoundPool is already preloading; no-op hook for first-tap readiness
    }

    fun playMeow() {
        if (isReleased) return
        if (isLoaded && soundId != 0) {
            soundPool.play(soundId, 1.0f, 1.0f, 1, 0, 1.0f)
        } else {
            // Instant fallback if triggered right after launch before SoundPool finishes decoding
            loadExecutor.execute {
                if (isReleased) return@execute
                runCatching {
                    MediaPlayer.create(appContext, R.raw.cat_meow)?.apply {
                        setOnCompletionListener { mp -> mp.release() }
                        setOnErrorListener { mp, _, _ ->
                            mp.release()
                            true
                        }
                        start()
                    }
                }
            }
        }
    }

    fun release() {
        isReleased = true
        loadExecutor.shutdownNow()
        runCatching { soundPool.release() }
    }
}
