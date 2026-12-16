package com.screenstar.app.ui.view

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.SweepGradient
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import com.screenstar.app.util.ThemeManager
import com.screenstar.app.util.ThemePalette

class GradientSpinnerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var palette = ThemeManager.DEFAULT
    private var angle = 0f
    private val rect = RectF()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val animator = ValueAnimator.ofFloat(0f, 360f).apply {
        duration = 850L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            angle = it.animatedValue as Float
            invalidate()
        }
    }

    fun setThemePalette(newPalette: ThemePalette) {
        palette = newPalette
        rebuildShader()
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val stroke = 5f * resources.displayMetrics.density
        paint.strokeWidth = stroke
        val pad = stroke / 2f + 2f
        rect.set(pad, pad, w - pad, h - pad)
        rebuildShader()
    }

    private fun rebuildShader() {
        if (width <= 0 || height <= 0) return
        paint.shader = SweepGradient(
            width / 2f,
            height / 2f,
            intArrayOf(Color.TRANSPARENT, palette.accent1, palette.accent2, Color.TRANSPARENT),
            floatArrayOf(0f, 0.28f, 0.58f, 0.85f)
        )
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        if (visibility == VISIBLE) {
            if (!animator.isStarted) animator.start()
        } else {
            animator.cancel()
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        animator.cancel()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.save()
        canvas.rotate(angle, width / 2f, height / 2f)
        canvas.drawArc(rect, 0f, 360f, false, paint)
        canvas.restore()
    }
}
