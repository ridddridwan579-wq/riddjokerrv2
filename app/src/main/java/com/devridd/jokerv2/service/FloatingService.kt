
package com.devridd.jokerv2.service

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.widget.Toast
import android.view.WindowManager.LayoutParams

class FloatingService : Service() {

    private lateinit var windowManager: WindowManager
    private var floatingView: TextView? = null
    private var params: LayoutParams? = null

    private var initialX = 0
    private var initialY = 0
    private var touchX = 0f
    private var touchY = 0f
    private var moved = false

    override fun onCreate() {
        super.onCreate()

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        showFloatingButton()
    }

    private fun showFloatingButton() {
        if (floatingView != null) return

        val button = TextView(this).apply {
            text = "J"
            textSize = 22f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER

            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(57, 255, 136))
            }

            elevation = 12f
        }

        val windowType =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                LayoutParams.TYPE_PHONE
            }

        val layoutParams = LayoutParams(
            58,
            58,
            windowType,
            LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 30
            y = 250
        }

        button.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = layoutParams.x
                    initialY = layoutParams.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()

                    if (kotlin.math.abs(dx) > 5 ||
                        kotlin.math.abs(dy) > 5
                    ) {
                        moved = true
                    }

                    layoutParams.x = initialX + dx
                    layoutParams.y = initialY + dy

                    try {
                        windowManager.updateViewLayout(
                            view,
                            layoutParams
                        )
                    } catch (_: Exception) {
                    }

                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        Toast.makeText(
                            this,
                            "DEV RIDD JOKER V2 aktif",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    true
                }

                else -> false
            }
        }

        try {
            windowManager.addView(button, layoutParams)
            floatingView = button
            params = layoutParams
        } catch (error: Exception) {
            Toast.makeText(
                this,
                "Gagal menampilkan floating: ${error.message}",
                Toast.LENGTH_LONG
            ).show()
            stopSelf()
        }
    }

    override fun onDestroy() {
        floatingView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }

        floatingView = null
        params = null

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
