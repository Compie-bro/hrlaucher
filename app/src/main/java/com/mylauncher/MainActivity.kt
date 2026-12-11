package com.hyperussia.launcher

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONObject
import java.io.File
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {

    private val configUrl = "https://compie-bro.github.io/mylauncher/config.json"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(48, 48, 48, 48)

        val news = TextView(this)
        news.textSize = 18f
        news.text = "Загрузка..."

        val play = Button(this)
        play.text = "Играть"

        layout.addView(news)
        layout.addView(play)
        setContentView(layout)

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
                news.text = json.optString("news", "Нет новостей")
            }
        }
    }
}
