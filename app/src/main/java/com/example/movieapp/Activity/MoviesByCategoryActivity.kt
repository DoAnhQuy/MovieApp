package com.example.movieapp.Activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.movieapp.Activity.MovieListActivity
import com.example.movieapp.Adapter.CategoryAdapter
import com.example.movieapp.Domain.Genres.Genre
import com.example.movieapp.databinding.ActivityCategoriesBinding

class MoviesByCategoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCategoriesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoriesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val categories = listOf(
            Genre(1, "Action"),
            Genre(2, "Comedy"),
            Genre(3, "Drama"),
            Genre(4, "Horror"),
            Genre(5, "Romance")
        )

        val categoryAdapter = CategoryAdapter(categories) { category ->
            val intent = Intent(this, MovieListActivity::class.java)
            intent.putExtra("genreId", category.id)
            intent.putExtra("genreName", category.name)
            startActivity(intent)
        }

        binding.genreRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.genreRecyclerView.adapter = categoryAdapter
    }
}
