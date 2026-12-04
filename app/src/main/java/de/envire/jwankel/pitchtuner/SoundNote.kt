package de.envire.jwankel.pitchtuner

import kotlin.math.ln
import kotlin.math.log2
import kotlin.math.pow

class SoundNote(val pitchInHz: Float) {

    companion object {
        /** Reference pitch (A4). Mutable, so Java code can still do `SoundNote.f0 = 442`. */
        @JvmField
        var f0: Double = 440.0

        /** Frequency ratio of one semitone (12th root of 2). */
        @JvmField
        val a: Double = 2.0.pow(1.0 / 12.0)
    }

    /** Semitones relative to f0 (A4 = 0). */
    // Math.round instead of roundToInt(): for an undetected pitch (-1 Hz) the value is NaN;
    // Math.round(NaN) returns 0 like before, roundToInt() would throw.
    val n: Int = Math.round(ln(pitchInHz / f0) / ln(a)).toInt()

    /** Frequency of the nearest note we are aiming for. */
    val currentRefNote: Double = f0 * a.pow(n)

    /** Deviation from currentRefNote in cents. */
    val cents: Double = 1200 * log2(pitchInHz / currentRefNote)

    /** Index of the note name, 0..11 (0 = C). */
    val norm: Int = (n + 9).mod(12)
}
