package com.screenstar.app.ui.view

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator

class ThemeCircleView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var colorStart = Color.parseColor("#FF3B3B")
    private var colorEnd = Color.parseColor("#FF9A3D")
    private var active = false
    private var ringAngle = 0f

    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glossPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val ringAnimator = ValueAnimator.ofFloat(0f, 360f).apply {
        duration = 12000L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            ringAngle = it.animatedValue as Float
            if (active) invalidate()
        }
    }

    fun configure(startHex: String, endHex: String, isActive: Boolean) {
        colorStart = Color.parseColor(startHex)
        colorEnd = Color.parseColor(endHex)
        active = isActive
        if (active && !ringAnimator.isStarted) {
            ringAnimator.start()
        } else if (!active && ringAnimator.isRunning) {
            ringAnimator.cancel()
        }
        rebuildPaints()
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        rebuildPaints()
    }

    private fun rebuildPaints() {
        if (width <= 0 || height <= 0) return
        val cx = width / 2f
        val cy = height / 2f
        val r = 27f * resources.displayMetrics.density

        circlePaint.shader = LinearGradient(
            cx - r, cy - r, cx + r, cy + r,
            colorStart, colorEnd, Shader.TileMode.CLAMP
        )

        glossPaint.shader = RadialGradient(
            cx - r * 0.35f, cy - r * 0.45f, r * 0.6f,
            intArrayOf(Color.argb(190, 255, 255, 255), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )

        ringPaint.color = Color.argb(140, Color.red(colorStart), Color.green(colorStart), Color.blue(colorStart))
        ringPaint.strokeWidth = 2f * resources.displayMetrics.density
        val dash = 5f * resources.displayMetrics.density
        ringPaint.pathEffect = DashPathEffect(floatArrayOf(dash, dash), 0f)

        checkPaint.textSize = 24f * resources.displayMetrics.scaledDensity
        checkPaint.setShadowLayer(6f, 0f, 2f, Color.argb(166, 0, 0, 0))
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        ringAnimator.cancel()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val r = 27f * resources.displayMetrics.density * (if (active) 1.05f else 1f)

        if (active) {
            canvas.save()
            canvas.rotate(ringAngle, cx, cy)
            canvas.drawCircle(cx, cy, 32f * resources.displayMetrics.density, ringPaint)
            canvas.restore()
        }

        canvas.drawCircle(cx, cy, r, circlePaint)
        canvas.drawCircle(cx, cy, r, glossPaint)

        if (active) {
            val fm = checkPaint.fontMetrics
            val textY = cy - (fm.ascent + fm.descent) / 2f
            canvas.drawText("✓", cx, textY, checkPaint)
        }
    }
}
