package com.example.movieapp.Activity

import android.content.Intent
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View.GONE
import android.view.View.VISIBLE
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.movieapp.Adapter.FilmListAdapter
import com.example.movieapp.R
import com.example.movieapp.ViewModel.MainViewModel
import com.example.movieapp.databinding.ActivityMainBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth


/**
 * MainActivity - Màn hình chính của ứng dụng
 * Hiển thị danh sách phim phổ biến và sắp chiếu
 */
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    
    private lateinit var adapterPopular: FilmListAdapter
    private lateinit var adapterUpComing: FilmListAdapter
    private lateinit var adapterNowPlaying: FilmListAdapter
    private lateinit var adapterTopRated: FilmListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Khởi tạo Firebase (nếu google-services.json được thêm vào project)
        var firebaseInitialized = false
        try {
            val app = FirebaseApp.initializeApp(this)
            firebaseInitialized = app != null || FirebaseApp.getApps(this).isNotEmpty()
        } catch (e: Exception) {
            // ignore if initialization fails (developer may add google-services.json later)
            firebaseInitialized = false
        }

        // Nếu Firebase đã khởi tạo thì dùng FirebaseAuth, ngược lại fallback sang SharedPreferences check cũ
        if (firebaseInitialized) {
            val currentUser = try {
                FirebaseAuth.getInstance().currentUser
            } catch (e: Exception) {
                null
            }
            if (currentUser == null) {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                return
            }
        } else {
            // fallback: kiểm tra SharedPreferences (trước khi tích hợp Firebase)
        val prefs = getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("is_logged_in", false)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
            }
        }
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Sử dụng binding để lấy BottomNavigationView thay vì findViewById
        val bottomNavigationView = binding.bottomNavigationView
        // Thiết lập listener cho các tab ở thanh điều hướng dưới cùng
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Đang ở MainActivity (Home) — không cần chuyển màn hình
                    true
                }
                R.id.nav_favorites -> {
                    // Mở màn hình Yêu thích. Bọc try/catch để tránh crash nếu có lỗi.
                    try {
                    startActivity(Intent(this, FavoritesActivity::class.java))
                    } catch (e: Exception) {
                        // Nếu có lỗi, thông báo cho người dùng (không thoát app)
                        android.widget.Toast.makeText(this, "Không thể mở mục Yêu thích", android.widget.Toast.LENGTH_SHORT).show()
                    }
                    true
                }
                R.id.nav_categories -> {
                    // Mở màn hình Thể loại
                    try {
                    startActivity(Intent(this, CategoriesActivity::class.java))
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(this, "Không thể mở mục Thể loại", android.widget.Toast.LENGTH_SHORT).show()
                    }
                    true
                }
                R.id.nav_account -> {
                    // Navigate to Account
                    try {
                    startActivity(Intent(this, AccountActivity::class.java))
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(this, "Không thể mở mục Tài khoản", android.widget.Toast.LENGTH_SHORT).show()
                    }
                    true
                }
                else -> false
            }
        }

        initView()
        setupSearchBar()
        setupObservers()
        viewModel.loadAllData()
    }

    /**
     * Khởi tạo các view components
     */
    private fun initView() {
        binding.rcViewNowPlaying.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rcViewUpComing.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rcViewTopRated.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rcViewPopular.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.scrollView2.visibility = VISIBLE

        // Setup search bar
        setupSearchBar()
    }

    /**
     * Setup search bar functionality
     */
    private fun setupSearchBar() {
        binding.edtSearch.setOnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
        }
        
        binding.edtSearch.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                val intent = Intent(this, SearchActivity::class.java)
                startActivity(intent)
            }
        }
        
        binding.edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (!s.isNullOrBlank() && s.length > 2) {
                    val intent = Intent(this@MainActivity, SearchActivity::class.java)
                    intent.putExtra("query", s.toString())
                    startActivity(intent)
                }
            }
        })
    }

    /**
     * Setup LiveData observers để cập nhật UI khi data thay đổi
     */
    private fun setupObservers() {
        // Popular Movies
        viewModel.popularMovies.observe(this, Observer { movies ->
            adapterPopular = FilmListAdapter(movies, this)
            binding.rcViewPopular.adapter = adapterPopular
            binding.scrollView2.visibility = VISIBLE
        })

        // Upcoming Movies
        viewModel.upcomingMovies.observe(this, Observer { movies ->
            adapterUpComing = FilmListAdapter(movies, this)
            binding.rcViewUpComing.adapter = adapterUpComing
        })

        // NowPlaying Movies
        viewModel.nowplayingMovies.observe(this, Observer { movies ->
            adapterNowPlaying = FilmListAdapter(movies, this)
            binding.rcViewNowPlaying.adapter = adapterNowPlaying
        })
        // TopRated Movies
        viewModel.topratedMovies.observe(this, Observer { movies ->
            adapterTopRated = FilmListAdapter(movies, this)
            binding.rcViewTopRated.adapter = adapterTopRated
        })

        // loading states
        viewModel.isLoadingPopular.observe(this, Observer { isLoading ->
            binding.loading3.visibility = if (isLoading) VISIBLE else GONE
        })

        viewModel.isLoadingUpcoming.observe(this, Observer { isLoading ->
            binding.loading2.visibility = if (isLoading) VISIBLE else GONE
        })
        viewModel.isLoadingNowPlaying.observe(this, Observer { isLoading ->
            binding.loading1.visibility = if (isLoading) VISIBLE else GONE
        })
        viewModel.isLoadingTopRated.observe(this, Observer { isLoading ->
            binding.loading4.visibility = if (isLoading) VISIBLE else GONE
        })

        // error messages
        viewModel.errorMessage.observe(this, Observer { error ->
            // TODO: Hiển thị error message cho user
        })
    }
}