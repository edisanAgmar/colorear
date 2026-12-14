package com.example.colorear

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import kotlin.math.min

/**
 * Muestra el nombre (arriba) y el dibujo, y deja pintar con el dedo como un plumón.
 * La pintura se recorta a cada parte (y a cada letra), así que nunca se sale
 * del contorno y cada parte siempre se pinta con su propio color.
 */
class DrawingView(context: Context) : View(context) {

    private var drawing: Drawing? = null
    private var shapes: List<Pair<Path, Int>> = emptyList()
    private var bitmap: Bitmap? = null
    private var bitmapCanvas: Canvas? = null
    private var lastX = 0f
    private var lastY = 0f

    private val rainbow = intArrayOf(
        Color.rgb(229, 57, 53),
        Color.rgb(251, 140, 0),
        Color.rgb(255, 214, 0),
        Color.rgb(67, 160, 71),
        Color.rgb(66, 165, 245),
        Color.rgb(171, 71, 188)
    )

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

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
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
            marker.strokeWidth = min(w, h) * 0.06f
            outline.strokeWidth = min(w, h) * 0.008f + 3f
            rebuild()
        }
    }

    private fun rebuild() {
        val d = drawing ?: return
        if (width == 0 || height == 0) return

        // Espacio: nombre arriba + dibujo cuadrado debajo, centrados en la pantalla
        val side = min(width * 0.92f, height * 0.74f)
        val titleH = side * 0.24f
        val gap = side * 0.04f
        val top = (height - (titleH + gap + side)) / 2f
        val left = (width - side) / 2f

        val list = ArrayList<Pair<Path, Int>>()

        // --- Letras del nombre (cada letra de un color) ---
        titlePaint.textSize = titleH
        val maxW = width * 0.92f
        val tw = titlePaint.measureText(d.name)
        if (tw > maxW) titlePaint.textSize = titlePaint.textSize * maxW / tw
        val total = titlePaint.measureText(d.name)
        val x0 = (width - total) / 2f
        val baseline = top + titleH * 0.9f
        var k = 0
        for (i in d.name.indices) {
            if (d.name[i] == ' ') continue
            val p = Path()
            titlePaint.getTextPath(
                d.name, i, i + 1,
                x0 + titlePaint.measureText(d.name, 0, i), baseline, p
            )
            list.add(p to rainbow[k % rainbow.size])
            k++
        }

        // --- Partes del dibujo ---
        val m = Matrix().apply {
            setScale(side / 100f, side / 100f)
            postTranslate(left, top + titleH + gap)
        }
        for (part in d.parts) {
            val p = Path()
            part.path.transform(m, p)
            list.add(p to part.color)
        }

        shapes = list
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
