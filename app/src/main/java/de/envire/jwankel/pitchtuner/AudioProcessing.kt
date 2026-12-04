package de.envire.jwankel.pitchtuner

import android.app.Activity
import android.app.Fragment
import android.content.Context
import android.os.Bundle
import android.util.Log
import be.tarsos.dsp.AudioDispatcher
import be.tarsos.dsp.pitch.PitchDetectionHandler
import be.tarsos.dsp.pitch.PitchProcessor

/**
 * Retained headless fragment that runs the pitch detection.
 * NOTE: currently not used – MainActivity only references it in commented-out code.
 */
@Suppress("DEPRECATION") // android.app.Fragment is deprecated
class AudioProcessing : Fragment() {

    interface TaskCallbacks {
        fun doSoundCalculation(pitchInHz: Float)
    }

    // Written on the UI thread, read on the audio thread.
    @Volatile private var ready = false
    @Volatile private var quitting = false

    private var dispatcher: AudioDispatcher? = null
    private var callbacks: TaskCallbacks? = null
    private var hostActivity: Activity? = null
    private var thread: Thread? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is Activity) {
            hostActivity = context
            callbacks = context as TaskCallbacks
        }
    }

    override fun onAttach(activity: Activity) {
        super.onAttach(activity)
        hostActivity = activity
        callbacks = activity as TaskCallbacks
    }

    private fun doSoundCalculation(pitchInHz: Float) {
        callbacks?.doSoundCalculation(pitchInHz)
    }

    /**
     * Fragment initialization. We say we want to be retained and start our thread.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Tell the framework to try to keep this fragment around during a configuration change.
        retainInstance = true

        val pdh = PitchDetectionHandler { result, _ ->
            val pitchInHz = result.pitch
            Log.d(TAG, "PitchDetectionHandler reached")

            if (ready) {
                hostActivity?.runOnUiThread {
                    Log.d(TAG, "run: received pitch: $pitchInHz")
                    if (pitchInHz > 1) {
                        doSoundCalculation(pitchInHz)
                    }
                }
            }
        }

        val mic = openDefaultMicrophone()
        if (mic != null) {
            val (newDispatcher, bufferSize) = mic
            dispatcher = newDispatcher
            newDispatcher.addAudioProcessor(
                PitchProcessor(
                    PitchProcessor.PitchEstimationAlgorithm.FFT_YIN,
                    SAMPLE_RATE.toFloat(), bufferSize, pdh
                )
            )
            thread = Thread(newDispatcher, "Audio Dispatcher").apply { start() }
            Log.d(TAG, "onCreate: audio dispatcher started")
        } else {
            Log.d(TAG, "could not open the microphone")
        }
    }

    /**
     * Called when the Fragment's Activity is ready to go, both after the initial
     * fragment creation and after the fragment is re-attached to a new activity.
     */
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        // We are ready for our thread to go.
        if (thread != null) {
            ready = true
        }
    }

    /**
     * Called when the fragment is going away. NOT called when the fragment
     * is being propagated between activity instances.
     */
    override fun onDestroy() {
        if (thread != null) {
            ready = false
            quitting = true
        }
        super.onDestroy()
    }

    /**
     * Called right before the fragment is detached from its current activity instance.
     * Make sure the audio thread will not touch any activity state afterwards.
     */
    override fun onDetach() {
        if (thread != null) {
            dispatcher?.stop()
            ready = false
        }
        super.onDetach()
        callbacks = null
        hostActivity = null
    }

    private companion object {
        const val TAG = "AudioProcessing"
    }
}
