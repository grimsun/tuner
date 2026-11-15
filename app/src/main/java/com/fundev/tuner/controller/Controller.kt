package com.fundev.tuner.controller

import android.content.Context
import androidx.preference.PreferenceManager
import com.fundev.tuner.Constants.TUNING_PREFERENCE_KEY
import com.fundev.tuner.audio.IAudioEngine
import com.fundev.tuner.music.Tuning

class Controller(private val audioEngine: IAudioEngine, private val stateManager: StateManager) {

    private var recording = false

    init {
        audioEngine.callback = IAudioEngine.Callback { stateManager.updateMeasuredFrequency(it) }
    }

    fun start(listener: StateManager.Listener, context: Context, recordAudio: Boolean) {
        stateManager.changeTuning(getTuning(context))
        stateManager.listener = listener
        listener.onStateChange(stateManager.state)
        if (recordAudio && !recording) {
            audioEngine.start()
            recording = true
        }
    }

    fun stop() {
        if (recording) {
            audioEngine.halt()
            recording = false
        }
        stateManager.listener = null
    }

    fun reset() {
        stateManager.resetState()
    }

    fun selectString(ind: Int) {
        stateManager.selectString(ind)
    }

    private fun getTuning(context: Context): Tuning {
        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)
        val tuningName = sharedPreferences.getString(TUNING_PREFERENCE_KEY, null)
        return Tuning.fromName(tuningName)
    }
}
