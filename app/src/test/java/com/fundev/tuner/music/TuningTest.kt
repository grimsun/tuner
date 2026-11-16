package com.fundev.tuner.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TuningTest {
    private val a4 = Note(Note.Name.A, 4)

    @Test
    fun centsFromIsZeroAtExactPitch() {
        assertEquals(0.0, a4.centsFrom(440.0), 1e-9)
    }

    @Test
    fun centsFromOneSemitoneIsHundredCents() {
        assertEquals(100.0, a4.centsFrom(466.16), 0.1)
        assertEquals(-100.0, a4.centsFrom(415.30), 0.1)
    }

    @Test
    fun inTuneWithinFiveCents() {
        assertTrue(a4.inTune(441.0)) // ~3.9 cents sharp
        assertFalse(a4.inTune(443.0)) // ~11.8 cents sharp
    }

    @Test
    fun fromNameFallsBackToDefault() {
        assertEquals(Tuning.DEFAULT, Tuning.fromName(null))
        assertEquals(Tuning.DEFAULT, Tuning.fromName("unknown"))
        assertEquals("Drop C", Tuning.fromName("Drop C").name)
    }

    @Test
    fun standardTuningRecognizesLowE() {
        val standard = Tuning.fromName("Standard")
        assertTrue(standard.validFrequency(82.41))
        assertFalse(standard.validFrequency(1000.0))
    }
}
