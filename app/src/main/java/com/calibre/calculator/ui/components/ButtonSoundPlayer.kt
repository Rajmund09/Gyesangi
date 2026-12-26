package com.calibre.calculator.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.view.View
import com.calibre.calculator.data.preferences.ButtonSoundStyle
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Ultra-low-latency synthesized PCM sound engine producing realistic
 * Apple / Samsung / Vivo / Retro calculator click sounds in memory
 * using [AudioAttributes.USAGE_MEDIA] so they work even when system
 * touch sounds are disabled.
 */
object ButtonSoundPlayer {

    private const val SAMPLE_RATE = 44100
    private val executor = Executors.newSingleThreadExecutor()
    private val pcmCache = mutableMapOf<ButtonSoundStyle, ShortArray>()

    fun play(@Suppress("UNUSED_PARAMETER") view: View, style: ButtonSoundStyle) {
        executor.execute {
            try {
                val samples = pcmCache.getOrPut(style) { synthesize(style) }
                val byteCount = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteCount)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.setNotificationMarkerPosition(samples.size)
                track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                    override fun onMarkerReached(t: AudioTrack?) {
                        try {
                            t?.release()
                        } catch (_: Exception) {
                            // ignore
                        }
                    }

                    override fun onPeriodicNotification(t: AudioTrack?) = Unit
                })
                track.play()
            } catch (_: Exception) {
                // Gracefully ignore audio errors on restricted environments
            }
        }
    }

    private fun synthesize(style: ButtonSoundStyle): ShortArray = when (style) {
        // Apple iOS: short, warm, muted wooden tock (~18ms)
        ButtonSoundStyle.APPLE -> render(durationMs = 18) { t ->
            val env = exp(-t * 240.0)
            val body = sin(2.0 * PI * 920.0 * t) * 0.55 +
                sin(2.0 * PI * 410.0 * t) * 0.45
            body * env * 0.55
        }
        // Samsung One UI: bright, crisp glass droplet tap (~22ms)
        ButtonSoundStyle.SAMSUNG -> render(durationMs = 22) { t ->
            val env = exp(-t * 195.0)
            val chime = sin(2.0 * PI * 1480.0 * t) * 0.65 +
                sin(2.0 * PI * 2220.0 * t) * 0.35
            chime * env * 0.50
        }
        // Vivo OriginOS: soft, rounded low-mid pop (~24ms)
        ButtonSoundStyle.VIVO -> render(durationMs = 24) { t ->
            val attack = (t / 0.002).coerceAtMost(1.0)
            val decay = exp(-t * 170.0)
            val pitch = 580.0 + 260.0 * exp(-t * 320.0)
            sin(2.0 * PI * pitch * t) * attack * decay * 0.62
        }
        // Retro LCD Pocket Calculator: clean crisp chirp (~34ms)
        ButtonSoundStyle.RETRO_BEEP -> render(durationMs = 34) { t ->
            val env = (1.0 - (t / 0.034)).coerceIn(0.0, 1.0)
            val wave = sin(2.0 * PI * 1820.0 * t) * 0.78 +
                sin(2.0 * PI * 3640.0 * t) * 0.22
            wave * env * 0.35
        }
    }

    private fun render(durationMs: Int, generator: (Double) -> Double): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val sample = generator(t).coerceIn(-1.0, 1.0)
            (sample * Short.MAX_VALUE).toInt().toShort()
        }
    }
}
