package com.example.movieapp.Domain.MovieLists

data class UpComming(
    val dates: DatesX,
    val page: Int,
    val results: List<ResultXXX>,
    val total_pages: Int,
    val total_results: Int
)