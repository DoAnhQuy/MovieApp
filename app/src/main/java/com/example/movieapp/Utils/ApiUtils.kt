package com.example.movieapp.Utils

/**
 * Utility class quản lý TMDB API endpoints và URLs
 * Cung cấp các helper functions để tạo API URLs và image URLs
 */
object ApiUtils {
    // TMDB API Base URLs
    /** Base URL cho TMDB API v3 */
    const val BASE_URL = "https://api.themoviedb.org/3/"
    
    /** Base URL cho image với kích thước w500 (poster) */
    const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500"
    
    /** Base URL cho backdrop image với kích thước w780 */
    const val BACKDROP_BASE_URL = "https://image.tmdb.org/t/p/w780"
    
    /** Base URL cho image gốc (kích thước lớn nhất) */
    const val ORIGINAL_IMAGE_BASE_URL = "https://image.tmdb.org/t/p/original"
    
    /**
     * TMDB API Key
     * TODO: Thay thế bằng API key của bạn
     * Lấy API key tại: https://www.themoviedb.org/settings/api
     */
    const val API_KEY = "73b0edbf57f1f3980e357937f72854ae"
    const val language = "vi-VN"
    
    // ========== Movie Lists Endpoints ==========
    
    /**
     * Lấy URL cho API phim phổ biến
     * 
     * @param page Số trang (mặc định: 1)
     * @return URL endpoint cho popular movies
     */
    fun getPopularMoviesUrl(page: Int = 1): String = 
        "https://api.themoviedb.org/3/movie/popular?api_key=$API_KEY&language=$language&page=$page"
    
    /**
     * Lấy URL cho API phim được đánh giá cao nhất
     * 
     * @param page Số trang (mặc định: 1)
     * @return URL endpoint cho top rated movies
     */
    fun getTopRatedMoviesUrl(page: Int = 1): String = 
        "https://api.themoviedb.org/3/movie/top_rated?api_key=$API_KEY&page=$page&language=$language"
    
    /**
     * Lấy URL cho API phim đang chiếu
     * 
     * @param page Số trang (mặc định: 1)
     * @return URL endpoint cho now playing movies
     */
    fun getNowPlayingMoviesUrl(page: Int = 1): String = 
        "https://api.themoviedb.org/3/movie/now_playing?api_key=$API_KEY&page=$page&language=$language"
    
    /**
     * Lấy URL cho API phim sắp chiếu
     * 
     * @param page Số trang (mặc định: 1)
     * @return URL endpoint cho upcoming movies
     */
    fun getUpcomingMoviesUrl(page: Int = 1): String = 
        "https://api.themoviedb.org/3/movie/upcoming?api_key=$API_KEY&page=$page&language=$language"
    
    // ========== Movie Details Endpoints ==========
    
    /**
     * Lấy URL cho API chi tiết phim
     * 
     * @param movieId ID của phim
     * @return URL endpoint cho movie details
     */
    fun getMovieDetailsUrl(movieId: Int): String = 
        "https://api.themoviedb.org/3/movie/$movieId?api_key=$API_KEY&language=$language"
    
    /**
     * Lấy URL cho API hình ảnh của phim
     * 
     * @param movieId ID của phim
     * @return URL endpoint cho movie images
     */
    fun getMovieImagesUrl(movieId: Int): String = 
        "https://api.themoviedb.org/3/movie/$movieId/images?api_key=$API_KEY"
    
    /**
     * Lấy URL cho API video/trailer của phim
     * 
     * @param movieId ID của phim
     * @return URL endpoint cho movie videos
     */
    fun getMovieVideosUrl(movieId: Int): String = 
        "https://api.themoviedb.org/3/movie/$movieId/videos?api_key=$API_KEY&language=$language"
    
    /**
     * Lấy URL cho API credits của phim (cast & crew)
     */
    fun getMovieCreditsUrl(movieId: Int): String =
        "https://api.themoviedb.org/3/movie/$movieId/credits?api_key=$API_KEY&language=$language"
    
    /**
     * Lấy URL cho API đánh giá của phim
     * 
     * @param movieId ID của phim
     * @param page Số trang (mặc định: 1)
     * @return URL endpoint cho movie reviews
     */
    fun getMovieReviewsUrl(movieId: Int, page: Int = 1): String = 
        "https://api.themoviedb.org/3/movie/$movieId/reviews?api_key=$API_KEY&page=$page&language=$language"
    
    // ========== Search Endpoints ==========
    
    /**
     * Lấy URL cho API tìm kiếm phim
     * 
     * @param query Từ khóa tìm kiếm
     * @param page Số trang (mặc định: 1)
     * @return URL endpoint cho search movies
     */
    fun getSearchMoviesUrl(query: String, page: Int = 1): String = 
        "https://api.themoviedb.org/3/search/movie?api_key=$API_KEY&query=${java.net.URLEncoder.encode(query, "UTF-8")}&page=$page&language=$language"
    
    /**
     * Lấy URL cho API tìm kiếm keywords
     * 
     * @param query Từ khóa tìm kiếm
     * @param page Số trang (mặc định: 1)
     * @return URL endpoint cho search keywords
     */
    fun getSearchKeywordsUrl(query: String, page: Int = 1): String = 
        "https://api.themoviedb.org/3/search/keyword?api_key=$API_KEY&query=${java.net.URLEncoder.encode(query, "UTF-8")}&page=$page"
    
    // ========== Genres Endpoints ==========
    
    /**
     * Lấy URL cho API danh sách thể loại
     * 
     * @return URL endpoint cho genres list
     */
    fun getGenresListUrl(): String = 
        "https://api.themoviedb.org/3/genre/movie/list?api_key=$API_KEY&language=$language"
    
    /**
     * Lấy URL cho API phim theo thể loại
     * 
     * @param genreId ID của thể loại
     * @param page Số trang (mặc định: 1)
     * @return URL endpoint cho discover movies by genre
     */
    fun getDiscoverMoviesByGenreUrl(genreId: Int, page: Int = 1): String = 
        "https://api.themoviedb.org/3/discover/movie?api_key=$API_KEY&with_genres=$genreId&page=$page&language=$language&sort_by=popularity.desc"
    
    // ========== Collections Endpoints ==========
    
    /**
     * Lấy URL cho API chi tiết collection
     * 
     * @param collectionId ID của collection
     * @return URL endpoint cho collection details
     */
    fun getCollectionDetailsUrl(collectionId: Int): String = 
        "https://api.themoviedb.org/3/collection/$collectionId?api_key=$API_KEY&language=$language"
    
    // ========== Helper Functions ==========
    
    /**
     * Tạo full URL cho poster image
     * 
     * @param posterPath Đường dẫn poster từ API response (ví dụ: /abc123.jpg)
     * @return Full URL của poster image, hoặc empty string nếu posterPath null/empty
     */
    fun getImageUrl(posterPath: String?): String {
        return if (!posterPath.isNullOrEmpty()) {
            // Loại bỏ dấu / ở đầu nếu có
            val cleanPath = if (posterPath.startsWith("/")) posterPath else "/$posterPath"
            "$IMAGE_BASE_URL$cleanPath"
        } else {
            ""
        }
    }
    
    /**
     * Tạo full URL cho backdrop image
     * 
     * @param backdropPath Đường dẫn backdrop từ API response (ví dụ: /abc123.jpg)
     * @return Full URL của backdrop image, hoặc empty string nếu backdropPath null/empty
     */
    fun getBackdropUrl(backdropPath: String?): String {
        return if (!backdropPath.isNullOrEmpty()) {
            // Loại bỏ dấu / ở đầu nếu có
            val cleanPath = if (backdropPath.startsWith("/")) backdropPath else "/$backdropPath"
            "$BACKDROP_BASE_URL$cleanPath"
        } else {
            ""
        }
    }
}
