package com.example.movieapp.Domain.MovieLists

data class TopRated(
    val page: Int,
    val results: List<ResultXX>,
    val total_pages: Int,
    val total_results: Int,
)
