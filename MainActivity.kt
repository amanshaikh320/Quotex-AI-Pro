package com.example.quotexaipro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import android.graphics.Color

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
            setBackgroundColor(Color.rgb(12, 18, 32))
        }
        fun label(text: String, size: Float) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(Color.WHITE)
            setPadding(0, 12, 0, 12)
        }
        layout.addView(label("QUOTEX AI PRO", 26f))
        layout.addView(label("Android starter • OTC + Normal (analysis only)", 15f))
        layout.addView(label("Floating panel permission is required. Screen capture must be approved each time by Android.", 14f))
        val overlay = Button(this).apply { text = "1. Allow floating panel" }
        overlay.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else {
                startService(Intent(this, FloatingSignalService::class.java))
            }
        }
        layout.addView(overlay)
        val capture = Button(this).apply { text = "2. Start chart screen capture (next build)" }
        capture.setOnClickListener {
            android.widget.Toast.makeText(this, "Screen-capture analysis is not implemented in this starter build.", android.widget.Toast.LENGTH_LONG).show()
        }
        layout.addView(capture)
        layout.addView(label("Important: This starter does not read Quotex data or generate live BUY/SELL predictions yet. OTC feeds are not publicly verified. Never treat a signal as guaranteed.", 13f))
        setContentView(layout)
    }
}
