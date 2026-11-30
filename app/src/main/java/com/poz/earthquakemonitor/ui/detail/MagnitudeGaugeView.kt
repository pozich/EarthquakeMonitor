package com.poz.earthquakemonitor.ui.detail

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import kotlin.math.min

/**
 * Классический Android View (Canvas): шкала магнитуды 0–10 в виде дуги.
 * Встраивается в Compose через AndroidView на экране деталей.
 */
class MagnitudeGaugeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private var shown = 0f
    private var animator: ValueAnimator? = null

    var trackColor: Int = Color.LTGRAY
        set(value) { field = value; trackPaint.color = value; invalidate() }

    var textColor: Int = Color.BLACK
        set(value) { field = value; textPaint.color = value; labelPaint.color = value; invalidate() }

    private val density = resources.displayMetrics.density

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 14 * density
        strokeCap = Paint.Cap.ROUND
        color = trackColor
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 14 * density
        strokeCap = Paint.Cap.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 40 * density
        isFakeBoldText = true
        color = textColor
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 13 * density
        color = textColor
    }
    private val arc = RectF()

    fun setMagnitude(value: Float, animate: Boolean = true) {
        val target = value.coerceIn(0f, MAX)
        animator?.cancel()
        if (!animate) {
            shown = target
            invalidate()
            return
        }
        animator = ValueAnimator.ofFloat(shown, target).apply {
            duration = 900
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                shown = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val stroke = trackPaint.strokeWidth
        val size = min(width, height * 2).toFloat() - stroke
        val left = (width - size) / 2f
        val top = stroke / 2f
        arc.set(left, top, left + size, top + size)

        canvas.drawArc(arc, START, SWEEP, false, trackPaint)
        valuePaint.color = colorFor(shown)
        canvas.drawArc(arc, START, SWEEP * (shown / MAX), false, valuePaint)

        val cx = width / 2f
        val cy = top + size / 2f
        canvas.drawText("%.1f".format(shown), cx, cy - 4 * density, textPaint)
        canvas.drawText(levelLabel(shown), cx, cy + 16 * density, labelPaint)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        // Полукруг: высота ≈ половина ширины + место под подпись.
        val h = (w / 2f + 24 * density).toInt()
        setMeasuredDimension(w, resolveSize(h, heightMeasureSpec))
    }

    private fun colorFor(m: Float): Int = when {
        m < 3f -> 0xFF43A047.toInt()
        m < 5f -> 0xFFF9A825.toInt()
        m < 6f -> 0xFFEF6C00.toInt()
        m < 7f -> 0xFFD32F2F.toInt()
        else -> 0xFF6A1B9A.toInt()
    }

    private fun levelLabel(m: Float): String = when {
        m < 2f -> "микро"
        m < 4f -> "слабое"
        m < 5f -> "лёгкое"
        m < 6f -> "умеренное"
        m < 7f -> "сильное"
        m < 8f -> "мощное"
        else -> "катастрофическое"
    }

    private companion object {
        const val MAX = 10f
        const val START = 180f
        const val SWEEP = 180f
    }
}
