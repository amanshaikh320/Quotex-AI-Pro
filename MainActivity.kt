package com.example.quotexaipro

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(28, 36, 28, 24)
        layout.setBackgroundColor(Color.rgb(15, 20, 35))

        fun label(text: String, size: Float) =
            TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(Color.WHITE)
                setPadding(0, 12, 0, 12)
            }

        layout.addView(label("QUOTEX AI PRO", 28f))
        layout.addView(label("OTC SIGNAL ANALYZER", 18f))

        val ema9 = EditText(this).apply {
            hint = "EMA 9 value"
            inputType = 8194
        }

        val ema21 = EditText(this).apply {
            hint = "EMA 21 value"
            inputType = 8194
        }

        val rsi = EditText(this).apply {
            hint = "RSI value (0-100)"
            inputType = 8194
        }

        layout.addView(ema9)
        layout.addView(ema21)
        layout.addView(rsi)

        val result = label("WAITING FOR ANALYSIS", 22f)
        layout.addView(result)

        val button = Button(this)
        button.text = "ANALYZE SIGNAL"

        button.setOnClickListener {
            try {
                val a = ema9.text.toString().toDouble()
                val b = ema21.text.toString().toDouble()
                val c = rsi.text.toString().toDouble()

                result.text = when {
                    a > b && c > 50 && c < 70 ->
                        "BUY SIGNAL 🟢"
                    a < b && c < 50 && c > 30 ->
                        "SELL SIGNAL 🔴"
                    else -> "WAIT ⚪"
                }
            } catch (e: Exception) {
                result.text = "Enter valid EMA and RSI values"
            }
        }

        layout.addView(button)
        setContentView(layout)
    }
}
