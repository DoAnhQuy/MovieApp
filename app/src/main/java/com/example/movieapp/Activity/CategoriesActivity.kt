package com.example.movieapp.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.movieapp.Utils.VerticalSpaceItemDecoration
import com.example.movieapp.Activity.AccountActivity
import com.example.movieapp.Activity.FavoritesActivity
import com.example.movieapp.Activity.MainActivity
import com.example.movieapp.Activity.MovieListActivity
import com.example.movieapp.Adapter.CategoryAdapter
import com.example.movieapp.R
import com.example.movieapp.ViewModel.GenreViewModel
import com.example.movieapp.databinding.ActivityCategoriesBinding
import com.google.android.material.bottomnavigation.BottomNavigationView

// Activity để hiển thị danh sách các thể loại phim
class CategoriesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCategoriesBinding
    private val viewModel: GenreViewModel by viewModels()
    private lateinit var categoryAdapter: CategoryAdapter // Thay đổi từ genreAdapter thành categoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // Kích hoạt chế độ hiển thị toàn màn hình
        binding = ActivityCategoriesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNavigationView() // Thiết lập thanh điều hướng dưới cùng
        setupCategoryRecyclerView() // Thiết lập RecyclerView cho các thể loại
        setupObservers() // Thiết lập các Observer để theo dõi dữ liệu
        viewModel.loadGenres() // Tải danh sách thể loại
    }

    // Thiết lập thanh điều hướng dưới cùng
    private fun setupBottomNavigationView() {
        // Dùng binding để lấy BottomNavigationView
        val bottomNavigationView = binding.bottomNavigationView
        // Thiết lập listener cho các tab dưới cùng (có try/catch để tránh crash)
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    try {
                        val intent = Intent(this, MainActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        startActivity(intent)
                    } catch (e: Exception) { /* bỏ qua */ }
                    finish()
                    true
                }
                R.id.nav_favorites -> {
                    try {
                        val intent = Intent(this, FavoritesActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        startActivity(intent)
                    } catch (e: Exception) { /* bỏ qua */ }
                    finish()
                    true
                }
                R.id.nav_categories -> {
                    // Đang ở màn hình Thể loại -> không làm gì
                    true
                }
                R.id.nav_account -> {
                    try { startActivity(Intent(this, AccountActivity::class.java)) } catch (e: Exception) { /* bỏ qua */ }
                    finish()
                    true
                }
                else -> false
            }
        }
        bottomNavigationView.selectedItemId = R.id.nav_categories // Đặt mục đã chọn mặc định
    }

    // Thiết lập RecyclerView cho các thể loại
    private fun setupCategoryRecyclerView() {
        // Hiển thị các thể loại theo chiều dọc (1 column) và cho phép cuộn
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        binding.genreRecyclerView.layoutManager = layoutManager

        // Thêm khoảng cách dọc giữa các item (16dp)
        val spacingDp = 16
        val spacingPx = (spacingDp * resources.displayMetrics.density).toInt()
        binding.genreRecyclerView.addItemDecoration(VerticalSpaceItemDecoration(spacingPx))
    }

    // Thiết lập các Observer để theo dõi dữ liệu từ ViewModel
    private fun setupObservers() {
        viewModel.genres.observe(this, Observer { categories -> // Đổi tên biến từ it thành categories
            categoryAdapter = CategoryAdapter(categories) { category -> // Sử dụng CategoryAdapter
                // Khi click vào thể loại -> mở màn hình lọc phim theo thể loại
                val intent = Intent(this, CategoryFilteredMoviesActivity::class.java)
                intent.putExtra("genreId", category.id) // Truyền ID thể loại
                intent.putExtra("genreName", category.name) // Truyền tên thể loại
                startActivity(intent)
            }
            binding.genreRecyclerView.adapter = categoryAdapter // Gán adapter cho RecyclerView
        })

        viewModel.errorMessage.observe(this, Observer { errorMessage -> // Đổi tên biến từ it thành errorMessage
            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show() // Hiển thị thông báo lỗi
        })
    }
}