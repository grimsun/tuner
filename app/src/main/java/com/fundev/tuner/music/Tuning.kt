package com.fundev.tuner.music

class Tuning(val notes: List<Note>, val name: String, val instrument: Instrument) {
    companion object {
        private val STANDARD = Tuning(listOf(
            Note(Note.Name.E, 2),
            Note(Note.Name.A, 2),
            Note(Note.Name.D, 3),
            Note(Note.Name.G, 3),
            Note(Note.Name.B, 3),
            Note(Note.Name.E, 4)),
            "Standard",
            Instrument.GUITAR_6)

        private val D_STANDARD = Tuning(listOf(
            Note(Note.Name.D, 2),
            Note(Note.Name.G, 2),
            Note(Note.Name.C, 3),
            Note(Note.Name.F, 3),
            Note(Note.Name.A, 3),
            Note(Note.Name.D, 4)),
            "D Standard",
            Instrument.GUITAR_6)

        private val DROP_C = Tuning(listOf(
            Note(Note.Name.C, 2),
            Note(Note.Name.G, 2),
            Note(Note.Name.C, 3),
            Note(Note.Name.F, 3),
            Note(Note.Name.A, 3),
            Note(Note.Name.D, 4)),
            "Drop C",
            Instrument.GUITAR_6)

        private val DROP_D = Tuning(listOf(
            Note(Note.Name.D, 2),
            Note(Note.Name.A, 2),
            Note(Note.Name.D, 3),
            Note(Note.Name.G, 3),
            Note(Note.Name.B, 3),
            Note(Note.Name.E, 4)),
            "Drop D",
            Instrument.GUITAR_6)

        // Half step down; notes are displayed with sharps (D# G# C# F# A# D#).
        private val EB_STANDARD = Tuning(listOf(
            Note(Note.Name.Ds, 2),
            Note(Note.Name.Gs, 2),
            Note(Note.Name.Cs, 3),
            Note(Note.Name.Fs, 3),
            Note(Note.Name.As, 3),
            Note(Note.Name.Ds, 4)),
            "Eb Standard",
            Instrument.GUITAR_6)

        private val OPEN_G = Tuning(listOf(
            Note(Note.Name.D, 2),
            Note(Note.Name.G, 2),
            Note(Note.Name.D, 3),
            Note(Note.Name.G, 3),
            Note(Note.Name.B, 3),
            Note(Note.Name.D, 4)),
            "Open G",
            Instrument.GUITAR_6)

        private val DADGAD = Tuning(listOf(
            Note(Note.Name.D, 2),
            Note(Note.Name.A, 2),
            Note(Note.Name.D, 3),
            Note(Note.Name.G, 3),
            Note(Note.Name.A, 3),
            Note(Note.Name.D, 4)),
            "DADGAD",
            Instrument.GUITAR_6)

        val DEFAULT = STANDARD

        val ALL_TUNINGS = listOf(STANDARD, DROP_D, EB_STANDARD, D_STANDARD, DROP_C, OPEN_G, DADGAD)
            .associateBy { it.name }

        fun fromName(name: String?): Tuning = ALL_TUNINGS[name] ?: DEFAULT
    }

    fun validFrequency(frequency: Double): Boolean = notes.any { it.validFrequency(frequency) }
}
