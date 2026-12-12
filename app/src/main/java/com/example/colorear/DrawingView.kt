package com.example.colorear

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.view.MotionEvent
import android.view.View
import kotlin.math.min

/**
 * Muestra un dibujo y deja pintar con el dedo (como un plumón).
 * La pintura se recorta a cada parte del dibujo, así que nunca se sale del
 * contorno y cada parte siempre se pinta con su propio color.
 */
class DrawingView(context: Context) : View(context) {

    private var drawing: Drawing? = null
    private var shapes: List<Pair<Path, Int>> = emptyList()
    private var bitmap: Bitmap? = null
    private var bitmapCanvas: Canvas? = null
    private var lastX = 0f
    private var lastY = 0f

    private val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.BLACK
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private val marker = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    fun setDrawing(d: Drawing) {
        drawing = d
        rebuild()
    }

    fun clear() {
        bitmap?.eraseColor(Color.TRANSPARENT)
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) {
            bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            bitmapCanvas = Canvas(bitmap!!)
            marker.strokeWidth = min(w, h) * 0.07f
            outline.strokeWidth = min(w, h) * 0.008f + 3f
            rebuild()
        }
    }

    private fun rebuild() {
        val d = drawing ?: return
        if (width == 0 || height == 0) return
        val side = min(width, height) * 0.92f
        val m = Matrix().apply {
            setScale(side / 100f, side / 100f)
            postTranslate((width - side) / 2f, (height - side) / 2f)
        }
        shapes = d.parts.map { part ->
            val p = Path()
            part.path.transform(m, p)
            p to part.color
        }
        bitmap?.eraseColor(Color.TRANSPARENT)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(Color.WHITE)
        bitmap?.let { canvas.drawBitmap(it, 0f, 0f, null) }
        for ((path, _) in shapes) canvas.drawPath(path, outline)
    }

    private fun paintSegment(x0: Float, y0: Float, x1: Float, y1: Float, dot: Boolean) {
        val c = bitmapCanvas ?: return
        for ((path, color) in shapes) {
            c.save()
            c.clipPath(path)
            marker.color = color
            if (dot) c.drawPoint(x1, y1, marker) else c.drawLine(x0, y0, x1, y1, marker)
            c.restore()
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                lastX = e.x; lastY = e.y
                paintSegment(lastX, lastY, e.x, e.y, true)
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until e.historySize) {
                    val hx = e.getHistoricalX(i)
                    val hy = e.getHistoricalY(i)
                    paintSegment(lastX, lastY, hx, hy, false)
                    lastX = hx; lastY = hy
                }
                paintSegment(lastX, lastY, e.x, e.y, false)
                lastX = e.x; lastY = e.y
            }
        }
        invalidate()
        return true
    }
}
