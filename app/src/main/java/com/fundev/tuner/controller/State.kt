package com.fundev.tuner.controller

import com.fundev.tuner.music.InString
import com.fundev.tuner.music.Tuning

class State(val tuning: Tuning) {
    val strings: List<InString> = tuning.notes.mapIndexed { ind, note -> InString(ind, note) }
    // Automatically start tuning with a first string.
    var currentString: InString = strings[0]
    // Last detected frequency in Hz, or null if nothing was detected yet.
    var frequency: Double? = null
}
