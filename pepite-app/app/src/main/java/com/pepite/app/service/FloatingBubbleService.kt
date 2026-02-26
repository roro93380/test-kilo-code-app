package com.pepite.app.service

import android.animation.ValueAnimator
import android.app.Notification
import android.app.Service
import android.content.Intent
import android.graphics.*
import android.os.IBinder
import android.view.*
import android.view.animation.LinearInterpolator
import androidx.core.app.NotificationCompat
import com.pepite.app.PepiteApplication
import com.pepite.app.R

class FloatingBubbleService : Service() {

    companion object {
        const val NOTIFICATION_ID = 1002
    }

    private var windowManager: WindowManager? = null
    private var bubbleView: View? = null
    private var params: WindowManager.LayoutParams? = null
    private var rotationAnimator: ValueAnimator? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(NOTIFICATION_ID, createNotification())
        createBubble()
    }

    private fun createBubble() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        // Create custom bubble view
        bubbleView = BubbleView(this)

        params = WindowManager.LayoutParams(
            dpToPx(56),
            dpToPx(56),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = dpToPx(200)
        }

        windowManager?.addView(bubbleView, params)

        // Setup touch listener for drag and tap
        setupTouchListener()

        // Start rotation animation for recording indicator
        startRotationAnimation()
    }

    private fun setupTouchListener() {
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var isClick = true
        var longPressHandler = android.os.Handler(mainLooper)
        var isLongPress = false

        bubbleView?.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params?.x ?: 0
                    initialY = params?.y ?: 0
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    isClick = true
                    isLongPress = false

                    // Long press detection
                    longPressHandler.postDelayed({
                        isLongPress = true
                        // Hide bubble on long press
                        hideBubble()
                    }, 500)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - initialTouchX
                    val dy = event.rawY - initialTouchY

                    if (Math.abs(dx) > 10 || Math.abs(dy) > 10) {
                        isClick = false
                        longPressHandler.removeCallbacksAndMessages(null)
                    }

                    params?.x = initialX + dx.toInt()
                    params?.y = initialY + dy.toInt()
                    windowManager?.updateViewLayout(bubbleView, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    longPressHandler.removeCallbacksAndMessages(null)
                    if (isClick && !isLongPress) {
                        // Tap - stop recording
                        ScreenRecordService.stopRecording(this)
                        stopSelf()
                    } else {
                        // Snap to edge
                        snapToEdge()
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun snapToEdge() {
        val display = windowManager?.defaultDisplay
        val size = Point()
        display?.getSize(size)

        val currentX = params?.x ?: 0
        val targetX = if (currentX < size.x / 2) 0 else size.x - dpToPx(56)

        val animator = ValueAnimator.ofInt(currentX, targetX)
        animator.duration = 200
        animator.addUpdateListener { animation ->
            params?.x = animation.animatedValue as Int
            try {
                windowManager?.updateViewLayout(bubbleView, params)
            } catch (_: Exception) {}
        }
        animator.start()
    }

    private fun startRotationAnimation() {
        rotationAnimator = ValueAnimator.ofFloat(0f, 360f).apply {
            duration = 2000
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                (bubbleView as? BubbleView)?.rotationAngle = it.animatedValue as Float
                bubbleView?.invalidate()
            }
            start()
        }
    }

    private fun hideBubble() {
        bubbleView?.visibility = View.GONE
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, PepiteApplication.CHANNEL_BUBBLE)
            .setContentTitle("Pépite")
            .setContentText("Bulle flottante active")
            .setSmallIcon(R.drawable.ic_tile_pepite)
            .setOngoing(true)
            .build()
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()
        rotationAnimator?.cancel()
        bubbleView?.let {
            try {
                windowManager?.removeView(it)
            } catch (_: Exception) {}
        }
    }

    // Custom View for the bubble with rotating red border
    inner class BubbleView(context: android.content.Context) : View(context) {

        var rotationAngle = 0f

        private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1A1A1A")
            style = Paint.Style.FILL
        }

        private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f * resources.displayMetrics.density
        }

        private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFD700")
            textSize = 24f * resources.displayMetrics.density
            textAlign = Paint.Align.CENTER
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val cx = width / 2f
            val cy = height / 2f
            val radius = Math.min(cx, cy) - 4f * resources.displayMetrics.density

            // Background circle
            canvas.drawCircle(cx, cy, radius, bgPaint)

            // Rotating red border (partial arc)
            val sweepGradient = SweepGradient(
                cx, cy,
                intArrayOf(
                    Color.parseColor("#FF1744"),
                    Color.parseColor("#FF174400"),
                    Color.parseColor("#FF174400"),
                    Color.parseColor("#FF1744"),
                ),
                floatArrayOf(0f, 0.3f, 0.7f, 1f)
            )

            val matrix = Matrix()
            matrix.postRotate(rotationAngle, cx, cy)
            sweepGradient.setLocalMatrix(matrix)

            borderPaint.shader = sweepGradient
            val rect = RectF(
                cx - radius, cy - radius,
                cx + radius, cy + radius
            )
            canvas.drawArc(rect, 0f, 360f, false, borderPaint)

            // Gold diamond icon in center
            canvas.drawText("💎", cx, cy + iconPaint.textSize / 3, iconPaint)
        }
    }
}
