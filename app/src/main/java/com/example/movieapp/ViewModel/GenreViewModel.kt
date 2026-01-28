package com.example.movieapp.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.movieapp.Data.Repository.MovieRepository
import com.example.movieapp.Domain.Common.MovieListResponse
import com.example.movieapp.Domain.Genres.Genre
import com.example.movieapp.Domain.Genres.MovieList

/**
 * ViewModel cho GenreActivity
 * Quản lý logic và data cho màn hình thể loại
 * 
 * @param application Application context
 */
class GenreViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MovieRepository(application.applicationContext)

    // LiveData cho danh sách thể loại
    private val _genres = MutableLiveData<List<Genre>>()
    val genres: LiveData<List<Genre>> = _genres

    // LiveData cho danh sách phim theo thể loại
    private val _moviesByGenre = MutableLiveData<List<com.example.movieapp.Domain.Common.MovieResult>>()
    val moviesByGenre: LiveData<List<com.example.movieapp.Domain.Common.MovieResult>> = _moviesByGenre

    // LiveData cho thể loại được chọn
    private val _selectedGenre = MutableLiveData<Genre?>()
    val selectedGenre: LiveData<Genre?> = _selectedGenre

    // LiveData cho loading states
    private val _isLoadingGenres = MutableLiveData<Boolean>()
    val isLoadingGenres: LiveData<Boolean> = _isLoadingGenres

    private val _isLoadingMovies = MutableLiveData<Boolean>()
    val isLoadingMovies: LiveData<Boolean> = _isLoadingMovies

    // LiveData cho error messages
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    /**
     * Load danh sách thể loại
     */
    fun loadGenres() {
        _isLoadingGenres.value = true
        repository.getGenres(object : MovieRepository.ApiCallback<MovieList> {
            override fun onSuccess(data: MovieList) {
                _genres.postValue(data.genres)
                _isLoadingGenres.postValue(false)
            }

            override fun onError(error: String) {
                _errorMessage.postValue(error)
                _isLoadingGenres.postValue(false)
            }
        })
    }

    /**
     * Load danh sách phim theo thể loại
     * 
     * @param genreId ID của thể loại
     */
    fun loadMoviesByGenre(genreId: Int) {
        _isLoadingMovies.value = true
        repository.getMoviesByGenre(genreId, 1, object : MovieRepository.ApiCallback<MovieListResponse> {
            override fun onSuccess(data: MovieListResponse) {
                _moviesByGenre.postValue(data.results)
                _isLoadingMovies.postValue(false)
            }

            override fun onError(error: String) {
                _errorMessage.postValue(error)
                _isLoadingMovies.postValue(false)
            }
        })
    }

    /**
     * Chọn một thể loại
     * 
     * @param genre Thể loại được chọn
     */
    fun selectGenre(genre: Genre) {
        _selectedGenre.value = genre
        loadMoviesByGenre(genre.id)
    }
}
