package com.example.movieapp.Activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.movieapp.databinding.ActivityImageViewerBinding

/**
 * Activity hiển thị ảnh fullscreen khi người dùng bấm vào ảnh trong gallery
 * Nhận extra "image_url" từ intent
 */
class ImageViewerActivity : AppCompatActivity() {
    private lateinit var binding: ActivityImageViewerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityImageViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val imageUrl = intent.getStringExtra("image_url") ?: ""
        if (imageUrl.isEmpty()) {
            finish()
            return
        }

        Glide.with(this)
            .load(imageUrl)
            .into(binding.imgFull)

        binding.btnClose.setOnClickListener { finish() }
    }
}


