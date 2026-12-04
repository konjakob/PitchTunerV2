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

class TargetCircle(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val ringPaint = Paint().apply {
        color = Color.WHITE
        strokeWidth = 1f
        style = Paint.Style.STROKE
        isAntiAlias = true
    }

    private val fillPaint = Paint().apply {
        color = Color.GREEN
        strokeWidth = 1f
        style = Paint.Style.FILL_AND_STROKE
        isAntiAlias = true
    }

    private var x0 = 0f
    private var y0 = 0f
    private var r = 0f

    private var rings = 0

    init {
        calcScreenConfig()
    }

    fun calcScreenConfig() {
        val displayMetrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        (context as Activity).windowManager.defaultDisplay.getMetrics(displayMetrics)
        val height = displayMetrics.heightPixels
        val width = displayMetrics.widthPixels

        // integer division as in the original Java code
        r = (width / 10).toFloat()
        x0 = (width / 2).toFloat()
        y0 = (height / 3).toFloat()

        if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            r = (height / 10).toFloat()
            y0 = (height / 2).toFloat()
        }
    }

    override fun onDraw(canvas: Canvas) {
        for (i in 0 until rings) {
            canvas.drawCircle(x0, y0, r - i * 10, ringPaint)
        }

        if (rings == 5) {
            canvas.drawCircle(x0, y0, r - 4 * 10, fillPaint)
        }
    }

    fun drawRings(k: Int) {
        rings = k
        invalidate()
    }
}
