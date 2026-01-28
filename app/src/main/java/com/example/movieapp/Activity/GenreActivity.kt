package com.example.movieapp.Activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View.GONE
import android.view.View.VISIBLE
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.movieapp.Adapter.FilmListAdapter
import com.example.movieapp.Adapter.GenreAdapter
import com.example.movieapp.ViewModel.GenreViewModel
import com.example.movieapp.databinding.ActivityGenreBinding

/**
 * GenreActivity - Màn hình thể loại phim
 * Hiển thị danh sách thể loại và phim theo thể loại được chọn
 */
class GenreActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGenreBinding
    private val viewModel: GenreViewModel by viewModels()
    
    private lateinit var genreAdapter: GenreAdapter
    private lateinit var movieAdapter: FilmListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGenreBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setupObservers()
        viewModel.loadGenres()
    }

    /**
     * Khởi tạo các view components
     */
    private fun initView() {
        binding.rcGenres.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rcGenreMovies.layoutManager = GridLayoutManager(this, 2)
        
        binding.imgBack.setOnClickListener {
            finish()
        }
        
        binding.imgHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }

    /**
     * Setup LiveData observers để cập nhật UI khi data thay đổi
     */
    @SuppressLint("SetTextI18n")
    private fun setupObservers() {
        // Observe genres list
        viewModel.genres.observe(this, Observer { genres ->
            genreAdapter = GenreAdapter(genres) { genre ->
                viewModel.selectGenre(genre)
            }
            binding.rcGenres.adapter = genreAdapter
        })

        // Observe selected genre
        viewModel.selectedGenre.observe(this, Observer { genre ->
            genre?.let {
                binding.txtSelectedGenre.text = "Thể loại: ${it.name}"
            }
        })

        // Observe movies by genre
        viewModel.moviesByGenre.observe(this, Observer { movies ->
            movieAdapter = FilmListAdapter(movies, this)
            binding.rcGenreMovies.adapter = movieAdapter
        })

        // Observe loading states
        viewModel.isLoadingGenres.observe(this, Observer { isLoading ->
            binding.progressBarGenres.visibility = if (isLoading) VISIBLE else GONE
        })

        viewModel.isLoadingMovies.observe(this, Observer { isLoading ->
            binding.progressBarMovies.visibility = if (isLoading) VISIBLE else GONE
            binding.rcGenreMovies.visibility = if (isLoading) GONE else VISIBLE
        })

        // Observe error messages
        viewModel.errorMessage.observe(this, Observer { error ->
            // TODO: Hiển thị error message cho user
        })
    }
}
