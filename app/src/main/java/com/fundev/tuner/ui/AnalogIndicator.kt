package com.fundev.tuner.ui

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable

// Draws a tuner needle over a dashed scale. Position 0.5 means "in tune".
class AnalogIndicator(color: Int) : Drawable() {
    private val needlePaint = Paint().apply {
        this.color = color
        strokeWidth = 2f
        isAntiAlias = true
        style = Paint.Style.STROKE
    }

    private val scalePaint = Paint().apply {
        this.color = color
        strokeWidth = 100f
        isAntiAlias = true
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(5f, 10f, 15f, 20f), 0f)
    }

    private val scalePath = Path()
    private val scaleRect = RectF()

    // In range [0, 1].
    var indicatorPosition: Float = 0.5f
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidateSelf()
        }

    override fun draw(canvas: Canvas) {
        val cx = bounds.exactCenterX()
        val bottom = bounds.bottom.toFloat()
        canvas.save()
        canvas.rotate(-20f + 40f * indicatorPosition, cx, bottom)
        canvas.drawLine(cx, bottom, cx, bounds.top + bounds.height() * 0.25f, needlePaint)
        canvas.restore()

        scaleRect.set(
            bounds.left.toFloat(), bounds.top + bounds.height() / 2f,
            bounds.right.toFloat(), bounds.top + bounds.height() * 0.6f)
        scalePath.reset()
        scalePath.arcTo(scaleRect, 200f, 140f)
        canvas.drawPath(scalePath, scalePaint)
    }

    override fun setAlpha(alpha: Int) {
        needlePaint.alpha = alpha
        scalePaint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        needlePaint.colorFilter = colorFilter
        scalePaint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
