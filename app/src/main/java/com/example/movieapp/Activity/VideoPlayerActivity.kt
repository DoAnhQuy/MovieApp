package com.example.movieapp.Activity

import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.movieapp.databinding.ActivityVideoPlayerBinding

/**
 * Activity để phát video YouTube nhúng trong WebView
 * Nhận extra "video_key" (YouTube key) từ intent
 */
class VideoPlayerActivity : AppCompatActivity() {
    private lateinit var binding: ActivityVideoPlayerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityVideoPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Nếu intent chứa "tmdb_url" thì mở trang TMDB (WebView) — trang TMDB sẽ chứa player và có thể tự play via fragment #play=key
        val tmdbUrl = intent.getStringExtra("tmdb_url")
        val videoKey = intent.getStringExtra("video_key")

        // Setup WebView
        val webView: WebView = binding.webViewPlayer
        binding.progressBar.visibility = View.VISIBLE
        webView.settings.javaScriptEnabled = true
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                if (newProgress >= 90) {
                    binding.progressBar.visibility = View.GONE
                }
            }
        }

        when {
            !tmdbUrl.isNullOrEmpty() -> {
                // Mở trang TMDB trong WebView; nếu URL có fragment #play=key thì TMDB sẽ bật player
                webView.loadUrl(tmdbUrl)
            }
            !videoKey.isNullOrEmpty() -> {
                // Fallback: mở YouTube embed nếu chỉ có video key
                val embedUrl = "https://www.youtube.com/embed/$videoKey?autoplay=1&rel=0"
                webView.loadUrl(embedUrl)
            }
            else -> {
                // Không có gì để phát -> đóng activity
                finish()
                return
            }
        }

        binding.btnClose.setOnClickListener { finish() }
    }
}


