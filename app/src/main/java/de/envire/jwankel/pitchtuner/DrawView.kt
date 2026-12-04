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

class DrawView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val outlinePaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeWidth = 3.5f
        color = Color.WHITE
    }

    private val pointerPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeWidth = 3f
        color = Color.RED
    }

    // Pointer tip. Not called x/y: those would clash with View.getX()/getY().
    private var tipX = 0f
    private var tipY = 0f
    private var x0 = 0f
    private var y0 = 0f
    private var r = 1f

    init {
        calcScreenConfig()
        calcPos(0.0)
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

        if (resources.configuration.orientation != Configuration.ORIENTATION_PORTRAIT) {
            y0 = (screenHeight * 7 / 8).toFloat()
        }

        r = ((screenHeight * 3 / 4) * 0.8).toFloat()

        pivotX = x0
        pivotY = y0
    }

    // k is given in deg
    private fun calcPos(k: Double) {
        val dRadCircle = (2 * asin(x0 * 0.9 / r / 180 * PI) * 180 / PI).toFloat()
        val dRadStart = (PI / 2 - dRadCircle / 2).toFloat()

        if (!k.isNaN()) {
            tipX = -r * cos((k + 1) / 2 * dRadCircle + dRadStart).toFloat() + x0
            tipY = -r * sin((k + 1) / 2 * dRadCircle + dRadStart).toFloat() + y0
        }
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawLine(x0, y0, tipX, tipY, outlinePaint)
        canvas.drawLine(x0, y0, tipX, tipY, pointerPaint)
    }

    fun changeVal(k: Double) {
        calcPos(k)
        invalidate()
    }
}
