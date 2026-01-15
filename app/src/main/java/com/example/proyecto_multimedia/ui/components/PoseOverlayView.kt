package com.example.proyecto_multimedia.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.example.proyecto_multimedia.utils.Keypoint

class PoseOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var keypoints: List<Keypoint> = emptyList()

    private val pointPaint = Paint().apply {
        color = Color.RED
        style = Paint.Style.FILL
        strokeWidth = 15f
    }

    private val linePaint = Paint().apply {
        color = Color.GREEN
        strokeWidth = 10f
        style = Paint.Style.STROKE
    }

    private val connections = listOf(
        Pair(5, 6), Pair(6, 8), Pair(8, 10),
        Pair(5, 7), Pair(7, 9), Pair(9, 10),
        Pair(11, 12),
        Pair(5, 11), Pair(6, 12),
        Pair(11, 13), Pair(13, 15),
        Pair(12, 14), Pair(14, 16)
    )

    fun setKeypoints(newKeypoints: List<Keypoint>) {
        this.keypoints = newKeypoints
        postInvalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (keypoints.isEmpty()) return

        val viewWidth = width.toFloat()

        for ((startId, endId) in connections) {
            val startPoint = keypoints.find { it.id == startId }
            val endPoint = keypoints.find { it.id == endId }

            if (startPoint != null && endPoint != null) {
                val startX = viewWidth - startPoint.x.toFloat()
                val endX = viewWidth - endPoint.x.toFloat()

                canvas.drawLine(
                    startX, startPoint.y.toFloat(),
                    endX, endPoint.y.toFloat(),
                    linePaint
                )
            }
        }

        for (point in keypoints) {
            val pointX = viewWidth - point.x.toFloat()
            canvas.drawCircle(pointX, point.y.toFloat(), 15f, pointPaint)
        }
    }
}