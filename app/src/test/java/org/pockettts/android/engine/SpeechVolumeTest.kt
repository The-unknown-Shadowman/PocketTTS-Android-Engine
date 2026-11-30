package org.pockettts.android.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechVolumeTest {
    @Test fun normalVolumePreservesTheExistingPcmConversion() {
        for (sample in listOf(-1.5f, -0.5f, 0f, 0.125f, 0.8f, 1.5f)) {
            assertEquals((sample.coerceIn(-1f, 1f) * 32767f).toInt().toShort(),
                SpeechVolume.pcm16(sample, 1f))
        }
    }

    @Test fun boostRaisesQuietSpeechAndLimitsPeaks() {
        assertEquals(2 * SpeechVolume.pcm16(0.125f, 1f) + 1, SpeechVolume.pcm16(0.125f, 2f).toInt())
        val peak = SpeechVolume.pcm16(0.9f, 2f).toInt()
        assertTrue(peak > SpeechVolume.pcm16(0.7f, 2f) && peak < Short.MAX_VALUE)
        assertEquals(-peak, SpeechVolume.pcm16(-0.9f, 2f).toInt())
        assertEquals(0, SpeechVolume.pcm16(Float.NaN, 2f).toInt())
    }
}
