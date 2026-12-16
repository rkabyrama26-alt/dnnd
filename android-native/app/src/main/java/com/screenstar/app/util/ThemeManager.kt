package com.screenstar.app.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Shader
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat

data class ThemePalette(
    val id: String,
    val accent1: Int,
    val accent2: Int,
    val accent1RgbTriple: Triple<Int, Int, Int>
)

object ThemeManager {

    val DEFAULT = ThemePalette("default", Color.parseColor("#FF3B3B"), Color.parseColor("#FF9A3D"), Triple(255, 59, 59))
    val GREEN = ThemePalette("green", Color.parseColor("#00C853"), Color.parseColor("#69F0AE"), Triple(0, 200, 83))
    val GOLD = ThemePalette("gold", Color.parseColor("#FFD700"), Color.parseColor("#FFB300"), Triple(255, 215, 0))

    fun paletteFor(themeId: String): ThemePalette = when (themeId) {
        "green" -> GREEN
        "gold" -> GOLD
        else -> DEFAULT
    }

    fun alphaAccent1(palette: ThemePalette, alpha: Int): Int {
        val (r, g, b) = palette.accent1RgbTriple
        return Color.argb(alpha, r, g, b)
    }

    fun alphaAccent2(palette: ThemePalette, alpha: Int): Int {
        return Color.argb(alpha, Color.red(palette.accent2), Color.green(palette.accent2), Color.blue(palette.accent2))
    }

    fun applyGradientIcon(imageView: ImageView, @DrawableRes drawableRes: Int, palette: ThemePalette) {
        val context = imageView.context
        val drawable = ContextCompat.getDrawable(context, drawableRes)?.mutate() ?: return
        val w = drawable.intrinsicWidth.coerceAtLeast(64)
        val h = drawable.intrinsicHeight.coerceAtLeast(64)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, w, h)
        drawable.draw(canvas)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                palette.accent1, palette.accent2,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        imageView.setImageDrawable(BitmapDrawable(context.resources, bitmap))
    }

    fun createPillGradient(palette: ThemePalette, radiusDp: Float, density: Float): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(palette.accent1, palette.accent2)
        ).apply {
            cornerRadius = radiusDp * density
        }
    }

    fun createCardRadialGlow(palette: ThemePalette): GradientDrawable {
        return GradientDrawable().apply {
            gradientType = GradientDrawable.RADIAL_GRADIENT
            gradientRadius = 260f
            setGradientCenter(0.5f, 0.28f)
            colors = intArrayOf(alphaAccent1(palette, 26), Color.TRANSPARENT)
        }
    }
}
