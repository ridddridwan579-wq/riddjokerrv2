
package com.devridd.jokerv2.service

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.devridd.jokerv2.MainActivity
import com.devridd.jokerv2.data.local.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlin.math.abs

class FloatingService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var preferences: PreferencesManager

    private val serviceScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var floatingView: LinearLayout? = null
    private var windowParams: WindowManager.LayoutParams? = null
    private var expanded = false
    private var currentAlpha = 1f

    private var initialX = 0
    private var initialY = 0
    private var touchX = 0f
    private var touchY = 0f
    private var moved = false

    private val green = Color.rgb(57, 255, 136)
    private val dark = Color.rgb(8, 11, 18)
    private val surface = Color.rgb(17, 24, 39)
    private val white = Color.WHITE

    override fun onCreate() {
        super.onCreate()

        preferences = PreferencesManager(this)

        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(
                this,
                "Izin overlay belum diberikan.",
                Toast.LENGTH_LONG
            ).show()
            stopSelf()
            return
        }

        windowManager =
            getSystemService(WINDOW_SERVICE) as WindowManager

        serviceScope.launch {
            preferences.floatingAlpha.collect { alpha ->
                currentAlpha = alpha.coerceIn(0.2f, 1f)
                floatingView?.alpha = currentAlpha
            }
        }

        showFloatingPanel()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun rounded(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun makeText(
        text: String,
        size: Float,
        color: Int
    ): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
    }

    private fun addPanelButton(
        panel: LinearLayout,
        text: String,
        action: () -> Unit
    ) {
        val button = makeText(text, 13f, white).apply {
            background = rounded(surface, 12)
            isClickable = true
            setOnClickListener {
                action()
            }
        }

        panel.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(7)
            }
        )
    }

    private fun showFloatingPanel() {
        if (floatingView != null) return

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            alpha = currentAlpha
        }

        val bubble = makeText("J", 22f, Color.BLACK).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(green)
            }
            elevation = dp(8).toFloat()
        }

        root.addView(
            bubble,
            LinearLayout.LayoutParams(dp(58), dp(58))
        )

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = rounded(dark, 18)
            visibility = View.GONE
        }

        panel.addView(
            makeText("DEV RIDD JOKER", 16f, green)
        )

        panel.addView(
            makeText("FLOATING ASSISTANT", 11f, Color.LTGRAY)
        )

        addPanelButton(panel, "BUKA APLIKASI JOKER") {
            openJoker()
        }

        addPanelButton(panel, "KE BERANDA ANDROID") {
            openHome()
        }

        addPanelButton(panel, "KECILKAN PANEL") {
            togglePanel(panel)
        }

        addPanelButton(panel, "TUTUP FLOATING") {
            stopSelf()
        }

        root.addView(
            panel,
            LinearLayout.LayoutParams(
                dp(230),
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(8)
            }
        )

        val windowType =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            }

        val params = WindowManager.LayoutParams(
            dp(58),
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(20)
            y = dp(200)
        }

        bubble.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()

                    if (abs(dx) > dp(5) || abs(dy) > dp(5)) {
                        moved = true
                    }

                    params.x = (initialX + dx).coerceAtLeast(0)
                    params.y = (initialY + dy).coerceAtLeast(0)

                    try {
                        windowManager.updateViewLayout(root, params)
                    } catch (_: Exception) {
                    }

                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        togglePanel(panel)
                    }
                    true
                }

                else -> false
            }
        }

        try {
            windowManager.addView(root, params)
            floatingView = root
            windowParams = params
        } catch (error: Exception) {
            Toast.makeText(
                this,
                "Gagal menampilkan floating: ${error.message}",
                Toast.LENGTH_LONG
            ).show()
            stopSelf()
        }
    }

    private fun togglePanel(panel: LinearLayout) {
        val params = windowParams ?: return

        expanded = !expanded

        if (expanded) {
            panel.visibility = View.VISIBLE
            params.width = dp(230)
        } else {
            panel.visibility = View.GONE
            params.width = dp(58)
        }

        try {
            floatingView?.let {
                windowManager.updateViewLayout(it, params)
            }
        } catch (_: Exception) {
        }
    }

    private fun openJoker() {
        try {
            val intent = Intent(
                this,
                MainActivity::class.java
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Gagal membuka JOKER",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun openHome() {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        startActivity(intent)
    }

    override fun onDestroy() {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                preferences.setFloatingEnabled(false)
            } catch (_: Exception) {
            }
        }

        serviceScope.cancel()

        floatingView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }

        floatingView = null
        windowParams = null
        expanded = false

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
