package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.R
import com.example.data.model.KeyType
import kotlin.random.Random

/**
 * Zero-latency mechanical keyboard sound engine powered by SoundPool.
 * Plays distinct key-down and key-up .wav switch effects with +/- 5% pitch randomization
 * so rapid typing sounds organic and never robotic.
 */
class MechanicalSoundEngine(context: Context) {

    private val loadedSoundIds = HashSet<Int>()
    private val soundPool: SoundPool

    private val keyDownId: Int
    private val keyUpId: Int
    private val spaceDownId: Int
    private val returnDownId: Int

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(12)
            .setAudioAttributes(audioAttributes)
            .build()

        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                synchronized(loadedSoundIds) {
                    loadedSoundIds.add(sampleId)
                }
            }
        }

        keyDownId = soundPool.load(context, R.raw.mech_key_down, 1)
        keyUpId = soundPool.load(context, R.raw.mech_key_up, 1)
        spaceDownId = soundPool.load(context, R.raw.mech_space_down, 1)
        returnDownId = soundPool.load(context, R.raw.mech_return_down, 1)
    }

    fun playKeyDown(keyType: KeyType, volume: Float = 0.85f) {
        val sampleId = when (keyType) {
            KeyType.SPACE -> spaceDownId
            KeyType.ENTER -> returnDownId
            else -> keyDownId
        }
        playWithPitchJitter(sampleId, volume.coerceIn(0f, 1f))
    }

    fun playKeyUp(volume: Float = 0.65f) {
        // Key-up release snap is slightly softer than bottom-out impact
        val releaseVol = (volume * 0.55f).coerceIn(0f, 1f)
        playWithPitchJitter(keyUpId, releaseVol)
    }

    private fun playWithPitchJitter(sampleId: Int, volume: Float) {
        if (volume <= 0.01f) return
        val isReady = synchronized(loadedSoundIds) { loadedSoundIds.contains(sampleId) }
        if (!isReady) return

        // +/- 5% pitch variation (0.95f .. 1.05f)
        val randomizedRate = 0.95f + Random.nextFloat() * 0.10f
        soundPool.play(sampleId, volume, volume, 1, 0, randomizedRate)
    }

    fun release() {
        synchronized(loadedSoundIds) {
            loadedSoundIds.clear()
        }
        soundPool.release()
    }
}
