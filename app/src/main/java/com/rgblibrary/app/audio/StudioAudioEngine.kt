package com.rgblibrary.app.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Generates a gentle nocturnal studio harmonic bed while an episode plays
 * so the player feels tactile and alive offline before remote audio files are uploaded.
 */
class StudioAudioEngine(private val scope: CoroutineScope) {
    private var synthJob: Job? = null
    private var audioTrack: AudioTrack? = null

    @Volatile
    private var currentVolume: Float = 0.7f

    @Volatile
    private var currentBaseFreq: Double = 146.83 // D3 warm ambient root

    fun start(volume: Float, baseFreq: Double = 146.83) {
        currentVolume = volume.coerceIn(0f, 1f)
        currentBaseFreq = baseFreq
        if (synthJob?.isActive == true) return

        synthJob = scope.launch(Dispatchers.Default) {
            val sampleRate = 22050
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(2048)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            audioTrack = track
            val chunkSize = 1024
            val buffer = ShortArray(chunkSize)
            var phase = 0.0
            var lfoPhase = 0.0

            runCatching { track.play() }
            try {
                while (isActive) {
                    val vol = currentVolume * 0.045f // Very soft nocturnal bed
                    val f1 = currentBaseFreq
                    val f2 = currentBaseFreq * 1.5
                    for (i in 0 until chunkSize) {
                        val breath = 0.65 + 0.35 * sin(lfoPhase)
                        val sample = (sin(phase) * 0.65 + sin(phase * (f2 / f1)) * 0.35) * breath * vol
                        buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        phase += (2.0 * PI * f1) / sampleRate
                        lfoPhase += (2.0 * PI * 0.22) / sampleRate
                        if (phase > 2.0 * PI * 1000) phase -= 2.0 * PI * 1000
                        if (lfoPhase > 2.0 * PI) lfoPhase -= 2.0 * PI
                    }
                    track.write(buffer, 0, chunkSize)
                }
            } finally {
                runCatching {
                    track.pause()
                    track.flush()
                    track.release()
                }
                if (audioTrack === track) audioTrack = null
            }
        }
    }

    fun updateVolume(volume: Float) {
        currentVolume = volume.coerceIn(0f, 1f)
    }

    fun updateSpeakerTone(speakerId: String?) {
        currentBaseFreq = when (speakerId) {
            "per-001" -> 130.81
            "per-002" -> 164.81
            "per-003" -> 146.83
            "per-004" -> 196.00
            "per-005" -> 138.59
            "per-006" -> 174.61
            else -> 146.83
        }
    }

    fun stop() {
        synthJob?.cancel()
        synthJob = null
    }
}
