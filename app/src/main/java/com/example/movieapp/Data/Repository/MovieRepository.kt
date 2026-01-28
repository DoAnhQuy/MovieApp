package com.example.movieapp.Data.Repository

import android.content.Context
import android.util.Log
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.movieapp.Data.Mapper.MovieMapper
import com.example.movieapp.Domain.Common.MovieDates
import com.example.movieapp.Domain.Common.MovieListResponse
import com.example.movieapp.Domain.Common.MovieListResponseWithDates
import com.example.movieapp.Domain.Movies.Details
import com.example.movieapp.Domain.Movies.Images
import com.example.movieapp.Domain.Movies.Reviews
import com.example.movieapp.Domain.Movies.Videos
import com.example.movieapp.Domain.Genres.MovieList as GenreList
import com.example.movieapp.Domain.MovieLists.Popular
import com.example.movieapp.Domain.MovieLists.TopRated
import com.example.movieapp.Domain.MovieLists.NowPlaying
import com.example.movieapp.Domain.MovieLists.UpComming
import com.example.movieapp.Domain.Genres.DiscoverMovie
import com.example.movieapp.Domain.Movies.Credits
import com.example.movieapp.Utils.ApiUtils
import com.google.gson.Gson

/**
 * Repository layer cho Movie App
 * Quản lý tất cả các API calls và data operations
 *
 * @param context Context của ứng dụng
 */
class MovieRepository(private val context: Context) {
    private val requestQueue: RequestQueue = Volley.newRequestQueue(context)
    private val gson = Gson()

    /**
     * Callback interface cho các API calls
     */
    interface ApiCallback<T> {
        fun onSuccess(data: T)
        fun onError(error: String)
    }

    /**
     * Lấy danh sách phim phổ biến
     *
     * @param page Số trang (mặc định: 1)
     * @param callback Callback để xử lý kết quả
     */
    fun getPopularMovies(page: Int = 1, callback: ApiCallback<MovieListResponse>) {
        val url = ApiUtils.getPopularMoviesUrl(page)
        makeRequestWithMapping(url, Popular::class.java, callback) { popular ->
            MovieListResponse(
                page = popular.page,
                results = popular.results.map { MovieMapper.toMovieResult(it) },
                total_pages = popular.total_pages,
                total_results = popular.total_results
            )
        }
    }


    /**
     * Lấy thông tin chi tiết của một bộ phim
     *
     * @param movieId ID của phim
     * @param callback Callback để xử lý kết quả
     */
    fun getMovieDetails(movieId: Int, callback: ApiCallback<Details>) {
        val url = ApiUtils.getMovieDetailsUrl(movieId)
        makeRequest(url, Details::class.java, callback)
    }

    /**
     * Lấy hình ảnh của một bộ phim
     *
     * @param movieId ID của phim
     * @param callback Callback để xử lý kết quả
     */
    fun getMovieImages(movieId: Int, callback: ApiCallback<Images>) {
        val url = ApiUtils.getMovieImagesUrl(movieId)
        makeRequest(url, Images::class.java, callback)
    }

    /**
     * Lấy video/trailer của một bộ phim
     *
     * @param movieId ID của phim
     * @param callback Callback để xử lý kết quả
     */
    fun getMovieVideos(movieId: Int, callback: ApiCallback<Videos>) {
        val url = ApiUtils.getMovieVideosUrl(movieId)
        makeRequest(url, Videos::class.java, callback)
    }

    /**
     * Lấy credits (cast & crew) của một bộ phim
     */
    fun getMovieCredits(movieId: Int, callback: ApiCallback<Credits>) {
        val url = ApiUtils.getMovieCreditsUrl(movieId)
        makeRequest(url, Credits::class.java, callback)
    }

    /**
     * Lấy đánh giá của một bộ phim
     *
     * @param movieId ID của phim
     * @param page Số trang (mặc định: 1)
     * @param callback Callback để xử lý kết quả
     */
    fun getMovieReviews(movieId: Int, page: Int = 1, callback: ApiCallback<Reviews>) {
        val url = ApiUtils.getMovieReviewsUrl(movieId, page)
        makeRequest(url, Reviews::class.java, callback)
    }

    /**
     * Lấy danh sách thể loại phim
     *
     * @param callback Callback để xử lý kết quả
     */
    fun getGenres(callback: ApiCallback<GenreList>) {
        val url = ApiUtils.getGenresListUrl()
        makeRequest(url, GenreList::class.java, callback)
    }

    /**
     * Lấy danh sách phim được đánh giá cao nhất
     *
     * @param page Số trang (mặc định: 1)
     * @param callback Callback để xử lý kết quả
     */
    fun getTopRatedMovies(page: Int = 1, callback: ApiCallback<MovieListResponseWithDates>) {
        val url = ApiUtils.getTopRatedMoviesUrl(page)
        makeRequestWithMapping(url, TopRated::class.java, callback) { topRated ->
            MovieListResponseWithDates(
                dates = MovieDates(
                    maximum = "",
                    minimum = ""
                ),
                page = topRated.page,
                results = topRated.results.map { MovieMapper.toMovieResult(it) },
                total_pages = topRated.total_pages,
                total_results = topRated.total_results
            )
        }
    }



    /**
     * Lấy danh sách phim đang chiếu
     *
     * @param page Số trang (mặc định: 1)
     * @param callback Callback để xử lý kết quả
     */
    fun getNowPlayingMovies(page: Int = 1, callback: ApiCallback<MovieListResponseWithDates>) {
        val url = ApiUtils.getNowPlayingMoviesUrl(page)
        makeRequestWithMapping(url, NowPlaying::class.java, callback) { nowPlaying ->
            MovieListResponseWithDates(
                dates = MovieDates(
                    maximum = nowPlaying.dates.maximum,
                    minimum = nowPlaying.dates.minimum
                ),
                page = nowPlaying.page,
                results = nowPlaying.results.map { MovieMapper.toMovieResult(it) },
                total_pages = nowPlaying.total_pages,
                total_results = nowPlaying.total_results
            )
        }
    }

    /**
     * Lấy danh sách phim sắp chiếu
     *
     * @param page Số trang (mặc định: 1)
     * @param callback Callback để xử lý kết quả
     */
    fun getUpcomingMovies(page: Int = 1, callback: ApiCallback<MovieListResponseWithDates>) {
        val url = ApiUtils.getUpcomingMoviesUrl(page)
        makeRequestWithMapping(url, UpComming::class.java, callback) { upcoming ->
            MovieListResponseWithDates(
                dates = MovieDates(
                    maximum = upcoming.dates.maximum,
                    minimum = upcoming.dates.minimum
                ),
                page = upcoming.page,
                results = upcoming.results.map { MovieMapper.toMovieResult(it) },
                total_pages = upcoming.total_pages,
                total_results = upcoming.total_results
            )
        }
    }


    /**
     * Tìm kiếm phim
     *
     * @param query Từ khóa tìm kiếm
     * @param page Số trang (mặc định: 1)
     * @param callback Callback để xử lý kết quả
     */
    fun searchMovies(query: String, page: Int = 1, callback: ApiCallback<MovieListResponse>) {
        val url = ApiUtils.getSearchMoviesUrl(query, page)
        makeRequestWithMapping(url, DiscoverMovie::class.java, callback) { searchResult ->
            MovieListResponse(
                page = searchResult.page,
                results = searchResult.results.map { MovieMapper.toMovieResult(it) },
                total_pages = searchResult.total_pages,
                total_results = searchResult.total_results
            )
        }
    }

    /**
     * Lấy danh sách phim theo thể loại
     *
     * @param genreId ID của thể loại
     * @param page Số trang (mặc định: 1)
     * @param callback Callback để xử lý kết quả
     */
    fun getMoviesByGenre(genreId: Int, page: Int = 1, callback: ApiCallback<MovieListResponse>) {
        val url = ApiUtils.getDiscoverMoviesByGenreUrl(genreId, page)
        makeRequestWithMapping(url, DiscoverMovie::class.java, callback) { discoverMovie ->
            MovieListResponse(
                page = discoverMovie.page,
                results = discoverMovie.results.map { MovieMapper.toMovieResult(it) },
                total_pages = discoverMovie.total_pages,
                total_results = discoverMovie.total_results
            )
        }
    }

    /**
     * Generic method để thực hiện API request
     *
     * @param url URL của API endpoint
     * @param clazz Class type để parse JSON response
     * @param callback Callback để xử lý kết quả
     */
    private fun <T> makeRequest(url: String, clazz: Class<T>, callback: ApiCallback<T>) {
        val stringRequest = StringRequest(
            Request.Method.GET,
            url,
            { response ->
                try {
                    val data = gson.fromJson(response, clazz)
                    callback.onSuccess(data)
                } catch (e: Exception) {
                    Log.e("MovieRepository", "Error parsing JSON: ${e.message}", e)
                    callback.onError("Lỗi parse dữ liệu: ${e.message}")
                }
            },
            { error ->
                Log.e("MovieRepository", "Error: ${error.message}", error)
                callback.onError("Lỗi kết nối: ${error.message}")
            }
        )
        requestQueue.add(stringRequest)
    }

    /**
     * Generic method để thực hiện API request với mapping
     *
     * @param url URL của API endpoint
     * @param clazz Class type để parse JSON response
     * @param callback Callback để xử lý kết quả
     * @param mapper Function để map từ domain model cũ sang model mới
     */
    private fun <T, R> makeRequestWithMapping(
        url: String,
        clazz: Class<T>,
        callback: ApiCallback<R>,
        mapper: (T) -> R
    ) {
        val stringRequest = StringRequest(
            Request.Method.GET,
            url,
            { response ->
                try {
                    val data = gson.fromJson(response, clazz)
                    val mappedData = mapper(data)
                    callback.onSuccess(mappedData)
                } catch (e: Exception) {
                    Log.e("MovieRepository", "Error parsing JSON: ${e.message}", e)
                    callback.onError("Lỗi parse dữ liệu: ${e.message}")
                }
            },
            { error ->
                Log.e("MovieRepository", "Error: ${error.message}", error)
                callback.onError("Lỗi kết nối: ${error.message}")
            }
        )
        requestQueue.add(stringRequest)
    }
}
