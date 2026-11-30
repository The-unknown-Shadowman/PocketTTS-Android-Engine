package org.pockettts.android.engine

import android.content.Context
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

internal class SpeechVolumeSlider(context: Context) : LinearLayout(context) {
    private val label = TextView(context).apply { setTextColor(context.getColor(R.color.pocket_muted)) }
    private val slider = SeekBar(context).apply {
        max = (SpeechVolume.MAX - SpeechVolume.NORMAL) / STEP
    }

    init {
        orientation = VERTICAL
        addView(label, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        addView(slider, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        refresh()
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(view: SeekBar, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                val percent = SpeechVolume.NORMAL + progress * STEP
                SpeechVolume.setPercent(context, percent)
                updateLabel(percent)
            }

            override fun onStartTrackingTouch(view: SeekBar) = Unit
            override fun onStopTrackingTouch(view: SeekBar) = Unit
        })
    }

    fun refresh() {
        val percent = SpeechVolume.percent(context)
        slider.progress = (percent - SpeechVolume.NORMAL) / STEP
        updateLabel(percent)
    }

    private fun updateLabel(percent: Int) {
        label.text = context.getString(R.string.speech_volume_value, percent)
        slider.contentDescription = label.text
    }

    private companion object {
        const val STEP = 10
    }
}
