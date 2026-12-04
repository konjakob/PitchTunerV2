package de.envire.jwankel.pitchtuner

import android.os.Handler
import android.os.Message
import be.tarsos.dsp.AudioEvent
import be.tarsos.dsp.pitch.PitchDetectionHandler
import be.tarsos.dsp.pitch.PitchDetectionResult

class SoundDetectionHandler(private val handler: Handler) : PitchDetectionHandler {

    override fun handlePitch(pitchDetectionResult: PitchDetectionResult, audioEvent: AudioEvent) {
        val pitchInHz = pitchDetectionResult.pitch
        val message = Message.obtain().apply { obj = SoundNote(pitchInHz) }
        handler.sendMessage(message)
    }
}
