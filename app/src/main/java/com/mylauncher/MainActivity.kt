package com.hyperussia.launcher

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONObject
import java.io.File
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {

    private val configUrl = "https://compie-bro.github.io/hrlaucher/config.json"

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(24), dp(48), dp(24), dp(32))
        root.background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.parseColor("#1A0F2E"), Color.parseColor("#0B0614"))
        )

        val title = TextView(this)
        title.text = "HYPE RUSSIA"
        title.textSize = 34f
        title.setTextColor(Color.WHITE)
        title.typeface = Typeface.DEFAULT_BOLD
        title.gravity = Gravity.CENTER
        title.letterSpacing = 0.15f

        val card = LinearLayout(this)
        card.setPadding(dp(20), dp(20), dp(20), dp(20))
        val cardBg = GradientDrawable()
        cardBg.cornerRadius = dp(20).toFloat()
        cardBg.setColor(Color.parseColor("#2A1B47"))
        cardBg.setStroke(dp(1), Color.parseColor("#6C4BC4"))
        card.background = cardBg

        val news = TextView(this)
        news.text = "Загрузка..."
        news.textSize = 17f
        news.setTextColor(Color.parseColor("#E6DFF5"))
        card.addView(news)

        val cardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        )
        cardParams.topMargin = dp(32)
        cardParams.bottomMargin = dp(24)

        val play = Button(this)
        play.text = "ИГРАТЬ"
        play.textSize = 20f
        play.setTextColor(Color.WHITE)
        play.typeface = Typeface.DEFAULT_BOLD
        val btnBg = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(Color.parseColor("#7B4DFF"), Color.parseColor("#C94DFF"))
        )
        btnBg.cornerRadius = dp(30).toFloat()
        play.background = btnBg
        play.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
            }
            false
        }

        root.addView(title)
        root.addView(card, cardParams)
        root.addView(play, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(60)
        ))
        setContentView(root)

        thread {
            val cache = File(filesDir, "config.json")
            val text = try {
                val t = URL(configUrl).readText()
                cache.writeText(t)
                t
            } catch (e: Exception) {
                if (cache.exists()) cache.readText() else "{}"
            }
            val json = JSONObject(text)
            runOnUiThread {
    val host = json.optString("serverHost")
    val port = json.optInt("serverPort")
    news.text = json.optString("news", "Нет новостей") + "\n\nСервер: $host:$port"

    play.setOnClickListener {
        val game = packageManager.getLaunchIntentForPackage(json.optString("clientPackage"))
        if (game == null) {
            android.widget.Toast.makeText(this, "Клиент игры не установлен", android.widget.Toast.LENGTH_LONG).show()
        } else {
            game.putExtra("host", host)
            game.putExtra("port", port)
            startActivity(game)
        }
    }
}
    }
}
