package com.example.movieapp.Activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.movieapp.Adapter.FilmListAdapter
import com.example.movieapp.Domain.Common.MovieResult
import com.example.movieapp.databinding.ActivityFavoritesBinding
import android.content.Context
import android.content.Intent
import com.example.movieapp.R
import com.google.gson.Gson

class FavoritesActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFavoritesBinding
    private lateinit var adapterFavorites: FilmListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoritesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Thiết lập BottomNavigationView giống các màn hình khác để chuyển đổi tab
        binding.bottomNavigationView.selectedItemId = R.id.nav_favorites
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Trở về MainActivity mà không tạo instance mới nếu đã tồn tại
                    try {
                        val intent = Intent(this, MainActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        startActivity(intent)
                    } catch (_: Exception) {}
                    finish()
                    true
                }
                R.id.nav_favorites -> true // đang ở favorites
                R.id.nav_categories -> {
                    try {
                        val intent = Intent(this, CategoriesActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        startActivity(intent)
                    } catch (_: Exception) {}
                    finish()
                    true
                }
                R.id.nav_account -> {
                    try { startActivity(Intent(this, AccountActivity::class.java)) } catch (_: Exception) {}
                    finish()
                    true
                }
                else -> false
            }
        }

        // Tải favorites từ SharedPreferences (các mục được lưu dưới key "fav_json_{movieId}")
        val prefs = getSharedPreferences("favorites_prefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val favoriteMovies = mutableListOf<MovieResult>()
        for ((key, value) in prefs.all) {
            if (key.startsWith("fav_json_")) {
                try {
                    val json = value as? String
                    if (json != null) {
                        val movie = gson.fromJson(json, MovieResult::class.java)
                        favoriteMovies.add(movie)
                    }
                } catch (e: Exception) {
                    // bỏ qua entry không hợp lệ
                }
            }
        }

        adapterFavorites = FilmListAdapter(favoriteMovies, this)

        binding.rcViewFavorites.layoutManager = LinearLayoutManager(this)
        binding.rcViewFavorites.adapter = adapterFavorites
    }
}
