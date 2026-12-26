package com.aiscreen.assistant.overlay

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var rootView: LinearLayout? = null
    private var statusView: TextView? = null
    private var answerView: TextView? = null
    private var confidenceView: TextView? = null
    private var params: WindowManager.LayoutParams? = null
    private var isExpanded = false

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        buildOverlay()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_HIDE -> stopSelf()
            ACTION_UPDATE -> {
                val active = intent.getBooleanExtra(EXTRA_ACTIVE, true)
                val answer = intent.getStringExtra(EXTRA_ANSWER) ?: ""
                val confidence = intent.getIntExtra(EXTRA_CONFIDENCE, 0)
                val hasQuestion = intent.getBooleanExtra(EXTRA_HAS_QUESTION, false)
                statusView?.text = if (active) "AI  ● ACTIVE" else "AI  ○ PAUSED"
                if (hasQuestion) {
                    isExpanded = true
                    answerView?.text = "ANSWER: $answer"
                    confidenceView?.text = "CONFIDENCE  $confidence%"
                } else {
                    isExpanded = false
                }
                applyExpandState()
            }
        }
        return START_NOT_STICKY
    }

    private fun buildOverlay() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 18, 28, 18)
            background = GradientDrawable().apply {
                setColor(Color.argb(215, 16, 19, 25))
                cornerRadius = 40f
                setStroke(2, Color.argb(90, 56, 189, 248))
            }
        }

        statusView = TextView(this).apply {
            text = "AI  ● ACTIVE"
            textSize = 11f
            setTextColor(Color.rgb(226, 232, 240))
        }
        answerView = TextView(this).apply {
            text = "ANSWER: —"
            textSize = 15f
            setPadding(0, 10, 0, 2)
            setTextColor(Color.rgb(56, 189, 248))
            visibility = View.GONE
        }
        confidenceView = TextView(this).apply {
            text = "CONFIDENCE  —%"
            textSize = 10f
            setTextColor(Color.rgb(148, 163, 184))
            visibility = View.GONE
        }

        container.addView(statusView)
        container.addView(answerView)
        container.addView(confidenceView)

        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 40
            y = 260
        }

        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false

        container.setOnTouchListener { _, event ->
            val lp = params ?: return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = lp.x; startY = lp.y
                    touchX = event.rawX; touchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (kotlin.math.abs(dx) > 8 || kotlin.math.abs(dy) > 8) moved = true
                    lp.x = startX + dx
                    lp.y = startY + dy
                    windowManager?.updateViewLayout(container, lp)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        isExpanded = !isExpanded
                        applyExpandState()
                    }
                    true
                }
                else -> false
            }
        }

        rootView = container
        windowManager?.addView(container, params)
    }

    private fun applyExpandState() {
        val show = if (isExpanded) View.VISIBLE else View.GONE
        answerView?.visibility = show
        confidenceView?.visibility = show
    }

    override fun onDestroy() {
        rootView?.let { windowManager?.removeView(it) }
        rootView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_UPDATE = "com.aiscreen.assistant.overlay.UPDATE"
        const val ACTION_HIDE = "com.aiscreen.assistant.overlay.HIDE"
        const val EXTRA_ACTIVE = "active"
        const val EXTRA_ANSWER = "answer"
        const val EXTRA_CONFIDENCE = "confidence"
        const val EXTRA_HAS_QUESTION = "has_question"
    }
}