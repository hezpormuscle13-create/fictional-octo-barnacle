package com.bongocat.mobile

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot

/**
 * Vẽ con Bongo Cat bằng Canvas (không cần asset ảnh).
 * Có thể thay bằng bitmap PNG nếu muốn.
 */
@SuppressLint("ViewConstructor")
class FloatingCatView(context: Context) : View(context) {

    var isLeftPawDown = false
    var isRightPawDown = false
    var catSize = 220f
        set(v) { field = v; requestLayout(); invalidate() }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 100f
        textAlign = Paint.Align.CENTER
    }
    private val pawPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFB6C1")
    }
    private var downX = 0f; private var downY = 0f
    private var startW = 0; private var startH = 0

    override fun onMeasure(w: Int, h: Int) {
        setMeasuredDimension(catSize.toInt(), catSize.toInt())
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        // body
        paint.color = Color.WHITE
        canvas.drawOval(0f, h*0.15f, w, h, paint)
        // ears
        val ear = Path().apply {
            moveTo(w*0.15f, h*0.3f); lineTo(w*0.25f, h*0.05f); lineTo(w*0.4f, h*0.25f); close()
        }
        canvas.drawPath(ear, paint)
        val ear2 = Path().apply {
            moveTo(w*0.85f, h*0.3f); lineTo(w*0.75f, h*0.05f); lineTo(w*0.6f, h*0.25f); close()
        }
        canvas.drawPath(ear2, paint)
        // eyes
        paint.color = Color.BLACK
        canvas.drawCircle(w*0.35f, h*0.5f, 8f, paint)
        canvas.drawCircle(w*0.65f, h*0.5f, 8f, paint)
        // paws
        pawPaint.color = if (isLeftPawDown) Color.parseColor("#FF69B4")
                        else Color.parseColor("#FFB6C1")
        canvas.drawCircle(w*0.25f, h*0.85f, 28f, pawPaint)
        pawPaint.color = if (isRightPawDown) Color.parseColor("#FF69B4")
                        else Color.parseColor("#FFB6C1")
        canvas.drawCircle(w*0.75f, h*0.85f, 28f, pawPaint)
    }

    // Cho phép kéo + resize từ góc phải dưới
    private var lastX = 0f; private var lastY = 0f
    private var resizing = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.rawX; downY = event.rawY
                lastX = event.rawX; lastY = event.rawY
                startW = width; startH = height
                resizing = (event.x > width * 0.75f && event.y > height * 0.75f)
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.rawX - lastX
                val dy = event.rawY - lastY
                if (resizing) {
                    val delta = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                    catSize = (catSize + delta * 0.5f).coerceIn(120f, 600f)
                } else {
                    (parent as? android.view.View)?.let { p ->
                        p.x += dx; p.y += dy
                    }
                }
                lastX = event.rawX; lastY = event.rawY
            }
            MotionEvent.ACTION_UP -> { resizing = false }
        }
        return true
    }
}
