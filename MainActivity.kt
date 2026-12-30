package com.receivercast.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var status: TextView
    private lateinit var ipInput: EditText
    private lateinit var pathInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 18, 28)
        window.navigationBarColor = Color.BLACK

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 12)
            setBackgroundColor(Color.rgb(12, 18, 28))
        }
        val title = TextView(this).apply {
            text = "ReceiverCast"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(title, matchWrap())
        val subtitle = TextView(this).apply {
            text = "مشغل مستقل للرسيفر عبر شبكة Wi-Fi"
            textSize = 14f
            setTextColor(Color.LTGRAY)
        }
        root.addView(subtitle, matchWrap())

        status = TextView(this).apply {
            text = "الحالة: أدخل عنوان الرسيفر ثم اضغط اتصال"
            textSize = 14f
            setTextColor(Color.rgb(120, 210, 160))
            setPadding(0, 14, 0, 12)
        }
        root.addView(status, matchWrap())

        ipInput = EditText(this).apply {
            setSingleLine(true)
            setText("10.156.200.85")
            hint = "IP الرسيفر"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
        }
        root.addView(ipInput, matchWrap())

        pathInput = EditText(this).apply {
            setSingleLine(true)
            setText("/player.13828204")
            hint = "مسار البث"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
        }
        root.addView(pathInput, matchWrap())

        val connect = Button(this).apply {
            text = "اختبار الاتصال"
            setOnClickListener { testConnection() }
        }
        root.addView(connect, matchWrap())

        val play = Button(this).apply {
            text = "تشغيل البث"
            setOnClickListener { playStream() }
        }
        root.addView(play, matchWrap())

        playerView = PlayerView(this).apply {
            useController = true
            setBackgroundColor(Color.BLACK)
        }
        root.addView(playerView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val note = TextView(this).apply {
            text = "ملاحظة: هذا إصدار تأسيسي. رابط player الحالي مأخوذ من اختبارك السابق وقد يكون مؤقتاً؛ اكتشاف رابط القناة تلقائياً هو المرحلة التالية."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, 10, 0, 0)
        }
        root.addView(note, matchWrap())
        setContentView(root)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun buildUrl(): String {
        val host = ipInput.text.toString().trim()
        var path = pathInput.text.toString().trim()
        if (!path.startsWith("/")) path = "/$path"
        return "http://$host:8085$path"
    }

    private fun testConnection() {
        val url = buildUrl()
        status.text = "الحالة: جارٍ اختبار $url"
        thread {
            var result = ""
            try {
                val c = (URL(url).openConnection() as HttpURLConnection)
                c.connectTimeout = 5000
                c.readTimeout = 5000
                c.requestMethod = "GET"
                c.setRequestProperty("Range", "bytes=0-0")
                c.connect()
                result = "HTTP ${c.responseCode} | ${c.contentType ?: "نوع غير معروف"}"
                c.disconnect()
            } catch (e: Exception) {
                result = "فشل الاتصال: ${e.javaClass.simpleName}: ${e.message}"
            }
            runOnUiThread { status.text = "الحالة: $result" }
        }
    }

    private fun playStream() {
        val url = buildUrl()
        try {
            if (player == null) {
                player = ExoPlayer.Builder(this).build().also { p ->
                    playerView.player = p
                    p.addListener(object : Player.Listener {
                        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                            status.text = "خطأ تشغيل: ${error.errorCodeName}"
                        }
                        override fun onPlaybackStateChanged(playbackState: Int) {
                            status.text = when (playbackState) {
                                Player.STATE_BUFFERING -> "الحالة: جارٍ تحميل البث..."
                                Player.STATE_READY -> "الحالة: البث جاهز"
                                Player.STATE_ENDED -> "الحالة: انتهى البث"
                                else -> status.text
                            }
                        }
                    })
                }
            }
            player?.setMediaItem(MediaItem.fromUri(url))
            player?.prepare()
            player?.play()
            status.text = "الحالة: جارٍ تشغيل البث..."
        } catch (e: Exception) {
            status.text = "تعذر بدء المشغل: ${e.message}"
        }
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
    }

    override fun onDestroy() {
        playerView.player = null
        player?.release()
        player = null
        super.onDestroy()
    }
}
