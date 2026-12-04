package de.envire.jwankel.pitchtuner

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.util.DisplayMetrics
import android.view.View
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin

/** Draws the scale ticks of the tuner dial. */
class BackgroundView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val paint = Paint().apply {
        color = Color.WHITE
        textSize = 20f
        isAntiAlias = true
    }

    private var x0 = 0f
    private var y0 = 0f
    private var r = 0f
    // Only used by the (commented-out) number labels of the original code.
    private var dMax = 100f

    init {
        calcScreenConfig()
    }

    fun calcScreenConfig() {
        val displayMetrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        (context as Activity).windowManager.defaultDisplay.getMetrics(displayMetrics)
        val screenHeight = displayMetrics.heightPixels
        val screenWidth = displayMetrics.widthPixels

        // integer divisions as in the original Java code
        x0 = (screenWidth / 2).toFloat()
        y0 = (screenHeight * 3 / 4).toFloat()

        if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            y0 = (screenHeight * 7 / 8).toFloat()
        }

        r = ((screenHeight * 3 / 4) * 0.8).toFloat()
    }

    fun updateMaximum(fMax: Float) {
        dMax = fMax
        invalidate()
    }

    fun changeVal(r: Float) {
        dMax = r
    }

    override fun onDraw(canvas: Canvas) {
        val segmentsDetail = SEGMENTS * 2

        val dRadCircle = 2 * asin(x0 * 0.9 / r / 180 * PI) * 180 / PI
        val dRadStart = PI / 2 - dRadCircle / 2

        for (i in 0..segmentsDetail) {
            val angle = i.toDouble() / segmentsDetail * dRadCircle + dRadStart

            // outer and inner end of the tick
            val x = r * cos(angle) + x0
            val y = -r * sin(angle) + y0
            val xs = r * 0.95 * cos(angle) + x0
            val ys = -r * 0.95 * sin(angle) + y0

            canvas.drawLine(x.toFloat(), y.toFloat(), xs.toFloat(), ys.toFloat(), paint)
        }
    }

    private companion object {
        const val SEGMENTS = 6
    }
}
