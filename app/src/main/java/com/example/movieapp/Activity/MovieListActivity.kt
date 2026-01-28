package com.example.movieapp.Activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import com.example.movieapp.Adapter.FilmListAdapter
import com.example.movieapp.ViewModel.GenreViewModel
import com.example.movieapp.databinding.ActivityMovieListBinding

class MovieListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMovieListBinding
    private val viewModel: GenreViewModel by viewModels()
    private lateinit var filmListAdapter: FilmListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMovieListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val genreId = intent.getIntExtra("genreId", -1)
        val genreName = intent.getStringExtra("genreName")

        if (genreId != -1 && genreName != null) {
            binding.txtGenreTitle.text = genreName
            setupMovieRecyclerView()
            setupObservers()
            viewModel.loadMoviesByGenre(genreId)
        } else {
            Toast.makeText(this, "Thể loại không hợp lệ", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupMovieRecyclerView() {
        binding.rcMovie.layoutManager = GridLayoutManager(this, 2) // Display in 2 columns
    }

    private fun setupObservers() {
        viewModel.moviesByGenre.observe(this, Observer {
            filmListAdapter = FilmListAdapter(it, this)
            binding.rcMovie.adapter = filmListAdapter
        })

        viewModel.isLoadingMovies.observe(this, Observer {
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        })

        viewModel.errorMessage.observe(this, Observer {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        })
    }
}