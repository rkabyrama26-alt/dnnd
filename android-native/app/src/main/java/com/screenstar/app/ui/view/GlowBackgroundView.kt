package com.screenstar.app.ui.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import com.screenstar.app.util.ThemeManager
import com.screenstar.app.util.ThemePalette

class GlowBackgroundView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var palette: ThemePalette = ThemeManager.DEFAULT
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun setThemePalette(newPalette: ThemePalette) {
        palette = newPalette
        rebuildShaders()
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        rebuildShaders()
    }

    private fun rebuildShaders() {
        if (width <= 0 || height <= 0) return
        val w = width.toFloat()
        val h = height.toFloat()

        glowPaint.shader = RadialGradient(
            w * 0.5f,
            h * 0.42f,
            (maxOf(w, h) * 0.55f).coerceAtLeast(1f),
            intArrayOf(ThemeManager.alphaAccent1(palette, 41), Color.TRANSPARENT),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )

        linePaint.shader = RadialGradient(
            w * 0.5f,
            h * 0.45f,
            (maxOf(w, h) * 0.55f).coerceAtLeast(1f),
            intArrayOf(ThemeManager.alphaAccent1(palette, 13), Color.TRANSPARENT),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        linePaint.strokeWidth = resources.displayMetrics.density
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.parseColor("#050507"))
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glowPaint)

        val stepPx = 35f * resources.displayMetrics.density
        var x = stepPx
        while (x < width) {
            canvas.drawLine(x, 0f, x, height.toFloat(), linePaint)
            x += stepPx
        }
    }
}
