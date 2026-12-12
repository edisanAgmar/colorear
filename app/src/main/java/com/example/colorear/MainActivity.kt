package com.example.colorear

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private var index = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val all = Drawings.all
        val view = DrawingView(this)

        val title = TextView(this).apply {
            textSize = 20f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.BLACK)
        }

        fun show() {
            view.setDrawing(all[index])
            title.text = all[index].name
        }

        val prev = Button(this).apply {
            text = "◀"
            setOnClickListener { index = (index - 1 + all.size) % all.size; show() }
        }
        val next = Button(this).apply {
            text = "▶"
            setOnClickListener { index = (index + 1) % all.size; show() }
        }
        val clear = Button(this).apply {
            text = "Borrar"
            setOnClickListener { view.clear() }
        }

        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16, 8, 16, 8)
            addView(prev)
            addView(title, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(next)
            addView(clear)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            addView(view, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
            addView(bar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }

        setContentView(root)
        show()
    }
}
