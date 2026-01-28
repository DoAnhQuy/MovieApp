package com.example.movieapp.Domain.Keywords

data class Movies(
    val id: Int,
    val page: Int,
    val results: List<ResultX>,
    val total_pages: Int,
    val total_results: Int
)