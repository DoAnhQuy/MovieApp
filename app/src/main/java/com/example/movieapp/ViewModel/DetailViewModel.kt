package com.example.movieapp.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.movieapp.Data.Repository.MovieRepository
import com.example.movieapp.Domain.Movies.Details
import com.example.movieapp.Domain.Movies.Images
import com.example.movieapp.Domain.Movies.Reviews
import com.example.movieapp.Domain.Movies.Videos
import com.example.movieapp.Domain.Movies.Credits

/**
 * ViewModel cho DetailActivity
 * Quản lý logic và data cho màn hình chi tiết phim
 * 
 * @param application Application context
 */
class DetailViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MovieRepository(application.applicationContext)

    // LiveData cho Movie Details
    private val _movieDetails = MutableLiveData<Details?>()
    val movieDetails: LiveData<Details?> = _movieDetails

    // LiveData cho Movie Images
    private val _movieImages = MutableLiveData<Images?>()
    val movieImages: LiveData<Images?> = _movieImages

    // LiveData cho Movie Videos
    private val _movieVideos = MutableLiveData<Videos?>()
    val movieVideos: LiveData<Videos?> = _movieVideos
    // LiveData cho credits (cast)
    private val _movieCredits = MutableLiveData<Credits?>()
    val movieCredits: LiveData<Credits?> = _movieCredits

    // LiveData cho Movie Reviews
    private val _movieReviews = MutableLiveData<Reviews?>()
    val movieReviews: LiveData<Reviews?> = _movieReviews

    // LiveData cho loading states
    private val _isLoadingDetails = MutableLiveData<Boolean>()
    val isLoadingDetails: LiveData<Boolean> = _isLoadingDetails

    private val _isLoadingImages = MutableLiveData<Boolean>()
    val isLoadingImages: LiveData<Boolean> = _isLoadingImages

    private val _isLoadingVideos = MutableLiveData<Boolean>()
    val isLoadingVideos: LiveData<Boolean> = _isLoadingVideos

    private val _isLoadingReviews = MutableLiveData<Boolean>()
    val isLoadingReviews: LiveData<Boolean> = _isLoadingReviews

    // LiveData cho error messages
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    /**
     * Load thông tin chi tiết phim
     * 
     * @param movieId ID của phim
     */
    fun loadMovieDetails(movieId: Int) {
        _isLoadingDetails.value = true
        repository.getMovieDetails(movieId, object : MovieRepository.ApiCallback<Details> {
            override fun onSuccess(data: Details) {
                _movieDetails.postValue(data)
                _isLoadingDetails.postValue(false)
            }

            override fun onError(error: String) {
                _errorMessage.postValue(error)
                _isLoadingDetails.postValue(false)
            }
        })
    }

    /**
     * Load hình ảnh của phim
     * 
     * @param movieId ID của phim
     */
    fun loadMovieImages(movieId: Int) {
        _isLoadingImages.value = true
        repository.getMovieImages(movieId, object : MovieRepository.ApiCallback<Images> {
            override fun onSuccess(data: Images) {
                _movieImages.postValue(data)
                _isLoadingImages.postValue(false)
            }

            override fun onError(error: String) {
                _isLoadingImages.postValue(false)
                // Không hiển thị error cho images vì không critical
            }
        })
    }

    /**
     * Load video/trailer của phim
     * 
     * @param movieId ID của phim
     */
    fun loadMovieVideos(movieId: Int) {
        _isLoadingVideos.value = true
        repository.getMovieVideos(movieId, object : MovieRepository.ApiCallback<Videos> {
            override fun onSuccess(data: Videos) {
                _movieVideos.postValue(data)
                _isLoadingVideos.postValue(false)
            }

            override fun onError(error: String) {
                _isLoadingVideos.postValue(false)
                // Không hiển thị error cho videos vì không critical
            }
        })
    }

    /**
     * Load credits (cast & crew) của phim
     */
    fun loadMovieCredits(movieId: Int) {
        repository.getMovieCredits(movieId, object : MovieRepository.ApiCallback<Credits> {
            override fun onSuccess(data: Credits) {
                _movieCredits.postValue(data)
            }

            override fun onError(error: String) {
                // Không bắt buộc hiển thị lỗi credits
            }
        })
    }

    /**
     * Load đánh giá của phim
     * 
     * @param movieId ID của phim
     */
    fun loadMovieReviews(movieId: Int) {
        _isLoadingReviews.value = true
        repository.getMovieReviews(movieId, 1, object : MovieRepository.ApiCallback<Reviews> {
            override fun onSuccess(data: Reviews) {
                _movieReviews.postValue(data)
                _isLoadingReviews.postValue(false)
            }

            override fun onError(error: String) {
                _isLoadingReviews.postValue(false)
                // Không hiển thị error cho reviews vì không critical
            }
        })
    }

    /**
     * Load tất cả dữ liệu cho màn hình chi tiết
     * 
     * @param movieId ID của phim
     */
    fun loadAllMovieData(movieId: Int) {
        loadMovieDetails(movieId)
        loadMovieImages(movieId)
        loadMovieVideos(movieId)
        loadMovieCredits(movieId)
        loadMovieReviews(movieId)
    }
}
