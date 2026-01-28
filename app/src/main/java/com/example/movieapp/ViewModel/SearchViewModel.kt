package com.example.movieapp.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.movieapp.Data.Repository.MovieRepository
import com.example.movieapp.Domain.Common.MovieListResponse

/**
 * ViewModel cho SearchActivity
 * Quản lý logic và data cho màn hình tìm kiếm
 * 
 * @param application Application context
 */
class SearchViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MovieRepository(application.applicationContext)

    // LiveData cho search results
    private val _searchResults = MutableLiveData<List<com.example.movieapp.Domain.Common.MovieResult>>()
    val searchResults: LiveData<List<com.example.movieapp.Domain.Common.MovieResult>> = _searchResults

    // LiveData cho loading state
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // LiveData cho error messages
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    // LiveData để kiểm tra có kết quả không
    private val _hasResults = MutableLiveData<Boolean>()
    val hasResults: LiveData<Boolean> = _hasResults

    /**
     * Tìm kiếm phim
     * Tìm kiếm chính xác theo từ khóa người dùng nhập
     * 
     * @param query Từ khóa tìm kiếm
     */
    fun searchMovies(query: String) {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isBlank()) {
            _searchResults.value = emptyList()
            _hasResults.value = false
            return
        }

        _isLoading.value = true
        _hasResults.value = true

        // Gọi API với từ khóa chính xác
        repository.searchMovies(trimmedQuery, 1, object : MovieRepository.ApiCallback<MovieListResponse> {
            override fun onSuccess(data: MovieListResponse) {
                // Lọc kết quả để đảm bảo khớp với từ khóa (tùy chọn, có thể bỏ qua vì API đã filter)
                _searchResults.postValue(data.results)
                _hasResults.postValue(data.results.isNotEmpty())
                _isLoading.postValue(false)
            }

            override fun onError(error: String) {
                _errorMessage.postValue(error)
                _hasResults.postValue(false)
                _isLoading.postValue(false)
            }
        })
    }

    /**
     * Clear search results
     */
    fun clearResults() {
        _searchResults.value = emptyList()
        _hasResults.value = false
    }
}
