package org.pockettts.android.engine

import android.content.Context
import kotlin.math.abs

internal object SpeechVolume {
    const val NORMAL = 100
    const val MAX = 200
    private const val PREFS = "pockettts_audio"
    private const val KEY = "speech_volume_percent"

    fun percent(context: Context): Int = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getInt(KEY, NORMAL).coerceIn(NORMAL, MAX)

    fun setPercent(context: Context, percent: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt(KEY, percent.coerceIn(NORMAL, MAX)).apply()
    }

    fun pcm16(sample: Float, gain: Float): Short {
        if (!sample.isFinite()) return 0
        val amplified = sample * gain
        val magnitude = abs(amplified)
        // Keep ordinary samples linear and compress peaks smoothly at raised gain.
        // The soft knee approaches full scale without flattening consecutive peaks.
        val limited = if (gain <= 1f || magnitude <= 0.8f) {
            amplified.coerceIn(-1f, 1f)
        } else {
            val excess = magnitude - 0.8f
            val peak = 1f - 0.04f / (0.2f + excess)
            if (amplified < 0f) -peak else peak
        }
        return (limited * 32767f).toInt().toShort()
    }
}
