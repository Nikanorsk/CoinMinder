package com.coinminder.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class PaperBackgroundView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density

    private val lineSpacing = 36f * density
    private val marginX = 48f * density
    private val holeCenterX = 22f * density
    private val holeRadius = 7f * density

    private val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#BFCFE0")
        strokeWidth = density.coerceAtLeast(1f)
    }

    private val marginPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E8A0A0")
        strokeWidth = 1.5f * density
    }

    private val holeFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }

    private val holeRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.parseColor("#D8CFBA")
        strokeWidth = 1.5f * density
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawColor(Color.parseColor("#FBF6EA"))

        var y = 0f
        while (y < height) {
            canvas.drawLine(0f, y, width.toFloat(), y, rulePaint)
            y += lineSpacing
        }

        canvas.drawLine(marginX, 0f, marginX, height.toFloat(), marginPaint)

        val positions = floatArrayOf(0.25f, 0.5f, 0.75f)
        for (fraction in positions) {
            val cy = height * fraction
            canvas.drawCircle(holeCenterX, cy, holeRadius, holeFillPaint)
            canvas.drawCircle(holeCenterX, cy, holeRadius, holeRingPaint)
        }
    }
}
