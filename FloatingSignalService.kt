package com.example.quotexaipro

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

class FloatingSignalService : Service() {

    private var windowManager: WindowManager? = null
    private var panel: TextView? = null

    companion object {
        const val EXTRA_SIGNAL = "signal_text"
        const val ACTION_STOP = "stop_floating"
    }

    override fun onCreate() {
        super.onCreate()

        if (Build.VERSION.SDK_INT >= 23 &&
            !android.provider.Settings.canDrawOverlays(this)
        ) {
            stopSelf()
            return
        }

        windowManager =
            getSystemService(WINDOW_SERVICE) as WindowManager

        panel = TextView(this).apply {
            text = "QUOTEX AI PRO\nNO SIGNAL ⚪"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(30, 41, 59))
            textSize = 15f
            setPadding(20, 16, 20, 16)
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= 26)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.END
        params.x = 20
        params.y = 200

        windowManager?.addView(panel, params)
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        val signal = intent?.getStringExtra(EXTRA_SIGNAL)

        if (signal != null) {
            panel?.text = "QUOTEX AI PRO\n$signal"
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        panel?.let {
            windowManager?.removeView(it)
        }

        panel = null
        windowManager = null

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
