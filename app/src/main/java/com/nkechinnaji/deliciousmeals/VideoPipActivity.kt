package com.nkechinnaji.deliciousmeals

import android.app.PictureInPictureParams
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

const val EXTRA_YOUTUBE_URL = "youtube_url"

/** Activity that plays a YouTube video and enters PIP. Dismiss PIP to stop the video. */
class VideoPipActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val youtubeUrl = intent.getStringExtra(EXTRA_YOUTUBE_URL)
        val videoId = youtubeUrl?.let { youtubeVideoId(it) }

        if (videoId == null) {
            finish()
            return
        }

        setContent {
            Surface(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = {
                        WebView(this).apply {
                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    view?.postDelayed({
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            enterPip()
                                        }
                                    }, 1200)
                                }
                            }
                            webChromeClient = WebChromeClient()
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            loadDataWithBaseURL(
                                "https://www.youtube-nocookie.com",
                                youtubeEmbedHtml(videoId),
                                "text/html",
                                "UTF-8",
                                null,
                            )
                        }
                    },
                )
            }
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode)
        if (!isInPictureInPictureMode) {
            finish()
        }
    }

    private fun enterPip() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            try {
                enterPictureInPictureMode(params)
            } catch (_: Exception) {
                finish()
            }
        }
    }

    private fun youtubeVideoId(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val trimmed = url.trim()
        Regex("""[?&]v=([^&]+)""").find(trimmed)?.let { return it.groupValues[1] }
        Regex("""youtu\.be/([^?&\s]+)""").find(trimmed)?.let { return it.groupValues[1] }
        return null
    }

    private fun youtubeEmbedHtml(videoId: String): String = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>*{margin:0;padding:0} html,body{width:100%;height:100%;background:#000}
            .c{position:relative;width:100%;padding-bottom:56.25%;height:0}
            iframe{position:absolute;top:0;left:0;width:100%;height:100%;border:0}
            </style>
        </head>
        <body><div class="c"><iframe src="https://www.youtube-nocookie.com/embed/$videoId?playsinline=1&autoplay=1" referrerpolicy="strict-origin-when-cross-origin" allow="accelerometer;autoplay;encrypted-media;gyroscope;picture-in-picture" allowfullscreen></iframe></div></body>
        </html>
    """.trimIndent()
}
