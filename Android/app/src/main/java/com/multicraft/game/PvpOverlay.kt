/*
 * MultiCraft PvP client overlay.
 * Copyright (C) 2027
 * Licensed under the same LGPL-3.0-or-later terms as the host project.
 */
package com.multicraft.game

import android.app.AlertDialog
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import kotlin.math.roundToInt

/**
 * First UI milestone: an in-game floating settings button and adjustable
 * on-screen guide circle. This deliberately does not synthesize combat input;
 * aim correction and attack automation need native game-side target/input hooks.
 */
class PvpOverlay(private val activity: GameActivity) {
    private val prefs = activity.getSharedPreferences("PvpClientSettings", Context.MODE_PRIVATE)
    private val root = FrameLayout(activity)
    private val circle = GuideCircle(activity)
    private var attached = false

    fun attach() {
        if (attached) return
        attached = true
        circle.visibility = if (prefs.getBoolean("circle_enabled", true)) View.VISIBLE else View.GONE
        circle.radiusDp = prefs.getInt("circle_radius", 120).toFloat()
        val params = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
        root.addView(circle, params)

        val button = Button(activity).apply {
            text = "PVP"
            textSize = 12f
            isAllCaps = false
            setOnClickListener { showSettings() }
        }
        val buttonParams = FrameLayout.LayoutParams(dp(58), dp(48), Gravity.TOP or Gravity.END).apply {
            topMargin = dp(42)
            marginEnd = dp(10)
        }
        root.addView(button, buttonParams)
        activity.window.addContentView(root, params)
    }

    private fun showSettings() {
        val panel = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(8))
        }
        panel.addView(TextView(activity).apply {
            text = "MULTICRAFT • PVP CLIENT"
            textSize = 18f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.WHITE)
        })
        val enabled = android.widget.CheckBox(activity).apply {
            text = "Показывать круг наведения"
            setTextColor(Color.WHITE)
            isChecked = prefs.getBoolean("circle_enabled", true)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean("circle_enabled", checked).apply()
                circle.visibility = if (checked) View.VISIBLE else View.GONE
            }
        }
        panel.addView(enabled)
        val radiusLabel = TextView(activity).apply {
            setTextColor(Color.WHITE)
            text = "Размер круга: ${prefs.getInt("circle_radius", 120)}"
        }
        panel.addView(radiusLabel)
        panel.addView(SeekBar(activity).apply {
            max = 260
            progress = (prefs.getInt("circle_radius", 120) - 40).coerceIn(0, 260)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val radius = progress + 40
                    circle.radiusDp = radius.toFloat()
                    radiusLabel.text = "Размер круга: $radius"
                    prefs.edit().putInt("circle_radius", radius).apply()
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        })
        panel.addView(TextView(activity).apply {
            text = "Это визуальная настройка. Автодоводка и автокликер ещё не подключены к игровому движку."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(8), 0, 0)
        })
        AlertDialog.Builder(activity)
            .setView(panel)
            .setPositiveButton("Закрыть", null)
            .show()
            .window?.setType(WindowManager.LayoutParams.TYPE_APPLICATION)
    }

    private fun dp(value: Int) = (value * activity.resources.displayMetrics.density).roundToInt()

    private class GuideCircle(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f * resources.displayMetrics.density
            color = Color.CYAN
        }
        var radiusDp: Float = 120f
            set(value) {
                field = value
                invalidate()
            }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val r = radiusDp * resources.displayMetrics.density
            canvas.drawCircle(width / 2f, height / 2f, r, paint)
            paint.strokeWidth = resources.displayMetrics.density
            canvas.drawLine(width / 2f - dp(7), height / 2f, width / 2f + dp(7), height / 2f, paint)
            canvas.drawLine(width / 2f, height / 2f - dp(7), width / 2f, height / 2f + dp(7), paint)
        }

        private fun dp(v: Int) = v * resources.displayMetrics.density
    }
}
