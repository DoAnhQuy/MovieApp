package com.example.movieapp.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import com.example.movieapp.Adapter.FilmListAdapter
import com.example.movieapp.R
import com.example.movieapp.ViewModel.GenreViewModel
import com.example.movieapp.databinding.ActivityCategoryFilteredMoviesBinding

/**
 * Activity hiển thị danh sách phim lọc theo thể loại (category/genre)
 * - Nhận `genreId` và `genreName` từ intent
 * - Sử dụng `GenreViewModel` để tải phim và hiển thị bằng `FilmListAdapter`
 */
class CategoryFilteredMoviesActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCategoryFilteredMoviesBinding
    private val viewModel: GenreViewModel by viewModels()
    private lateinit var filmListAdapter: FilmListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // Kích hoạt hiển thị toàn màn hình an toàn
        binding = ActivityCategoryFilteredMoviesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Lấy dữ liệu intent truyền đến
        val genreId = intent.getIntExtra("genreId", -1)
        val genreName = intent.getStringExtra("genreName")

        // Nếu genreId hợp lệ thì setup UI và load dữ liệu
        if (genreId != -1) {
            binding.categoryTitle.text = genreName ?: "Thể loại"
            binding.filteredMoviesRecyclerView.layoutManager = GridLayoutManager(this, 2) // 2 cột
            setupObservers()
            viewModel.loadMoviesByGenre(genreId)
        } else {
            // Nếu không có genreId hợp lệ thì thông báo và đóng activity
            Toast.makeText(this, "Thể loại không hợp lệ", Toast.LENGTH_SHORT).show()
            finish()
        }
        // Thiết lập BottomNavigationView giống các màn hình khác
        binding.bottomNavigationView.selectedItemId = R.id.nav_categories
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    try {
                        val intent = Intent(this, MainActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        startActivity(intent)
                    } catch (_: Exception) {}
                    finish()
                    true
                }
                R.id.nav_favorites -> {
                    try {
                        val intent = Intent(this, FavoritesActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        startActivity(intent)
                    } catch (_: Exception) {}
                    finish()
                    true
                }
                R.id.nav_categories -> true
                R.id.nav_account -> {
                    try {
                        val intent = Intent(this, AccountActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        startActivity(intent)
                    } catch (_: Exception) {}
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    // Thiết lập observers để nhận dữ liệu từ ViewModel
    private fun setupObservers() {
        // Khi danh sách phim theo thể loại thay đổi, cập nhật adapter
        viewModel.moviesByGenre.observe(this, Observer { movies ->
            filmListAdapter = FilmListAdapter(movies, this)
            binding.filteredMoviesRecyclerView.adapter = filmListAdapter
        })

        // Hiển thị thông báo lỗi nếu có
        viewModel.errorMessage.observe(this, Observer { errorMessage ->
            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
        })
    }
}


