package com.example.quotexaipro

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.provider.Settings
import android.net.Uri
import android.text.InputType
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private lateinit var ema9: EditText
    private lateinit var ema21: EditText
    private lateinit var rsi: EditText
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
            setBackgroundColor(Color.rgb(15, 20, 35))
        }

        fun label(text: String, size: Float) =
            TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(Color.WHITE)
                setPadding(0, 12, 0, 12)
            }

        fun input(hintText: String): EditText {
            return EditText(this).apply {
                hint = hintText
                inputType = InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL or
                    InputType.TYPE_NUMBER_FLAG_SIGNED
                setTextColor(Color.WHITE)
                setHintTextColor(Color.LTGRAY)
            }
        }

        layout.addView(label("QUOTEX AI PRO", 28f))
        layout.addView(label("OTC SIGNAL ANALYZER", 18f))

        ema9 = input("EMA 9 value")
        ema21 = input("EMA 21 value")
        rsi = input("RSI value (0-100)")

        layout.addView(ema9)
        layout.addView(ema21)
        layout.addView(rsi)

        result = label("WAITING FOR ANALYSIS", 22f)
        layout.addView(result)

        val analyze = Button(this).apply {
            text = "ANALYZE SIGNAL"
        }

        analyze.setOnClickListener {
            analyzeSignal()
        }

        layout.addView(analyze)

        val show = Button(this).apply {
            text = "SHOW FLOATING PANEL"
        }

        show.setOnClickListener {
            if (!Settings.canDrawOverlays(this@MainActivity)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            } else {
                startFloating("NO SIGNAL ⚪")
            }
        }

        layout.addView(show)

        val stop = Button(this).apply {
            text = "STOP FLOATING PANEL"
        }

        stop.setOnClickListener {
            val intent = Intent(
                this@MainActivity,
                FloatingSignalService::class.java
            )
            intent.action = FloatingSignalService.ACTION_STOP
            startService(intent)
        }

        layout.addView(stop)

        setContentView(layout)
    }

    private fun analyzeSignal() {
        try {
            val a = ema9.text.toString().toDouble()
            val b = ema21.text.toString().toDouble()
            val c = rsi.text.toString().toDouble()

            if (!a.isFinite() || !b.isFinite() ||
                !c.isFinite() || c !in 0.0..100.0
            ) {
                result.text = "INVALID VALUES"
                return
            }

            val signal = when {
                a > b && c > 50 && c < 70 ->
                    "BUY SIGNAL 🟢"

                a < b && c < 50 && c > 30 ->
                    "SELL SIGNAL 🔴"

                else ->
                    "WAIT ⚪"
            }

            result.text = signal

            if (Settings.canDrawOverlays(this)) {
                startFloating(signal)
            }

        } catch (e: Exception) {
            result.text = "ENTER VALID VALUES"
        }
    }

    private fun startFloating(signal: String) {
        val intent = Intent(
            this,
            FloatingSignalService::class.java
        )

        intent.putExtra(
            FloatingSignalService.EXTRA_SIGNAL,
            signal
        )

        startService(intent)
    }
}
