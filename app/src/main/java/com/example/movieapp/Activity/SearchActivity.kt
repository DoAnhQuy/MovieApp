package com.example.movieapp.Activity

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View.GONE
import android.view.View.VISIBLE
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import com.example.movieapp.Adapter.FilmListAdapter
import com.example.movieapp.ViewModel.SearchViewModel
import com.example.movieapp.databinding.ActivitySearchBinding

/**
 * SearchActivity - Màn hình tìm kiếm phim
 * Cho phép người dùng tìm kiếm phim theo từ khóa
 */
class SearchActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySearchBinding
    private val viewModel: SearchViewModel by viewModels()
    
    private lateinit var adapter: FilmListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setupSearchBar()
        setupObservers()
        
        // Get search query from intent if available
        val query = intent.getStringExtra("query")
        if (!query.isNullOrBlank()) {
            binding.editTextSearch.setText(query)
            viewModel.searchMovies(query)
        }
    }

    /**
     * Khởi tạo các view components
     */
    private fun initView() {
        // Sử dụng GridLayoutManager với 2 cột để hiển thị hình ảnh cạnh nhau
        binding.rcSearchResults.layoutManager = GridLayoutManager(this, 2)
        
        binding.imgBack.setOnClickListener {
            finish()
        }
        
        binding.btnSearch.setOnClickListener {
            val query = binding.editTextSearch.text.toString()
            if (query.isNotBlank()) {
                viewModel.searchMovies(query)
            }
        }
    }

    /**
     * Setup search bar với TextWatcher để search real-time
     * Tìm kiếm ngay khi người dùng gõ từ khóa
     */
    private fun setupSearchBar() {
        binding.editTextSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString()?.trim() ?: ""
                if (query.isNotEmpty() && query.length >= 1) {
                    // Tìm kiếm ngay khi có ít nhất 1 ký tự
                    viewModel.searchMovies(query)
                } else {
                    viewModel.clearResults()
                }
            }
        })
    }

    /**
     * Setup LiveData observers để cập nhật UI khi data thay đổi
     */
    private fun setupObservers() {
        // Observe search results
        viewModel.searchResults.observe(this, Observer { movies ->
            adapter = FilmListAdapter(movies, this)
            binding.rcSearchResults.adapter = adapter
        })

        // Observe loading state
        viewModel.isLoading.observe(this, Observer { isLoading ->
            binding.progressBarSearch.visibility = if (isLoading) VISIBLE else GONE
            binding.rcSearchResults.visibility = if (isLoading) GONE else VISIBLE
        })

        // Observe has results
        viewModel.hasResults.observe(this, Observer { hasResults ->
            binding.txtNoResults.visibility = if (hasResults) GONE else VISIBLE
        })

        // Observe error messages
        viewModel.errorMessage.observe(this, Observer { error ->
            // TODO: Hiển thị error message cho user
        })
    }
}
