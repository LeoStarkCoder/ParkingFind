package com.example.parkeasy.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class SimplePieChart @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var data = listOf<Pair<Float, Int>>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rectF = RectF()

    fun setData(newData: List<Pair<Float, Int>>) {
        this.data = newData
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (data.isEmpty()) return

        val total = data.sumOf { it.first.toDouble() }.toFloat()
        if (total == 0f) return

        val width = width.toFloat()
        val height = height.toFloat()
        val size = Math.min(width, height)
        val left = (width - size) / 2
        val top = (height - size) / 2
        rectF.set(left, top, left + size, top + size)

        var startAngle = -90f
        for (item in data) {
            val sweepAngle = (item.first / total) * 360f
            paint.color = item.second
            canvas.drawArc(rectF, startAngle, sweepAngle, true, paint)
            startAngle += sweepAngle
        }
    }
}
