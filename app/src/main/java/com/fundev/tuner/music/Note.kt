package com.fundev.tuner.music

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow

class Note(val name: Name, private val octave: Int) {
    enum class Name(val value: String) {
        C("C"),
        Cs("C#"),
        D("D"),
        Ds("D#"),
        E("E"),
        F("F"),
        Fs("F#"),
        G("G"),
        Gs("G#"),
        A("A"),
        As("A#"),
        B("B"),
    }

    companion object {
        const val CONCERT_PITCH = 440.0 // frequency of A4
        const val IN_TUNE_DELTA = 5.0 // in cents
        const val RECOGNIZABLE_DELTA = 100.0 // in cents
        private const val A4_POSITION = 9 + 12 * 4
    }

    private val position = name.ordinal + 12 * octave

    // frequency in hertz
    fun getFrequency(): Double = 2.0.pow((position - A4_POSITION) / 12.0) * CONCERT_PITCH

    // Deviation of the given frequency from this note, in cents (positive means sharp).
    fun centsFrom(frequency: Double): Double = 1200 * ln(frequency / getFrequency()) / ln(2.0)

    fun inTune(frequency: Double): Boolean = abs(centsFrom(frequency)) < IN_TUNE_DELTA

    fun validFrequency(frequency: Double): Boolean = abs(centsFrom(frequency)) < RECOGNIZABLE_DELTA
}
