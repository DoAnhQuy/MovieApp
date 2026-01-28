package com.example.movieapp.Domain.Movies

data class Lists(
    val id: Int,
    val page: Int,
    val results: List<Result>,
    val total_pages: Int,
    val total_results: Int
)