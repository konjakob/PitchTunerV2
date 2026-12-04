package de.envire.jwankel.pitchtuner

import android.media.AudioFormat
import android.media.AudioRecord
import be.tarsos.dsp.AudioDispatcher
import be.tarsos.dsp.io.android.AudioDispatcherFactory

/** Sample rate used for pitch detection. */
internal const val SAMPLE_RATE = 22050

/**
 * Opens the default microphone.
 *
 * Tries the device's minimum buffer size first (fallback 7680), then 1024, 2048, … 32768 –
 * the same order as the former recursive connectMic() in MainActivity / AudioProcessing.
 *
 * @return the dispatcher together with the buffer size that worked, or null if none did.
 */
internal fun openDefaultMicrophone(): Pair<AudioDispatcher, Int>? {
    var preferred = AudioRecord.getMinBufferSize(
        SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
    )
    if (preferred < 1) {
        preferred = 7680
    }

    val candidates = listOf(preferred) + List(6) { 1024 shl it }
    for (bufferSize in candidates) {
        try {
            return AudioDispatcherFactory.fromDefaultMicrophone(SAMPLE_RATE, bufferSize, 0) to bufferSize
        } catch (e: IllegalArgumentException) {
            // try the next buffer size
        }
    }
    return null
}
