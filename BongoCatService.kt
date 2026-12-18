package com.bongocat.mobile

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.*
import androidx.core.app.NotificationCompat

class BongoCatService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var catView: FloatingCatView
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var reader: RawInputReader

    override fun onBind(p: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForeground(1, buildNotification())
        addCatOverlay()
        startInputReader()
    }

    private fun addCatOverlay() {
        catView = FloatingCatView(this)
        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = 200; params.y = 400
        wm.addView(catView, params)
    }

    private fun startInputReader() {
        reader = RawInputReader(
            onKey = { code ->
                // code 272/273 = chuột, các code khác = phím
                if (code == RawInputReader.BTN_LEFT)
                    flashPaw(left = true)
                else if (code == RawInputReader.BTN_RIGHT)
                    flashPaw(left = false)
                else
                    flashPaw(left = (code % 2 == 0))
            },
            onMouseMove = { _, _ -> /* có thể animate */ },
            onMouseClick = { left -> flashPaw(left) }
        )
        reader.start()
    }

    private var flashToken = 0
    private fun flashPaw(left: Boolean) {
        if (left) catView.isLeftPawDown = true else catView.isRightPawDown = true
        catView.invalidate()
        val token = ++flashToken
        catView.postDelayed({
            if (token == flashToken) {
                catView.isLeftPawDown = false
                catView.isRightPawDown = false
                catView.invalidate()
            }
        }, 160)
    }

    override fun onDestroy() {
        super.onDestroy()
        try { reader.stop() } catch (_: Throwable) {}
        try { wm.removeView(catView) } catch (_: Throwable) {}
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                "bongo", "Bongo Cat", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(ch)
        }
    }

    private fun buildNotification(): Notification {
        val pi = PendingIntent.getActivity(this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, "bongo")
            .setContentTitle("Bongo Cat đang chạy")
            .setContentText("Đang đọc phím & chuột")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentIntent(pi)
            .setOngoing(true)
            .build()
    }
}
