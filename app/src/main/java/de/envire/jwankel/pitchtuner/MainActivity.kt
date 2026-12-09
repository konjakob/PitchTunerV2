package de.envire.jwankel.pitchtuner

import android.Manifest
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.preference.PreferenceManager
import android.util.DisplayMetrics
import android.util.SparseArray
import android.view.WindowManager
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Space
import android.widget.TextView
import androidx.annotation.VisibleForTesting
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import be.tarsos.dsp.AudioDispatcher
import be.tarsos.dsp.pitch.PitchDetectionHandler
import be.tarsos.dsp.pitch.PitchProcessor
import java.text.DecimalFormat
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.pow

class MainActivity : AppCompatActivity() {

    companion object {
        const val PERMISSIONS_REQUEST_RECORD_AUDIO = 1
    }

    private val df = DecimalFormat("###.#")
    private val df1 = DecimalFormat("###")

    private lateinit var drawView: DrawView
    private lateinit var tc: TargetCircle
    private lateinit var cv: CentView
    private lateinit var frequencyText: TextView
    private lateinit var hsv: HorizontalScrollView

    private lateinit var prefs: SharedPreferences
    // Kept as a field: SharedPreferences only holds a weak reference to its listeners.
    private lateinit var listener: SharedPreferences.OnSharedPreferenceChangeListener

    private lateinit var noteNames: Array<String>
    private val noteViews = SparseArray<TextView>()

    private var detecting = false
    private var lastN = -1
    private var screenWidth = 0
    private var screenHeight = 0
    private var relPointer = 0.0

    private var dispatcher: AudioDispatcher? = null
    private var pitchProcessor: PitchProcessor? = null
    private lateinit var detectionHandler: PitchDetectionHandler

    private var iRing1 = 40
    private var iRing2 = 30
    private var iRing3 = 20
    private var iRing4 = 10

    private fun resetNoteColors() {
        for (i in 0 until noteViews.size()) {
            noteViews.valueAt(i).setTextColor(Color.GRAY)
        }
    }

    private fun uiCalc() {
        val displayMetrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        screenHeight = displayMetrics.heightPixels
        screenWidth = displayMetrics.widthPixels

        // integer divisions as in the original Java code
        relPointer = asin((screenWidth / 2) * 0.9 / ((screenHeight * 3 / 4) * 0.8) / 180 * PI) * 180 / PI

        frequencyText.y = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            (screenHeight * 2 / 3).toFloat()
        } else {
            (screenHeight / 2).toFloat()
        }
    }

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSIONS_REQUEST_RECORD_AUDIO) {
            // If the request is cancelled, the result arrays are empty.
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startDetection()
            }
        }
    }

    @Suppress("DEPRECATION") // getFragmentManager() for the android.app.DialogFragment
    fun startDetection() {
        if (detecting) {
            return
        }

        // check if we have the rights to record audio
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.RECORD_AUDIO)) {
                // Explain first; the dialog requests the permission afterwards.
                PermissionDeclarationDialogFragment().show(fragmentManager, "dialog")
            } else {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.RECORD_AUDIO),
                    PERMISSIONS_REQUEST_RECORD_AUDIO
                )
            }
            return
        }

        val (newDispatcher, bufferSize) = openDefaultMicrophone() ?: return

        val processor = PitchProcessor(
            PitchProcessor.PitchEstimationAlgorithm.FFT_YIN,
            SAMPLE_RATE.toFloat(), bufferSize, detectionHandler
        )

        Thread(newDispatcher, "Audio Dispatcher").start()
        newDispatcher.addAudioProcessor(processor)

        dispatcher = newDispatcher
        pitchProcessor = processor
        detecting = true
    }

    fun stopDetection() {
        if (!detecting) {
            return
        }
        dispatcher?.let { d ->
            pitchProcessor?.let { d.removeAudioProcessor(it) }
            d.stop()
        }
        detecting = false
    }

    private fun generateNoteBar() {
        val ll = findViewById<LinearLayout>(R.id.linNotes)

        noteViews.clear()
        ll.removeAllViews()

        val spaceBefore = Space(this)
        ll.addView(spaceBefore)
        for (i in 0 until 12) {
            val t = TextView(this).apply {
                text = "  ${noteNames[i]}  "
                textSize = 30f
                setTextColor(Color.WHITE)
            }
            ll.addView(t)
            noteViews.put(i, t)
        }
        val spaceAfter = Space(this)
        ll.addView(spaceAfter)

        // add the space before and after the first and last note
        spaceBefore.layoutParams.width = screenWidth / 2
        spaceAfter.layoutParams.width = screenWidth / 2
    }

    private fun loadNoteNames(p: SharedPreferences): Array<String> {
        val arrayRes = when (p.getString("prefNoteSystem", "0")) {
            "1" -> R.array.notes_de_flat
            "2" -> R.array.notes_fr_sharp
            "3" -> R.array.notes_fr_flat
            else -> R.array.notes_de_sharp
        }
        return resources.getStringArray(arrayRes)
    }

    private fun readRefNote(p: SharedPreferences): Double =
        p.getString("prefRefNote", null)?.toDoubleOrNull() ?: SoundNote.f0

    @Suppress("DEPRECATION") // android.preference.PreferenceManager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        drawView = findViewById(R.id.myDrawView1)
        tc = findViewById(R.id.viewTarget)
        frequencyText = findViewById(R.id.textView1)
        hsv = findViewById(R.id.scroll1)
        cv = findViewById(R.id.myCentBackground)

        prefs = PreferenceManager.getDefaultSharedPreferences(this)

        noteNames = loadNoteNames(prefs)
        SoundNote.f0 = readRefNote(prefs)

        iRing1 = prefs.getInt("prefRing1", 40)
        iRing2 = prefs.getInt("prefRing2", 30)
        iRing3 = prefs.getInt("prefRing3", 20)
        iRing4 = prefs.getInt("prefRing4", 10)

        uiCalc()

        hsv.isSmoothScrollingEnabled = true
        hsv.isHorizontalScrollBarEnabled = false

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        generateNoteBar()

        detecting = false
        val handler = Handler(Looper.getMainLooper()) { message ->
            (message.obj as? SoundNote)?.let { onSoundNote(it) }
            true
        }
        detectionHandler = SoundDetectionHandler(handler)

        listener = SharedPreferences.OnSharedPreferenceChangeListener { p, key ->
            onPreferenceChanged(p, key)
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)

        findViewById<ImageView>(R.id.ivSettings).setOnClickListener {
            startActivity(Intent(this, UserSettingActivity::class.java))
        }
    }

    private fun onSoundNote(sn: SoundNote) {
        if (sn.pitchInHz < 1) {
            return
        }

        // the cents are -50 to +50, map them to the pointer angle
        val cents = sn.cents
        val radPos = cents / 50 * (relPointer * 180 / PI)
        drawView.animate().rotation(radPos.toFloat()).setDuration(300).start()
        resetNoteColors()

        val absCents = abs(cents)
        tc.drawRings(
            when {
                absCents > iRing1 -> 1
                absCents > iRing2 -> 2
                absCents > iRing3 -> 3
                absCents > iRing4 -> 4
                else -> 5
            }
        )

        val t: TextView? = noteViews.get(sn.norm)
        if (t != null) {
            t.setTextColor(Color.WHITE)
            hsv.scrollTo(t.left + t.width / 2 - screenWidth / 2, t.top)
        }

        frequencyText.text = "${df.format(sn.pitchInHz.toDouble())} Hz"

        // check if the note changed
        if (lastN != sn.n) {
            val n = sn.n
            // update frequencies on the centview
            val f1Tmp = SoundNote.a.pow(n - 1) * SoundNote.f0   // previous semitone
            val f3 = SoundNote.a.pow(n) * SoundNote.f0          // current semitone

            val f1 = centsToRatio(50.0) * f1Tmp
            val f2 = centsToRatio(75.0) * f1Tmp
            val f4 = centsToRatio(25.0) * f3
            val f5 = centsToRatio(50.0) * f3

            lastN = n
            cv.setText(df1.format(f1), df1.format(f2), df1.format(f3), df1.format(f4), df1.format(f5))
        }
    }

    /** Shows a fixed pitch as if it had been detected. Used by the screenshot tests (fastlane screengrab). */
    @VisibleForTesting
    internal fun showNoteForScreenshot(pitchInHz: Float) {
        onSoundNote(SoundNote(pitchInHz))
    }

    private fun centsToRatio(cents: Double): Double = 2.0.pow(cents / 1200.0)

    private fun onPreferenceChanged(p: SharedPreferences, key: String?) {
        when (key) {
            "prefNoteSystem" -> {
                noteNames = loadNoteNames(p)
                generateNoteBar()
            }
            "prefRing1" -> iRing1 = p.getInt(key, iRing1)
            "prefRing2" -> iRing2 = p.getInt(key, iRing2)
            "prefRing3" -> iRing3 = p.getInt(key, iRing3)
            "prefRing4" -> iRing4 = p.getInt(key, iRing4)
            "prefRefNote" -> SoundNote.f0 = readRefNote(p)
        }
    }

    // onResume always follows onStart and onPause always precedes onStop,
    // so starting/stopping here covers both former call sites.
    override fun onResume() {
        super.onResume()
        startDetection()
    }

    override fun onPause() {
        super.onPause()
        stopDetection()
    }

    override fun onDestroy() {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
        super.onDestroy()
    }
}
