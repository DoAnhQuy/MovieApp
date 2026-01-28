package com.example.movieapp.Domain.Common

/**
 * Model chung cho response từ các API trả về danh sách phim
 * Sử dụng cho: Popular, TopRated, NowPlaying, UpComing, Search, Discover
 * 
 * @param page Trang hiện tại
 * @param results Danh sách phim
 * @param total_pages Tổng số trang
 * @param total_results Tổng số kết quả
 */
data class MovieListResponse(
    val page: Int,
    val results: List<MovieResult>,
    val total_pages: Int,
    val total_results: Int
)

/**
 * Response có thêm dates cho NowPlaying và UpComing
 */
data class MovieListResponseWithDates(
    val dates: MovieDates?,
    val page: Int,
    val results: List<MovieResult>,
    val total_pages: Int,
    val total_results: Int
)

/**
 * Model cho khoảng thời gian phát hành
 */
data class MovieDates(
    val maximum: String,
    val minimum: String
)
