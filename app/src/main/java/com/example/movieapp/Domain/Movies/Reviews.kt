package com.example.movieapp.Domain.Movies

data class Reviews(
    val id: Int,
    val page: Int,
    val results: List<ResultX>,
    val total_pages: Int,
    val total_results: Int
)