package de.envire.jwankel.pitchtuner

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.util.DisplayMetrics
import android.view.View
import kotlin.math.PI
import kotlin.math.asin

class CentView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val arc1 = Path()
    private val arc2 = Path()
    private val arc3 = Path()
    private val arc4 = Path()
    private val arc5 = Path()

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL_AND_STROKE
        color = Color.WHITE
        textSize = 16f
    }

    private var s1 = ""
    private var s2 = ""
    private var s3 = ""
    private var s4 = ""
    private var s5 = ""

    private var x0 = 0f
    private var y0 = 0f
    private var r = 0f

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

        val dRadCircle = 2 * asin(x0 * 0.9 / r / 180 * PI) * 180 / PI

        val oval = RectF(x0 - r, y0 - r, x0 + r, y0 + r)

        arc1.reset()
        arc2.reset()
        arc3.reset()
        arc4.reset()
        arc5.reset()

        arc1.addArc(oval, (270 - (dRadCircle / 2) * 180 / PI).toFloat(), 200f)
        arc2.addArc(oval, (250 - (dRadCircle / 4) * 180 / PI).toFloat(), 40f)
        arc3.addArc(oval, 250f, 40f)
        arc4.addArc(oval, (250 + (dRadCircle / 4) * 180 / PI).toFloat(), 40f)
        arc5.addArc(oval, (230 + (dRadCircle / 2) * 180 / PI).toFloat(), 40f)
    }

    fun setText(s1: String, s2: String, s3: String, s4: String, s5: String) {
        this.s1 = s1
        this.s2 = s2
        this.s3 = s3
        this.s4 = s4
        this.s5 = s5
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawTextOnPath(s1, arc1, 0f, -10f, textPaint)

        textPaint.textAlign = Paint.Align.CENTER
        canvas.drawTextOnPath(s2, arc2, 0f, -10f, textPaint)
        canvas.drawTextOnPath(s3, arc3, 0f, -10f, textPaint)
        canvas.drawTextOnPath(s4, arc4, 0f, -10f, textPaint)

        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawTextOnPath(s5, arc5, 0f, -10f, textPaint)
    }
}
