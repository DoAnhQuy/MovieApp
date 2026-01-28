package com.example.movieapp.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.movieapp.Data.Repository.MovieRepository
import com.example.movieapp.Domain.Common.MovieListResponse
import com.example.movieapp.Domain.Common.MovieListResponseWithDates

/**
 * ViewModel cho MainActivity
 * Quản lý logic và data cho màn hình chính
 * 
 * @param application Application context
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MovieRepository(application.applicationContext)

    // LiveData cho Popular Movies
    private val _popularMovies = MutableLiveData<List<com.example.movieapp.Domain.Common.MovieResult>>()
    val popularMovies: LiveData<List<com.example.movieapp.Domain.Common.MovieResult>> = _popularMovies

    // LiveData cho Upcoming Movies
    private val _upcomingMovies = MutableLiveData<List<com.example.movieapp.Domain.Common.MovieResult>>()
    val upcomingMovies: LiveData<List<com.example.movieapp.Domain.Common.MovieResult>> = _upcomingMovies

    private val _nowplayingMovies = MutableLiveData<List<com.example.movieapp.Domain.Common.MovieResult>>()
    val nowplayingMovies: LiveData<List<com.example.movieapp.Domain.Common.MovieResult>> = _nowplayingMovies

    private val _topratedMovies = MutableLiveData<List<com.example.movieapp.Domain.Common.MovieResult>>()
    val topratedMovies: LiveData<List<com.example.movieapp.Domain.Common.MovieResult>> = _topratedMovies

    // LiveData cho loading state
    private val _isLoadingPopular = MutableLiveData<Boolean>()
    val isLoadingPopular: LiveData<Boolean> = _isLoadingPopular

    private val _isLoadingUpcoming = MutableLiveData<Boolean>()
    val isLoadingUpcoming: LiveData<Boolean> = _isLoadingUpcoming

    private val _isLoadingNowPlaying = MutableLiveData<Boolean>()
    val isLoadingNowPlaying: LiveData<Boolean> = _isLoadingNowPlaying

    private val _isLoadingTopRated = MutableLiveData<Boolean>()
    val isLoadingTopRated: LiveData<Boolean> = _isLoadingTopRated

    // LiveData cho error messages
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    /**
     * Load danh sách phim phổ biến
     */
    private fun loadPopularMovies() {
        _isLoadingPopular.value = true
        repository.getPopularMovies(1, object : MovieRepository.ApiCallback<MovieListResponse> {
            override fun onSuccess(data: MovieListResponse) {
                _popularMovies.postValue(data.results)
                _isLoadingPopular.postValue(false)
            }

            override fun onError(error: String) {
                _errorMessage.postValue(error)
                _isLoadingPopular.postValue(false)
            }
        })
    }

    /**
     * Load danh sách phim sắp chiếu
     */
    private fun loadUpcomingMovies() {
        _isLoadingUpcoming.value = true
        repository.getUpcomingMovies(1, object : MovieRepository.ApiCallback<MovieListResponseWithDates> {
            override fun onSuccess(data: MovieListResponseWithDates) {
                _upcomingMovies.postValue(data.results)
                _isLoadingUpcoming.postValue(false)
            }

            override fun onError(error: String) {
                _errorMessage.postValue(error)
                _isLoadingUpcoming.postValue(false)
            }
        })
    }

    private fun loadNowPlayingMovies() {
        _isLoadingNowPlaying.value = true
        repository.getNowPlayingMovies(1, object : MovieRepository.ApiCallback<MovieListResponseWithDates> {
            override fun onSuccess(data: MovieListResponseWithDates) {
                _nowplayingMovies.postValue(data.results)
                _isLoadingNowPlaying.postValue(false)
            }

            override fun onError(error: String) {
                _errorMessage.postValue(error)
                _isLoadingNowPlaying.postValue(false)
            }
        })
    }

    private fun loadTopRatedMovies() {
        _isLoadingTopRated.value = true
        repository.getTopRatedMovies(1, object : MovieRepository.ApiCallback<MovieListResponseWithDates> {
            override fun onSuccess(data: MovieListResponseWithDates) {
                _topratedMovies.postValue(data.results)
                _isLoadingTopRated.postValue(false)
            }

            override fun onError(error: String) {
                _errorMessage.postValue(error)
                _isLoadingTopRated.postValue(false)
            }
        })
    }

    /**
     * Load tất cả dữ liệu cho màn hình chính
     */
    fun loadAllData() {
        loadPopularMovies()
        loadUpcomingMovies()
        loadNowPlayingMovies()
        loadTopRatedMovies()
    }

}
