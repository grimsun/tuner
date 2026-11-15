package com.fundev.tuner.controller

import com.fundev.tuner.music.InString
import com.fundev.tuner.music.Note
import com.fundev.tuner.music.Tuning

class StateManager {

    fun interface Listener {
        fun onStateChange(state: State)
    }

    lateinit var state: State
        private set
    var listener: Listener? = null

    fun updateMeasuredFrequency(frequency: Double) {
        // Ignore sounds that are not close to any string of the current tuning.
        if (!state.tuning.validFrequency(frequency)) return

        state.frequency = frequency
        val string = state.currentString
        when {
            string.note.inTune(frequency) -> string.state = InString.State.IN_TUNE
            string.state == InString.State.IN_TUNE -> string.state = InString.State.OUT_OF_TUNE
        }
        listener?.onStateChange(state)
    }

    fun selectString(ind: Int) {
        state.currentString = state.strings[ind]
        state.frequency = null
        listener?.onStateChange(state)
    }

    fun changeTuning(t: Tuning) {
        if (!::state.isInitialized || state.tuning != t) {
            state = State(t)
            listener?.onStateChange(state)
        }
    }

    fun resetState() {
        state = State(state.tuning)
        listener?.onStateChange(state)
    }
}
